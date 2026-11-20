# 📄 Giải Thích Mã Nguồn: CloudinaryHelper.java

**Đường dẫn file code:** [`CloudinaryHelper.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/util/CloudinaryHelper.java)  
**Package:** `com.project.homefinder.core.util`  
**Phân loại:** Utility / Cloud Media Management (Tiện ích tải và tối ưu hình ảnh đám mây)  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Cung cấp giải pháp lưu trữ hình ảnh đám mây miễn phí cho ứng dụng RentHub thông qua Cloudinary SDK với cơ chế tải lên không cần ký số (Unsigned Upload).
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Chủ trọ khi đăng tin phòng mới hoặc cập nhật ảnh phòng trọ; sinh viên khi đổi ảnh đại diện cá nhân.
  * **Where (Nhận/Gọi dữ liệu):** Nhận `Uri` của ảnh được chọn từ bộ sưu tập (Gallery) hoặc Camera; tải trực tiếp lên Cloudinary CDN và trả về đường dẫn HTTPS an toàn (`secure_url`).
  * **Why (Tại sao cần):** Tránh phụ thuộc vào Firebase Storage (vốn yêu cầu thẻ tín dụng hoặc giới hạn băng thông nghiêm ngặt), tự động nén và tối ưu kích thước ảnh giúp tải nhanh và tiết kiệm dung lượng 4G của sinh viên.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`public static final String CLOUD_NAME = "qkafpqwk"`**:
  * **Kiểu dữ liệu:** `String`.
  * **Ý nghĩa:** Định danh không gian đám mây (Cloud Name) chính thức của dự án RentHub trên hệ thống Cloudinary.
* **`public static final String UPLOAD_PRESET = "renthub_preset"`**:
  * **Kiểu dữ liệu:** `String`.
  * **Ý nghĩa:** Tên cấu hình tải lên không cần secret key (`Unsigned Upload Preset`). Preset này đã được thiết lập sẵn trên trang quản trị Cloudinary để tự động nén định dạng WebP và chuẩn hóa kích thước ảnh.
* **`public interface UploadListener`**:
  * Callback thông báo kết quả:
    * `void onSuccess(String imageUrl)`: Trả về link ảnh HTTPS hoàn chỉnh.
    * `void onError(String errorMessage)`: Trả về thông báo lỗi chi tiết khi quá trình upload gặp sự cố.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Phương thức khởi tạo `init(Context context)`
```java
public static void init(Context context) {
    try {
        Map<String, Object> config = new HashMap<>();
        config.put("cloud_name", CLOUD_NAME);
        config.put("secure", true);
        MediaManager.init(context, config);
    } catch (IllegalStateException ignored) {
        // Đã được khởi tạo trước đó
    }
}
```
* **Thời điểm gọi:** Được gọi một lần duy nhất tại `RentHubApplication.onCreate()`.
* **Cấu hình `secure = true`:** Bắt buộc mọi đường link ảnh sinh ra đều có tiền tố `https://` bảo mật.
* **Khối `try / catch (IllegalStateException ignored)`:** Ngăn ngừa ứng dụng bị crash nếu phương thức `init()` vô tình bị gọi lại nhiều hơn một lần trong cùng một tiến trình.

---

### 3.2. Phương thức tải ảnh `uploadImage(Uri imageUri, UploadListener listener)`
```java
public static void uploadImage(Uri imageUri, UploadListener listener) {
    MediaManager.get().upload(imageUri)
            .unsigned(UPLOAD_PRESET)
            .callback(new UploadCallback() {
                @Override
                public void onStart(String requestId) {}

                @Override
                public void onProgress(String requestId, long bytes, long totalBytes) {}

                @Override
                public void onSuccess(String requestId, Map resultData) {
                    String secureUrl = (String) resultData.get("secure_url");
                    if (listener != null) {
                        listener.onSuccess(secureUrl);
                    }
                }

                @Override
                public void onError(String requestId, ErrorInfo error) {
                    if (listener != null) {
                        listener.onError(error.getDescription());
                    }
                }

                @Override
                public void onReschedule(String requestId, ErrorInfo error) {
                    if (listener != null) {
                        listener.onError(error.getDescription());
                    }
                }
            })
            .dispatch();
}
```
* **`MediaManager.get().upload(imageUri).unsigned(UPLOAD_PRESET)`:** Tạo một tác vụ tải ảnh lên sử dụng preset không cần mã khóa bí mật, đảm bảo không làm lộ thông tin API Secret của lập trình viên trong mã nguồn Android.
* **`onSuccess(String requestId, Map resultData)`:** Lấy khóa `"secure_url"` từ bản đồ kết quả trả về của Cloudinary và gửi về cho `listener.onSuccess(secureUrl)`.
* **`.dispatch()`:** Đưa tác vụ vào hàng đợi chạy ngầm trong hệ thống background service của Cloudinary.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    SelectImage["Người dùng chọn ảnh từ thư viện (trả về Uri)"] --> CallUpload["CloudinaryHelper.uploadImage(imageUri, listener)"]
    CallUpload --> Dispatch["MediaManager đưa tác vụ vào hàng đợi ngầm"]
    Dispatch --> Uploading["Đang tải ảnh lên Cloudinary Server..."]
    
    Uploading -->|Thành công| ParseSecureUrl["Lấy link HTTPS: secure_url"]
    ParseSecureUrl --> SuccessCallback["listener.onSuccess(secureUrl)"]
    SuccessCallback --> SaveFirestore["Lưu link ảnh vào Firestore Room/User"]
    
    Uploading -->|Thất bại| ErrorCallback["listener.onError(errorDescription)"]
    ErrorCallback --> ShowError["Hiển thị thông báo tải ảnh thất bại"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Kiểm tra quyền truy cập bộ nhớ (`READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE`):**
   * Tham số truyền vào là `Uri`. Cần đảm bảo Activity/Fragment đã xin quyền truy cập ảnh trước khi chuyển `Uri` vào `uploadImage`, nếu không `MediaManager` sẽ gặp lỗi truy cập tệp cục bộ (`SecurityException`).
