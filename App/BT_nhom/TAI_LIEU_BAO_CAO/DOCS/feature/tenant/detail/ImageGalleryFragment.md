# 📄 ImageGalleryFragment.java

**Đường dẫn file code:** [`feature/tenant/detail/ImageGalleryFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/ImageGalleryFragment.java)  
**Package:** `com.project.homefinder.feature.tenant.detail`  
**Phân loại:** Feature Tenant (SCR_10)  
**Layout XML tương ứng:** `res/layout/fragment_image_gallery.xml`  
**Kế thừa & Annotation:** `BaseFragment<FragmentImageGalleryBinding>`, `@AndroidEntryPoint`  

---

🎯 **Mục đích tổng quát:**  
Màn hình Xem bộ sưu tập ảnh phòng trọ toàn màn hình (Fullscreen Image Gallery Fragment - SCR_10) trong kiến trúc Single Activity. Cho phép khách thuê duyệt qua toàn bộ ảnh thực tế của căn phòng trọ trên nền tối (Dark Theme), cuộn vuốt chuyển ảnh mượt mà bằng ViewPager2, tự động nhảy đúng vị trí ảnh người dùng vừa chạm ở màn hình chi tiết, và cập nhật chỉ số ảnh thời gian thực (`Ảnh X / Y`).

---

## 📌 1. Tổng quan & Vị trí trong Kiến trúc

* **Vị trí trong dự án:** Package `com.project.homefinder.feature.tenant.detail`, thuộc tầng Presentation (Khách thuê).
* **Màn hình:** `SCR_10: Fullscreen Photo Gallery` - Được điều hướng từ `RoomDetailFragment` (SCR_09) qua Action `action_room_detail_to_gallery`.
* **Kế thừa:** `BaseFragment<FragmentImageGalleryBinding>`, quản lý ViewBinding với nền đen điện ảnh (`#0A0A0A`) giúp ảnh phòng trọ hiển thị nổi bật và chân thực nhất.
* **Annotation:** `@AndroidEntryPoint` (Dagger Hilt).

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* `public static final String ARG_IMAGES = "ARG_IMAGES";`:
  * **Kiểu dữ liệu:** Hằng số `String`.
  * **Ý nghĩa:** Key đối số nhận danh sách các đường dẫn ảnh `ArrayList<String>`.
* `public static final String ARG_CURRENT_INDEX = "ARG_CURRENT_INDEX";`:
  * **Kiểu dữ liệu:** Hằng số `String`.
  * **Ý nghĩa:** Key đối số nhận vị trí index của bức ảnh mà khách thuê đã chạm vào ở màn hình chi tiết trước đó (để mở đúng ảnh đó đầu tiên).
* `private List<String> images = new ArrayList<>();`:
  * **Kiểu dữ liệu:** `List<String>`.
  * **Ý nghĩa:** Danh sách các URL ảnh được hiển thị trong Gallery.
* `private int currentIndex = 0;`:
  * **Kiểu dữ liệu:** `int`.
  * **Ý nghĩa:** Chỉ mục trang ảnh đang được hiển thị hiện tại.
* `private GalleryPagerAdapter adapter;`:
  * **Kiểu dữ liệu:** `GalleryPagerAdapter`.
  * **Ý nghĩa:** Adapter phụ trách cung cấp từng trang ảnh phóng to cho ViewPager2.

---

## ⚙️ 3. Các Phương Thức & Logic Cốt Lõi (Methods & Logic Flow)

### 3.1. Phương thức `inflateViewBinding`
```java
@Override
protected FragmentImageGalleryBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
    return FragmentImageGalleryBinding.inflate(inflater, container, false);
}
```
* **Nhiệm vụ:** Nạp layout XML `fragment_image_gallery.xml` thành ViewBinding và gắn vào giao diện.

---

### 3.2. Phương thức `initView()` - Nhận Arguments và khởi động Gallery
```java
@Override
protected void initView() {
    if (getArguments() != null) {
        ArrayList<String> extraList = getArguments().getStringArrayList(ARG_IMAGES);
        if (extraList != null && !extraList.isEmpty()) {
            images = extraList;
        }
        currentIndex = getArguments().getInt(ARG_CURRENT_INDEX, 0);
    }

    // Khởi tạo Adapter
    adapter = new GalleryPagerAdapter();
    adapter.setImages(images);
    binding.vpGallery.setAdapter(adapter);

    // Cuộn tới vị trí ảnh người dùng đã bấm
    if (currentIndex >= 0 && currentIndex < images.size()) {
        binding.vpGallery.setCurrentItem(currentIndex, false);
    }

    updateCounter(currentIndex, images.size());

    // Lắng nghe đổi trang
    binding.vpGallery.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
        @Override
        public void onPageSelected(int position) {
            super.onPageSelected(position);
            updateCounter(position, images.size());
        }
    });
}
```
* **Nhận dữ liệu an toàn:**
  * Lấy danh sách ảnh qua `getStringArrayList(ARG_IMAGES)` và `currentIndex` qua `getInt(ARG_CURRENT_INDEX, 0)`.
* **Chuyển ngay tới ảnh được chọn:**
  * Lệnh `binding.vpGallery.setCurrentItem(currentIndex, false);` với tham số `smoothScroll = false` giúp màn hình lập tức hiển thị đúng bức ảnh mà khách thuê vừa bấm mà không bị hiệu ứng lướt ngang giật mắt từ trang đầu tiên.
* **Lắng nghe sự kiện đổi ảnh:**
  * Gọi `updateCounter(position, images.size())` trong callback `onPageSelected` để cập nhật thanh thông tin phía trên.

---

### 3.3. Phương thức `updateCounter(int position, int total)`
```java
private void updateCounter(int position, int total) {
    binding.tvGalleryCounter.setText(String.format("Ảnh %d / %d", position + 1, Math.max(1, total)));
}
```
* **Nhiệm vụ:** Hiển thị số thứ tự ảnh theo format tự nhiên với người dùng (bắt đầu từ số `1` thay vì `0` của chỉ số mảng). Sử dụng `Math.max(1, total)` để phòng ngừa trường hợp chia mẫu hoặc hiển thị `0 / 0`.

---

### 3.4. Phương thức `initListener()`
```java
@Override
protected void initListener() {
    binding.btnGalleryBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
}
```
* **Nhiệm vụ:** Nút bấm mũi tên Back góc trên bên trái kích hoạt `navigateUp()`, đưa người dùng quay trở lại màn hình chi tiết phòng `RoomDetailFragment`.

---

## 🔗 4. Mối Liên Kết & Luồng Dữ Liệu (Interaction Flow)

```mermaid
sequenceDiagram
    autonumber
    participant Detail as RoomDetailFragment
    participant Gallery as ImageGalleryFragment
    participant Pager as ViewPager2
    participant Adapter as GalleryPagerAdapter

    Detail->>Gallery: NavController.navigate(action_room_detail_to_gallery, bundle)
    Gallery->>Adapter: setImages(images)
    Gallery->>Pager: setAdapter(adapter)
    Gallery->>Pager: setCurrentItem(position, false)
    Pager-->>Gallery: onPageSelected(position)
    Gallery->>Gallery: updateCounter(position, total) -> "Ảnh X / Y"
    Gallery-->>Detail: navigateUp() khi bấm nút Back
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Tối Ưu (Edge Cases & Notes)

1. **Hiển thị ảnh kích thước lớn:**
   * Sử dụng scaleType `fitCenter()` trong ảnh toàn màn hình để giữ nguyên tỉ lệ gốc của bức ảnh chụp (không bị crop mất góc nhà hay trần phòng).
2. **Nền đen tiết kiệm pin:**
   * Màu nền đen sâu `#0A0A0A` trên các màn hình OLED/AMOLED giúp các điểm ảnh đen tắt hoàn toàn, vừa tăng tương phản vừa tiết kiệm pin cho người dùng khi xem ảnh lâu.