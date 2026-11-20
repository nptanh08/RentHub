# 📄 Giải Thích Mã Nguồn: OnboardingAdapter.java

**Đường dẫn file code:** [`OnboardingAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/onboarding/OnboardingAdapter.java)  
**Package:** `com.project.homefinder.feature.auth.onboarding`  
**Phân loại:** Feature Adapter (Adapter hiển thị Slide hướng dẫn)  
**Kế thừa:** `RecyclerView.Adapter<OnboardingAdapter.SlideViewHolder>`  
**Layout Item:** `res/layout/item_onboarding_slide.xml`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Adapter liên kết danh sách các đối tượng dữ liệu `OnboardingSlide` vào thành phần `ViewPager2` trong `OnboardingFragment`, cho phép người dùng vuốt ngang mượt mà qua 3 màn hình giới thiệu các tính năng độc quyền của ứng dụng RentHub.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Sinh viên khi vừa cài đặt ứng dụng lần đầu.
  * **Where (Nhận/Gọi dữ liệu):** Nhận danh sách 3 slide từ `OnboardingFragment.setupSlideData()`; nạp ảnh online qua thư viện Glide và điền thông tin lên `ItemOnboardingSlideBinding`.
  * **Why (Tại sao cần):** Tối ưu trải nghiệm thị giác của sinh viên với hiệu ứng trượt thẻ, các huy hiệu nổi (badge) và hình ảnh trực quan.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`private final Context context`**:
  * Lưu trữ ngữ cảnh (Context) của Fragment/Activity để thư viện Glide nạp ảnh và quản lý vòng đời tải ảnh theo màn hình.
* **`private final List<OnboardingSlide> slides`**:
  * Danh sách chứa 3 đối tượng `OnboardingSlide` (mỗi đối tượng gồm link ảnh, 2 huy hiệu nổi, tiêu đề và mô tả).
* **`private final ItemOnboardingSlideBinding binding` (trong `SlideViewHolder`)**:
  * Đối tượng ViewBinding của từng trang slide (`item_onboarding_slide.xml`), quản lý các view:
    * `binding.imgSlide`: ImageView hiển thị ảnh minh họa lớn.
    * `binding.tvBadgeTopRight`: TextView huy hiệu góc trên bên phải (ví dụ: `"📍 Gần HUBT 500m"`).
    * `binding.tvBadgeBottomLeft`: TextView huy hiệu góc dưới bên trái (ví dụ: `"💰 0đ phí môi giới"`).
    * `binding.tvSlideTitle`: TextView tiêu đề chính của slide.
    * `binding.tvSlideDescription`: TextView đoạn văn bản mô tả chi tiết.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Khởi tạo ViewHolder `onCreateViewHolder`
```java
@NonNull
@Override
public SlideViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    ItemOnboardingSlideBinding binding = ItemOnboardingSlideBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false
    );
    return new SlideViewHolder(binding);
}
```
* Nạp layout XML `item_onboarding_slide.xml` thành ViewBinding và bọc trong `SlideViewHolder`.

---

### 3.2. Phương thức đổ dữ liệu `bind(OnboardingSlide slide)`
```java
public void bind(OnboardingSlide slide) {
    binding.tvSlideTitle.setText(slide.getTitle());
    binding.tvSlideDescription.setText(slide.getDescription());
    binding.tvBadgeTopRight.setText(slide.getBadgeTopRight());
    binding.tvBadgeBottomLeft.setText(slide.getBadgeBottomLeft());

    Glide.with(context)
            .load(slide.getImageUrl())
            .placeholder(R.drawable.ic_renthub_logo)
            .error(R.drawable.ic_renthub_logo)
            .into(binding.imgSlide);
}
```
* **Gán văn bản:** Điền đồng thời tiêu đề, mô tả và 2 nhãn badge nổi trên ảnh.
* **Tải ảnh bất đồng bộ với Glide:**
  * `.load(slide.getImageUrl())`: Nạp ảnh từ URL trên Cloudinary/Unsplash.
  * `.placeholder(R.drawable.ic_renthub_logo)`: Hiển thị logo RentHub trong thời gian chờ tải ảnh qua mạng.
  * `.error(R.drawable.ic_renthub_logo)`: Hiển thị ảnh thay thế an toàn nếu mất kết nối mạng.
  * `.into(binding.imgSlide)`: Gắn ảnh vào ImageView.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    Frag["OnboardingFragment"] -->|Truyền danh sách 3 slide| Adapter["OnboardingAdapter(context, slides)"]
    Adapter --> ViewPager["Gắn vào binding.viewPagerOnboarding"]
    ViewPager --> BindSlide["onBindViewHolder -> holder.bind(slide)"]
    BindSlide --> SetText["Gán title, description, badges"]
    BindSlide --> GlideLoad["Glide tải ảnh slide.getImageUrl()"]
    GlideLoad --> Display["Hiển thị trọn vẹn slide lên màn hình"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Kiểm tra biên danh sách `slides`:**
   * Hàm `getItemCount()` kiểm tra an toàn `slides != null ? slides.size() : 0` để tránh văng ứng dụng nếu danh sách truyền vào bị `null`.
