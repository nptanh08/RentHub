# 📄 Chi Tiết File Code: ForgotPasswordFragment.java (SCR_05)

**Đường dẫn file code:** [\`ForgotPasswordFragment.java\`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ForgotPasswordFragment.java)  
**Package:** \`com.project.homefinder.feature.auth.forgot\`  
**Phân loại:** \`Feature Auth (SCR_05)\`  
**Layout liên kết:** \`res/layout/fragment_forgot_password.xml\`  
**Lớp kế thừa:** \`BaseFragment<FragmentForgotPasswordBinding>\`  
**Annotation:** \`@AndroidEntryPoint\` (Dagger Hilt)  

---

### PHẦN 1: TỔNG QUAN & PHÂN TÍCH 5W1H (OVERVIEW)

* **What (Chức năng là gì):**  
  Là màn hình Khôi phục mật khẩu tài khoản người dùng sử dụng phương thức gửi đường dẫn (link) đặt lại mật khẩu bảo mật chính thống từ **Firebase Authentication** trực tiếp về hộp thư email cá nhân của người dùng.
* **Where & Who (Ngữ cảnh):**  
  * **Who:** Bất kỳ người dùng nào (Khách thuê hoặc Chủ trọ) bị quên mật khẩu đăng nhập vào ứng dụng RentHub.
  * **Where:** Được mở từ màn hình Đăng nhập (\`LoginFragment\`) qua nút bấm "Quên mật khẩu?"; giao tiếp trực tiếp với \`ForgotPasswordViewModel\` để kiểm tra tài khoản trên Cloud Firestore và kích hoạt dịch vụ email của Firebase.
  * **Gọi đến:** Gọi \`ForgotPasswordViewModel\`, thư viện \`MaterialAlertDialogBuilder\` và Intent mở ứng dụng email của hệ điều hành Android.
* **Why (Mục đích):**  
  * **Bảo mật:** Phương thức gửi link của Firebase Authentication là giải pháp chuẩn công nghiệp (Industry Standard). Tránh hoàn toàn nguy cơ người dùng tự ý đổi mật khẩu trong app khi chưa xác minh được quyền sở hữu email.
  * **Trải nghiệm người dùng:** Tinh gọn tối đa, loại bỏ hoàn toàn các bước cấp mã OTP 6 số rườm rà. Người dùng chỉ cần nhập đúng email là có thể khôi phục tài khoản trong vài giây.

---

### PHẦN 2: BẢNG GIẢI THÍCH CHI TIẾT DÒNG CODE (LINE-BY-LINE)

| Dòng / Đoạn Code | Cú pháp & Logic kỹ thuật | Ý nghĩa nghiệp vụ (Tại sao viết như vậy?) |
| :--- | :--- | :--- |
| `Dòng 28 - 36` | Annotation `@AndroidEntryPoint`, kế thừa `BaseFragment<FragmentForgotPasswordBinding>`, khai báo hằng số `KEY_EMAIL = "EXTRA_RECOVERY_EMAIL"` và biến `viewModel`. | Đăng ký với Hilt để tiêm phụ thuộc, chuẩn bị sẵn hằng số Bundle để chia sẻ dữ liệu khi cần. |
| `Dòng 42 - 45` | Phương thức `inflateViewBinding`: Gọi `FragmentForgotPasswordBinding.inflate(inflater, container, false)`. | Ánh xạ file giao diện XML `fragment_forgot_password.xml` thành ViewBinding đảm bảo an toàn kiểu dữ liệu. |
| `Dòng 47 - 50` | `initView()`: Khởi tạo ViewModel: `viewModel = new ViewModelProvider(this).get(ForgotPasswordViewModel.class)`. | Gắn kết vòng đời của ViewModel với Fragment, đảm bảo giữ nguyên trạng thái khi xoay màn hình. |
| `Dòng 54 - 57` | Sự kiện nút Back: Gán `btnBack` và `btnBackToLogin` gọi `popBackStack()`. | Cho phép người dùng linh hoạt quay lại màn hình Đăng nhập bằng cả icon mũi tên trên TopBar và nút văn bản bên dưới. |
| `Dòng 59 - 72` | `addTextChangedListener` trên `etRecoveryEmail`: Kiểm tra `TextUtils.isEmpty(s)` để ẩn/hiện nút xóa `btnClearEmail`. Bấm nút xóa thì gọi `setText("")`. | Tiện ích nhập liệu thân thiện: Giúp người dùng xóa nhanh email gõ sai chỉ với 1 chạm. |
| `Dòng 74 - 76` | Sự kiện nút gửi: `binding.btnSubmitFirebaseEmail.setOnClickListener(v -> handleSendFirebaseEmail())`. | Kích hoạt luồng kiểm tra dữ liệu và gửi yêu cầu khôi phục mật khẩu. |
| `Dòng 79 - 88` | `initData()`: Quan sát `viewModel.isLoading` để gọi `showLoading()`; quan sát `viewModel.resetResult` để xử lý kết quả trả về. | Áp dụng cơ chế phản ứng bất đồng bộ (Reactive UI): Giao diện tự động phản ứng theo dữ liệu phát ra từ ViewModel. |
| `Dòng 90 - 97` | Kiểm tra trạng thái Resource: Nếu `SUCCESS`, gọi `showEmailSentSuccessDialog(email)`; nếu `ERROR`, gán lỗi vào ô nhập `binding.etRecoveryEmail.setError(resource.message)` và hiển thị Toast. | Phản hồi minh bạch cho người dùng: Thông báo rõ ràng lý do nếu email không hợp lệ hoặc chưa từng đăng ký. |
| `Dòng 100 - 106` | Phương thức `handleSendFirebaseEmail()`: Lấy email từ `getValidatedEmail()`, đóng bàn phím ảo bằng `hideKeyboard()` và gọi `viewModel.sendPasswordResetEmail(email)`. | Đảm bảo dữ liệu đã được validate chặt chẽ trước khi gửi request lên máy chủ Firebase, đồng thời đóng bàn phím để người dùng quan sát dialog loading. |
| `Dòng 108 - 117` | Phương thức `getValidatedEmail()`: Kiểm tra chuỗi rỗng bằng `TextUtils.isEmpty()` và đối chiếu regex email bằng `Patterns.EMAIL_ADDRESS.matcher(email).matches()`. | Ngăn chặn việc gửi chuỗi rác hoặc email sai định dạng lên server. |
| `Dòng 122 - 139` | Phương thức `showEmailSentSuccessDialog(String email)`: Tạo hộp thoại `MaterialAlertDialogBuilder` thông báo Firebase đã gửi email thành công kèm 2 nút: "Mở Hộp thư Email" và "Quay lại Đăng nhập". | Hướng dẫn cụ thể người dùng bước tiếp theo cần làm (kiểm tra hộp thư Inbox/Spam) và cung cấp lối tắt tiện lợi. |
| `Dòng 127 - 134` | Xử lý nút "Mở Hộp thư Email": Tạo `Intent(Intent.ACTION_MAIN)` với `addCategory(Intent.CATEGORY_APP_EMAIL)` và gắn cờ `FLAG_ACTIVITY_NEW_TASK`. | Kích hoạt hệ điều hành Android tự động tìm và mở ứng dụng Gmail/Email có sẵn trên máy của người dùng. |

---

### PHẦN 3: LUỒNG THỰC THI CHI TIẾT (STEP-BY-STEP EXECUTION FLOW)

#### 1. Sơ đồ luồng hoạt động (Mermaid Flowchart)
```mermaid
flowchart TD
    Start["Người dùng bấm 'Quên mật khẩu?' tại LoginFragment"] --> OpenFrag["Mở ForgotPasswordFragment"]
    OpenFrag --> Input["Người dùng nhập địa chỉ email"]
    Input --> ClickSubmit["Bấm nút: Gửi liên kết khôi phục"]
    
    ClickSubmit --> Validate{"Kiểm tra định dạng email?"}
    Validate -->|Không hợp lệ| ShowInputError["etRecoveryEmail.setError('Email không hợp lệ')"]
    
    Validate -->|Hợp lệ| HideKey["hideKeyboard() -> Gọi ViewModel.sendPasswordResetEmail()"]
    HideKey --> ShowLoading["showLoading(true): Bật hộp thoại xoay tròn"]
    
    ShowLoading --> CheckExist{"Kiểm tra tài khoản trên Firestore?"}
    CheckExist -->|Chưa đăng ký| ErrorNotExist["Báo lỗi: Email này chưa được đăng ký trong RentHub"]
    
    CheckExist -->|Đã đăng ký| FirebaseSend["Firebase Authentication: sendPasswordResetEmail()"]
    FirebaseSend -->|Thành công| SuccessDialog["showEmailSentSuccessDialog(): Hiện hộp thoại thành công"]
    
    SuccessDialog --> OptionUser{"Lựa chọn của người dùng"}
    OptionUser -->|Bấm Mở Hộp thư Email| OpenApp["Khởi chạy Intent mở ứng dụng Gmail"]
    OptionUser -->|Bấm Quay lại Đăng nhập| PopBack["popBackStack(): Quay về LoginFragment"]
```

#### 2. Các bước thực thi theo thứ tự thời gian:
* **Bước 1 (Nhận dữ liệu & Khởi tạo):**
  * Người dùng nhập địa chỉ email vào ô `etRecoveryEmail`.
  * Nhấn nút "Gửi liên kết khôi phục". Hàm `getValidatedEmail()` kiểm tra định dạng email chuẩn `[tên]@[tên_miền].[đuôi]`.
* **Bước 2 (Xử lý & Biến đổi dữ liệu):**
  * `hideKeyboard()` ẩn bàn phím ảo, `showLoading(true)` hiển thị vòng xoay tiến trình.
  * `ForgotPasswordViewModel` kiểm tra trước trên Firestore collection `users`. Nếu email không tồn tại trong hệ thống, lập tức chặn lại và báo lỗi để tránh spam.
  * Nếu tài khoản tồn tại, lệnh `authRepository.sendPasswordResetEmail(email)` được gửi đến Firebase Authentication để sinh mã token và gửi email tự động tới hòm thư người dùng.
* **Bước 3 (Kết thúc & Trả về):**
  * `resetResult` bắn tín hiệu `Resource.success()`.
  * Hộp thoại `MaterialAlertDialogBuilder` xuất hiện. Khi người dùng bấm "Mở Hộp thư Email", một Intent hệ thống được phóng ra (`startActivity(intent)`) đưa người dùng sang ứng dụng Gmail để hoàn tất việc đổi mật khẩu.

---

### ⚠️ CẢNH BÁO TIỀM ẨN (EDGE CASES & NOTES)

1. **Rủi ro thiết bị không có ứng dụng Email:**
   * *Nguy cơ:* Trên một số thiết bị Android tùy biến hoặc máy ảo (Emulator), có thể không có ứng dụng email nào đăng ký bộ lọc `CATEGORY_APP_EMAIL`. Lệnh `startActivity(intent)` có thể ném ngoại lệ `ActivityNotFoundException` gây crash app.
   * *Giải pháp đã cài đặt:* Đoạn code tại dòng 132 - 134 đã được bọc an toàn trong khối `try/catch`. Nếu không mở được app email, ứng dụng sẽ bắt ngoại lệ và hiển thị thông báo nhẹ nhàng: *"Vui lòng mở ứng dụng email của bạn"*.
2. **Cơ chế chống gửi trùng lặp (Double Submit):**
   * Trong lúc đang gửi email, hộp thoại `loadingDialog` được thiết lập `setCancelable(false)`, ngăn người dùng bấm liên tiếp nhiều lần vào nút Submit gây lãng phí hạn mức gửi mail của Firebase.
