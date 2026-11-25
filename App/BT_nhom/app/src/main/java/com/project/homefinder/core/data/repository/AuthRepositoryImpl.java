package com.project.homefinder.core.data.repository;

import android.content.SharedPreferences;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import com.project.homefinder.core.data.model.User;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Triển khai xử lý xác thực tài khoản qua Firebase Auth & Cloud Firestore.
 * Hỗ trợ lưu trữ phiên đăng nhập cục bộ và nhận diện 3 vai trò: TENANT, LANDLORD, ADMIN.
 */
@Singleton
public class AuthRepositoryImpl implements AuthRepository {

    private final FirebaseAuth auth;
    private final FirebaseFirestore firestore;
    private final SharedPreferences prefs;
    private final RoomRepository roomRepository;
    private final AppointmentRepository appointmentRepository;
    private final MarketRepository marketRepository;
    private final RentalRecordRepository rentalRecordRepository;

    @Inject
    public AuthRepositoryImpl(
            FirebaseAuth auth,
            FirebaseFirestore firestore,
            SharedPreferences prefs,
            RoomRepository roomRepository,
            AppointmentRepository appointmentRepository,
            MarketRepository marketRepository,
            RentalRecordRepository rentalRecordRepository
    ) {
        this.auth = auth;
        this.firestore = firestore;
        this.prefs = prefs;
        this.roomRepository = roomRepository;
        this.appointmentRepository = appointmentRepository;
        this.marketRepository = marketRepository;
        this.rentalRecordRepository = rentalRecordRepository;
    }

    @Override
    public void login(String email, String password, Callback<User> callback) {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            callback.onError("Vui lòng nhập đầy đủ email và mật khẩu.");
            return;
        }

        if (auth == null || firestore == null) {
            callback.onError("Chưa kết nối tới Firebase Authentication.");
            return;
        }

        // Đăng nhập thực tế 100% qua Firebase Authentication
        auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser() != null ? authResult.getUser().getUid() : "";
                    if (uid.isEmpty()) {
                        callback.onError("Không lấy được định danh người dùng.");
                        return;
                    }

