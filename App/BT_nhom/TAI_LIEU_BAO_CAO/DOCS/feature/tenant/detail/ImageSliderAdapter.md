# 📄 ImageSliderAdapter.java

**Đường dẫn file code:** [`feature/tenant/detail/ImageSliderAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/ImageSliderAdapter.java)  
**Package:** `com.project.homefinder.feature.tenant.detail`  
**Phân loại:** Adapter ViewPager2 (SCR_09)  
**Layout XML tương ứng:** `res/layout/item_image_slider.xml`  
**Kế thừa:** `RecyclerView.Adapter<ImageSliderAdapter.SliderViewHolder>`  

---

🎯 **Mục đích tổng quát:**  
Adapter cung cấp dữ liệu ảnh cho thành phần `ViewPager2` (Hero Image Slider) ở đầu màn hình Chi tiết phòng trọ (`RoomDetailFragment` - SCR_09). Hỗ trợ nạp ảnh bất đồng bộ từ Cloudinary/URL bằng Glide, tự động resize `centerCrop()` tối ưu hiển thị trên mọi kích thước màn hình điện thoại, và phát sự kiện click mở bộ sưu tập ảnh toàn màn hình (`ImageGalleryFragment` - SCR_10).

---

## 📌 1. Tổng quan & Vị trí trong Kiến trúc

* **Vị trí:** Package `com.project.homefinder.feature.tenant.detail`.
* **Màn hình:** Đi kèm màn hình `SCR_09: Room Listing Detail`.
* **Kế thừa:** `RecyclerView.Adapter` - Đây là chuẩn cấu trúc mới của Jetpack `ViewPager2` trong Android (thay thế cho `PagerAdapter` cũ của `ViewPager1`), giúp tái sử dụng View hiệu quả theo mẫu ViewHolder và tiết kiệm bộ nhớ đồ họa.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* `private final List<String> images = new ArrayList<>();`:
  * **Kiểu dữ liệu:** `List<String>`.
  * **Ý nghĩa:** Danh sách lưu trữ các đường dẫn URL ảnh của căn phòng trọ hiện tại.
* `private OnImageClickListener onImageClickListener;`:
  * **Kiểu dữ liệu:** Interface callback do chính lớp định nghĩa.
  * **Ý nghĩa:** Lắng nghe sự kiện người dùng bấm vào một ảnh bất kỳ trong slider để kích hoạt hành vi mở trình xem ảnh toàn màn hình.
* `public interface OnImageClickListener`:
  * **Định nghĩa:** `void onImageClick(int position);`
  * **Ý nghĩa:** Truyền chỉ mục vị trí (`position`) của ảnh được click về cho `RoomDetailFragment`.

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
* **Nhiệm vụ:** Làm rỗng danh sách ảnh cũ (`images.clear()`), nạp danh sách ảnh mới an toàn (kiểm tra `newImages != null` phòng tránh lỗi null), và thông báo cho ViewPager2 vẽ lại dữ liệu thông qua `notifyDataSetChanged()`.

---

### 3.2. Phương thức `onCreateViewHolder`
```java
@NonNull
@Override
public SliderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    ItemImageSliderBinding binding = ItemImageSliderBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false
    );
    return new SliderViewHolder(binding);
}
```
* **Nhiệm vụ:** Nạp layout XML `item_image_slider.xml` thành ViewBinding và đóng gói vào `SliderViewHolder`. Sử dụng `attachToParent = false` để ViewPager2 tự động quản lý vòng đời và kích thước của từng trang.

---

### 3.3. Lớp ViewHolder và phương thức `bind(String url, int position)`
```java
public void bind(String url, int position) {
    Glide.with(binding.getRoot().getContext())
            .load(url)
            .placeholder(R.drawable.placeholder_room)
            .error(R.drawable.placeholder_room)
            .centerCrop()
            .into(binding.ivSliderImage);

    itemView.setOnClickListener(v -> {
        if (onImageClickListener != null) {
            onImageClickListener.onImageClick(position);
        }
    });
}
```
* **Glide Image Loading:**
  * `.load(url)`: Tải ảnh từ URL mạng.
  * `.placeholder(R.drawable.placeholder_room)`: Hiển thị ảnh giữ chỗ trong lúc tải.
  * `.error(R.drawable.placeholder_room)`: Tránh màn hình trống nếu mạng chập chờn.
  * `.centerCrop()`: Cắt ảnh cân đối ở trung tâm, lấp đầy khung tỉ lệ hiển thị của slider mà không làm méo hình.
* **Sự kiện Click:** Khi người dùng chạm vào ảnh, kiểm tra `onImageClickListener != null` và kích hoạt hàm callback trả về vị trí ảnh `position`.

---

## 🔗 4. Mối Liên Kết & Luồng Dữ Liệu (Interaction Flow)

```
[Room.getFullImageGallery()] 
          ↓ (List<String>)
[RoomDetailFragment.setupImageSlider()] 
          ↓ sliderAdapter.setImages(imageGalleryList)
[ImageSliderAdapter] 
          ↓ bind() từng ảnh qua Glide vào item_image_slider.xml
[ViewPager2 (vpImageSlider)] 
          ↓ User chạm vào ảnh số K
[onImageClickListener.onImageClick(K)] 
          ↓
[RoomDetailFragment.openFullscreenGallery(K)]
          ↓ NavController.navigate(action_room_detail_to_gallery, bundle)
[ImageGalleryFragment (SCR_10)]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Tối Ưu (Edge Cases & Notes)

* **Tối ưu bộ nhớ Cache của Glide:** Glide tự động lưu cache 2 cấp (Memory Cache & Disk Cache). Do đó khi người dùng lướt đi lướt lại các ảnh trong slider, ứng dụng không phải tải lại từ Internet.
* **Xử lý danh sách ảnh rỗng:** Trong `setImages`, nếu danh sách rỗng, `getItemCount()` trả về `0`, ViewPager2 sẽ không render item nào và không phát sinh ngoại lệ `IndexOutOfBoundsException`.