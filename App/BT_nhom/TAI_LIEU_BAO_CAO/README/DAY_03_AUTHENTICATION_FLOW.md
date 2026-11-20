# 📅 BÁO CÁO CÔNG VIỆC - NGÀY 3 (DAY 3)
**Ngày thực hiện:** 28/10/2026  
**Dự án:** Ứng dụng Tìm kiếm & Thuê phòng trọ **RentHub**  
**Nền tảng:** Android Java (Native) | **Kiến trúc:** Enterprise MVVM + Single Activity  
**Package:** `com.project.homefinder`  

---

## 🎯 Mục tiêu Ngày 3
Hoàn thiện trọn vẹn luồng Xác thực tài khoản (Authentication Flow) theo chuẩn kiến trúc MVVM, Dagger Hilt và hệ thống lớp Base:
1. **SCR_03: Màn hình Đăng nhập (Login)** + Đăng nhập bằng Google (Google Sign-In).
2. **SCR_04: Màn hình Đăng ký (Register)** + Phân quyền vai trò Khách thuê (`TENANT`) / Chủ trọ (`LANDLORD`).
3. **SCR_05: Màn hình Quên mật khẩu (Forgot Password)**.
4. **Tính năng Đăng xuất (Logout)** và quản lý phiên làm việc (`SharedPreferences` & Firebase Auth).
5. Tích hợp thư viện lưu trữ đa phương tiện miễn phí **Cloudinary SDK**.

---

## 🛠️ Các công việc đã hoàn thành

### 1. Kiến trúc MVVM 3 tầng đồng bộ cho toàn bộ Luồng Xác thực
* **Tầng Data / Repository:**
  * [`AuthRepository.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/AuthRepository.java) & [`AuthRepositoryImpl.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/AuthRepositoryImpl.java):
    * Đăng nhập Email/Password & Đăng ký tài khoản trên Firebase Auth.
    * Đăng nhập bằng Google qua `GoogleAuthProvider.getCredential(idToken, null)`.
    * Tự động tạo và đồng bộ hồ sơ người dùng vào Cloud Firestore `/users/{uid}`.
    * Dịch tự động các mã lỗi Firebase sang tiếng Việt thân thiện (`translateFirebaseError`).
    * **Tích hợp sẵn 3 tài khoản Demo** phục vụ báo cáo và kiểm thử offline:
      * 👤 Khách thuê: `khachthue@renthub.com` | MK: `123456`
      * 🏠 Chủ trọ: `chutro@renthub.com` | MK: `123456`
      * 🛡️ Quản trị viên: `admin@renthub.com` | MK: `123456`
  * [`RepositoryModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/RepositoryModule.java): Liên kết Hilt Dependency Injection.

* **Tầng ViewModel:**
  * [`LoginViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/login/LoginViewModel.java): Kiểm tra dữ liệu đầu vào, gọi đăng nhập Email/Password hoặc Google Token.
  * [`RegisterViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/register/RegisterViewModel.java): Kiểm tra họ tên, email hợp lệ, số điện thoại, mật khẩu tối thiểu 6 ký tự, mật khẩu khớp nhau, chấp thuận điều khoản.
  * [`ForgotPasswordViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ForgotPasswordViewModel.java): Kiểm tra email và gửi link đặt lại mật khẩu.

* **Tầng Giao diện (Fragment kế thừa `BaseFragment`):**
  * [`LoginFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/login/LoginFragment.java): Bật/tắt loading tự động, ẩn/hiện mật khẩu, nút xóa nhanh, đăng nhập Google, phân quyền vai trò.
  * [`RegisterFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/register/RegisterFragment.java): Bộ chọn vai trò 2 thẻ trực quan (Khách tìm phòng vs Chủ cho thuê), ẩn/hiện mật khẩu & xác nhận mật khẩu.
  * **Luồng Khôi phục mật khẩu tinh gọn (Sử dụng liên kết chính thức từ Firebase):**
    * **Cơ chế Kiểm tra Tồn tại Tài khoản 2 chiều (Account Existence Validation):**
      * [`AuthRepository.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/AuthRepository.java) bổ sung phương thức `checkEmailExists(email, callback)`.
      * **Tại Màn hình Đăng ký (`RegisterFragment`):** Kiểm tra trước trên Cloud Firestore `users` & 3 tài khoản Demo. Nếu email **đã tồn tại** ➔ Từ chối đăng ký, báo lỗi trực tiếp vào ô Email: *"Email này đã được sử dụng bởi một tài khoản khác. Vui lòng đăng nhập hoặc dùng email khác!"*.
      * **Tại Màn hình Quên mật khẩu (`ForgotPasswordFragment`):** Kiểm tra email **phải tồn tại** trong hệ thống thì mới gửi liên kết khôi phục. Nếu email **chưa tồn tại** ➔ Báo lỗi ngay lập tức: *"Email chưa tồn tại trên hệ thống. Vui lòng đăng ký tài khoản mới!"*.
    * **Liên kết chính thức qua Email (Firebase Authentication):**
      * Giao diện tinh gọn với 1 ô nhập Email duy nhất và nút "Gửi liên kết khôi phục".
      * Gọi trực tiếp `sendPasswordResetEmail` của Firebase Authentication thẳng tới hộp thư người dùng.
      * Hiển thị hộp thoại Dialog xác nhận thành công kèm 2 nút tương tác tiện lợi: "Mở ứng dụng Email" và "Quay lại Đăng nhập". Không cần thêm luồng nhập OTP thủ công trong app, đảm bảo tiêu chuẩn bảo mật chính thống của Firebase.

---

### 2. Tính năng Đăng xuất tài khoản (Logout) & Quản lý phiên
* **Giao diện Trang chủ:** [`fragment_home.xml`](file:///d:/HUBT/BT_nhom/app/src/main/res/layout/fragment_home.xml) hiển thị thẻ người dùng với Họ tên, Email và Huy hiệu vai trò (`Khách tìm phòng`, `Chủ cho thuê`, `Quản trị viên`).
* **Logic Đăng xuất:** [`HomeFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeFragment.java) khi bấm **"Đăng xuất tài khoản"**:
  * Xóa sạch dữ liệu phiên lưu trong `SharedPreferences` và gọi `FirebaseAuth.signOut()`.
  * Điều hướng quay về màn hình Đăng nhập (`LoginFragment`) và xóa sạch BackStack ngăn quay lại.

---

### 3. Tích hợp Thư viện Đa phương tiện Cloudinary
* Bổ sung Cloudinary Android SDK `3.0.2` vào [`gradle/libs.versions.toml`](file:///d:/HUBT/BT_nhom/gradle/libs.versions.toml) và [`app/build.gradle.kts`](file:///d:/HUBT/BT_nhom/app/build.gradle.kts).
* Khởi tạo tự động tại [`RentHubApplication.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/RentHubApplication.java).
* Cung cấp tiện ích tải ảnh trực tiếp [`CloudinaryHelper.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/util/CloudinaryHelper.java) miễn phí trọn đời không cần thẻ visa.

---

### 4. Kết quả nghiệm thu (Build Verification)
* Chạy lệnh kiểm thử biên dịch:
  ```bash
  .\gradlew.bat :app:compileDebugSources --no-daemon
  ```
* **Kết quả:** **`BUILD SUCCESSFUL in 20s`** (100% không lỗi).
