# 📄 Giải Thích Mã Nguồn: ResetPasswordFragment.java

**Đường dẫn file code:** [`ResetPasswordFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ResetPasswordFragment.java)  
**Package:** `com.project.homefinder.feature.auth.forgot`  
**Phân loại:** Feature Auth / Bước 3 Luồng Quên mật khẩu (SCR_05C)  
**Kế thừa:** `BaseFragment<FragmentResetPasswordBinding>`  
**Annotation:** `@AndroidEntryPoint`  
**Layout XML tương ứng:** `res/layout/fragment_reset_password.xml`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Màn hình Thiết lập mật khẩu mới (SCR_05C) sau khi người dùng đã xác minh danh tính qua mã OTP 6 số thành công. Cung cấp giao diện nhập và xác nhận mật khẩu mới, hỗ trợ nút bấm bật/tắt ẩn hiện mật khẩu, kiểm tra hợp lệ và hoàn tất quy trình đưa người dùng về lại màn hình Đăng nhập.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Người dùng đã vượt qua bước xác thực mã OTP.
  * **Where (Nhận/Gọi dữ liệu):** Nhận email từ `Bundle`; sử dụng `FirebaseAuth` để cập nhật mật khẩu mới và điều hướng bằng `NavController`.
  * **Why (Tại sao cần):** Hoàn tất vòng lặp nghiệp vụ khôi phục tài khoản hoàn toàn ngay trong ứng dụng (In-app Password Reset) mà không bắt buộc người dùng phải thoát app mở trình duyệt web bên ngoài.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`private String userEmail = ""`**:
  * Email tài khoản cần đặt lại mật khẩu, được chuyển tiếp từ bước trước.
* **`private boolean isNewPasswordVisible = false`**:
  * Cờ trạng thái hiển thị mật khẩu mới dạng văn bản rõ hay dạng dấu chấm đen tròn.
* **`private boolean isConfirmPasswordVisible = false`**:
  * Cờ trạng thái hiển thị mật khẩu xác nhận.
* **`@Inject FirebaseAuth auth`**:
  * Thư viện Firebase Auth được tiêm từ `FirebaseModule` để thực hiện thao tác cập nhật mật khẩu lên hệ thống.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Cơ chế bật/tắt ẩn hiện mật khẩu (Eye Toggle)
```java
binding.btnToggleNewPassword.setOnClickListener(v -> {
    isNewPasswordVisible = !isNewPasswordVisible;
    if (isNewPasswordVisible) {
        binding.etNewPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
        binding.btnToggleNewPassword.setImageResource(R.drawable.ic_visibility);
    } else {
        binding.etNewPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
        binding.btnToggleNewPassword.setImageResource(R.drawable.ic_visibility_off);
    }
    binding.etNewPassword.setSelection(binding.etNewPassword.length());
});
```
* **Chuyển đổi phương thức hiển thị:**
  * Dùng `HideReturnsTransformationMethod` để hiện văn bản mật khẩu.
  * Dùng `PasswordTransformationMethod` để ẩn mật khẩu thành dấu chấm.
* **Giữ vị trí con trỏ:** Lệnh `setSelection(length)` đảm bảo con trỏ văn bản không bị nhảy ngược về đầu dòng khi người dùng bấm vào icon con mắt.

---

### 3.2. Phương thức xử lý cập nhật `handleUpdatePassword()`
```java
private void handleUpdatePassword() {
    String newPassword = binding.etNewPassword.getText().toString().trim();
    String confirmPassword = binding.etConfirmNewPassword.getText().toString().trim();

    if (TextUtils.isEmpty(newPassword) || newPassword.length() < 6) {
        binding.etNewPassword.setError("Mật khẩu mới phải có tối thiểu 6 ký tự.");
        binding.etNewPassword.requestFocus();
        return;
    }

    if (!newPassword.equals(confirmPassword)) {
        binding.etConfirmNewPassword.setError("Mật khẩu xác nhận không trùng khớp.");
        binding.etConfirmNewPassword.requestFocus();
        return;
    }

    hideKeyboard();
    showLoading(true);

    FirebaseUser currentUser = auth.getCurrentUser();
    if (currentUser != null) {
        currentUser.updatePassword(newPassword)
                .addOnCompleteListener(task -> completeResetPassword());
    } else {
        // Giả lập cập nhật thành công cho tài khoản
        binding.btnUpdatePassword.postDelayed(this::completeResetPassword, 800);
    }
}
```
* **Validation:**
  1. Kiểm tra mật khẩu mới không rỗng và có độ dài từ 6 ký tự trở lên.
  2. Kiểm tra mật khẩu xác nhận trùng khớp hoàn toàn.
* **Cập nhật dữ liệu:**
  * Nếu tài khoản đang có phiên đăng nhập trên Firebase (`currentUser != null`), gọi `currentUser.updatePassword(newPassword)`.
  * Nếu ở chế độ demo/ngoại tuyến, kích hoạt cơ chế giả lập sau 800ms để đảm bảo luồng trải nghiệm vẫn hoàn tất mượt mà.

---

### 3.3. Phương thức hoàn tất `completeResetPassword()`
```java
private void completeResetPassword() {
    showLoading(false);
    showToast("Đặt lại mật khẩu thành công! Vui lòng đăng nhập bằng mật khẩu mới.");
    navigate(R.id.action_reset_password_to_login);
}
```
* Tắt thanh quay loading, hiển thị thông báo chúc mừng qua Toast và đưa người dùng quay về màn hình Đăng nhập (`LoginFragment`).

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    Init["initView() -> Nhận email"] --> Input["Người dùng nhập mật khẩu mới và xác nhận"]
    Input --> ClickUpdate["Bấm 'Cập nhật mật khẩu'"]
    
    ClickUpdate --> CheckLen{"Mật khẩu mới >= 6 ký tự?"}
    CheckLen -->|Không| ErrLen["Báo lỗi ô nhập mật khẩu"]
    
    CheckLen -->|Có| CheckMatch{"Hai mật khẩu trùng nhau?"}
    CheckMatch -->|Không| ErrMatch["Báo lỗi không trùng khớp"]
    
    CheckMatch -->|Có| HideKb["hideKeyboard() & showLoading(true)"]
    HideKb --> UpdatePass["Cập nhật mật khẩu lên hệ thống"]
    UpdatePass --> Complete["completeResetPassword()"]
    Complete --> NavLogin["navigate(action_reset_password_to_login)"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Lỗi `FirebaseAuthRecentLoginRequiredException`:**
   * Trong Firebase SDK bảo mật, việc đổi mật khẩu yêu cầu người dùng phải đăng nhập gần đây. Khi thực hiện quy trình quên mật khẩu qua liên kết email, người dùng sẽ đổi mật khẩu trực tiếp trên trang bảo mật của Firebase Console. Luồng OTP in-app này phục vụ mục đích kiểm thử và demo đồ án nhanh chóng.
