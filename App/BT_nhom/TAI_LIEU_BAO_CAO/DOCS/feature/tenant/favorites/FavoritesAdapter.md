# 📄 FavoritesAdapter.java

**Đường dẫn file code:** [`feature/tenant/favorites/FavoritesAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/favorites/FavoritesAdapter.java)  
**Package:** `com.project.homefinder.feature.tenant.favorites`  
**Phân loại:** Adapter Tenant (SCR_13)  
**Layout XML tương ứng:** `res/layout/item_favorite_room.xml`  
**Kế thừa:** `RecyclerView.Adapter<FavoritesAdapter.FavoriteViewHolder>`  

---

🎯 **Mục đích tổng quát:**  
Adapter quản lý việc hiển thị danh sách các phòng trọ yêu thích trong `RecyclerView` của `FavoritesFragment`. Adapter tích hợp thuật toán `DiffUtil` để cập nhật dữ liệu mượt mà, tối ưu hiệu năng tái sử dụng ViewHolder, xử lý tải ảnh bất đồng bộ qua Glide và cung cấp giao diện riêng biệt cho phòng còn trống (`AVAILABLE`) so với phòng đã cho thuê (`RENTED`).

---

## 📌 1. Cấu Trúc ViewHolder & Giao Diện Item

* **Ảnh phòng:** Sử dụng thư viện Glide với hiệu ứng bo góc `RoundedCorners(24)` và căn giữa `CenterCrop()`.
* **Huy hiệu trạng thái phòng:**
  * Phòng còn trống: Badge xanh lá `🟢 Còn phòng` (`@color/status_available_bg`).
  * Phòng đã cho thuê: Badge xám `⚪ Đã cho thuê` (`@color/status_rented_bg`), đồng thời hiển thị thêm tag cảnh báo `Tạm hết phòng`.
* **Huy hiệu xác thực:** Hiển thị biểu tượng khi `room.isVerified() == true`.
* **Thông tin giá và cọc:** Định dạng tiền tệ phân tách hàng nghìn (`DecimalFormat("#,###")`) kèm thông tin tiền cọc.
* **Tiện ích tóm tắt:** Hiển thị tối đa 3 tiện ích nổi bật dạng chip pill bo tròn (`bg_pill_search_tag`).
* **Nút hành động linh hoạt:**
  * Nếu phòng còn trống: Nút "Gọi ngay" (`ic_phone`) + Nút "Chi tiết →" (xanh `@color/primary`).
  * Nếu phòng đã cho thuê: Nút "Phòng tương tự" + Nút "Xem lại →".

---

## ⚙️ 2. Interface Callback & Tương Tác

```java
public interface OnFavoriteActionListener {
    void onRoomClick(Room room);
    void onCallClick(Room room);
    void onFavoriteToggle(Room room, int position);
}
```

* `onRoomClick(Room room)`: Kích hoạt khi bấm vào thẻ hoặc nút "Chi tiết →".
* `onCallClick(Room room)`: Kích hoạt khi bấm nút "Gọi ngay" hoặc "Phòng tương tự".
* `onFavoriteToggle(Room room, int position)`: Kích hoạt khi bấm vào icon trái tim ở góc trên bên phải ảnh phòng.

---

## 🛡️ 3. Tối Ưu Hóa Với DiffUtil

Phương thức `updateData(List<Room> newRooms)` sử dụng `DiffUtil.calculateDiff` để tính toán chính xác phần tử nào bị xóa hoặc thay đổi trạng thái, giúp loại bỏ hiện tượng giật/chớp nháy giao diện khi người dùng bỏ lưu một phòng trọ.
