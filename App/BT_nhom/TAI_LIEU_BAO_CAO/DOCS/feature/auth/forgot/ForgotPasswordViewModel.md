# 📄 Giải Thích Mã Nguồn: ForgotPasswordViewModel.java

**Đường dẫn file code:** [`ForgotPasswordViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ForgotPasswordViewModel.java)  
**Package:** `com.project.homefinder.feature.auth.forgot`  
**Phân loại:** Feature ViewModel (Tầng ViewModel Quên mật khẩu)  
**Kế thừa:** `BaseViewModel`  
**Annotation:** `@HiltViewModel`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Quản lý logic khôi phục mật khẩu tài khoản trong hệ thống RentHub (SCR_05). Thực hiện quy trình 2 lớp: kiểm tra tính hợp lệ và sự tồn tại của Email trong cơ sở dữ liệu trước, sau đó kích hoạt dịch vụ gửi liên kết đặt lại mật khẩu của Firebase Auth.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Người dùng quên mật khẩu muốn khôi phục quyền truy cập vào tài khoản của mình.
  * **Where (Nhận/Gọi dữ liệu):** Nhận email từ `ForgotPasswordFragment`; giao tiếp với `AuthRepository` để kiểm tra tài khoản và gửi email khôi phục.
  * **Why (Tại sao cần):** Tránh việc gửi email khôi phục cho những địa chỉ email không tồn tại trong hệ thống, đồng thời cung cấp phản hồi rõ ràng cho người dùng nếu họ gõ nhầm email chưa đăng ký.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`private final AuthRepository authRepository`**:
  * Đối tượng xử lý nghiệp vụ xác thực do Dagger Hilt tiêm vào qua constructor.
* **`private final MutableLiveData<Resource<Void>> _resetResult`**:
  * Biến `MutableLiveData` nội bộ theo dõi tiến trình gửi email khôi phục mật khẩu.
* **`public LiveData<Resource<Void>> resetResult = _resetResult`**:
  * Biến `LiveData` công khai để `ForgotPasswordFragment` quan sát (`observe`), hiển thị thông báo thành công hoặc lỗi trên giao diện.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Phương thức kiểm tra email `checkEmailExists(String email, AuthRepository.Callback<Boolean> callback)`
```java
public void checkEmailExists(String email, AuthRepository.Callback<Boolean> callback) {
    if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
        callback.onError("Vui lòng nhập địa chỉ email hợp lệ.");
        return;
    }

    setLoading(true);
    authRepository.checkEmailExists(email, new AuthRepository.Callback<Boolean>() {
        @Override
        public void onSuccess(Boolean exists) {
            setLoading(false);
            callback.onSuccess(exists);
        }

        @Override
        public void onError(String errorMessage) {
            setLoading(false);
            callback.onError(errorMessage);
        }
    });
}
```
* Kiểm tra định dạng email bằng `Patterns.EMAIL_ADDRESS`.
* Gọi `authRepository.checkEmailExists` để kiểm tra xem tài khoản này đã có trong collection `users` hoặc danh sách tài khoản demo hay chưa.

---

### 3.2. Phương thức gửi liên kết reset `sendPasswordResetEmail(String email)`
```java
public void sendPasswordResetEmail(String email) {
    if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
        _resetResult.postValue(Resource.error("Vui lòng nhập địa chỉ email hợp lệ."));
        return;
    }

    setLoading(true);
    _resetResult.postValue(Resource.loading());

    // Bước 1: Kiểm tra tài khoản có tồn tại không
    authRepository.checkEmailExists(email, new AuthRepository.Callback<Boolean>() {
        @Override
        public void onSuccess(Boolean exists) {
            if (!exists) {
                setLoading(false);
                setErrorMessage("Email này chưa được đăng ký trong hệ thống RentHub.");
                _resetResult.postValue(Resource.error("Email này chưa được đăng ký trong hệ thống RentHub. Vui lòng kiểm tra lại hoặc tạo tài khoản mới."));
                return;
            }

            // Bước 2: Đã tồn tại -> Tiến hành gửi email qua Firebase
            authRepository.sendPasswordResetEmail(email, new AuthRepository.Callback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    setLoading(false);
                    setSuccessMessage("Đã gửi email khôi phục mật khẩu!");
                    _resetResult.postValue(Resource.success(null));
                }

                @Override
                public void onError(String errorMessage) {
                    setLoading(false);
                    setErrorMessage(errorMessage);
                    _resetResult.postValue(Resource.error(errorMessage));
                }
            });
        }

        @Override
        public void onError(String errorMessage) {
            setLoading(false);
            setErrorMessage(errorMessage);
            _resetResult.postValue(Resource.error(errorMessage));
        }
    });
}
```
* **Quy trình 2 bước khép kín:**
  1. Kiểm tra tồn tại: Nếu `!exists`, lập tức dừng tiến trình và trả về thông báo lỗi thân thiện: *"Email này chưa được đăng ký trong hệ thống RentHub"*.
  2. Nếu tài khoản tồn tại: Gọi `authRepository.sendPasswordResetEmail(email)` để Firebase chính thức gửi liên kết đặt lại mật khẩu an toàn đến hòm thư người dùng.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    UserClick["Người dùng nhấn 'Gửi liên kết'"] --> CheckFormat{"Email hợp lệ?"}
    CheckFormat -->|Không| PostFormatErr["_resetResult.postValue(ERROR: Email không hợp lệ)"]
    
    CheckFormat -->|Có| CheckExists["authRepository.checkEmailExists(email)"]
    CheckExists --> CheckResult{"exists == true?"}
    
    CheckResult -->|Không tồn tại| PostNotExist["_resetResult.postValue(ERROR: Email chưa đăng ký)"]
    CheckResult -->|Đã tồn tại| CallFirebase["authRepository.sendPasswordResetEmail(email)"]
    
    CallFirebase -->|Thành công| PostSuccess["_resetResult.postValue(SUCCESS)<br/>UI hiển thị Dialog chúc mừng"]
    CallFirebase -->|Thất bại| PostFirebaseErr["_resetResult.postValue(ERROR: Lỗi Firebase)"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Kiểm tra thư rác (Spam/Junk Folder):**
   * Email đặt lại mật khẩu do Firebase gửi đôi khi có thể bị lọc vào thư mục Spam của sinh viên. UI cần có lưu ý nhắc nhở người dùng kiểm tra cả hòm thư Spam/Quảng cáo nếu không thấy thư trong hộp thư đến.
