# 📄 GalleryPagerAdapter.java

**Đường dẫn file code:** [`feature/tenant/detail/GalleryPagerAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/GalleryPagerAdapter.java)  
**Package:** `com.project.homefinder.feature.tenant.detail`  
**Phân loại:** Adapter ViewPager2 (SCR_10)  
**Layout XML tương ứng:** `res/layout/item_gallery_image.xml`  
**Kế thừa:** `RecyclerView.Adapter<GalleryPagerAdapter.GalleryViewHolder>`  

---

🎯 **Mục đích tổng quát:**  
Adapter cung cấp các trang hiển thị ảnh khổ lớn toàn màn hình cho thành phần ViewPager2 trong `ImageGalleryFragment` (SCR_10). Đảm bảo hiển thị ảnh chuẩn tỉ lệ (`fitCenter()`) trên nền đen, tự động giải phóng tài nguyên ảnh khi cuộn qua và tải ảnh mượt mà bằng thư viện Glide.

---

## 📌 1. Tổng quan & Vị trí trong Kiến trúc

* **Vị trí trong dự án:** Package `com.project.homefinder.feature.tenant.detail`.
* **Màn hình:** Phục vụ cho `SCR_10: Fullscreen Image Gallery`.
* **Kế thừa:** `RecyclerView.Adapter` kế thừa cơ chế tái sử dụng View (ViewHolder Pattern) giúp tránh rò rỉ bộ nhớ đồ họa khi người dùng vuốt qua lại nhiều ảnh độ phân giải cao.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* `private final List<String> images = new ArrayList<>();`:
  * **Kiểu dữ liệu:** `List<String>`.
  * **Ý nghĩa:** Danh sách URL ảnh chất lượng cao cần render lên từng trang toàn màn hình.
* `ItemGalleryImageBinding binding`:
  * **Kiểu dữ liệu:** `ItemGalleryImageBinding` (ViewBinding sinh ra từ `item_gallery_image.xml`).
  * **Ý nghĩa:** Tham chiếu trực tiếp đến `ImageView` (`ivGalleryImage`) mà không cần `findViewById`.

---

## ⚙️ 3. Các Phương Thức & Logic Cốt Lõi (Methods & Logic Flow)

### 3.1. Phương thức `setImages(List<String> newImages)`
```java
public void setImages(List<String> newImages) {
    images.clear();
    if (newImages != null) {
        images.addAll(newImages);
    }
    notifyDataSetChanged();
}
```
* **Nhiệm vụ:** Cập nhật danh sách ảnh mới cho Adapter, có kiểm tra `null-safety` trước khi thêm vào `images`.

---

### 3.2. Phương thức `onCreateViewHolder`
```java
@NonNull
@Override
public GalleryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    ItemGalleryImageBinding binding = ItemGalleryImageBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false
    );
    return new GalleryViewHolder(binding);
}
```
* **Nhiệm vụ:** Tạo đối tượng `GalleryViewHolder` từ layout `item_gallery_image.xml`.

---

### 3.3. Lớp ViewHolder và phương thức `bind(String url)`
```java
public void bind(String url) {
    Glide.with(binding.getRoot().getContext())
            .load(url)
            .placeholder(R.drawable.placeholder_room)
            .error(R.drawable.placeholder_room)
            .fitCenter()
            .into(binding.ivGalleryImage);
}
```
* **Logic kỹ thuật:**
  * `.load(url)`: Tải ảnh từ URL mạng hoặc CDN.
  * `.fitCenter()`: Căn giữa ảnh và co giãn để toàn bộ bức ảnh nằm trọn trong màn hình mà không bị xén bớt mép ảnh. Khác với màn hình chi tiết (dùng `centerCrop` để lấp đầy khung tỷ lệ), màn hình phóng to cần `fitCenter` để người thuê có thể ngắm trọn vẹn toàn bộ căn phòng.
  * `.placeholder()` và `.error()`: Hiển thị hình ảnh thay thế trong lúc chờ hoặc khi gặp sự cố đường truyền mạng.

---

## 🔗 4. Mối Liên Kết & Luồng Dữ Liệu (Interaction Flow)

```
[ImageGalleryFragment] 
         ↓ truyền ArrayList<String> images
[GalleryPagerAdapter.setImages()] 
         ↓ nạp dữ liệu vào RecyclerView nội tại của ViewPager2
[bind(url)] 
         ↓ Glide tải và giải nén ảnh bitmap
[Hiển thị ảnh toàn màn hình với nền tối]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Tối Ưu (Edge Cases & Notes)

* **Giải phóng bộ nhớ ảnh:** Khi Activity bị đóng (`finish()`), Glide tự động hủy các request đang tải dở và giải phóng bitmap liên kết với Context của Activity, tránh hoàn toàn nguy cơ rò rỉ bộ nhớ (Memory Leak).