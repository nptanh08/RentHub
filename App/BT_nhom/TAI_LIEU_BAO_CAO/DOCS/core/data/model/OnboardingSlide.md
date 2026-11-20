# 📄 Giải Thích Mã Nguồn: OnboardingSlide.java

**Đường dẫn file code:** [`OnboardingSlide.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/OnboardingSlide.java)  
**Package:** `com.project.homefinder.core.data.model`  
**Phân loại:** Data Model (Thực thể Dữ liệu Slide Giới thiệu)  
**Kế thừa/Cài đặt:** `Serializable`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Định nghĩa cấu trúc dữ liệu cho mỗi trang slide giới thiệu trong màn hình Onboarding (`OnboardingFragment`), hiển thị qua `ViewPager2` kết hợp `OnboardingAdapter`.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Sinh viên lần đầu tải và mở ứng dụng RentHub.
  * **Where (Nhận/Gọi dữ liệu):** Khởi tạo danh sách 3 slide tại `OnboardingFragment.setupSlideData()` và truyền vào `OnboardingAdapter`.
  * **Why (Tại sao cần):** Trình bày trực quan các thế mạnh của ứng dụng: Tìm trọ gần HUBT, Giá cả minh bạch, Đặt lịch xem phòng an toàn.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`private String imageUrl`**:
  * **Kiểu dữ liệu:** `String`.
  * **Ý nghĩa:** Đường link ảnh minh họa của slide (lưu trữ trên Unsplash/Cloudinary) được nạp bằng thư viện Glide.
* **`private String badgeTopRight`**:
  * **Kiểu dữ liệu:** `String`.
  * **Ý nghĩa:** Nội dung huy hiệu (badge) nổi ở góc trên bên phải của hình ảnh (ví dụ: `"📍 Gần HUBT 500m"`, `"✨ Đã kiểm duyệt"`).
* **`private String badgeBottomLeft`**:
  * **Kiểu dữ liệu:** `String`.
  * **Ý nghĩa:** Nội dung huy hiệu nổi ở góc dưới bên trái của hình ảnh (ví dụ: `"💰 0đ phí môi giới"`, `"⭐ Đánh giá 4.9/5"`).
* **`private String title`**:
  * **Kiểu dữ liệu:** `String`.
  * **Ý nghĩa:** Tiêu đề lớn in đậm của slide (ví dụ: `"Tìm Trọ Gần HUBT Dễ Dàng"`, `"Thông Tin Minh Bạch 100%"`).
* **`private String description`**:
  * **Kiểu dữ liệu:** `String`.
  * **Ý nghĩa:** Đoạn văn bản mô tả chi tiết giải thích rõ hơn về lợi ích của tính năng.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

* **`public OnboardingSlide(String imageUrl, String badgeTopRight, String badgeBottomLeft, String title, String description)`:**
  * Khởi tạo một trang slide hoàn chỉnh với đầy đủ ảnh, huy hiệu và văn bản.
* **Các phương thức `getImageUrl()`, `getBadgeTopRight()`, `getBadgeBottomLeft()`, `getTitle()`, `getDescription()`:**
  * Cung cấp dữ liệu để `OnboardingAdapter.bindData(...)` gán giá trị tương ứng lên layout `item_onboarding_slide.xml`.

---

## 🔗 4. Sơ Đồ Cấu Trúc Thực Thể (Entity Diagram)

```mermaid
classDiagram
    class OnboardingSlide {
        -String imageUrl
        -String badgeTopRight
        -String badgeBottomLeft
        -String title
        -String description
        +OnboardingSlide(imageUrl, badgeTopRight, badgeBottomLeft, title, description)
        +getImageUrl() String
        +getBadgeTopRight() String
        +getBadgeBottomLeft() String
        +getTitle() String
        +getDescription() String
    }
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Fallback khi ảnh tải chậm hoặc lỗi mạng:**
   * Vì `imageUrl` là link online, `OnboardingAdapter` khi dùng Glide cần cấu hình `.placeholder(R.drawable.placeholder_image)` và `.error(R.drawable.error_image)` để tránh hiển thị khoảng trống màu xám nếu thiết bị chưa có kết nối mạng.
