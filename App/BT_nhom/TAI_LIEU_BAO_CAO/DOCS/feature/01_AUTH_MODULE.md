# 🔐 TẦNG FEATURE: LUỒNG XÁC THỰC (AUTHENTICATION MODULE)

Tài liệu này giải thích chi tiết mục đích, vai trò và luồng tương tác giữa các màn hình trong gói `com.project.homefinder.feature.auth`.

---

## 📌 Tổng quan Luồng Xác thực
Luồng Xác thực quản lý toàn bộ trải nghiệm từ khi người dùng mở ứng dụng lần đầu cho đến khi đăng nhập và phân quyền vào màn hình tương ứng với vai trò.

```mermaid
flowchart TD
    Splash["1. Splash Screen (SCR_01)"] -->|Chưa từng xem Onboarding| Onboarding["2. Onboarding Slider (SCR_02)"]
    Splash -->|Đã có phiên đăng nhập| Home["Trang chủ (HomeFragment)"]
    Splash -->|Chưa đăng nhập| Login["3. Đăng nhập (SCR_03)"]
    Onboarding -->|Bấm Bắt đầu| Login
    Login -->|Chưa có tài khoản| Register["4. Đăng ký (SCR_04)"]
    Login -->|Quên mật khẩu| Forgot["5. Khôi phục mật khẩu (SCR_05)"]
    Forgot -->|Gửi link qua Firebase| SuccessDialog["Hộp thoại mở Email"]
    Register -->|Đăng ký thành công| Home
    Login -->|Đăng nhập thành công| Home
```

---

## 📑 Danh mục các File Code trong `feature.auth`

### 1. Màn hình Khởi động: [`SplashFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/splash/SplashFragment.java) (SCR_01)
* **Nhiệm vụ:**
  * Hiển thị logo thương hiệu RentHub kèm hiệu ứng chuyển động fade-in & trượt nhẹ nhàng.
  * Kiểm tra trạng thái người dùng trong `SharedPreferences`:
    * Nếu là lần đầu cài app (`IS_FIRST_LAUNCH == true`) ➔ Điều hướng tới `OnboardingFragment`.
    * Nếu đã từng đăng nhập và phiên vẫn còn hợp lệ (`FirebaseAuth.getCurrentUser() != null`) ➔ Điều hướng thẳng tới `HomeFragment`.
    * Nếu chưa đăng nhập ➔ Điều hướng tới `LoginFragment`.

---

### 2. Màn hình Giới thiệu: [`OnboardingFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/onboarding/OnboardingFragment.java) & [`OnboardingAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/onboarding/OnboardingAdapter.java) (SCR_02)
* **Nhiệm vụ:**
  * Trình chiếu 3 slide giới thiệu tính năng vượt trội của RentHub:
    1. *Tìm phòng trọ chuẩn sinh viên HUBT:* Gần trường, minh bạch giá.
    2. *Bộ lọc thông minh đa tiêu chí:* Lọc theo khoảng giá, tiện ích, vị trí.
    3. *Kết nối trực tiếp Chủ trọ:* Không qua trung gian lừa đảo, bảo mật.
  * Tích hợp thanh chấm chỉ số trang (Dots Indicator) đồng bộ với `ViewPager2`.
  * Hỗ trợ nút "Bỏ qua" (Skip) và nút "Tiếp tục" / "Bắt đầu ngay".

---

### 3. Màn hình Đăng nhập: [`LoginFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/login/LoginFragment.java) & [`LoginViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/login/LoginViewModel.java) (SCR_03)
* **Nhiệm vụ:**
  * **Đăng nhập bằng Email/Mật khẩu:** Kiểm tra định dạng Email, độ dài mật khẩu và gọi `authRepository.loginWithEmail`.
  * **Đăng nhập bằng Google One-Tap:** Sử dụng Google Sign-In SDK lấy `IdToken` và đăng nhập vào Firebase Auth.
  * **Nút điền nhanh Demo Account:** Hỗ trợ giám khảo/thầy cô chấm bài kiểm thử nhanh với 3 vai trò (Khách thuê, Chủ trọ, Quản trị viên) chỉ bằng 1 cú chạm.
  * **Tự động điều hướng và phân quyền:** Căn cứ vào trường `role` trong Firestore để mở đúng không gian làm việc.

---

### 4. Màn hình Đăng ký: [`RegisterFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/register/RegisterFragment.java) & [`RegisterViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/register/RegisterViewModel.java) (SCR_04)
* **Nhiệm vụ:**
  * **Bộ chọn vai trò trực quan (Role Selector):** Cho phép người dùng chọn:
    * 👤 **Khách tìm phòng (`TENANT`):** Sinh viên HUBT tìm trọ.
    * 🏠 **Chủ cho thuê (`LANDLORD`):** Chủ nhà đăng tin và quản lý phòng trọ.
  * **Xác thực dữ liệu chặt chẽ (Validation):**
    * Họ tên không được bỏ trống.
    * Định dạng Email hợp lệ (`Patterns.EMAIL_ADDRESS`).
    * Số điện thoại hợp lệ (10 chữ số).
    * Mật khẩu tối thiểu 6 ký tự.
    * Mật khẩu nhập lại phải trùng khớp (`password.equals(confirmPassword)`).
    * Bắt buộc tích chọn đồng ý Điều khoản sử dụng & Chính sách bảo mật RentHub.
  * **Kiểm tra trùng lặp Email:** Kiểm tra email trên Firestore trước khi cho phép tạo tài khoản mới.

---

### 5. Màn hình Quên mật khẩu: [`ForgotPasswordFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ForgotPasswordFragment.java) & [`ForgotPasswordViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ForgotPasswordViewModel.java) (SCR_05)
* **Nhiệm vụ:**
  * Nhận địa chỉ email cần khôi phục mật khẩu.
  * Kiểm tra trước xem email có tồn tại trên Firestore hay không. Nếu chưa từng đăng ký, báo lỗi trực tiếp ngăn chặn spam.
  * Gọi trực tiếp Firebase Authentication `sendPasswordResetEmail(email)` để gửi đường dẫn khôi phục mật khẩu chính thức về hòm thư người dùng.
  * Bật hộp thoại `MaterialAlertDialogBuilder` thông báo thành công kèm 2 lựa chọn: **"Mở Hộp thư Email"** và **"Quay lại Đăng nhập"**.
