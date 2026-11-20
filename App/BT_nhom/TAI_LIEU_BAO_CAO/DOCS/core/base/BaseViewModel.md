# 📄 Giải Thích Mã Nguồn: BaseViewModel.java

**Đường dẫn file code:** [`BaseViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseViewModel.java)  
**Package:** `com.project.homefinder.core.base`  
**Phân loại:** Core Architecture (Kiến trúc nền tảng tầng ViewModel)  
**Kế thừa:** `androidx.lifecycle.ViewModel`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Là lớp trừu tượng cơ sở cho toàn bộ các ViewModel trong ứng dụng. Quản lý 3 trạng thái căn bản và phổ quát nhất của mọi màn hình theo mô hình MVVM:
  1. Trạng thái tải (`isLoading`) để bật/tắt ProgressBar hoặc Shimmer.
  2. Trạng thái lỗi (`errorMessage`) để thông báo lỗi cho người dùng qua Toast/Snackbar/Dialog.
  3. Trạng thái thành công (`successMessage`) để thông báo khi tác vụ hoàn thành (ví dụ: đăng ký thành công, đổi mật khẩu thành công).
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Các ViewModel con như `LoginViewModel`, `RegisterViewModel`, `HomeViewModel`, `SearchViewModel`, v.v.
  * **Where (Nhận/Gọi dữ liệu):** Nhận dữ liệu trạng thái từ các Repository và đẩy ra ngoài UI thông qua `LiveData`.
  * **Why (Tại sao cần):** Áp dụng nguyên tắc đóng gói dữ liệu (Encapsulation) của Google Architecture: biến `MutableLiveData` chỉ cho phép ViewModel nội bộ thay đổi, còn UI chỉ được quyền quan sát (`LiveData` read-only).

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`protected final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>(false)`**:
  * **Kiểu dữ liệu:** `MutableLiveData<Boolean>` (khởi tạo mặc định với giá trị `false`).
  * **Ý nghĩa nghiệp vụ:** Biến nội bộ (backing property có tiền tố `_`) dùng để ghi nhận trạng thái đang tải dữ liệu hay đã hoàn tất.
* **`public LiveData<Boolean> isLoading = _isLoading`**:
  * **Kiểu dữ liệu:** `LiveData<Boolean>` (bất biến - read-only).
  * **Ý nghĩa nghiệp vụ:** Biến công khai để tầng UI (`Fragment`/`Activity`) quan sát (`observe`). UI không thể tự ý gọi `.setValue()` hay làm sai lệch trạng thái tải từ bên ngoài.
* **`protected final MutableLiveData<String> _errorMessage = new MutableLiveData<>()`**:
  * **Kiểu dữ liệu:** `MutableLiveData<String>`.
  * **Ý nghĩa nghiệp vụ:** Lưu trữ chuỗi thông báo lỗi khi có sự cố phát sinh (ví dụ: mạng mất kết nối, email sai định dạng, tài khoản không tồn tại).
* **`public LiveData<String> errorMessage = _errorMessage`**:
  * **Kiểu dữ liệu:** `LiveData<String>` (read-only).
  * **Ý nghĩa nghiệp vụ:** Cho phép UI lắng nghe lỗi và tự động hiển thị Toast/Dialog cảnh báo cho người dùng.
* **`protected final MutableLiveData<String> _successMessage = new MutableLiveData<>()`**:
  * **Kiểu dữ liệu:** `MutableLiveData<String>`.
  * **Ý nghĩa nghiệp vụ:** Lưu trữ thông báo thành công cho các tác vụ cần xác nhận (ví dụ: "Đã gửi liên kết khôi phục mật khẩu!").
* **`public LiveData<String> successMessage = _successMessage`**:
  * **Kiểu dữ liệu:** `LiveData<String>` (read-only).
  * **Ý nghĩa nghiệp vụ:** Cung cấp dữ liệu thành công cho UI quan sát.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Phương thức `setLoading(boolean loading)`
```java
public void setLoading(boolean loading) {
    _isLoading.postValue(loading);
}
```
* **Kỹ thuật:** Sử dụng `postValue(loading)` thay vì `setValue()`.
* **Ý nghĩa:** Cho phép cập nhật giá trị an toàn ngay cả khi đang chạy trong một luồng nền (Background Thread / Worker Thread / Coroutine) mà không gây ra lỗi `IllegalStateException: Cannot invoke setValue on a background thread`.

---

### 3.2. Phương thức `setErrorMessage(String message)`
```java
public void setErrorMessage(String message) {
    _errorMessage.postValue(message);
}
```
* **Ý nghĩa:** Đẩy thông điệp lỗi về Main Thread để UI cập nhật trạng thái lỗi hiển thị.

---

### 3.3. Phương thức `setSuccessMessage(String message)`
```java
public void setSuccessMessage(String message) {
    _successMessage.postValue(message);
}
```
* **Ý nghĩa:** Đẩy thông điệp thành công về Main Thread để UI xử lý chuyển trang hoặc đóng màn hình.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart LR
    subgraph ViewModel
        SetLoading["setLoading(true)"] --> PostIsLoading["_isLoading.postValue(true)"]
        PostIsLoading --> LiveIsLoading["isLoading (LiveData)"]
        
        SetError["setErrorMessage(msg)"] --> PostError["_errorMessage.postValue(msg)"]
        PostError --> LiveError["errorMessage (LiveData)"]
        
        SetSuccess["setSuccessMessage(msg)"] --> PostSuccess["_successMessage.postValue(msg)"]
        PostSuccess --> LiveSuccess["successMessage (LiveData)"]
    end
    
    subgraph UI ["Tầng UI (Activity / Fragment)"]
        LiveIsLoading -->|observe()| ToggleProgress["Hiển thị / Ẩn ProgressBar"]
        LiveError -->|observe()| ShowToastError["Hiển thị Toast / Dialog Lỗi"]
        LiveSuccess -->|observe()| ShowToastSuccess["Hiển thị Toast Thành công"]
    end
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Phân biệt `setValue()` và `postValue()`:**
   * Trong Android Java, nếu gọi `setValue()` từ background thread của Firebase callback hoặc Network task, ứng dụng sẽ bị crash ngay lập tức. Vì vậy việc `BaseViewModel` sử dụng `postValue()` là giải pháp phòng ngừa lỗi đa luồng (Thread-safety).
2. **Hiện tượng SingleLiveEvent / Re-delivery:**
   * Khi người dùng xoay màn hình (configuration change), `LiveData` có thể phát lại (re-emit) giá trị `_errorMessage` hoặc `_successMessage` cũ, khiến thông báo Toast hiện lại một lần nữa. Với thông báo một lần (one-off event), có thể cân nhắc đặt lại giá trị về `null` sau khi UI đã tiêu thụ thông báo.
