# 📄 Giải Thích Mã Nguồn: LoginViewModel.java

**Đường dẫn file code:** [`LoginViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/login/LoginViewModel.java)  
**Package:** `com.project.homefinder.feature.auth.login`  
**Kiến trúc:** Presentation Layer / ViewModel chuẩn MVVM  
**Lớp kế thừa:** `BaseViewModel`  
**Annotation:** `@HiltViewModel` (Dagger Hilt)  

---

## 🎯 1. Vai Trò & Mục Đích (Overview 5W1H)
* **What (Chức năng chính):** Là bộ điều phối logic của Màn hình Đăng nhập (SCR_03); chịu trách nhiệm kiểm tra tính hợp lệ của biểu mẫu (Validate Form Email/Password), cập nhật trạng thái tải (Loading), gọi `AuthRepository` để thực thi xác thực qua Firebase Auth hoặc Google Token, và phát kết quả về cho Fragment thông qua `LiveData`.
* **Who (Ai sử dụng):** Do `LoginFragment` quan sát và giao tiếp.
* **Where (Ngữ cảnh):** Nhận `AuthRepository` được tiêm tự động qua Constructor; phát dữ liệu qua kênh `loginResult`.
* **Why (Mục đích):** Đảm bảo nguyên lý Single Responsibility (Trách nhiệm đơn lẻ): `LoginFragment` chỉ lo hiển thị giao diện, toàn bộ nghiệp vụ kiểm tra logic và giao tiếp mạng được gom gọn trong ViewModel.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`private final AuthRepository authRepository`**:
  * **Kiểu dữ liệu:** Interface `AuthRepository` (được Hilt tiêm instance `AuthRepositoryImpl`).
  * **Ý nghĩa:** Kho lưu trữ trung gian thực hiện các lệnh đăng nhập với Firebase Authentication và Cloud Firestore.
* **`private final MutableLiveData<Resource<User>> _loginResult = new MutableLiveData<>()`**:
  * **Kiểu dữ liệu:** `MutableLiveData` chứa đối tượng trạng thái `Resource<User>`.
  * **Ý nghĩa:** Biến nội bộ (private) dùng để cập nhật các trạng thái: Đang đăng nhập (`Resource.loading`), thành công (`Resource.success(user)`), hoặc thất bại (`Resource.error(message)`).
* **`public LiveData<Resource<User>> loginResult = _loginResult`**:
  * **Kiểu dữ liệu:** `LiveData` chỉ đọc (public).
  * **Ý nghĩa:** Cung cấp kênh quan sát an toàn cho `LoginFragment`, ngăn chặn bên ngoài tự ý thay đổi dữ liệu trái phép.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Phương thức `login(String email, String password)`
```java
public void login(String email, String password) {
    // 1. Kiểm tra validation form
    if (TextUtils.isEmpty(email)) {
        _loginResult.postValue(Resource.error("Vui lòng nhập Email hoặc Số điện thoại."));
        return;
    }

    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches() && !email.matches("\\d{10}")) {
        _loginResult.postValue(Resource.error("Định dạng email hoặc số điện thoại không hợp lệ."));
        return;
    }

    if (TextUtils.isEmpty(password)) {
        _loginResult.postValue(Resource.error("Vui lòng nhập mật khẩu."));
        return;
    }

    if (password.length() < 6) {
        _loginResult.postValue(Resource.error("Mật khẩu phải có tối thiểu 6 ký tự."));
        return;
    }

    // 2. Bắt đầu gọi mạng
    setLoading(true);
    _loginResult.postValue(Resource.loading());

    // 3. Gọi AuthRepository
    authRepository.login(email, password, new AuthRepository.Callback<User>() {
        @Override
        public void onSuccess(User user) {
            setLoading(false);
            setSuccessMessage("Đăng nhập thành công!");
            _loginResult.postValue(Resource.success(user));
        }

        @Override
        public void onError(String errorMessage) {
            setLoading(false);
            setErrorMessage(errorMessage);
            _loginResult.postValue(Resource.error(errorMessage));
        }
    });
}
```

* **Khối kiểm tra hợp lệ (Form Validation):**
  * `TextUtils.isEmpty(email)`: Chặn ngay nếu để trống ô tài khoản.
  * `Patterns.EMAIL_ADDRESS.matcher(email).matches() || email.matches("\\d{10}")`: Cho phép người dùng linh hoạt đăng nhập bằng cả địa chỉ Email hoặc Số điện thoại 10 chữ số.
  * `password.length() < 6`: Đảm bảo quy chuẩn mật khẩu Firebase (tối thiểu 6 ký tự).
* **Khối thực thi bất đồng bộ:**
  * Bật `setLoading(true)` và phát `Resource.loading()` để UI hiển thị vòng xoay tiến trình.
  * Gọi `authRepository.login(email, password, callback)`:
    * Nhánh `onSuccess(User user)`: Đóng loading, phát thông báo thành công và trả đối tượng `user` (chứa vai trò `role`) về cho Fragment điều hướng.
    * Nhánh `onError(String errorMessage)`: Đóng loading, bắn thông báo lỗi tiếng Việt (vd: "Mật khẩu không chính xác", "Tài khoản không tồn tại") ra UI.

---

### 3.2. Phương thức `loginWithGoogle(String idToken)`
* Bật `setLoading(true)` và phát `Resource.loading()`.
* Chuyển mã `idToken` lấy từ Google One-Tap sang cho `authRepository.loginWithGoogle(idToken, callback)` để hoàn tất việc liên kết tài khoản Firebase.

### 3.3. Phương thức `isUserAlreadyLoggedIn()`
* Gọi `authRepository.isUserLoggedIn()` để kiểm tra nhanh xem thiết bị đã có phiên đăng nhập hợp lệ từ trước hay chưa.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    Submit["LoginFragment gọi: login(email, password)"] --> CheckEmail{"Email hợp lệ / SĐT 10 số?"}
    CheckEmail -->|Không| ErrorEmail["Bắn Resource.error('Email không hợp lệ')"]
    
    CheckEmail -->|Hợp lệ| CheckPass{"Mật khẩu >= 6 ký tự?"}
    CheckPass -->|Không| ErrorPass["Bắn Resource.error('Mật khẩu >= 6 ký tự')"]
    
    CheckPass -->|Hợp lệ| StartLoading["setLoading(true) & _loginResult = Resource.loading()"]
    StartLoading --> CallRepo["authRepository.login(email, password)"]
    
    CallRepo --> Result{"Kết quả từ Firebase Auth"}
    Result -->|Thất bại| ErrorResult["setLoading(false) & _loginResult = Resource.error(message)"]
    Result -->|Thành công| SuccessResult["setLoading(false) & _loginResult = Resource.success(user)"]
    
    SuccessResult --> UI["LoginFragment nhận User -> Điều hướng theo Role"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Sử dụng `.postValue()` thay vì `.setValue()`:**
   * Trong callback `onSuccess` và `onError`, code luôn sử dụng `_loginResult.postValue()` để đảm bảo cập nhật dữ liệu an toàn kể cả khi Firebase trả về kết quả trên một Background Thread.
