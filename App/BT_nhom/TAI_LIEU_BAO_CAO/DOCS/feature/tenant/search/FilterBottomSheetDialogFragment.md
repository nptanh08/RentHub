# 📄 Chi Tiết File Code: FilterBottomSheetDialogFragment.java (SCR_08)

**Đường dẫn file code:** [\`FilterBottomSheetDialogFragment.java\`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/FilterBottomSheetDialogFragment.java)  
**Package:** \`com.project.homefinder.feature.tenant.search\`  
**Phân loại:** \`Feature Tenant Filter (SCR_08)\`  
**Layout liên kết:** \`res/layout/bottom_sheet_filter.xml\`  
**Lớp kế thừa:** \`com.google.android.material.bottomsheet.BottomSheetDialogFragment\`  

---

### PHẦN 1: TỔNG QUAN & PHÂN TÍCH 5W1H (OVERVIEW)

* **What (Chức năng là gì):**  
  Là thành phần giao diện dạng bảng trượt từ đáy màn hình (Modal BottomSheet Dialog) cung cấp bộ lọc phòng trọ chuyên sâu đa tiêu chí: khoảng giá (RangeSlider), khu vực quận/huyện quanh HUBT, phân loại phòng (phòng trọ, chung cư mini, căn hộ, ở ghép) và danh sách tiện ích bắt buộc.
* **Where & Who (Ngữ cảnh):**  
  * **Who:** Do đối tượng Khách thuê (Sinh viên trường HUBT) sử dụng để tinh chỉnh kết quả tìm phòng phù hợp với ngân sách và nhu cầu cá nhân.
  * **Where:** Được mở lên từ \`SearchFragment\` (SCR_07) khi bấm vào biểu tượng Filter trên TopBar; nhận dữ liệu đầu vào là đối tượng \`FilterCriteria\` hiện tại và trả kết quả về cho \`SearchViewModel\` thông qua callback \`OnFilterAppliedListener\`.
  * **Gọi đến:** Gọi Material 3 Slider (\`RangeSlider\`), ChipGroup, và mô hình thực thể \`FilterCriteria\`.
* **Why (Mục đích):**  
  * **Nghiệp vụ:** Nhu cầu khách thuê trọ rất phân hóa (ví dụ: cần phòng khép kín dưới 3 triệu, có điều hòa và tự do giờ giấc). Bộ lọc giúp thu hẹp phạm vi tìm kiếm nhanh chóng.
  * **Hiệu năng & Trải nghiệm:** Sử dụng BottomSheet giúp người dùng thao tác lọc ngay trên màn hình tìm kiếm mà không cần chuyển trang hoặc tải lại toàn bộ Activity, mang lại trải nghiệm liền mạch theo chuẩn Material Design 3.

---

### PHẦN 2: BẢNG GIẢI THÍCH CHI TIẾT DÒNG CODE (LINE-BY-LINE)

| Dòng / Đoạn Code | Cú pháp & Logic kỹ thuật | Ý nghĩa nghiệp vụ (Tại sao viết như vậy?) |
| :--- | :--- | :--- |
| `Dòng 22 - 30` | Khai báo class kế thừa `BottomSheetDialogFragment`, định nghĩa interface callback `OnFilterAppliedListener` và các biến nội bộ `binding`, `criteria`, `listener`. | Áp dụng Callback Pattern để truyền dữ liệu bất đồng bộ giữa Dialog và Fragment cha mà không bị ràng buộc chặt (loose coupling). |
| `Dòng 32 - 38` | Factory method `newInstance(FilterCriteria currentCriteria)`. Đóng gói tiêu chí vào `Bundle` qua `args.putSerializable("criteria", ...)`. | Chuẩn hóa quy trình khởi tạo Fragment trong Android. Khi hệ thống tái tạo (recreate) Fragment lúc xoay màn hình, các tham số trong `Bundle` sẽ không bị mất. |
| `Dòng 48 - 63` | Phương thức `onCreateDialog`: Ép `BottomSheetBehavior.STATE_EXPANDED`, `setSkipCollapsed(true)` và đặt chiều cao BottomSheet bằng `85% displayHeight`. | Khắc phục hiện tượng BottomSheet bị co cụm (collapsed), đảm bảo mở rộng hiển thị đầy đủ RangeSlider, các Chip quận, phân loại phòng và tiện ích kèm nút Áp dụng cố định ở đáy. |
| `Dòng 66 - 69` | Phương thức `onCreateView` nạp ViewBinding: `BottomSheetFilterBinding.inflate(inflater, container, false)`. | Tránh sử dụng `findViewById` truyền thống, đảm bảo type-safety và null-safety khi truy cập các View trong XML. |
| `Dòng 51 - 64` | `onViewCreated`: Đọc `criteria` từ `getArguments()`. Nếu `null` thì tự `new FilterCriteria()`. Sau đó gọi `setupViewsWithInitialData()` và `setupListeners()`. | Đảm bảo tính toàn vẹn của dữ liệu: luôn có một đối tượng `criteria` hợp lệ để hiển thị lên giao diện, tránh lỗi `NullPointerException`. |
| `Dòng 68 - 76` | Xử lý biên độ giá: Ép giá trị `min` và `max` nằm trong ngưỡng an toàn `[500.000f, 15.000.000f]`, thiết lập vào `sliderPriceRange.setValues(min, max)` và cập nhật nhãn `updatePriceBadge`. | Ngăn ngừa lỗi crash của Material `RangeSlider` khi giá trị vượt ngoài dải `valueFrom` / `valueTo` hoặc `min > max`. |
| `Dòng 78 - 91` | Cấu trúc rẽ nhánh `if/else if` kiểm tra chuỗi `district` để kích hoạt `setChecked(true)` cho chip quận tương ứng (Hai Bà Trưng, Hoàng Mai, Đống Đa, Cầu Giấy, Thanh Xuân). | Tự động đồng bộ và hiển thị lại quận/huyện mà người dùng đã chọn trước đó khi mở lại bộ lọc. |
| `Dòng 94 - 105` | Cấu trúc rẽ nhánh `if/else if` đối chiếu hằng số loại phòng `Room.CAT_PHONG_TRO`, `Room.CAT_CHUNG_CU_MINI`, `Room.CAT_CAN_HO`, `Room.CAT_O_GHEP`. | Đồng bộ danh mục phòng đã chọn, mặc định chọn chip "Tất cả" nếu chưa có tiêu chí. |
| `Dòng 108 - 118` | Duyệt danh sách tiện ích `amenities` bằng phương thức `.contains()` để bật/tắt 8 chip tiện nghi (Điều hòa, Nóng lạnh, Gác lửng, Giờ giấc tự do, Chỗ để xe, Ban công, Máy giặt, Thang máy). | Cho phép chọn đồng thời nhiều tiện ích bắt buộc theo đúng thói quen tìm trọ của sinh viên. |
| `Dòng 123 - 128` | Lắng nghe sự kiện trượt: `binding.sliderPriceRange.addOnChangeListener((slider, value, fromUser) -> ...)`. | Bắt sự kiện thời gian thực khi ngón tay đang kéo nút trượt để cập nhật ngay nhãn giá tiền (vd: "2 tr - 4.5 tr"). |
| `Dòng 131 - 134` | Đăng ký sự kiện click cho 4 nút Preset: `< 2 triệu`, `2 - 4.5 triệu`, `4.5 - 7 triệu`, `> 7 triệu`. Gọi trực tiếp `slider.setValues(...)`. | Tối ưu hóa trải nghiệm một chạm: người dùng không cần căn chỉnh ngón tay tỉ mỉ, bấm nút là thanh trượt tự nhảy đúng khoảng giá. |
| `Dòng 137` | Xử lý nút Đặt lại: `btnResetFilter.setOnClickListener(v -> resetAllViews())`. | Cho phép người dùng xóa nhanh mọi tùy chọn lọc và khôi phục về trạng thái tìm kiếm mặc định. |
| `Dòng 140 - 146` | Xử lý nút Áp dụng: Gọi `gatherCriteriaFromViews()`, kích hoạt callback `listener.onFilterApplied(criteria)` và gọi `dismiss()`. | Gom toàn bộ dữ liệu mới nhất trên giao diện vào Model, bắn kết quả về màn hình tìm kiếm cha và đóng BottomSheet. |
| `Dòng 150 - 154` | Phương thức `updatePriceBadge(float min, float max)` sử dụng `DecimalFormat("#.#")` chia cho `1_000_000.0` để định dạng nhãn chuỗi hiển thị triệu đồng. | Tránh hiển thị số 0 quá dài gây rối mắt, định dạng gọn gàng thân thiện với giao diện di động. |
| `Dòng 164 - 210` | Phương thức `gatherCriteriaFromViews()`: Lấy danh sách giá từ slider; lấy `checkedChipId` từ `chipGroupDistrict` và `chipGroupCategory`; duyệt 8 chip tiện ích và nạp vào mảng `ArrayList<String>`. | Thu thập chính xác trạng thái người dùng vừa tương tác, đóng gói thành đối tượng DTO `FilterCriteria` hoàn chỉnh. |
| `Dòng 213 - 216` | Phương thức `onDestroyView()`: Gọi `super.onDestroyView()` và gán `binding = null`. | Giải phóng bộ nhớ ViewBinding khi Dialog bị đóng, ngăn ngừa tuyệt đối lỗi Memory Leak trong Android. |

---

### PHẦN 3: LUỒNG THỰC THI CHI TIẾT (STEP-BY-STEP EXECUTION FLOW)

#### 1. Sơ đồ luồng hoạt động (Mermaid Flowchart)
```mermaid
flowchart TD
    Start["SearchFragment: Bấm nút Filter"] --> NewInstance["Khởi tạo: newInstance(criteria)"]
    NewInstance --> ShowSheet["Hiển thị BottomSheet trên màn hình"]
    ShowSheet --> SetupViews["setupViewsWithInitialData(): Điền giá, quận, tiện ích cũ"]
    SetupViews --> UserAction{"Người dùng tương tác"}
    
    UserAction -->|Kéo thanh trượt / Bấm Preset| UpdateSlider["sliderPriceRange.setValues() -> updatePriceBadge()"]
    UserAction -->|Chọn Chip| SelectChips["Tích chọn Quận / Loại phòng / Tiện ích"]
    UserAction -->|Bấm Đặt lại| Reset["resetAllViews(): Đưa mọi tiêu chí về mặc định"]
    
    UpdateSlider --> UserAction
    SelectChips --> UserAction
    Reset --> UserAction
    
    UserAction -->|Bấm Áp dụng bộ lọc| Gather["gatherCriteriaFromViews(): Đóng gói vào FilterCriteria"]
    Gather --> Callback["listener.onFilterApplied(criteria)"]
    Callback --> Dismiss["dismiss(): Đóng BottomSheet & Giải phóng View"]
    Dismiss --> ViewModel["SearchViewModel nhận criteria -> Gọi Repository lọc phòng"]
```

#### 2. Các bước thực thi theo thứ tự thời gian:
* **Bước 1 (Nhận dữ liệu & Khởi tạo):**
  * `SearchFragment` gọi `FilterBottomSheetDialogFragment.newInstance(currentCriteria)`.
  * Khởi tạo giao diện trong `onCreateView()`, trích xuất `criteria` từ gói `Bundle`.
  * Hàm `setupViewsWithInitialData()` được gọi để khôi phục lại vị trí thanh trượt giá, chip quận huyện, chip loại phòng và các tiện ích đã chọn trước đó.
* **Bước 2 (Xử lý & Biến đổi dữ liệu):**
  * Khi người dùng kéo Slider hoặc bấm các nút preset (`< 2tr`, `2-4.5tr`), hàm `addOnChangeListener` được kích hoạt liên tục để cập nhật text hiển thị (vd: `2.0 tr - 4.5 tr`).
  * Người dùng bấm tích/bỏ tích các chip trong `chipGroupDistrict`, `chipGroupCategory`, `chipGroupAmenities`.
  * Khi người dùng nhấn nút "Áp dụng bộ lọc", hàm `gatherCriteriaFromViews()` trích xuất các giá trị từ View gán vào đối tượng `criteria`.
* **Bước 3 (Kết thúc & Trả về):**
  * Callback `listener.onFilterApplied(criteria)` được kích hoạt, chuyển giao đối tượng `FilterCriteria` sang cho `SearchViewModel`.
  * Hàm `dismiss()` được gọi để đóng BottomSheet trượt xuống dưới.
  * Trong `onDestroyView()`, biến `binding = null` được thực thi để giải phóng tài nguyên.

---

### ⚠️ CẢNH BÁO TIỀM ẨN (EDGE CASES & NOTES)

1. **Rủi ro RangeSlider crash do dải giá bất thường:**
   * *Nguy cơ:* Nếu dữ liệu `minPrice` hoặc `maxPrice` truyền vào nhỏ hơn `500.000` hoặc lớn hơn `15.000.000` (ngoài dải `valueFrom`/`valueTo` định nghĩa trong XML), thư viện Material Components sẽ ném ra ngoại lệ `IllegalArgumentException` làm văng ứng dụng (crash app).
   * *Giải pháp đã cài đặt:* Đoạn code tại dòng 70 - 72 đã chủ động kẹp biên độ (clamping):
     `if (min < 500_000f) min = 500_000f; if (max > 15_000_000f) max = 15_000_000f; if (min > max) min = 500_000f;`.
2. **Rủi ro Memory Leak khi giữ tham chiếu Listener:**
   * *Nguy cơ:* Nếu Activity/Fragment cha bị hủy mà BottomSheet vẫn giữ tham chiếu mạnh (Strong Reference) thông qua `listener`, Garbage Collector không thể giải phóng Fragment cha.
   * *Giải pháp:* Đảm bảo gọi `dismiss()` trước khi kết thúc và xóa binding trong `onDestroyView()`.
3. **Điểm tối ưu hóa (Optimization):**
   * Trong tương lai khi số lượng tiện ích tăng lên (trên 20 tiện ích), nên chuyển từ việc khai báo từng Chip XML cứng sang `RecyclerView` kết hợp `FlexboxLayoutManager` để tải động danh sách tiện ích từ Firestore.
