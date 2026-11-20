# 📄 Giải Thích Mã Nguồn: Resource.java

**Đường dẫn file code:** [`Resource.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/util/Resource.java)  
**Package:** `com.project.homefinder.core.util`  
**Phân loại:** Utility / State Wrapper (Lớp đóng gói trạng thái dữ liệu MVVM)  
**Khai báo class:** `public class Resource<T>`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Là một lớp bao bọc (wrapper class) theo chuẩn thiết kế kiến trúc Android của Google. Đóng gói cả dữ liệu phản hồi (`data`), trạng thái xử lý (`status`), và thông điệp lỗi (`message`) vào cùng một đối tượng `LiveData<Resource<T>>`.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Được sử dụng rộng rãi bởi `LoginViewModel`, `RegisterViewModel`, `ForgotPasswordViewModel`, và các màn hình lắng nghe kết quả phản hồi.
  * **Where (Nhận/Gọi dữ liệu):** ViewModel khởi tạo các đối tượng `Resource.loading()`, `Resource.success(data)`, hoặc `Resource.error(msg)` và gửi ra ngoài cho UI `observe`.
  * **Why (Tại sao cần):** Thay vì phải tạo 3 biến `LiveData` riêng lẻ cho từng tác vụ (`isLoading`, `errorMessage`, `dataResult`), sử dụng `Resource<T>` giúp tầng UI xử lý tập trung mọi trạng thái chỉ trong một khối lệnh `switch/case` duy nhất.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Enum (Properties & Fields)

### 2.1. Enum `Status`
```java
public enum Status {
    SUCCESS,
    ERROR,
    LOADING
}
```
* **`LOADING`**: Đang trong quá trình gửi yêu cầu lên máy chủ / Firestore.
* **`SUCCESS`**: Yêu cầu đã thực hiện thành công và có dữ liệu hợp lệ.
* **`ERROR`**: Quá trình thất bại (lỗi mạng, sai mật khẩu, tài khoản không hợp lệ).

---

### 2.2. Các trường thuộc tính bất biến (Immutable Fields)
* **`public final Status status`**:
  * Trạng thái hiện tại của tác vụ.
* **`public final T data`**:
  * Dữ liệu kết quả kiểu generic `T` (ví dụ: `User`, `List<Room>`, hoặc `Boolean`). Sẽ có giá trị khi `status == Status.SUCCESS`, và bằng `null` khi đang tải hoặc lỗi.
* **`public final String message`**:
  * Thông điệp giải thích nguyên nhân lỗi khi `status == Status.ERROR`.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Constructor đóng kín `private Resource(...)`
```java
private Resource(Status status, T data, String message) {
    this.status = status;
    this.data = data;
    this.message = message;
}
```
* Ngăn chặn việc khởi tạo tùy tiện từ bên ngoài với các trạng thái không hợp lệ (ví dụ: vừa có lỗi vừa có data). Bắt buộc phải thông qua các Static Factory Methods chuẩn dưới đây.

---

### 3.2. Ba phương thức khởi tạo tĩnh (Static Factory Methods)
* **`public static <T> Resource<T> loading()`**:
  * Trả về `new Resource<>(Status.LOADING, null, null)`. Báo hiệu UI bật thanh quay loading.
* **`public static <T> Resource<T> success(T data)`**:
  * Trả về `new Resource<>(Status.SUCCESS, data, null)`. Chuyển dữ liệu thành công cho UI hiển thị.
* **`public static <T> Resource<T> error(String msg)`**:
  * Trả về `new Resource<>(Status.ERROR, null, msg)`. Chuyển thông điệp lỗi cho UI hiển thị cảnh báo.

---

## 🔗 4. Sơ Đồ Tiêu Thụ Dữ Liệu Tại Tầng UI (Flowchart)

```mermaid
flowchart TD
    VM["ViewModel: _loginResult.postValue(Resource.loading())"] --> UI["UI Observer: Resource<User>"]
    
    UI --> CheckStatus{"resource.status"}
    CheckStatus -->|LOADING| ShowLoading["showLoading(true)"]
    CheckStatus -->|SUCCESS| HandleSuccess["showLoading(false)<br/>Lấy user = resource.data<br/>Điều hướng vào màn hình chính"]
    CheckStatus -->|ERROR| HandleError["showLoading(false)<br/>Hiển thị lỗi: resource.message"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Kiểm tra null của `data` khi `SUCCESS`:**
   * Dù `status == SUCCESS`, trong một số trường hợp kết quả trả về từ server có thể là danh sách rỗng hoặc đối tượng rỗng. Tầng UI luôn nên kiểm tra `if (resource.data != null)` trước khi truy cập các thuộc tính bên trong để bảo đảm an toàn.
