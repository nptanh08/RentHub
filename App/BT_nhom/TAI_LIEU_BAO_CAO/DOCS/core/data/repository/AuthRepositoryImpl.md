# 📄 Giải Thích Mã Nguồn: AuthRepositoryImpl.java

**Đường dẫn file code:** [`AuthRepositoryImpl.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/AuthRepositoryImpl.java)  
**Package:** `com.project.homefinder.core.data.repository`  
**Phân loại:** Data Layer / Repository Implementation  
**Cài đặt:** `AuthRepository`  
**Annotation:** `@Singleton`, `@Inject` (Dagger Hilt)  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Là lớp thực thi toàn bộ logic nghiệp vụ xác thực người dùng trong hệ thống RentHub. Kết hợp Firebase Authentication (quản lý phiên, mật khẩu, Google Sign-In) và Cloud Firestore (lưu trữ hồ sơ cá nhân và vai trò `TENANT` / `LANDLORD` / `ADMIN`), đồng thời lưu cache phiên vào `SharedPreferences` để ứng dụng mở nhanh ngoại tuyến.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Được tiêm (`@Inject`) vào `LoginViewModel`, `RegisterViewModel`, `ForgotPasswordViewModel`, và `HomeViewModel`.
  * **Where (Nhận/Gọi dữ liệu):** Nhận `FirebaseAuth`, `FirebaseFirestore`, `SharedPreferences` từ Hilt Modules; gọi trực tiếp Firebase API và đọc/ghi collection `"users"`.
  * **Why (Tại sao cần):** Tích hợp sẵn 3 tài khoản Demo giả lập để chấm điểm đồ án / thuyết trình mượt mà; dịch toàn bộ mã lỗi tiếng Anh của Firebase sang tiếng Việt dễ hiểu cho sinh viên.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

### 2.1. Các dịch vụ tiêm phụ thuộc (Injected Dependencies)
* **`private final FirebaseAuth auth`**:
  * Đối tượng quản lý xác thực tài khoản của Firebase SDK (đăng nhập, tạo user, gửi link reset mật khẩu, đăng xuất).
* **`private final FirebaseFirestore firestore`**:
  * Đối tượng cơ sở dữ liệu NoSQL đám mây của Firebase (lưu hồ sơ chi tiết tại collection `"users/{uid}"`).
* **`private final SharedPreferences prefs`**:
  * Bộ nhớ lưu trữ `Key-Value` cục bộ trên thiết bị, dùng để cache thông tin phiên (`user_id`, `user_email`, `user_name`, `user_role`).

---

### 2.2. Các tài khoản mẫu Demo phục vụ kiểm thử (Mock Demo Accounts)
* **`public static final String DEMO_TENANT_EMAIL = "khachthue@renthub.com"`**:
  * Email tài khoản mẫu vai trò Khách thuê / Sinh viên HUBT.
* **`public static final String DEMO_LANDLORD_EMAIL = "chutro@renthub.com"`**:
  * Email tài khoản mẫu vai trò Chủ nhà trọ.
* **`public static final String DEMO_ADMIN_EMAIL = "admin@renthub.com"`**:
  * Email tài khoản mẫu vai trò Quản trị viên hệ thống.
* **`public static final String DEMO_PASSWORD = "123456"`**:
  * Mật khẩu dùng chung cho cả 3 tài khoản demo.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Phương thức đăng nhập `login(String email, String password, Callback<User> callback)`
* **Bước 1 - Kiểm tra Demo:**
  * Gọi hàm `isDemoAccount(email, password)`. Nếu khớp, gọi `handleDemoLogin(email, callback)` và trả về ngay mà không cần kết nối mạng.
* **Bước 2 - Đăng nhập Firebase Auth:**
  * Gọi `auth.signInWithEmailAndPassword(email, password)`.
  * Nếu thất bại: Gọi `translateFirebaseError(e.getMessage())` và trả về `callback.onError(...)`.
* **Bước 3 - Truy vấn hồ sơ Firestore:**
  * Lấy `uid = authResult.getUser().getUid()`.
  * Đọc document tại `firestore.collection("users").document(uid).get()`.
  * Nếu tìm thấy: Chuyển đổi thành đối tượng `User` qua `doc.toObject(User.class)`.
  * Nếu không tìm thấy hoặc lỗi mạng: Khởi tạo đối tượng `fallbackUser` mặc định với vai trò `ROLE_TENANT` để tránh chặn người dùng ngoài màn hình.
  * Gọi `saveSession(user)` để lưu cache và kích hoạt `callback.onSuccess(user)`.

---

### 3.2. Phương thức đăng nhập Google `loginWithGoogle(String idToken, Callback<User> callback)`
* **Kiểm tra Token:** Nếu `idToken == null || idToken.isEmpty()` thì báo lỗi.
* **Tạo Credential:** `AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);`.
* **Xác thực:** `auth.signInWithCredential(credential)`.
* **Đồng bộ Firestore:**
  * Đọc document của `uid`.
  * Nếu là lần đầu tiên đăng nhập bằng Google (document chưa tồn tại): Tự động tạo một bản ghi `User` mới với `role = User.ROLE_TENANT`, lưu lên Firestore bằng `.set(user)`.
  * Lưu cache phiên qua `saveSession(user)` và gọi `callback.onSuccess(user)`.

---

### 3.3. Phương thức đăng ký `register(String fullName, String email, String phone, String password, String role, Callback<User> callback)`
* **Chặn trùng email Demo:** Không cho phép tạo tài khoản trùng với 3 email demo (`DEMO_TENANT_EMAIL`, etc.).
* **Kiểm tra trùng lặp trên Firestore:**
  * Truy vấn `firestore.collection("users").whereEqualTo("email", cleanEmail).limit(1).get()`.
  * Nếu đã có tài khoản: Trả về `callback.onError("Email này đã được đăng ký trước đó...")`.
* **Tạo tài khoản Auth & Lưu Firestore:**
  * Gọi `auth.createUserWithEmailAndPassword(cleanEmail, password)`.
  * Lấy `uid`, tạo đối tượng `User newUser = new User(uid, cleanEmail, fullName, phone, role, "")`.
  * Lưu vào Firestore qua `firestore.collection("users").document(uid).set(newUser)`.
  * Lưu cache phiên và báo thành công.

---

### 3.4. Gửi email khôi phục mật khẩu `sendPasswordResetEmail(String email, Callback<Void> callback)`
```java
@Override
public void sendPasswordResetEmail(String email, Callback<Void> callback) {
    auth.sendPasswordResetEmail(email)
            .addOnSuccessListener(aVoid -> callback.onSuccess(null))
            .addOnFailureListener(e -> callback.onError(translateFirebaseError(e.getMessage())));
}
```
* Gọi trực tiếp API chính chủ của Firebase. Người dùng sẽ nhận được email có đường dẫn an toàn do Google gửi để tự đặt lại mật khẩu mới trên trình duyệt.

---

### 3.5. Kiểm tra tồn tại email `checkEmailExists(String email, Callback<Boolean> callback)`
* Kiểm tra email có thuộc 3 tài khoản demo hay không (trả về `true`).
* Kiểm tra trong collection `"users"` trên Firestore.
* Nếu Firestore không thấy hoặc lỗi, kiểm tra tiếp qua `auth.fetchSignInMethodsForEmail(cleanEmail)`.

---

### 3.6. Quản lý phiên: `getCurrentUserSession()`, `isUserLoggedIn()`, `logout()`, `saveSession()`
* **`saveSession(User user)`**:
  * Ghi đồng thời 5 trường `user_id`, `user_email`, `user_name`, `user_phone`, `user_role` vào `prefs` bằng `.apply()`.
* **`getCurrentUserSession()`**:
  * Đọc các trường từ `prefs` để tái tạo lại đối tượng `User` trong RAM mà không cần gọi mạng mỗi khi mở ứng dụng.
* **`isUserLoggedIn()`**:
  * Kiểm tra `auth.getCurrentUser() != null` hoặc chuỗi `user_id` trong `prefs` không rỗng.
* **`logout()`**:
  * Gọi `auth.signOut()`, đồng thời xóa sạch cả 5 key trong `prefs` bằng `.remove(...).apply()`.

---

### 3.7. Bộ dịch lỗi tiếng Việt `translateFirebaseError(String error)`
* Tự động nhận diện chuỗi lỗi kỹ thuật của Firebase SDK và chuyển thành tiếng Việt:
  * `wrong-password` / `INVALID_LOGIN_CREDENTIALS` ➔ `"Email hoặc mật khẩu không chính xác."`
  * `user-not-found` ➔ `"Tài khoản không tồn tại trên hệ thống."`
  * `email-already-in-use` ➔ `"Email này đã được đăng ký trước đó."`
  * `network-request-failed` ➔ `"Lỗi kết nối mạng, vui lòng kiểm tra Internet."`

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động Đăng Nhập (Flowchart)

```mermaid
flowchart TD
    LoginCall["login(email, password)"] --> CheckDemo{"isDemoAccount?"}
    
    CheckDemo -->|Khớp tài khoản Demo| CreateDemoUser["handleDemoLogin() -> Khởi tạo User mẫu"]
    CreateDemoUser --> SaveDemoSession["saveSession(demoUser) -> callback.onSuccess()"]
    
    CheckDemo -->|Không phải Demo| CallAuth["auth.signInWithEmailAndPassword()"]
    CallAuth -->|Thất bại| TranslateErr["translateFirebaseError() -> callback.onError()"]
    
    CallAuth -->|Thành công| GetFirestore["Đọc Firestore /users/{uid}"]
    GetFirestore -->|Tìm thấy| ParseUser["toObject(User.class)"]
    GetFirestore -->|Không thấy / Lỗi mạng| FallbackUser["Tạo Fallback User mặc định"]
    
    ParseUser --> SaveSession["saveSession(user)"]
    FallbackUser --> SaveSession
    SaveSession --> Success["callback.onSuccess(user)"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Enumeration Protection của Firebase:**
   * Trên các dự án Firebase mới, Google bật tính năng bảo vệ chống quét email. Hàm `fetchSignInMethodsForEmail` có thể luôn trả về danh sách rỗng để bảo mật. Việc code kiểm tra collection `"users"` trên Firestore trước là giải pháp tối ưu giúp vượt qua hạn chế này.
2. **Dữ liệu ngoại tuyến (Offline Graceful Degradation):**
   * Nếu thiết bị mất mạng sau khi đã đăng nhập thành công một lần, `saveSession` trong `SharedPreferences` bảo đảm người dùng vẫn có thể xem được tên và vai trò của mình mà không bị văng ứng dụng.
