# 📄 Giải Thích Mã Nguồn: FeaturedRoomAdapter.java

**Đường dẫn file code:** [`FeaturedRoomAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/FeaturedRoomAdapter.java)  
**Package:** `com.project.homefinder.feature.tenant.home.adapter`  
**Phân loại:** Feature Adapter (Adapter hiển thị danh sách phòng trọ nổi bật)  
**Kế thừa:** `BaseAdapter<Room, ItemRoomFeaturedBinding>`  
**Layout Item:** `res/layout/item_room_featured.xml`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Adapter quản lý danh sách các phòng trọ "Nổi bật" (Featured / VIP Rooms) cuộn ngang tại Trang chủ RentHub. Hiển thị thẻ card lớn với ảnh đại diện độ nét cao, nhãn giá nổi bật (ví dụ: `3.5 tr/tháng`), khoảng cách tới trường HUBT, diện tích, nhãn khuyến mãi ("Giá tốt", "Gần trường"), và nút trái tim yêu thích có khả năng bấm lưu trực tiếp.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Sinh viên HUBT tìm kiếm các phòng trọ chất lượng cao nhất, uy tín nhất gần trường.
  * **Where (Nhận/Gọi dữ liệu):** Nhận danh sách `List<Room>` từ `HomeViewModel._featuredRooms`; nạp ảnh qua Glide và chuyển tiếp sự kiện thả tim về `HomeFragment`.
  * **Why (Tại sao cần):** Tăng tỷ lệ tiếp cận các phòng trọ đẹp, tạo điểm nhấn thẩm mỹ cho Trang chủ với thẻ card hiện đại chuẩn Material You.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`public interface OnFavoriteClickListener`**:
  * Callback giao tiếp riêng biệt khi người dùng bấm vào icon trái tim trên thẻ phòng:
    * `void onFavoriteClick(Room room, int position)`: Chuyển dữ liệu phòng và vị trí được thả tim.
* **`private OnFavoriteClickListener onFavoriteClickListener`**:
  * Lưu trữ tham chiếu callback do `HomeFragment` đăng ký.
* **`ItemRoomFeaturedBinding binding` (trong `bindData`)**:
  * Quản lý các view trong thẻ card:
    * `binding.tvRoomTitle`: Tiêu đề bài đăng phòng trọ.
    * `binding.tvRoomPriceBadge`: Huy hiệu giá nổi bật góc trên ảnh.
    * `binding.tvRoomArea`: Diện tích phòng (ví dụ: `25 m²`).
    * `binding.tvDistanceInfo`: Khoảng cách tới trung tâm/trường học/địa điểm (ví dụ: `Cách trung tâm 500m`).
    * `binding.tvHighlightTag`: Nhãn tag nổi bật (ví dụ: `"Giá tốt"`, `"Mới sửa"`).
    * `binding.ivRoomThumb`: ImageView ảnh thumbnail phòng trọ.
    * `binding.ivFavoriteHeart`: ImageView icon trái tim.
    * `binding.btnFavorite`: Nút bọc để mở rộng diện tích bấm cho icon trái tim.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Phương thức đổ dữ liệu `bindData(...)`
```java
@Override
protected void bindData(@NonNull ItemRoomFeaturedBinding binding, Room item, int position) {
    binding.tvRoomTitle.setText(item.getTitle());
    binding.tvRoomPriceBadge.setText(item.getFormattedPrice());
    binding.tvRoomArea.setText(item.getFormattedArea());
    binding.tvDistanceInfo.setText(item.getDistanceInfo());
    binding.tvHighlightTag.setText(item.getHighlightTag() != null ? item.getHighlightTag() : "Giá tốt");

    // Load Thumbnail (Glide or Vector Placeholder)
    if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
        Glide.with(binding.getRoot().getContext())
                .load(item.getImageUrl())
                .placeholder(R.drawable.placeholder_room)
                .error(R.drawable.placeholder_room)
                .centerCrop()
                .into(binding.ivRoomThumb);
    } else {
        binding.ivRoomThumb.setImageResource(R.drawable.placeholder_room);
    }

    // Favorite Heart State
    if (item.isFavorite()) {
        binding.ivFavoriteHeart.setImageResource(R.drawable.ic_heart_filled);
        binding.ivFavoriteHeart.setColorFilter(ContextCompat.getColor(binding.getRoot().getContext(), R.color.favorite_red));
    } else {
        binding.ivFavoriteHeart.setImageResource(R.drawable.ic_heart_outline);
        binding.ivFavoriteHeart.setColorFilter(ContextCompat.getColor(binding.getRoot().getContext(), R.color.text_hint));
    }

    binding.btnFavorite.setOnClickListener(v -> {
        item.setFavorite(!item.isFavorite());
        notifyItemChanged(position);
        if (onFavoriteClickListener != null) {
            onFavoriteClickListener.onFavoriteClick(item, position);
        }
    });
}
```
* **Đổ dữ liệu cơ bản:** Định dạng giá (`getFormattedPrice`), diện tích (`getFormattedArea`) và khoảng cách từ đối tượng `Room`.
* **Tải ảnh phòng bằng Glide:** Áp dụng `.centerCrop()` để cắt ảnh chuẩn theo tỷ lệ khung hình mà không bị méo mó ảnh.
* **Xử lý trạng thái Yêu thích (Favorite):**
  * Nếu `item.isFavorite() == true`: Đổi icon sang tim đặc đỏ (`ic_heart_filled` + màu `favorite_red`).
  * Nếu `false`: Đổi icon sang viền xám (`ic_heart_outline` + màu `text_hint`).
* **Sự kiện bấm tim (`btnFavorite`):**
  * Đảo ngược cờ: `item.setFavorite(!item.isFavorite())`.
  * Cập nhật ngay lập tức giao diện item đó: `notifyItemChanged(position)`.
  * Bắn callback `onFavoriteClick` để `HomeFragment` hiển thị thông báo Toast hoặc lưu vào danh sách yêu thích cá nhân.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    VM["HomeViewModel._featuredRooms"] --> SetData["FeaturedRoomAdapter.setData(rooms)"]
    SetData --> Bind["bindData(binding, room, position)"]
    
    Bind --> LoadImg["Glide nạp ảnh phòng + Bo góc & Cắt ảnh centerCrop"]
    Bind --> CheckFav{"room.isFavorite()?"}
    CheckFav -->|true| RedHeart["Icon trái tim đặc màu đỏ"]
    CheckFav -->|false| GrayHeart["Icon trái tim viền xám"]
    
    Bind --> ClickFav["Người dùng bấm vào nút Trái tim"]
    ClickFav --> ToggleFav["Đảo trạng thái: room.setFavorite(!isFavorite)"]
    ToggleFav --> RefreshItem["notifyItemChanged(position) -> Đổi màu tim"]
    ToggleFav --> TriggerCB["onFavoriteClickListener.onFavoriteClick(room, position)"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Tránh xung đột click giữa nút Tim và toàn bộ thẻ Phòng:**
   * Vì `btnFavorite` nằm bên trong `holder.itemView`, việc đặt `setOnClickListener` riêng cho `btnFavorite` sẽ bắt trúng sự kiện bấm tim mà không kích hoạt sự kiện mở màn hình chi tiết phòng của `BaseAdapter.onItemClickListener`.
