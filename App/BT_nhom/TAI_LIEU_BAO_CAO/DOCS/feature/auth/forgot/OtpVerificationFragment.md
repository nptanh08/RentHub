# 📄 Giải Thích Mã Nguồn: OtpVerificationFragment.java

**Đường dẫn file code:** [`OtpVerificationFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/OtpVerificationFragment.java)  
**Package:** `com.project.homefinder.feature.auth.forgot`  
**Phân loại:** Feature Auth / Bước 2 Luồng Quên mật khẩu (SCR_05B)  
**Kế thừa:** `BaseFragment<FragmentOtpVerificationBinding>`  
**Annotation:** `@AndroidEntryPoint`  
**Layout XML tương ứng:** `res/layout/fragment_otp_verification.xml`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Màn hình xác thực mã bảo mật 6 số (OTP Verification). Cung cấp 6 ô nhập mã chuyên dụng có tính năng tự động chuyển con trỏ sang ô tiếp theo khi gõ và tự động lùi lại khi xóa, bộ đếm ngược 60 giây để gửi lại mã (`CountDownTimer`), và nút tiện ích điền nhanh mã OTP phục vụ chấm điểm đồ án.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Người dùng đang trong quy trình khôi phục mật khẩu thông qua phương thức OTP.
  * **Where (Nhận/Gọi dữ liệu):** Nhận `targetEmail` và mã `currentOtp` từ `Bundle` truyền sang từ `ForgotPasswordFragment`; sau khi xác thực thành công sẽ chuyển tiếp sang `ResetPasswordFragment`.
  * **Why (Tại sao cần):** Xác nhận quyền sở hữu email của người dùng trước khi cho phép cấp lại mật khẩu mới.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`private String targetEmail = ""`**:
  * Địa chỉ email của người dùng nhận mã OTP, được truyền qua `Bundle` bằng key `ForgotPasswordFragment.KEY_EMAIL`.
* **`private String currentOtp = "829314"`**:
  * Chuỗi 6 chữ số chứa mã OTP đang có hiệu lực. Giá trị mặc định là `"829314"` để hỗ trợ kiểm thử nhanh khi bảo vệ đồ án.
* **`private CountDownTimer countDownTimer`**:
  * Bộ đếm thời gian đếm ngược 60 giây của Android SDK, dùng để khóa nút "Gửi lại mã" tránh việc người dùng bấm liên tục gây nghẽn hệ thống.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Phương thức khởi tạo `initView()`
```java
@Override
protected void initView() {
    if (getArguments() != null) {
        targetEmail = getArguments().getString(ForgotPasswordFragment.KEY_EMAIL, "");
        currentOtp = getArguments().getString(ForgotPasswordFragment.KEY_OTP, "829314");
    }

    binding.tvOtpSubtitle.setText(String.format("Mã xác thực gồm 6 chữ số đã được gửi tới:\n%s", targetEmail));
    updateDemoOtpBanner();
    setupOtpInputBoxes();
    startCountdownTimer();
}
```
* Đọc email và mã OTP từ `getArguments()`.
* Hiển thị thông báo email nhận mã lên `binding.tvOtpSubtitle`.
* Thiết lập cơ chế nhảy ô tự động (`setupOtpInputBoxes`) và kích hoạt bộ đếm thời gian (`startCountdownTimer`).

---

### 3.2. Cơ chế tự động chuyển con trỏ giữa 6 ô nhập `setupOtpInputBoxes()` & `setupBoxWatcher()`
```java
private void setupBoxWatcher(EditText current, EditText next, EditText previous) {
    current.addTextChangedListener(new TextWatcher() {
        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            if (s.length() == 1 && next != null) {
                next.requestFocus();
            }
        }
        // ...
    });

    current.setOnKeyListener((v, keyCode, event) -> {
        if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DEL) {
            if (current.getText().length() == 0 && previous != null) {
                previous.requestFocus();
                previous.setText("");
                return true;
            }
        }
        return false;
    });
}
```
* **Khi gõ (`s.length() == 1`):** Tự động chuyển tiêu điểm (focus) sang ô kế tiếp (`next.requestFocus()`).
* **Khi nhấn phím xóa Backspace (`keyCode == KeyEvent.KEYCODE_DEL`):** Nếu ô hiện tại đã trống, con trỏ tự động lùi về ô trước đó (`previous.requestFocus()`) và xóa ký tự của ô đó, tạo cảm giác gõ mượt mà như bàn phím hệ điều hành iOS/Android gốc.

---

### 3.3. Nút điền nhanh mã Demo `fillOtp(String otp)`
```java
private void fillOtp(String otp) {
    if (otp != null && otp.length() == 6) {
        binding.etOtp1.setText(String.valueOf(otp.charAt(0)));
        binding.etOtp2.setText(String.valueOf(otp.charAt(1)));
        binding.etOtp3.setText(String.valueOf(otp.charAt(2)));
        binding.etOtp4.setText(String.valueOf(otp.charAt(3)));
        binding.etOtp5.setText(String.valueOf(otp.charAt(4)));
        binding.etOtp6.setText(String.valueOf(otp.charAt(5)));
        binding.etOtp6.requestFocus();
        binding.etOtp6.setSelection(1);
    }
}
```
* Phục vụ giảng viên hoặc ban giám khảo bấm thử nghiệm ngay mà không cần phải mở ứng dụng email để tìm mã.

---

### 3.4. Bộ đếm ngược 60 giây `startCountdownTimer()`
```java
countDownTimer = new CountDownTimer(60000, 1000) {
    @Override
    public void onTick(long millisUntilFinished) {
        if (!isAdded()) return;
        long seconds = millisUntilFinished / 1000;
        binding.tvCountdown.setText(String.format(Locale.getDefault(), "00:%02d", seconds));
    }

    @Override
    public void onFinish() {
        if (!isAdded()) return;
        binding.tvCountdown.setText("00:00");
        binding.tvResendOtp.setEnabled(true);
        binding.tvResendOtp.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
    }
}.start();
```
* Khóa nút "Gửi lại mã" (`setEnabled(false)`) trong 60 giây.
* Cập nhật thời gian từng giây theo định dạng `00:59`, `00:58`,...
* Khi đếm về `00:00`, mở khóa nút gửi lại và đổi màu chữ sang màu xanh tím chủ đạo.

---

### 3.5. Kiểm tra và xác thực `verifyOtpCode()`
* Ghép chuỗi từ 6 ô: `enteredOtp = etOtp1 + etOtp2 + etOtp3 + etOtp4 + etOtp5 + etOtp6`.
* Nếu chưa đủ 6 ký tự: Nhắc nhở người dùng bằng Toast.
* Nếu `enteredOtp.equals(currentOtp)`: Báo thành công, đóng bàn phím và chuyển sang màn hình đặt mật khẩu mới `navigate(R.id.action_otp_to_reset_password, bundle)`.
* Nếu sai: Báo *"Mã OTP không chính xác. Vui lòng kiểm tra lại!"*.

---

### 3.6. Vòng đời hủy `onDestroyView()`
* Gọi `countDownTimer.cancel()` để hủy bộ đếm khi người dùng bấm Back rời khỏi màn hình, tránh rò rỉ bộ nhớ hoặc gọi cập nhật giao diện sau khi view đã bị hủy.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    Init["initView() -> Đọc targetEmail & currentOtp"] --> Timer["Bắt đầu đếm ngược 60s"]
    Timer --> Input["Người dùng nhập 6 ô OTP hoặc bấm 'Điền nhanh'"]
    
    Input --> ClickVerify["Bấm nút 'Xác nhận mã OTP'"]
    ClickVerify --> Concat["Ghép chuỗi 6 ô nhập: enteredOtp"]
    Concat --> CheckLength{"Đủ 6 ký tự?"}
    CheckLength -->|Không| WarnLength["showToast: Vui lòng nhập đủ 6 chữ số"]
    
    CheckLength -->|Đủ 6 số| CheckMatch{"enteredOtp == currentOtp?"}
    CheckMatch -->|Sai mã| WarnIncorrect["showToast: Mã OTP không chính xác"]
    CheckMatch -->|Chính xác| NavReset["navigate(action_otp_to_reset_password)"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Kiểm tra `isAdded()` trong Timer Callback:**
   * Trong phương thức `onTick()` và `onFinish()` của `CountDownTimer`, lệnh kiểm tra `if (!isAdded()) return;` là tối quan trọng để ngăn chặn crash nếu người dùng bấm nút quay lại trước khi hết 60 giây.
