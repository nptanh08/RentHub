# 🛠️ TẦNG CORE: TIỆN ÍCH & TRẠNG THÁI (UTILITIES & HELPERS)

Tài liệu này giải thích chi tiết mục đích, vai trò và cách sử dụng các tiện ích dùng chung trong gói `com.project.homefinder.core.util`.

---

## 📑 Danh mục các File trong `core.util`

| STT | Tên File | Vai trò | Mục đích sử dụng |
|:---:|---|---|---|
| 1 | [`CloudinaryHelper.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/util/CloudinaryHelper.java) | Quản lý Đa phương tiện | Tải ảnh trực tiếp từ thiết bị lên Cloudinary CDN hoàn toàn miễn phí |
| 2 | [`Resource.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/util/Resource.java) | Bao bọc Trạng thái Dữ liệu | Quản lý 3 trạng thái bất đồng bộ: `SUCCESS`, `ERROR`, `LOADING` |

---

## 🔍 Chi tiết từng File Code

### 1. [`CloudinaryHelper.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/util/CloudinaryHelper.java)
```java
public class CloudinaryHelper
```
* **Bối cảnh giải pháp:**
  * Firebase Cloud Storage yêu cầu thẻ thanh toán quốc tế (Credit Card) và có hạn mức băng thông ngặt nghèo.
  * Dự án RentHub đã tích hợp giải pháp **Cloudinary Android SDK** với tài khoản miễn phí vĩnh viễn, cho phép tải ảnh phòng trọ chất lượng cao, tự động nén ảnh và phân phối qua mạng CDN toàn cầu siêu nhanh.
* **Cấu hình tích hợp:**
  ```java
  public static final String CLOUD_NAME = "qkafpqwk"; 
  public static final String UPLOAD_PRESET = "renthub_preset";
  ```
* **Các phương thức chính:**
  * `init(Context context)`: Được gọi 1 lần duy nhất trong `RentHubApplication.onCreate()` để khởi tạo `MediaManager`.
  * `uploadImage(Uri imageUri, UploadListener listener)`: Sử dụng cơ chế tải ảnh không cần ký danh (Unsigned Upload Preset), trả về link ảnh bảo mật `https://res.cloudinary.com/...` để lưu trực tiếp vào trường `imageUrl` hoặc mảng `images` trong Firestore.

---

### 2. [`Resource.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/util/Resource.java)
```java
public class Resource<T>
```
* **Mục đích:** Là một Wrapper Class chuẩn của Google Android Architecture Guide. Giúp lớp giao diện (`Fragment`) có thể lắng nghe `LiveData<Resource<T>>` và phản ứng chính xác với từng trạng thái của tác vụ mạng.
* **Enum Trạng thái `Status`:**
  * `Status.LOADING`: Dữ liệu đang được tải (UI bật ProgressBar).
  * `Status.SUCCESS`: Dữ liệu đã lấy về thành công (UI ẩn ProgressBar, hiển thị dữ liệu `data`).
  * `Status.ERROR`: Tác vụ thất bại (UI ẩn ProgressBar, hiển thị `message` thông báo lỗi).
* **Các hàm khởi tạo nhanh (Factory Methods):**
  * `Resource.loading()`: Tạo trạng thái đang tải.
  * `Resource.success(T data)`: Tạo trạng thái thành công chứa đối tượng `data`.
  * `Resource.error(String msg, @Nullable T data)`: Tạo trạng thái lỗi kèm thông điệp.
