# 📄 Giải Thích Mã Nguồn: RecommendedRoomAdapter.java

**Đường dẫn file code:** [`RecommendedRoomAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/RecommendedRoomAdapter.java)  
**Package:** `com.project.homefinder.feature.tenant.home.adapter`  
**Phân loại:** Feature Adapter (Adapter hiển thị danh sách phòng gợi ý)  
**Kế thừa:** `BaseAdapter<Room, ItemRoomRecommendationBinding>`  
**Layout Item:** `res/layout/item_room_recommendation.xml`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Adapter quản lý danh sách các phòng trọ "Gợi ý cho bạn" cuộn dọc tại Trang chủ RentHub và kết quả tìm kiếm. Hiển thị thẻ ngang chi tiết gồm ảnh thumbnail, huy hiệu Đã kiểm duyệt (Verified Badge), khoảng cách và phương tiện đi lại (Đi bộ / Đi xe máy), điểm đánh giá sao, số lượt nhận xét, diện tích và tối đa 3 chip tiện ích tiêu biểu (Điều hòa, Nóng lạnh, Wifi).
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Sinh viên HUBT duyệt danh sách phòng chi tiết để so sánh tiện nghi và quãng đường đi học.
  * **Where (Nhận/Gọi dữ liệu):** Nhận danh sách `List<Room>` từ `HomeViewModel._recommendedRooms` hoặc `SearchViewModel._searchResults`.
  * **Why (Tại sao cần):** Cung cấp góc nhìn thông tin cô đọng nhất giúp sinh viên quyết định xem chi tiết phòng hoặc đặt lịch xem phòng nhanh chóng.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`ItemRoomRecommendationBinding binding` (trong `bindData`)**:
  * Quản lý các View trong thẻ phòng gợi ý:
    * `binding.tvRecTitle`: Tiêu đề phòng trọ.
    * `binding.tvRecPrice`: Giá thuê dạng rút gọn (ví dụ: `2.8 tr`).
    * `binding.tvRecRating`: Điểm đánh giá (ví dụ: `★ 4.8`).
    * `binding.tvRecReviewCount`: Tổng số lượt sinh viên đã đánh giá (ví dụ: `(18 đánh giá)`).
    * `binding.tvRecDistance`: Khoảng cách tới trung tâm/trường học (ví dụ: `Cách trung tâm 500m`).
    * `binding.layoutVerifiedBadge`: Layout huy hiệu tích xanh "Đã kiểm duyệt".
    * `binding.ivCommuteIcon`: ImageView icon phương tiện đi lại (xe máy hoặc đi bộ).
    * `binding.tvChipArea`: Chip diện tích (ví dụ: `22 m²`).
    * `binding.tvChip1`, `binding.tvChip2`, `binding.tvChip3`: Ba chip hiển thị tên 3 tiện ích đầu tiên.
    * `binding.ivRecThumb`: ImageView ảnh thumbnail phòng trọ.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Phương thức đổ dữ liệu `bindData(...)`
```java
@Override
protected void bindData(@NonNull ItemRoomRecommendationBinding binding, Room item, int position) {
    binding.tvRecTitle.setText(item.getTitle());
    binding.tvRecPrice.setText(String.format("%.1f tr", item.getPrice() / 1_000_000.0));
    binding.tvRecRating.setText(String.format("★ %.1f", item.getRating()));
    binding.tvRecReviewCount.setText(String.format("(%d đánh giá)", item.getReviewCount()));
    binding.tvRecDistance.setText(item.getDistanceInfo());

    // Verified Badge
    binding.layoutVerifiedBadge.setVisibility(item.isVerified() ? View.VISIBLE : View.GONE);

    // Commute Icon (Walk or Bike)
    if ("bike".equalsIgnoreCase(item.getCommuteType())) {
        binding.ivCommuteIcon.setImageResource(R.drawable.ic_directions_bike);
    } else {
        binding.ivCommuteIcon.setImageResource(R.drawable.ic_directions_walk);
    }
    // ...
```
* **Định dạng dữ liệu số:** Rút gọn giá tiền triệu `item.getPrice() / 1_000_000.0` giúp giao diện không bị tràn chữ.
* **Huy hiệu kiểm duyệt (`isVerified`):** Nếu phòng đã được ban quản trị kiểm tra thực tế thì hiển thị tích xanh (`View.VISIBLE`), ngược lại ẩn đi (`View.GONE`).
* **Phương tiện di chuyển (`commuteType`):** Tự động chọn icon xe máy (`ic_directions_bike`) nếu phòng cách trường trên 1.5km hoặc người dùng chọn phương tiện xe máy; chọn icon người đi bộ (`ic_directions_walk`) nếu phòng sát cạnh trường dưới 1km.

---

### 3.2. Logic phân chia hiển thị các chip tiện ích (Amenities Chips)
```java
List<String> amenities = item.getAmenities();
if (amenities != null && amenities.size() >= 3) {
    binding.tvChip1.setVisibility(View.VISIBLE);
    binding.tvChip1.setText(amenities.get(0));
    binding.tvChip2.setVisibility(View.VISIBLE);
    binding.tvChip2.setText(amenities.get(1));
    binding.tvChip3.setVisibility(View.VISIBLE);
    binding.tvChip3.setText(amenities.get(2));
} else if (amenities != null && amenities.size() == 2) {
    binding.tvChip1.setVisibility(View.VISIBLE);
    binding.tvChip1.setText(amenities.get(0));
    binding.tvChip2.setVisibility(View.VISIBLE);
    binding.tvChip2.setText(amenities.get(1));
    binding.tvChip3.setVisibility(View.GONE);
} else if (amenities != null && amenities.size() == 1) {
    binding.tvChip1.setVisibility(View.VISIBLE);
    binding.tvChip1.setText(amenities.get(0));
    binding.tvChip2.setVisibility(View.GONE);
    binding.tvChip2.setVisibility(View.GONE);
} else {
    binding.tvChip1.setVisibility(View.GONE);
    binding.tvChip2.setVisibility(View.GONE);
    binding.tvChip3.setVisibility(View.GONE);
}
```
* Xử lý linh hoạt số lượng chip hiển thị theo dữ liệu thực tế của phòng, tránh việc chip trống làm mất cân đối layout item.

---

### 3.3. Tải ảnh thumbnail với Glide
* Nạp ảnh đại diện qua link online với `.centerCrop()` và ảnh placeholder dự phòng nếu mạng chập chờn.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    VM["HomeViewModel._recommendedRooms"] --> SetData["RecommendedRoomAdapter.setData(list)"]
    SetData --> Bind["bindData(binding, room, position)"]
    
    Bind --> CheckVerified{"room.isVerified()?"}
    CheckVerified -->|true| ShowBadge["layoutVerifiedBadge: VISIBLE"]
    CheckVerified -->|false| HideBadge["layoutVerifiedBadge: GONE"]
    
    Bind --> CheckCommute{"room.getCommuteType() == 'bike'?"}
    CheckCommute -->|Đúng| BikeIcon["ivCommuteIcon: ic_directions_bike"]
    CheckCommute -->|Sai| WalkIcon["ivCommuteIcon: ic_directions_walk"]
    
    Bind --> BindChips["Hiển thị tối đa 3 Chip tiện ích"]
    Bind --> GlideThumb["Glide nạp ảnh ivRecThumb"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Kiểm tra null của `amenities`:**
   * Danh sách `item.getAmenities()` có thể bị `null` nếu phòng mới tạo chưa kịp chọn tiện ích. Việc kiểm tra `amenities != null` trước khi truy cập phần tử ngăn chặn hoàn toàn lỗi `NullPointerException`.
