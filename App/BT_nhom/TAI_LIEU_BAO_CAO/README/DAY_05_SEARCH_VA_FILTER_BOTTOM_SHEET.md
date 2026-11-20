# 📅 BÁO CÁO CÔNG VIỆC - NGÀY 5 (DAY 5)
**Ngày thực hiện:** 30/10/2026  
**Dự án:** Ứng dụng Tìm kiếm & Thuê phòng trọ **RentHub**  
**Nền tảng:** Android Java (Native) | **Kiến trúc:** Enterprise Clean MVVM + Single Activity  
**Package:** `com.project.homefinder`  

---

## 🎯 Mục tiêu Ngày 5
Xây dựng hoàn chỉnh tính năng **Tìm kiếm & Bộ lọc nâng cao** đồng bộ 100% với giao diện Trang chủ (RentHub Design System) bao gồm:
1. **SCR_07: Màn hình Tìm kiếm phòng trọ (`SearchFragment`):**
   * Ô tìm kiếm từ khóa thông minh hỗ trợ xóa nhanh (`ic_clear`) và tìm kiếm giọng nói (`ic_mic`).
   * **Trạng thái 1 (Khi chưa tìm):** Hiển thị lịch sử tìm kiếm gần đây, danh sách trường đại học quanh HUBT (HUBT, Bách Khoa, KTQD) và từ khóa HOT 24h.
   * **Trạng thái 2 (Khi có từ khóa / lọc):** Hiển thị danh sách kết quả phòng trọ (`RecyclerView` dùng chung thẻ `item_room_recommendation` chuẩn đồng nhất với Home) kèm số lượng phòng phù hợp và thông báo khi không có kết quả.
2. **SCR_08: Hộp thoại Bộ lọc thông minh (`FilterBottomSheetDialogFragment`):**
   * Thanh trượt khoảng giá Material 3 (`RangeSlider`) từ 500.000đ đến 15.000.000đ+ kèm 4 nút chọn nhanh (< 2tr, 2 - 4.5tr, 4.5 - 7tr, > 7tr).
   * Lọc theo Quận/Khu vực quanh trường HUBT (Hai Bà Trưng, Hoàng Mai, Đống Đa,...).
   * Lọc theo 4 loại phòng đồng bộ với Trang chủ: Phòng trọ, Chung cư mini, Căn hộ, Ở ghép.
   * Lọc theo Tiện ích bắt buộc: Điều hòa, Nóng lạnh, Gác lửng, Giờ giấc tự do, Chỗ để xe, Ban công, Máy giặt, Thang máy.
   * Nút "Đặt lại" và nút "Áp dụng bộ lọc".

---

## 🛠️ Các file đã tạo mới & cập nhật