                    // Đọc hồ sơ chi tiết và vai trò (Role) từ Firestore /users/{uid}
                    firestore.collection("users").document(uid).get()
                            .addOnSuccessListener(documentSnapshot -> {
                                User user;
                                if (documentSnapshot.exists()) {
                                    user = User.fromDocumentSnapshot(documentSnapshot);
                                    if (user == null) {
                                        callback.onError("Không thể đọc dữ liệu hồ sơ tài khoản. Vui lòng thử lại sau.");
                                        return;
                                    }
                                    if (user.getUserId() == null || user.getUserId().trim().isEmpty()) {
                                        user.setUserId(uid);
                                    }
                                    if (user.getRole() == null || user.getRole().trim().isEmpty()) {
                                        user.setRole(User.ROLE_TENANT);
                                    }
                                } else {
                                    user = new User(uid, email.trim(), "Người dùng RentHub", "", User.ROLE_TENANT, "");
                                    firestore.collection("users").document(uid).set(user);
                                }
                                if ("BANNED".equalsIgnoreCase(user.getStatus())) {
                                    logout();
                                    callback.onError("Tài khoản của bạn đã bị Quản trị viên tạm khóa.");
                                    return;
                                }
                                saveSession(user);
                                callback.onSuccess(user);
                            })
                            .addOnFailureListener(e -> callback.onError("Không thể tải hồ sơ tài khoản từ máy chủ: " + translateFirebaseError(e.getMessage())));
                })
                .addOnFailureListener(e -> {
                    callback.onError(translateFirebaseError(e.getMessage()));
                });
    }

    @Override
    public void loginWithGoogle(String idToken, Callback<User> callback) {
        if (idToken == null || idToken.isEmpty()) {
            callback.onError("Không lấy được mã xác thực Google Token.");
            return;
        }
        if (auth == null || firestore == null) {
            callback.onError("Chưa kết nối tới Firebase Authentication.");
            return;
        }

        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        auth.signInWithCredential(credential)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser == null) {
                        callback.onError("Không tìm thấy thông tin tài khoản Google.");
                        return;
                    }

                    String uid = firebaseUser.getUid();
                    String email = firebaseUser.getEmail() != null ? firebaseUser.getEmail() : "";
                    String name = firebaseUser.getDisplayName() != null ? firebaseUser.getDisplayName() : "Người dùng Google";
                    String photo = firebaseUser.getPhotoUrl() != null ? firebaseUser.getPhotoUrl().toString() : "";

                    firestore.collection("users").document(uid).get()
                            .addOnSuccessListener(doc -> {
                                User user;
                                if (doc.exists()) {
                                    user = User.fromDocumentSnapshot(doc);
                                    if (user == null) {
                                        callback.onError("Không thể đọc dữ liệu hồ sơ Google. Vui lòng thử lại sau.");
                                        return;
                                    }
                                    if (user.getUserId() == null || user.getUserId().trim().isEmpty()) {
                                        user.setUserId(uid);
                                    }
                                    if (user.getRole() == null || user.getRole().trim().isEmpty()) {
                                        user.setRole(User.ROLE_TENANT);
                                    }
                                } else {
                                    user = new User(uid, email, name, "", User.ROLE_TENANT, photo);
                                    firestore.collection("users").document(uid).set(user);
                                }
                                if ("BANNED".equalsIgnoreCase(user.getStatus())) {
                                    logout();
                                    callback.onError("Tài khoản của bạn đã bị Quản trị viên tạm khóa.");
                                    return;
                                }
                                saveSession(user);
                                callback.onSuccess(user);
                            })
                            .addOnFailureListener(e -> callback.onError("Không thể tải hồ sơ Google từ máy chủ: " + translateFirebaseError(e.getMessage())));
                })
                .addOnFailureListener(e -> callback.onError(translateFirebaseError(e.getMessage())));
    }

    @Override
    public void register(String fullName, String email, String phone, String password, String role, Callback<User> callback) {
        String cleanEmail = email != null ? email.trim() : "";
        // Chặn tuyệt đối tự đăng ký quyền ADMIN từ client
        final String safeRole = User.ROLE_LANDLORD.equalsIgnoreCase(role) ? User.ROLE_LANDLORD : User.ROLE_TENANT;

        // 1. Kiểm tra trước xem email đã tồn tại trong Firestore hay chưa
        firestore.collection("users")
                .whereEqualTo("email", cleanEmail)
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot != null && !querySnapshot.isEmpty()) {
                        callback.onError("Email này đã được đăng ký trước đó. Vui lòng đăng nhập hoặc sử dụng email khác.");
                        return;
                    }

                    // 2. Tiến hành tạo tài khoản thực tế trên Firebase Auth
                    auth.createUserWithEmailAndPassword(cleanEmail, password)
                            .addOnSuccessListener(authResult -> {
                                String uid = authResult.getUser() != null ? authResult.getUser().getUid() : "";
                                User newUser = new User(uid, cleanEmail, fullName, phone, safeRole, "");

                                // Lưu hồ sơ thực tế vào Firestore
                                firestore.collection("users").document(uid).set(newUser)
                                        .addOnSuccessListener(aVoid -> {
                                            saveSession(newUser);
                                            callback.onSuccess(newUser);
                                        })
                                        .addOnFailureListener(e -> callback.onError("Lỗi lưu thông tin: " + e.getMessage()));
                            })
                            .addOnFailureListener(e -> callback.onError(translateFirebaseError(e.getMessage())));
                })
                .addOnFailureListener(e -> {
                    // Fallback: Nếu lỗi kết nối Firestore, tiếp tục gọi Firebase Auth để kiểm tra
                    auth.createUserWithEmailAndPassword(cleanEmail, password)
                            .addOnSuccessListener(authResult -> {
                                String uid = authResult.getUser() != null ? authResult.getUser().getUid() : "";
                                User newUser = new User(uid, cleanEmail, fullName, phone, safeRole, "");

                                firestore.collection("users").document(uid).set(newUser)
                                        .addOnSuccessListener(aVoid -> {
                                            saveSession(newUser);
                                            callback.onSuccess(newUser);
                                        })
                                        .addOnFailureListener(err -> callback.onError("Lỗi lưu thông tin: " + err.getMessage()));
                            })
                            .addOnFailureListener(err -> callback.onError(translateFirebaseError(err.getMessage())));
                });
    }

    @Override
    public void sendPasswordResetEmail(String email, Callback<Void> callback) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(translateFirebaseError(e.getMessage())));
    }

    @Override
    public void checkEmailExists(String email, Callback<Boolean> callback) {
        if (email == null || email.trim().isEmpty()) {
            callback.onSuccess(false);
            return;
        }
        String cleanEmail = email.trim();

        // Kiểm tra trên Cloud Firestore collection "users"
        firestore.collection("users")
                .whereEqualTo("email", cleanEmail)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    boolean existsInFirestore = queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty();
                    if (existsInFirestore) {
                        callback.onSuccess(true);
                    } else {
                        // Fallback kiểm tra thêm qua Firebase Auth
                        auth.fetchSignInMethodsForEmail(cleanEmail)
                                .addOnSuccessListener(result -> {
                                    boolean existsInAuth = result.getSignInMethods() != null && !result.getSignInMethods().isEmpty();
                                    callback.onSuccess(existsInAuth);
                                })
                                .addOnFailureListener(e -> {
                                    // Firebase bật enumeration protection -> trả về false nếu Firestore không thấy
                                    callback.onSuccess(false);
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    // Nếu lỗi truy vấn Firestore, thử kiểm tra qua auth
                    auth.fetchSignInMethodsForEmail(cleanEmail)
                            .addOnSuccessListener(result -> {
                                boolean existsInAuth = result.getSignInMethods() != null && !result.getSignInMethods().isEmpty();
                                callback.onSuccess(existsInAuth);
                            })
                            .addOnFailureListener(err -> callback.onError("Không thể kiểm tra tài khoản: " + translateFirebaseError(err.getMessage())));
                });
    }

    @Override
    public User getCurrentUserSession() {
        String uid = prefs.getString("user_id", "");
        if (uid.isEmpty()) {
            FirebaseUser firebaseUser = auth != null ? auth.getCurrentUser() : null;
            if (firebaseUser != null) {
                String email = firebaseUser.getEmail() != null ? firebaseUser.getEmail() : "";
                User user = new User(
                        firebaseUser.getUid(),
                        email,
                        firebaseUser.getDisplayName() != null && !firebaseUser.getDisplayName().isEmpty()
                                ? firebaseUser.getDisplayName() : "Người dùng RentHub",
                        firebaseUser.getPhoneNumber() != null ? firebaseUser.getPhoneNumber() : "",
                        User.ROLE_TENANT,
                        firebaseUser.getPhotoUrl() != null ? firebaseUser.getPhotoUrl().toString() : ""
                );
                saveSession(user);
                return user;
            }
            return null;
        }

        User user = new User();
        user.setUserId(uid);
        String email = prefs.getString("user_email", "");
        user.setEmail(email);
        user.setFullName(prefs.getString("user_name", ""));
        user.setPhoneNumber(prefs.getString("user_phone", ""));
        String savedRole = prefs.getString("user_role", User.ROLE_TENANT);
        user.setRole(savedRole != null && !savedRole.trim().isEmpty() ? savedRole.trim() : User.ROLE_TENANT);
        user.setAvatarUrl(prefs.getString("user_avatar", ""));
        return user;
    }

    @Override
    public boolean isUserLoggedIn() {
        return (auth != null && auth.getCurrentUser() != null) || !prefs.getString("user_id", "").isEmpty();
    }

    @Override
    public void logout() {
        try {
            if (auth != null) {
                auth.signOut();
            }
        } catch (Exception ignored) {}
        if (roomRepository != null) roomRepository.clearSessionCache();
        if (appointmentRepository != null) appointmentRepository.clearSessionCache();
        if (marketRepository != null) marketRepository.clearSessionCache();
        if (rentalRecordRepository != null) rentalRecordRepository.clearSessionCache();
        RentalRecordRepository.getInstance().clearSessionCache();
        MonthlyBillRepository.getInstance().clearSessionCache();
        com.project.homefinder.core.util.NotificationHelper.stopRealtimeListener();
        prefs.edit().clear().commit();
    }

    @Override
    public void updateUserProfile(String fullName, String phone, String avatarUrl, Callback<User> callback) {
        User current = getCurrentUserSession();
        String uid = (current != null && current.getUserId() != null) ? current.getUserId().trim() : "";
        if (uid.isEmpty() && auth != null && auth.getCurrentUser() != null) {
            uid = auth.getCurrentUser().getUid();
        }
        if (uid.isEmpty() || firestore == null) {
            if (callback != null) callback.onError("Phiên đăng nhập không hợp lệ. Vui lòng đăng nhập lại.");
            return;
        }
        if (current == null) {
            current = new User(uid, "", fullName != null ? fullName.trim() : "", phone != null ? phone.trim() : "", User.ROLE_TENANT, avatarUrl);
        } else {
            if (fullName != null && !fullName.trim().isEmpty()) {
                current.setFullName(fullName.trim());
            }
            if (phone != null && !phone.trim().isEmpty()) {
                current.setPhoneNumber(phone.trim());
            }
            if (avatarUrl != null && !avatarUrl.trim().isEmpty()) {
                current.setAvatarUrl(avatarUrl.trim());
            }
        }

        final User updatedUser = current;
        java.util.Map<String, Object> updates = new java.util.HashMap<>();
        updates.put("fullName", updatedUser.getFullName());
        updates.put("phoneNumber", updatedUser.getPhoneNumber());
        String avatarToSave = updatedUser.getAvatarUrl();
        if (avatarToSave != null && !avatarToSave.startsWith("file://") && !avatarToSave.startsWith("content://")) {
            // Chỉ lưu URL công khai (Cloudinary/HTTPS) — đường dẫn nội bộ thiết bị không xem được trên máy khác
            updates.put("avatarUrl", avatarToSave);
        }

        firestore.collection("users").document(uid).update(updates)
                .addOnSuccessListener(aVoid -> {
                    saveSession(updatedUser);
                    if (callback != null) callback.onSuccess(updatedUser);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError("Lỗi cập nhật hồ sơ lên Firebase: " + e.getMessage());
                });
    }

    private void saveSession(User user) {
        if (user == null) return;
        prefs.edit()
                .putString("user_id", user.getUserId())
                .putString("user_email", user.getEmail() != null ? user.getEmail() : "")
                .putString("user_name", user.getFullName() != null ? user.getFullName() : "")
                .putString("user_phone", user.getPhoneNumber() != null ? user.getPhoneNumber() : "")
                .putString("user_role", user.getRole() != null ? user.getRole() : User.ROLE_TENANT)
                .putString("user_avatar", user.getAvatarUrl() != null ? user.getAvatarUrl() : "")
                .apply();
    }

    private String translateFirebaseError(String error) {
        if (error == null) return "Có lỗi xảy ra, vui lòng thử lại.";
        if (error.contains("password is invalid") || error.contains("wrong-password") || error.contains("INVALID_LOGIN_CREDENTIALS")) {
            return "Email hoặc mật khẩu không chính xác.";
        }
        if (error.contains("no user record") || error.contains("user-not-found")) {
            return "Tài khoản không tồn tại trên hệ thống.";
        }
        if (error.contains("email-already-in-use")) {
            return "Email này đã được đăng ký trước đó.";
        }
        if (error.contains("network error") || error.contains("network-request-failed")) {
            return "Lỗi kết nối mạng, vui lòng kiểm tra Internet.";
        }
        return error;
    }
}
