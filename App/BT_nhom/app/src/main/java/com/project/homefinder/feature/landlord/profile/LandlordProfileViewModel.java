package com.project.homefinder.feature.landlord.profile;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.SetOptions;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.model.ViolationReport;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.data.repository.ReportRepository;
import com.project.homefinder.core.data.repository.RoomRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class LandlordProfileViewModel extends ViewModel {

    public interface ActionCallback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    private final AuthRepository authRepository;
    private final RoomRepository roomRepository;
    private final ReportRepository reportRepository;

    private final MutableLiveData<User> currentUser = new MutableLiveData<>();
    private final MutableLiveData<Integer> managedRoomsCount = new MutableLiveData<>(0);
    private final MutableLiveData<List<Room>> landlordRooms = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<ViolationReport>> reportedListings = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> responseRate = new MutableLiveData<>("");
    private final MutableLiveData<String> ratingScore = new MutableLiveData<>("0.0");
    private final MutableLiveData<String> ratingReviewsCount = new MutableLiveData<>("0 nhận xét");
    private final MutableLiveData<Boolean> notificationsEnabled = new MutableLiveData<>(true);
    private final MutableLiveData<Boolean> logoutSuccessEvent = new MutableLiveData<>(false);
    private final MutableLiveData<String> toastMessage = new MutableLiveData<>();

    private ListenerRegistration userSnapshotListener;
    private String observingUserId = "";
    private ListenerRegistration reportsSnapshotListener;
    private String observingReportsLandlordId = "";

    @Inject
    public LandlordProfileViewModel(AuthRepository authRepository,
                                    RoomRepository roomRepository,
                                    ReportRepository reportRepository) {
        this.authRepository = authRepository;
        this.roomRepository = roomRepository;
        this.reportRepository = reportRepository;
        loadProfileData();
    }

    public LiveData<List<ViolationReport>> getReportedListings() {
        return reportedListings;
    }

    public LiveData<User> getCurrentUser() {
        return currentUser;
    }

    public LiveData<Integer> getManagedRoomsCount() {
        return managedRoomsCount;
    }

    public LiveData<List<Room>> getLandlordRooms() {
        return landlordRooms;
    }

    public LiveData<String> getResponseRate() {
        return responseRate;
    }

    public LiveData<String> getRatingScore() {
        return ratingScore;
    }

    public LiveData<String> getRatingReviewsCount() {
        return ratingReviewsCount;
    }

    public LiveData<Boolean> getNotificationsEnabled() {
        return notificationsEnabled;
    }

    public LiveData<Boolean> getLogoutSuccessEvent() {
        return logoutSuccessEvent;
    }

    public LiveData<String> getToastMessage() {
        return toastMessage;
    }

    public void loadProfileData() {
        User user = authRepository.getCurrentUserSession();
        if (user == null || user.getUserId() == null || user.getUserId().trim().isEmpty()) {
            removeUserListener();
            removeReportsListener();
            currentUser.setValue(null);
            landlordRooms.postValue(new ArrayList<>());
            reportedListings.postValue(new ArrayList<>());
            managedRoomsCount.postValue(0);
            ratingScore.postValue("0.0");
            ratingReviewsCount.postValue("0 nhận xét");
            return;
        }

        String landlordId = user.getUserId().trim();
        User existing = currentUser.getValue();
        if (existing == null || !landlordId.equals(existing.getUserId())) {
            currentUser.setValue(user);
        }

        // Lắng nghe Realtime Firestore collection "users" và "reports" cho tài khoản hiện tại
        attachUserListener(landlordId);
        attachReportsListener(landlordId);

        roomRepository.getRoomsByLandlord(landlordId, new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                List<Room> rooms = result != null ? result : new ArrayList<>();
                landlordRooms.postValue(rooms);
                managedRoomsCount.postValue(rooms.size());

                // Tính điểm đánh giá và tổng nhận xét thực tế từ các phòng của chủ trọ trên Firestore
                int totalReviews = 0;
                double weightedSum = 0.0;
                for (Room r : rooms) {
                    if (r.getReviewCount() > 0 && r.getRating() > 0) {
                        weightedSum += r.getRating() * r.getReviewCount();
                        totalReviews += r.getReviewCount();
                    }
                }
                if (totalReviews > 0) {
                    double avg = weightedSum / totalReviews;
                    ratingScore.postValue(String.format(java.util.Locale.US, "%.1f", avg));
                    ratingReviewsCount.postValue(totalReviews + " nhận xét");
                } else {
                    ratingScore.postValue("0.0");
                    ratingReviewsCount.postValue("0 nhận xét");
                }
            }

            @Override
            public void onError(String errorMessage) {
                landlordRooms.postValue(new ArrayList<>());
                managedRoomsCount.postValue(0);
                ratingScore.postValue("0.0");
                ratingReviewsCount.postValue("0 nhận xét");
            }
        });
    }

    private void attachUserListener(String uid) {
        if (uid == null || uid.isEmpty() || uid.equals("landlord_default")) return;
        if (userSnapshotListener != null && uid.equals(observingUserId)) {
            return;
        }
        removeUserListener();
        observingUserId = uid;
        try {
            userSnapshotListener = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .addSnapshotListener((snapshot, error) -> {
                        if (error != null || snapshot == null || !snapshot.exists()) return;
                        User updatedUser = User.fromDocumentSnapshot(snapshot);
                        if (updatedUser != null) {
                            currentUser.postValue(updatedUser);
                        }
                    });
        } catch (Exception ignored) {
            observingUserId = "";
        }
    }

    private void removeUserListener() {
        if (userSnapshotListener != null) {
            userSnapshotListener.remove();
            userSnapshotListener = null;
        }
        observingUserId = "";
    }

    /**
     * Gửi hồ sơ đăng ký KYC & Bảo lãnh An tâm Cư trú RentHub lên Firebase Firestore
     */
    public void submitKycAndGuarantee(String cccd, String gpkd, String facilities, ActionCallback<Void> callback) {
        User u = currentUser.getValue();
        if (u == null) {
            if (callback != null) callback.onError("Không tìm thấy thông tin tài khoản đăng nhập.");
            return;
        }

        String uid = u.getUserId();
        if (uid == null || uid.trim().isEmpty()) {
            if (callback != null) callback.onError("Phiên đăng nhập không có mã tài khoản hợp lệ. Vui lòng đăng nhập lại.");
            return;
        }
        uid = uid.trim();

        u.setCccd(cccd);
        u.setGpkd(gpkd);
        u.setFacilities(facilities);
        u.setGuaranteeStatus("PENDING");
        u.setKycVerified(false);
        u.setGuaranteeSigned(false);
        currentUser.setValue(u);

        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();

            // 1. Cập nhật collection "users"
            Map<String, Object> userUpdates = new HashMap<>();
            userUpdates.put("cccd", cccd);
            userUpdates.put("gpkd", gpkd);
            userUpdates.put("facilities", facilities);
            userUpdates.put("guaranteeStatus", "PENDING");
            userUpdates.put("kycVerified", false);
            userUpdates.put("guaranteeSigned", false);
            userUpdates.put("isGuaranteeSigned", false);
            userUpdates.put("isVerified", false);
            userUpdates.put("verified", false);

            db.collection("users").document(uid).set(userUpdates, SetOptions.merge());

            // 2. Tạo hoặc Cập nhật collection "landlords" để Web Admin nhìn thấy ngay trong tab Ký duyệt
            Map<String, Object> landlordDoc = new HashMap<>();
            landlordDoc.put("id", uid);
            landlordDoc.put("fullName", u.getFullName() != null && !u.getFullName().isEmpty() ? u.getFullName() : "Chủ trọ");
            landlordDoc.put("phone", u.getPhoneNumber() != null ? u.getPhoneNumber() : "");
            landlordDoc.put("email", u.getEmail() != null ? u.getEmail() : "");
            landlordDoc.put("avatar", u.getAvatarUrl() != null ? u.getAvatarUrl() : "");
            landlordDoc.put("cccd", cccd);
            landlordDoc.put("gpkd", gpkd);
            landlordDoc.put("facilities", facilities);
            landlordDoc.put("guaranteeStatus", "PENDING");
            landlordDoc.put("kycStatus", "PENDING");
            landlordDoc.put("isVerified", false);
            landlordDoc.put("totalRooms", landlordRooms.getValue() != null ? landlordRooms.getValue().size() : 0);
            landlordDoc.put("createdAt", System.currentTimeMillis());

            db.collection("landlords").document(uid).set(landlordDoc, SetOptions.merge())
                    .addOnSuccessListener(aVoid -> {
                        if (callback != null) callback.onSuccess(null);
                    })
                    .addOnFailureListener(e -> {
                        if (callback != null) callback.onError(e.getMessage());
                    });
        } catch (Exception e) {
            if (callback != null) callback.onError(e.getMessage());
        }
    }

    public void setNotificationsEnabled(boolean enabled) {
        notificationsEnabled.setValue(enabled);
    }

    private void attachReportsListener(String landlordId) {
        if (reportsSnapshotListener != null && landlordId.equals(observingReportsLandlordId)) {
            return;
        }
        removeReportsListener();
        reportedListings.postValue(new ArrayList<>());
        observingReportsLandlordId = landlordId;
        if (landlordId.isEmpty() || reportRepository == null) return;

        reportsSnapshotListener = reportRepository.observeReportsByLandlord(landlordId, new ReportRepository.Callback<List<ViolationReport>>() {
            @Override
            public void onSuccess(List<ViolationReport> result) {
                reportedListings.postValue(result != null ? result : new ArrayList<>());
            }

            @Override
            public void onError(String errorMessage) {
                removeReportsListener();
            }
        });
    }

    private void removeReportsListener() {
        if (reportsSnapshotListener != null) {
            reportsSnapshotListener.remove();
            reportsSnapshotListener = null;
        }
        observingReportsLandlordId = "";
    }

    public void logout() {
        removeUserListener();
        removeReportsListener();
        authRepository.logout();
        logoutSuccessEvent.setValue(true);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        removeUserListener();
        removeReportsListener();
    }
}
