# 📄 Giải Thích Mã Nguồn: AuthRepository.java

**Đường dẫn file code:** [`AuthRepository.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/AuthRepository.java)  
**Package:** `com.project.homefinder.core.data.repository`  
**Phân loại:** Repository Interface (Hợp đồng nghiệp vụ Xác thực & Quản lý phiên)  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Là giao diện (interface) định nghĩa toàn bộ các chức năng nghiệp vụ liên quan đến xác thực tài khoản và quản lý phiên người dùng trong RentHub.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Được gọi bởi các ViewModel: `LoginViewModel`, `RegisterViewModel`, `ForgotPasswordViewModel`, và `HomeFragment`.
  * **Where (Nhận/Gọi dữ liệu):** Tầng ViewModel chỉ giao tiếp thông qua Interface này mà không phụ thuộc trực tiếp vào triển khai Firebase SDK (áp dụng nguyên lý Dependency Inversion trong SOLID).
  * **Why (Tại sao cần):** Cho phép dễ dàng thay thế giải pháp backend (chuyển từ Firebase sang Spring Boot / Node.js API) hoặc viết Unit Test với Mock Repository mà không cần sửa đổi mã nguồn ở tầng giao diện (UI) và tầng ViewModel.

---

## 🔍 2. Giải Thích Chi Tiết Cấu Trúc Callback & Các Phương Thức

### 2.1. Generic Interface `Callback<T>`
```java
interface Callback<T> {
    void onSuccess(T result);
    void onError(String errorMessage);
}
```
* **Ý nghĩa:** Chuẩn hóa cơ chế gọi lại bất đồng bộ (Asynchronous Callback):
  * `onSuccess(T result)`: Trả về kết quả thành công kiểu `T` (như `User`, `Boolean`, hoặc `Void`).
  * `onError(String errorMessage)`: Trả về chuỗi thông báo lỗi tiếng Việt thân thiện khi có sự cố.

---

### 2.2. Danh sách các phương thức nghiệp vụ
* **`void login(String email, String password, Callback<User> callback);`**:
  * Đăng nhập bằng tài khoản email và mật khẩu (hỗ trợ cả tài khoản demo và tài khoản thật trên Firebase).
* **`void loginWithGoogle(String idToken, Callback<User> callback);`**:
  * Đăng nhập nhanh bằng Google One-Tap / Firebase Google Auth sử dụng Google ID Token.
* **`void register(String fullName, String email, String phone, String password, String role, Callback<User> callback);`**:
  * Đăng ký tài khoản mới kèm lựa chọn vai trò (`TENANT` hoặc `LANDLORD`) và lưu trữ thông tin lên Firestore.
* **`void sendPasswordResetEmail(String email, Callback<Void> callback);`**:
  * Gửi email chứa liên kết đặt lại mật khẩu chính thống qua máy chủ Firebase.
* **`void checkEmailExists(String email, Callback<Boolean> callback);`**:
  * Kiểm tra trước xem email đã tồn tại trong cơ sở dữ liệu hay chưa trước khi gửi mã hoặc cho phép đặt lại mật khẩu.
* **`User getCurrentUserSession();`**:
  * Đọc thông tin người dùng đang đăng nhập từ bộ nhớ tạm cục bộ (`SharedPreferences`).
* **`boolean isUserLoggedIn();`**:
  * Kiểm tra nhanh trạng thái người dùng đã đăng nhập hay chưa để điều hướng ở Splash Screen.
* **`void logout();`**:
  * Đăng xuất tài khoản khỏi Firebase và xóa trắng thông tin phiên khỏi `SharedPreferences`.

---

## 🔗 4. Sơ Đồ Kiến Trúc (Architecture Diagram)

```mermaid
flowchart LR
    VM["ViewModels (Login, Register, Forgot, Home)"] -->|Gọi qua Interface| RepoInterface["AuthRepository"]
    RepoInterface -.->|Được triển khai bởi| RepoImpl["AuthRepositoryImpl"]
    RepoImpl --> FirebaseAuth["Firebase Authentication"]
    RepoImpl --> Firestore["Cloud Firestore"]
    RepoImpl --> Prefs["SharedPreferences"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Ràng buộc luồng (Thread-safety):**
   * Các hàm callback được trả về trên luồng mạng của Firebase. Tầng ViewModel khi nhận kết quả nên sử dụng `postValue()` hoặc `viewModelScope` để đẩy dữ liệu an toàn về Main Thread cho UI.