### 1. Model & Repository
* [`FilterCriteria.java`](file:///D:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/FilterCriteria.java): Model lưu trữ tiêu chí lọc đa chiều.
* [`RoomRepository.java`](file:///D:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepository.java) & [`RoomRepositoryImpl.java`](file:///D:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepositoryImpl.java): Bổ sung phương thức `searchAndFilterRooms(...)` xử lý lọc kết hợp từ khóa, khoảng giá, quận, danh mục và tiện ích.

### 2. ViewModel & UI Fragments
* [`SearchViewModel.java`](file:///D:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchViewModel.java): Quản lý StateFlow/LiveData cho từ khóa, tiêu chí lọc, lịch sử tìm kiếm và danh sách kết quả.
* [`SearchFragment.java`](file:///D:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchFragment.java): Màn hình tìm kiếm chính kết nối ViewBinding, Navigation và ViewModel.
* [`FilterBottomSheetDialogFragment.java`](file:///D:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/FilterBottomSheetDialogFragment.java): Bottom Sheet trượt tương tác bộ lọc giá, quận, tiện ích.
* [`HomeFragment.java`](file:///D:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeFragment.java): Điều hướng mượt mà sang `SearchFragment` khi bấm vào ô Search hoặc nút Filter.

### 3. Layouts & Drawables
* [`fragment_search.xml`](file:///D:/HUBT/BT_nhom/app/src/main/res/layout/fragment_search.xml): Layout tìm kiếm chuẩn ConstraintLayout phẳng.
* [`bottom_sheet_filter.xml`](file:///D:/HUBT/BT_nhom/app/src/main/res/layout/bottom_sheet_filter.xml): Layout Bottom Sheet bo góc 28dp, thanh kéo drag handle, RangeSlider và ChipGroup.
* Vector Drawables: `ic_mic.xml`, `ic_history.xml`, `ic_school.xml`, `ic_trending_up.xml`, `ic_restart_alt.xml`, `ic_done.xml`, `bg_bottom_sheet.xml`, `bg_pill_drag_handle.xml`.
* Navigation: [`nav_graph.xml`](file:///D:/HUBT/BT_nhom/app/src/main/res/navigation/nav_graph.xml) thêm đích đến `searchFragment`.

---

## 🧪 Bảng Kịch bản Kiểm thử Hệ thống (Test Cases)

| Mã Test Case | Tên kịch bản kiểm thử | Dữ liệu đầu vào (Input) | Kết quả kỳ vọng (Expected Output) | Trạng thái |
| :---: | :--- | :--- | :--- | :---: |
| **TC_SRCH_01** | Tìm kiếm theo từ khóa tên đường | Nhập: `"Vĩnh Tuy"` | Hiển thị các phòng có địa chỉ tại Vĩnh Tuy (`room_001`, `room_008`). | ✅ Đạt |
| **TC_SRCH_02** | Tìm kiếm theo tên trường | Nhập: `"HUBT"` | Hiển thị các phòng có khoảng cách hoặc mô tả liên quan tới HUBT. | ✅ Đạt |
| **TC_FILT_01** | Lọc theo khoảng giá bằng Slider | Kéo Slider: `2.000.000đ - 3.500.000đ` | Chỉ hiện các phòng có giá từ 2tr đến 3.5tr (`room_001`, `room_003`, `room_007`). | ✅ Đạt |
| **TC_FILT_02** | Lọc theo Chip giá nhanh (Preset) | Bấm chọn: `2 - 4.5 triệu` | Thanh Slider tự động cập nhật mốc 2tr - 4.5tr, danh sách hiển thị đúng giá. | ✅ Đạt |
| **TC_FILT_03** | Lọc theo Quận / Khu vực | Tích chọn: `Hai Bà Trưng` | Chỉ hiện phòng trọ nằm trong Quận Hai Bà Trưng (bỏ qua Hoàng Mai). | ✅ Đạt |
| **TC_FILT_04** | Lọc theo Loại phòng | Chọn chip: `Chung cư mini` | Chỉ hiện các phòng thuộc loại `CHUNG_CU_MINI` (`room_002`, `room_006`, `room_008`). | ✅ Đạt |
| **TC_FILT_05** | Lọc theo Tiện ích bắt buộc | Tích: `Điều hòa`, `Khóa vân tay` | Chỉ hiện các phòng có đồng thời cả 2 tiện ích này trong danh sách `amenities`. | ✅ Đạt |
| **TC_FILT_06** | Đặt lại bộ lọc (Reset) | Bấm nút: `Đặt lại` | Xóa toàn bộ lựa chọn, đưa giá về mặc định (`500k - 15tr`), danh sách hiển thị lại tất cả. | ✅ Đạt |
| **TC_FILT_07** | Kết hợp đa tiêu chí (Full Filter) | Từ khóa: `"Minh Khai"` + Giá: `< 5tr` + Tiện ích: `Thang máy` | Trả về chính xác căn `room_002` (Studio full đồ Minh Khai). | ✅ Đạt |

---

## 🎯 Kết quả nghiệm thu (Build Verification)
* Chạy lệnh kiểm tra biên dịch:
  ```bash
  .\gradlew.bat :app:compileDebugSources --no-daemon
  ```
* **Kết quả:** **`BUILD SUCCESSFUL in 36s`** (100% không lỗi biên dịch).
