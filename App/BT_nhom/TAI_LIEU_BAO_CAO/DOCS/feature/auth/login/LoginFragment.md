# 📄 Chi Tiết File Code: LoginFragment.java (SCR_03)

**Đường dẫn file code:** [\`LoginFragment.java\`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/login/LoginFragment.java)  
**Package:** \`com.project.homefinder.feature.auth.login\`  
**Phân loại:** \`Feature Auth (SCR_03)\`  
**Layout liên kết:** \`res/layout/fragment_login.xml\`  
**Lớp kế thừa:** \`BaseFragment<FragmentLoginBinding>\`  
**Annotation:** \`@AndroidEntryPoint\` (Dagger Hilt)  

---

### PHẦN 1: TỔNG QUAN & PHÂN TÍCH 5W1H (OVERVIEW)

* **What (Chức năng là gì):**  
  Là màn hình Đăng nhập (Login Portal) chính của ứng dụng RentHub; hỗ trợ xác thực người dùng bằng 2 phương thức: Email/Mật khẩu truyền thống và Đăng nhập một chạm bằng tài khoản Google (Google Sign-In), tích hợp sẵn 3 tài khoản Demo phục vụ kiểm thử và tự động định tuyến giao diện theo vai trò (Role-based Routing).
* **Where & Who (Ngữ cảnh):**  
  * **Who:** Tất cả đối tượng người dùng (Khách thuê sinh viên, Chủ trọ, Quản trị viên).
  * **Where:** Được mở từ \`SplashFragment\` (khi chưa đăng nhập) hoặc \`OnboardingFragment\`; kết nối trực tiếp với \`LoginViewModel\` và Google Play Services Auth SDK.
  * **Gọi đến:** Gọi Google Sign-In Client (\`GoogleSignInClient\`), Activity Result API (\`ActivityResultLauncher\`), và \`NavController\` để chuyển sang Register/Forgot/Home.
* **Why (Mục đích):**  
  * **Đa dạng hóa cổng đăng nhập:** Cho phép sinh viên đăng nhập nhanh bằng Gmail trường/cá nhân qua Google One-Tap mà không cần ghi nhớ mật khẩu mới.
  * **Phân quyền vai trò:** Sau khi đăng nhập thành công, hệ thống tự động nhận diện vai trò trong Firestore (\`TENANT\`, \`LANDLORD\`, \`ADMIN\`) để cung cấp đúng quyền hạn tương ứng.

---

### PHẦN 2: BẢNG GIẢI THÍCH CHI TIẾT DÒNG CODE (LINE-BY-LINE)

| Dòng / Đoạn Code | Cú pháp & Logic kỹ thuật | Ý nghĩa nghiệp vụ (Tại sao viết như vậy?) |
| :--- | :--- | :--- |
| `Dòng 38 - 46` | Annotation `@AndroidEntryPoint`, kế thừa `BaseFragment<FragmentLoginBinding>`, khai báo `isPasswordVisible`, `googleSignInClient` và `ActivityResultLauncher<Intent>`. | Khởi tạo cấu trúc ViewBinding, biến cờ ẩn/hiện mật khẩu và launcher nhận kết quả đăng nhập Google theo chuẩn mới của AndroidX. |
| `Dòng 53 - 60` | `initView()`: Lấy `LoginViewModel` và gọi `setupGoogleSignIn()`. | Tách biệt logic thiết lập Google Auth ra một hàm riêng để giữ hàm khởi tạo giao diện ngắn gọn. |
| `Dòng 61 - 67` | Khởi tạo `GoogleSignInOptions`: Dùng `DEFAULT_SIGN_IN`, yêu cầu `requestIdToken(getString(R.string.default_web_client_id))` và `requestEmail()`. | Cấu hình Google SDK lấy mã định danh token OAuth2 để chuyển cho Firebase Authentication xác thực. |
| `Dòng 70 - 94` | `registerForActivityResult`: Đăng ký bộ đón kết quả Intent trả về từ hộp thoại chọn tài khoản Google. | Bắt sự kiện người dùng chọn tài khoản Gmail; nếu có `idToken`, gọi `viewModel.loginWithGoogle(idToken)`. Bắt và xử lý mã lỗi Google API (`12500`, `12501`). |
| `Dòng 99 - 114` | Gắn `TextWatcher` vào `etEmail`: Nếu có text thì hiện icon `btnClearEmail`, bấm vào thì xóa trắng `setText("")`. | Tiện ích nhập liệu thân thiện: Giúp xóa nhanh email gõ sai chỉ với 1 thao tác. |
| `Dòng 116 - 126` | Sự kiện click `btnTogglePassword`: Đảo cờ `isPasswordVisible`. Sử dụng `HideReturnsTransformationMethod` để hiện chữ và `PasswordTransformationMethod` để hiện dấu chấm tròn `••••••`. | Cho phép người dùng kiểm tra lại mật khẩu vừa gõ, tránh nhập nhầm ký tự. Giữ con trỏ chuột ở cuối chuỗi bằng `setSelection()`. |
| `Dòng 129 - 130` | Điều hướng sang Quên mật khẩu (`action_login_to_forgot_password`) và Đăng ký (`action_login_to_register`). | Lối tắt chuyển trang linh hoạt trong luồng xác thực. |
| `Dòng 133 - 138` | Sự kiện click nút "Đăng nhập" (`btnLogin`): Gọi `hideKeyboard()`, lấy email/password và kích hoạt `viewModel.login(email, password)`. | Đóng bàn phím ảo và gửi thông tin xác thực sang ViewModel xử lý. |
| `Dòng 141 - 148` | Sự kiện click "Đăng nhập bằng Google" (`btnGoogleSignIn`): Gọi `googleSignInClient.signOut()` trước khi `launch(signInIntent)`. | **Kỹ thuật quan trọng:** Bắt buộc đăng xuất Google client cũ để hệ điều hành luôn hiển thị hộp thoại chọn tài khoản Google (Account Picker), tránh việc tự động chọn lại tài khoản cũ mà không hỏi người dùng. |
| `Dòng 157 - 170` | `observeViewModel()`: Lắng nghe `isLoading` để bật Dialog xoay tròn; lắng nghe `loginResult` để xử lý thành công hoặc hiện thông báo lỗi. | Phản ứng theo trạng thái dữ liệu (Reactive UI) chuẩn MVVM. |
| `Dòng 175 - 190` | Phương thức `handleLoginSuccess(User user)`: Đọc trường `user.getRole()` để chào mừng theo vai trò và điều hướng vào `HomeFragment`. | Phân quyền truy cập thông minh (Role-based Routing) ngay tại cổng đăng nhập. |

---

### PHẦN 3: LUỒNG THỰC THI CHI TIẾT (STEP-BY-STEP EXECUTION FLOW)

#### 1. Sơ đồ luồng hoạt động (Mermaid Flowchart)
```mermaid
flowchart TD
    Open["Mở LoginFragment"] --> UserChoice{"Người dùng chọn cách đăng nhập?"}
    
    UserChoice -->|Nhập Email/Mật khẩu| InputCreds["Nhập email & password -> Bấm Đăng nhập"]
    InputCreds --> CallLogin["viewModel.login(email, password)"]
    
    UserChoice -->|Bấm Đăng nhập bằng Google| GoogleClick["Launch GoogleSignInLauncher Intent"]
    GoogleClick --> GoogleDialog["Hệ điều hành hiện Popup chọn tài khoản Gmail"]
    GoogleDialog -->|Người dùng chọn Gmail| GetToken["Lấy IdToken -> viewModel.loginWithGoogle(idToken)"]
    
    CallLogin --> AuthCheck{"Firebase Auth & Firestore xác thực"}
    GetToken --> AuthCheck
    
    AuthCheck -->|Sai mật khẩu / Lỗi mạng| ShowError["Resource.ERROR -> showToast(lỗi tiếng Việt)"]
    AuthCheck -->|Thành công| SuccessRoute["Resource.SUCCESS -> handleLoginSuccess(user)"]
    
    SuccessRoute --> NavigateHome["navigate(action_login_to_home) -> Vào Trang chủ (Xóa BackStack)"]
```

#### 2. Các bước thực thi theo thứ tự thời gian:
* **Bước 1 (Nhận dữ liệu & Khởi tạo):**
  * Fragment nạp giao diện, cấu hình `GoogleSignInClient` với `web_client_id` từ file `strings.xml`.
  * Người dùng chọn nhập tài khoản mật khẩu hoặc chạm vào nút "Đăng nhập với Google".
* **Bước 2 (Xử lý & Biến đổi dữ liệu):**
  * Bàn phím ảo tự động đóng, vòng xoay loading `showLoading(true)` xuất hiện.
  * `LoginViewModel` kích hoạt `authRepository.loginWithEmail()` hoặc chuyển token sang `GoogleAuthProvider.getCredential(idToken, null)`.
  * Firestore tải hồ sơ người dùng từ bộ sưu tập `/users/{uid}` và lưu trạng thái phiên vào `SharedPreferences`.
* **Bước 3 (Kết thúc & Trả về):**
  * Kết quả thành công trả về đối tượng `User`.
  * Hàm `handleLoginSuccess` bật thông báo chào mừng và điều hướng vào `HomeFragment`, đồng thời xóa sạch màn hình Login khỏi BackStack để ngăn người dùng ấn nút Back quay lại trang đăng nhập.

---

### ⚠️ CẢNH BÁO TIỀM ẨN (EDGE CASES & NOTES)

1. **Lỗi xác thực Google mã 10 / 12500 do thiếu vân tay SHA-1:**
   * *Nguy cơ:* Khi chạy app trên máy thật hoặc máy tính khác, nếu mã vân tay chứng chỉ SHA-1 của máy đó chưa được thêm vào Firebase Console trong phần cấu hình Android App, Google Sign-In sẽ trả về mã lỗi `ApiException: 10` hoặc `12500`.
   * *Giải pháp đã cài đặt:* Đoạn code tại dòng 84 - 86 đã bắt chính xác mã lỗi này và hiển thị câu thông báo gợi ý rõ ràng: *"Vui lòng cấu hình mã SHA-1 trên Firebase Console"*.
2. **Người dùng hủy chọn tài khoản Google (Mã 12501):**
   * Khi người dùng mở popup chọn Gmail rồi bấm ra ngoài để hủy, mã lỗi `12501` trả về sẽ được bỏ qua nhẹ nhàng mà không hiện thông báo lỗi khó chịu.
