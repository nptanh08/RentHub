# 📄 Chi Tiết File Code: RegisterFragment.java (SCR_04)

**Đường dẫn file code:** [\`RegisterFragment.java\`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/register/RegisterFragment.java)  
**Package:** \`com.project.homefinder.feature.auth.register\`  
**Phân loại:** \`Feature Auth (SCR_04)\`  
**Layout liên kết:** \`res/layout/fragment_register.xml\`  
**Lớp kế thừa:** \`BaseFragment<FragmentRegisterBinding>\`  
**Annotation:** \`@AndroidEntryPoint\` (Dagger Hilt)  

---

### PHẦN 1: TỔNG QUAN & PHÂN TÍCH 5W1H (OVERVIEW)

* **What (Chức năng là gì):**  
  Là màn hình Đăng ký tài khoản người dùng mới vào hệ sinh thái RentHub; tích hợp bộ chọn vai trò 2 thẻ trực quan (Khách tìm phòng \`TENANT\` vs Chủ cho thuê \`LANDLORD\`), xác thực hợp lệ toàn bộ trường dữ liệu và lưu hồ sơ tài khoản lên Cloud Firestore.
* **Where & Who (Ngữ cảnh):**  
  * **Who:** Tân sinh viên trường HUBT muốn tạo tài khoản tìm trọ hoặc Chủ nhà trọ quanh khu vực Vĩnh Tuy muốn đăng bài cho thuê.
  * **Where:** Được mở từ liên kết "Đăng ký ngay" trên màn hình \`LoginFragment\`; kết nối với \`RegisterViewModel\` để kiểm tra tài khoản và gọi Firebase Auth + Firestore.
  * **Gọi đến:** Gọi \`RegisterViewModel\`, \`ContextCompat\` để đổi màu giao diện chọn vai trò, và \`NavController\` điều hướng.
* **Why (Mục đích):**  
  * **Phân quyền tại cổng đăng ký:** Tách bạch rõ ràng quyền hạn của người thuê và người cho thuê ngay từ thời điểm tạo tài khoản, tránh nhầm lẫn vai trò khi sử dụng các tính năng đăng tin sau này.
  * **Bảo vệ tính toàn vẹn dữ liệu:** Kiểm tra nghiêm ngặt họ tên, định dạng email, số điện thoại 10 số, mật khẩu tối thiểu 6 ký tự và mật khẩu xác nhận trùng khớp trước khi gửi dữ liệu lên đám mây.

---

### PHẦN 2: BẢNG GIẢI THÍCH CHI TIẾT DÒNG CODE (LINE-BY-LINE)

| Dòng / Đoạn Code | Cú pháp & Logic kỹ thuật | Ý nghĩa nghiệp vụ (Tại sao viết như vậy?) |
| :--- | :--- | :--- |
| `Dòng 27 - 34` | Annotation `@AndroidEntryPoint`, kế thừa `BaseFragment<FragmentRegisterBinding>`, khai báo biến vai trò `selectedRole = User.ROLE_TENANT`, cờ `isPasswordVisible` và `isConfirmPasswordVisible`. | Khởi tạo cấu trúc ViewBinding và gán giá trị mặc định cho vai trò là Khách tìm phòng (đối tượng chiếm 90% người dùng ứng dụng). |
| `Dòng 41 - 47` | `initView()`: Lấy `RegisterViewModel` và gọi hàm `selectRole(User.ROLE_TENANT)`. | Kích hoạt trạng thái giao diện mặc định ban đầu: Thẻ Khách thuê được chọn sáng màu xanh. |
| `Dòng 51 - 54` | Sự kiện nút Back: Gán `btnBack` và `tvGoToLogin` gọi `popBackStack()`. | Cho phép người dùng linh hoạt quay lại màn hình Đăng nhập bất cứ lúc nào. |
| `Dòng 56 - 57` | Sự kiện chọn vai trò: Bấm vào `cardTenant` gọi `selectRole(ROLE_TENANT)`, bấm vào `cardLandlord` gọi `selectRole(ROLE_LANDLORD)`. | Cho phép chuyển đổi linh hoạt vai trò bằng cách chạm trực tiếp vào thẻ tương ứng. |
| `Dòng 59 - 83` | Hai cụm lắng nghe icon con mắt: `btnTogglePassword` và `btnToggleConfirmPassword`. Dùng `HideReturnsTransformationMethod` và `PasswordTransformationMethod`. | Cho phép người dùng soi lại mật khẩu và mật khẩu xác nhận, tránh trường hợp gõ sai ký tự mà không biết. |
| `Dòng 86 - 96` | Sự kiện click nút "Đăng ký": Gọi `hideKeyboard()`, trích xuất toàn bộ dữ liệu từ 5 ô nhập liệu và checkbox điều khoản `cbTerms.isChecked()`, sau đó gọi `viewModel.register(...)`. | Đóng bàn phím ảo và gửi toàn bộ thông tin đăng ký sang ViewModel xử lý. |
| `Dòng 105 - 124` | `observeViewModel()`: Lắng nghe `isLoading` để bật Dialog xoay tròn; lắng nghe `registerResult` để xử lý thành công hoặc gán lỗi vào ô Email. | Phản ứng theo trạng thái dữ liệu (Reactive UI): Nếu email đã tồn tại, tự động trỏ con trỏ và hiện `setError()` ngay trên ô Email. |
| `Dòng 127 - 154` | Phương thức `selectRole(String role)`: Cập nhật biến `selectedRole`. Khi chọn Khách thuê: `cardTenant` nhận background `bg_role_card_selected`, hiện dấu tick xanh `badgeCheckTenant`, thẻ Chủ trọ về trạng thái unselected; và ngược lại. | Phản hồi thị giác trực quan sinh động theo chuẩn Material Design, giúp người dùng nhận thức rõ ràng vai trò mình đang chọn. |

---

### PHẦN 3: LUỒNG THỰC THI CHI TIẾT (STEP-BY-STEP EXECUTION FLOW)

#### 1. Sơ đồ luồng hoạt động (Mermaid Flowchart)
```mermaid
flowchart TD
    Open["Mở RegisterFragment từ LoginFragment"] --> SelectDefault["Mặc định chọn vai trò: Khách thuê (TENANT)"]
    SelectDefault --> UserFill["Người dùng điền Form: Họ tên, Email, SĐT, MK, Xác nhận MK"]
    
    UserFill --> CheckRoleOption{"Người dùng có đổi vai trò?"}
    CheckRoleOption -->|Bấm Thẻ Chủ trọ| ChangeLandlord["selectRole(LANDLORD): Thẻ Chủ trọ sáng xanh"]
    CheckRoleOption -->|Giữ nguyên| SubmitBtn["Bấm nút: Đăng ký tài khoản"]
    ChangeLandlord --> SubmitBtn
    
    SubmitBtn --> ValidateForm{"Kiểm tra dữ liệu tại ViewModel"}
    ValidateForm -->|Thiếu thông tin / Sai format / MK không khớp| ShowErrorForm["Báo lỗi cụ thể trên từng ô EditText"]
    
    ValidateForm -->|Hợp lệ| CheckEmailExist{"Kiểm tra Email trên Firestore /users"}
    CheckEmailExist -->|Đã có tài khoản| EmailDuplicate["etEmail.setError('Email này đã được sử dụng')"]
    
    CheckEmailExist -->|Email mới hoàn toàn| CreateFirebase["Firebase Auth tạo tài khoản -> Firestore lưu User"]
    CreateFirebase --> Success["showToast('Đăng ký thành công!') -> navigate(action_register_to_home)"]
```

#### 2. Các bước thực thi theo thứ tự thời gian:
* **Bước 1 (Nhận dữ liệu & Khởi tạo):**
  * Giao diện khởi tạo với vai trò mặc định `TENANT`.
  * Người dùng điền đầy đủ các trường: Họ và tên, Email sinh viên, Số điện thoại, Mật khẩu, Mật khẩu xác nhận và tích chọn "Tôi đồng ý với Điều khoản sử dụng".
* **Bước 2 (Xử lý & Biến đổi dữ liệu):**
  * Bấm "Đăng ký tài khoản", `hideKeyboard()` ẩn bàn phím ảo, `showLoading(true)` hiện biểu tượng xoay tròn.
  * `RegisterViewModel` kiểm tra: Mật khẩu tối thiểu 6 ký tự, 2 mật khẩu phải trùng khớp, email đúng chuẩn regex, sđt 10 chữ số.
  * Tiếp theo, Repository gửi lệnh kiểm tra `checkEmailExists()` trên Cloud Firestore. Nếu email đã được đăng ký từ trước, lập tức dừng lại và báo lỗi để tránh trùng lặp.
  * Nếu hợp lệ, tài khoản được tạo trên Firebase Auth và một Document mới với đầy đủ thông tin được ghi vào Cloud Firestore `/users/{uid}`.
* **Bước 3 (Kết thúc & Trả về):**
  * Kết quả thành công trả về đối tượng `User`.
  * Ứng dụng bật thông báo chào mừng kèm vai trò vừa tạo và tự động điều hướng thẳng vào Trang chủ `HomeFragment`.

---

### ⚠️ CẢNH BÁO TIỀM ẨN (EDGE CASES & NOTES)

1. **Rủi ro người dùng quên tích Điều khoản dịch vụ:**
   * *Nguy cơ:* Nếu người dùng điền đầy đủ thông tin nhưng quên tích chọn checkbox `cbTerms`, hệ thống cần có cơ chế cảnh báo rõ ràng.
   * *Giải pháp:* `RegisterViewModel` đã bắt chặt chẽ điều kiện `!termsAccepted` và bắn thông báo: *"Vui lòng đồng ý với Điều khoản sử dụng & Chính sách bảo mật RentHub"*.
2. **Cơ chế chống đăng ký trùng Email:**
   * Việc kiểm tra `checkEmailExists()` trước khi gọi `createUserWithEmailAndPassword()` giúp thông báo lỗi hiển thị bằng tiếng Việt thân thiện trực tiếp trên ô nhập Email thay vì để Firebase trả về mã lỗi hệ thống khó hiểu.
