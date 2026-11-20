# 🔍 TẦNG FEATURE: TÌM KIẾM & BỘ LỌC ĐA TIÊU CHÍ (SEARCH & FILTER MODULE)

Tài liệu này giải thích chi tiết mục đích, vai trò, cấu trúc và thuật toán lọc phòng trong gói `com.project.homefinder.feature.tenant.search`.

---

## 📌 Tổng quan Màn hình Tìm kiếm & Bộ lọc (SCR_07 & SCR_08)
Màn hình Tìm kiếm và Bộ lọc được thiết kế bám sát thiết kế Figma với 2 trạng thái trải nghiệm người dùng (UX States) thông minh:
1. **Trạng thái Gợi ý (Suggestions View):** Khi ô tìm kiếm trống, màn hình hiển thị:
   * Danh sách lịch sử **"Tìm kiếm gần đây"** (Vĩnh Tuy, Ngõ 296 Lĩnh Nam, Phòng có gác xép...) kèm nút xóa nhanh từng chip.
   * Danh mục thẻ **"Gần các trường đại học"** (HUBT < 500m, ĐH Bách Khoa, Kinh tế Quốc dân...).
   * Bảng xếp hạng xu hướng **"Từ khóa phổ biến TOP 24h"** có huy hiệu `HOT` và mũi tên xu hướng tìm kiếm.
   * Thẻ xanh cẩm nang **"Mẹo tìm nhanh cho bạn"**.
2. **Trạng thái Kết quả (Results View):** Khi người dùng gõ từ khóa hoặc áp dụng bộ lọc:
   * Ẩn phần gợi ý, hiển thị danh sách phòng kết quả bằng `RecyclerView` với `RecommendedRoomAdapter`.
   * Nếu không tìm thấy phòng phù hợp: Tự động hiển thị thẻ trạng thái trống (Empty State) kèm nút "Đặt lại bộ lọc".

---

## 📑 Danh mục các File Code trong `feature.tenant.search`

| STT | Tên File | Vai trò | Mục đích chi tiết |
|:---:|---|---|---|
| 1 | [`SearchFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchFragment.java) | Màn hình Tìm kiếm (SCR_07) | Tiếp nhận từ khóa, chuyển đổi giữa 2 trạng thái giao diện và mở Bộ lọc |
| 2 | [`SearchViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchViewModel.java) | Logic Lọc & Tìm kiếm | Quản lý đối tượng `FilterCriteria`, gọi Repository lọc đa tiêu chí |
| 3 | [`FilterBottomSheetDialogFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/FilterBottomSheetDialogFragment.java) | Modal Bộ lọc (SCR_08) | BottomSheet hiển thị RangeSlider giá, chọn quận/huyện, loại phòng, tiện ích |

---

## 🔍 Chi tiết từng Thành phần

### 1. [`FilterBottomSheetDialogFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/FilterBottomSheetDialogFragment.java)
```java
public class FilterBottomSheetDialogFragment extends BottomSheetDialogFragment
```
* **Các thành phần giao diện bộ lọc M3:**
  * **Khoảng giá (Dual Range Slider):** Sử dụng `com.google.android.material.slider.RangeSlider` kéo dải giá từ **500.000 đ** đến **15.000.000 đ+**, bước nhảy 200.000 đ.
  * **4 Nút Preset Giá nhanh:** `< 2 triệu`, `2 - 4.5 triệu`, `4.5 - 7 triệu`, `> 7 triệu`. Khi bấm, thanh Slider tự động co giãn về đúng dải giá.
  * **Chọn Khu vực (Quận / Huyện):** Hỗ trợ chọn các quận trọng điểm xung quanh HUBT: Hai Bà Trưng, Hoàng Mai, Đống Đa, Cầu Giấy, Thanh Xuân, Nam Từ Liêm.
  * **Chọn Loại phòng:** 4 nhóm tương ứng trang chủ (Phòng khép kín, Chung cư mini, Căn hộ, Ở ghép).
  * **Chọn Tiện ích bắt buộc:** Lưới các thẻ tiện ích có thể tích chọn nhiều (Điều hòa, Bình nóng lạnh, Gác lửng, Giờ giấc tự do, Chỗ để xe, Ban công, Máy giặt, Thang máy).
  * **Nút Đặt lại (Reset):** Khôi phục tất cả tiêu chí về trạng thái mặc định ban đầu.
  * **Nút Áp dụng:** Đóng BottomSheet và truyền đối tượng `FilterCriteria` sang cho `SearchViewModel` xử lý.

---

### 2. [`SearchViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchViewModel.java)
* **Đối tượng `FilterCriteria`:**
  * Lưu trữ trạng thái tổng hợp: `keyword`, `minPrice`, `maxPrice`, `district`, `category`, `requiredAmenities`.
* **Thuật toán Lọc đa tiêu chí (`searchAndFilter`):**
  * Kết hợp lọc chuỗi không dấu (Case-insensitive & Diacritics tolerant).
  * Kiểm tra điều kiện giá: `room.price >= minPrice && room.price <= maxPrice`.
  * Kiểm tra vị trí: Địa chỉ phòng phải chứa tên Quận được chọn.
  * Kiểm tra tiện ích: Danh sách tiện ích của phòng phải chứa tất cả các tiện ích mà người dùng yêu cầu (`room.getAmenities().containsAll(requiredList)`).

---

### 3. [`SearchFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchFragment.java)
* **Tìm kiếm tức thì (Instant Search):** Tích hợp `TextWatcher` trên ô nhập liệu, tự động tìm kiếm ngay khi người dùng gõ phím.
* **Nút Xóa nhanh (Clear button):** Tự động hiện biểu tượng `x` khi có chữ, bấm vào sẽ xóa trắng ô nhập và quay về màn hình Gợi ý ban đầu.
* **Tương tác Chip gợi ý:** Bấm vào bất kỳ thẻ trường đại học nào (vd: "HUBT < 500m") sẽ tự động điền "Vĩnh Tuy" vào ô tìm kiếm và kích hoạt bộ lọc.
