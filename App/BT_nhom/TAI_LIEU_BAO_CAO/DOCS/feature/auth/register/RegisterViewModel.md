# 📄 Giải Thích Mã Nguồn: RegisterViewModel.java

**Đường dẫn file code:** [`RegisterViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/register/RegisterViewModel.java)  
**Package:** `com.project.homefinder.feature.auth.register`  
**Phân loại:** Feature ViewModel (Tầng ViewModel Đăng ký tài khoản)  
**Kế thừa:** `BaseViewModel`  
**Annotation:** `@HiltViewModel`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Quản lý toàn bộ trạng thái và logic nghiệp vụ của Màn hình Đăng ký tài khoản (SCR_04). Chịu trách nhiệm xác thực chặt chẽ 6 tiêu chí dữ liệu đầu vào (Form Validation) trước khi gửi yêu cầu tạo tài khoản lên Firebase qua `AuthRepository`.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Khách thuê (sinh viên HUBT) hoặc Chủ nhà trọ tạo tài khoản mới.
  * **Where (Nhận/Gọi dữ liệu):** Nhận 7 tham số từ `RegisterFragment`; gọi `authRepository.register(...)` và phát trạng thái qua `registerResult`.
  * **Why (Tại sao cần):** Chặn ngay lập tức các dữ liệu sai định dạng ngay tại tầng Client (trước khi gọi mạng), giảm tải cho server và cung cấp phản hồi thông báo lỗi tức thì cho người dùng.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`private final AuthRepository authRepository`**:
  * Đối tượng Repository xử lý xác thực được Dagger Hilt tiêm vào qua `@Inject`.
* **`private final MutableLiveData<Resource<User>> _registerResult`**:
  * Biến `MutableLiveData` nội bộ lưu trữ trạng thái đăng ký đóng gói trong đối tượng `Resource<User>`.
* **`public LiveData<Resource<User>> registerResult = _registerResult`**:
  * Biến bất biến `LiveData` công khai để `RegisterFragment` quan sát (`observe`) để cập nhật giao diện (hiển thị loading, thông báo lỗi hoặc chuyển màn hình khi thành công).

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Phương thức đăng ký `register(...)`
```java
public void register(String fullName, String email, String phone, String password, String confirmPassword, String role, boolean termsAccepted)
```
Quy trình xác thực biểu mẫu gồm 7 bước tuần tự:

1. **Kiểm tra họ và tên (`TextUtils.isEmpty(fullName)`):**
   * Nếu để trống, phát `Resource.error("Vui lòng nhập họ và tên của bạn.")` và dừng hàm.
2. **Kiểm tra địa chỉ Email (`Patterns.EMAIL_ADDRESS.matcher(email).matches()`):**
   * Nếu email rỗng hoặc sai cú pháp (thiếu `@`, thiếu domain), phát `Resource.error("Địa chỉ email không đúng định dạng.")`.
3. **Kiểm tra số điện thoại (`phone.length() < 9 || !phone.matches("\\d+")`):**
   * Bắt buộc số điện thoại chỉ chứa các chữ số và có độ dài tối thiểu từ 9 chữ số trở lên.
4. **Kiểm tra độ dài mật khẩu (`password.length() < 6`):**
   * Tuân thủ tiêu chuẩn bảo mật của Firebase Auth (tối thiểu 6 ký tự).
5. **Kiểm tra khớp mật khẩu (`!password.equals(confirmPassword)`):**
   * Đảm bảo người dùng không gõ nhầm mật khẩu khi đăng ký.
6. **Kiểm tra chấp thuận điều khoản (`!termsAccepted`):**
   * Bắt buộc người dùng phải tích vào checkbox "Tôi đồng ý với Điều khoản dịch vụ & Chính sách bảo mật".
7. **Gọi Repository tạo tài khoản:**
   * Gọi `setLoading(true)` và `_registerResult.postValue(Resource.loading())`.
   * Chuyển dữ liệu sang `authRepository.register(...)`.
   * **Nếu thành công (`onSuccess`):** Gọi `setLoading(false)`, `setSuccessMessage("Đăng ký tài khoản thành công!")`, và `_registerResult.postValue(Resource.success(user))`.
   * **Nếu thất bại (`onError`):** Gọi `setLoading(false)`, `setErrorMessage(errorMessage)`, và `_registerResult.postValue(Resource.error(errorMessage))`.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    UserClick["Người dùng nhấn 'Tạo tài khoản'"] --> CallVM["register(...)"]
    CallVM --> ValName{"Họ tên hợp lệ?"}
    ValName -->|Không| ErrName["Báo lỗi họ tên"]
    
    ValName -->|Có| ValEmail{"Email đúng định dạng?"}
    ValEmail -->|Không| ErrEmail["Báo lỗi email"]
    
    ValEmail -->|Có| ValPhone{"SĐT >= 9 số và toàn số?"}
    ValPhone -->|Không| ErrPhone["Báo lỗi SĐT"]
    
    ValPhone -->|Có| ValPass{"Mật khẩu >= 6 ký tự?"}
    ValPass -->|Không| ErrPass["Báo lỗi mật khẩu"]
    
    ValPass -->|Có| ValMatch{"Mật khẩu xác nhận trùng khớp?"}
    ValMatch -->|Không| ErrMatch["Báo lỗi không khớp"]
    
    ValMatch -->|Có| ValTerms{"Đã tích chọn điều khoản?"}
    ValTerms -->|Không| ErrTerms["Báo lỗi chưa đồng ý điều khoản"]
    
    ValTerms -->|Có| CallRepo["authRepository.register()"]
    CallRepo --> PostLoading["_registerResult.postValue(LOADING)"]
    
    CallRepo -->|Thành công| PostSuccess["_registerResult.postValue(SUCCESS)"]
    CallRepo -->|Thất bại| PostError["_registerResult.postValue(ERROR)"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Thread-safety với `postValue`:**
   * Mọi cập nhật trạng thái trong callback đều dùng `_registerResult.postValue()` và `setLoading()` của `BaseViewModel`, bảo đảm an toàn tuyệt đối khi Firebase trả kết quả từ luồng nền.
