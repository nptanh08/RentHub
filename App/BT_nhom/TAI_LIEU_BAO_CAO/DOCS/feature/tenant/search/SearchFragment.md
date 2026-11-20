# 📄 Chi Tiết File Code: SearchFragment.java (SCR_07)

**Đường dẫn file code:** [\`SearchFragment.java\`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchFragment.java)  
**Package:** \`com.project.homefinder.feature.tenant.search\`  
**Phân loại:** \`Feature Tenant Search (SCR_07)\`  
**Layout liên kết:** \`res/layout/fragment_search.xml\`  
**Lớp kế thừa:** \`BaseFragment<FragmentSearchBinding>\`  
**Annotation:** \`@AndroidEntryPoint\` (Dagger Hilt)  

---

### PHẦN 1: TỔNG QUAN & PHÂN TÍCH 5W1H (OVERVIEW)

* **What (Chức năng là gì):**  
  Là màn hình Tìm kiếm phòng trọ thông minh dành cho sinh viên, hỗ trợ tìm kiếm tức thì theo từ khóa nhập liệu (Instant Text Search), phím tắt tìm nhanh theo các trường đại học lân cận (HUBT, Bách Khoa, KTQD), bảng xếp hạng từ khóa tìm kiếm phổ biến TOP 24h và hiển thị kết quả tìm kiếm kết hợp trạng thái rỗng (Empty State).
* **Where & Who (Ngữ cảnh):**  
  * **Who:** Dành cho Khách thuê (sinh viên HUBT) muốn chủ động tra cứu phòng trọ theo nhu cầu cụ thể.
  * **Where:** Được mở từ ô tìm kiếm trên Trang chủ (\`HomeFragment\`); giao tiếp hai chiều với \`SearchViewModel\` để lấy kết quả và mở \`FilterBottomSheetDialogFragment\` để lọc chuyên sâu.
  * **Gọi đến:** Gọi \`RecommendedRoomAdapter\` để render danh sách phòng và \`TextWatcher\` để bắt sự kiện gõ phím.
* **Why (Mục đích):**  
  * **Nghiệp vụ:** Giúp người dùng tiếp cận nhanh nhất tới phòng trọ mong muốn thông qua cả 2 hình thức: gõ từ khóa tự do hoặc bấm vào các gợi ý có sẵn.
  * **Hiệu năng & Trải nghiệm:** Áp dụng mô hình **Dual UX States (2 trạng thái giao diện)**: Ẩn phần gợi ý và tự động hiện danh sách kết quả ngay khi người dùng gõ phím, loại bỏ thao tác bấm nút "Tìm kiếm" thừa thãi.

---

### PHẦN 2: BẢNG GIẢI THÍCH CHI TIẾT DÒNG CODE (LINE-BY-LINE)

| Dòng / Đoạn Code | Cú pháp & Logic kỹ thuật | Ý nghĩa nghiệp vụ (Tại sao viết như vậy?) |
| :--- | :--- | :--- |
| `Dòng 25 - 30` | Annotation `@AndroidEntryPoint`, kế thừa `BaseFragment<FragmentSearchBinding>`, khai báo 2 biến toàn cục `viewModel` và `resultAdapter`. | Kích hoạt Dagger Hilt tiêm phụ thuộc, kế thừa các tiện ích quản lý vòng đời và ViewBinding an toàn từ `BaseFragment`. |
| `Dòng 32 - 34` | Ghi đè `inflateViewBinding`: `FragmentSearchBinding.inflate(inflater, container, false)`. | Khởi tạo đối tượng Binding gắn kết với layout XML `fragment_search.xml`. |
| `Dòng 37 - 48` | `initView()`: Lấy `SearchViewModel` từ `ViewModelProvider`, khởi tạo `RecommendedRoomAdapter`, gán `LinearLayoutManager` cho `rvSearchResults` và đăng ký listener xem chi tiết phòng. | Thiết lập khung danh sách hiển thị kết quả tìm kiếm ngay khi màn hình được tạo. |
| `Dòng 52 - 58` | Đăng ký sự kiện nút Back (`btnBack.setOnClickListener`) gọi `navigateUp()` và nút mở bộ lọc (`btnFilterTop.setOnClickListener`) gọi `openFilterBottomSheet()`. | Cung cấp khả năng điều hướng quay lại trang chủ và mở modal bộ lọc giá/tiện ích. |
| `Dòng 60 - 73` | Gắn `TextWatcher` vào `etSearchInput`: Tại `onTextChanged`, kiểm tra chuỗi nếu rỗng thì ẩn nút xóa (`btnClearInput.setVisibility(GONE)`), nếu có chữ thì hiện nút xóa và gọi `viewModel.setKeyword(query)`. | Cơ chế tìm kiếm tức thì (Instant Search): Tự động lọc dữ liệu ngay khi người dùng gõ từng ký tự mà không cần bấm thêm nút tìm kiếm. |
| `Dòng 75 - 78` | Xử lý nút xóa nhanh `btnClearInput.setOnClickListener`: Xóa trắng ô nhập `etSearchInput.setText("")` và giữ lại con trỏ `requestFocus()`. | Tối ưu trải nghiệm: Cho phép người dùng xóa nhanh toàn bộ từ khóa dài chỉ bằng một chạm. |
| `Dòng 89 - 102` | Sự kiện click thẻ trường ĐH: Khi bấm vào `cardUniHubt`, `cardUniHust`, `cardUniNeu`, tự động gán text vào ô tìm kiếm và gọi `viewModel.addRecentSearch(...)`. | Phím tắt thông minh: Người dùng không cần gõ bàn phím, chỉ cần chạm thẻ trường/địa điểm là tự động tìm các phòng trọ quanh khu vực đó. |
| `Dòng 105 - 109` | Sự kiện click vào các dòng xu hướng HOT TOP 24h (`tvTrend1` đến `tvTrend4`): Gán trực tiếp chuỗi "Chung cư mini full nội thất", "Phòng trọ giá tốt dưới 3 triệu"... vào ô tìm kiếm. | Giúp người dùng mới chưa biết tìm gì có thể nhanh chóng khám phá các cụm từ khóa đang được người thuê khác tìm kiếm nhiều nhất. |
| `Dòng 118 - 126` | Quan sát `viewModel.hasActiveSearch`: Nếu `true`, ẩn `scrollSuggestions` và hiện `layoutSearchResults`; nếu `false`, đảo ngược lại. | Điều khiển linh hoạt chuyển đổi giữa 2 trạng thái UX (Giao diện Gợi ý ban đầu vs Giao diện Kết quả tìm kiếm). |
| `Dòng 129 - 141` | Quan sát `viewModel.searchResults`: Nạp danh sách phòng vào Adapter qua `setData(rooms)`. Nếu số lượng bằng 0, hiển thị `layoutEmptyState`; ngược lại hiển thị `rvSearchResults`. | Thông báo minh bạch kết quả tìm kiếm; khi không tìm thấy phòng nào phù hợp, hiển thị thông báo thân thiện hướng dẫn người dùng thử lại. |
| `Dòng 154 - 171` | Quan sát `viewModel.recentSearches`: Xóa các chip cũ `chipGroupRecents.removeAllViews()`, duyệt mảng và tạo mới đối tượng `Chip` động có icon đóng `x`. | Hiển thị lịch sử tìm kiếm gần đây dưới dạng các Chip bo tròn; bấm vào Chip để tìm lại, bấm nút `x` để xóa từ khóa đó khỏi lịch sử. |
| `Dòng 179 - 186` | Phương thức `openFilterBottomSheet()`: Lấy `currentCriteria` từ ViewModel, gọi `FilterBottomSheetDialogFragment.newInstance(current)` và gán callback `viewModel.applyFilter(newCriteria)`. | Kết nối hai chiều với Modal BottomSheet để áp dụng các tiêu chí lọc nâng cao. |

---

### PHẦN 3: LUỒNG THỰC THI CHI TIẾT (STEP-BY-STEP EXECUTION FLOW)

#### 1. Sơ đồ luồng hoạt động (Mermaid Flowchart)
```mermaid
flowchart TD
    OpenSearch["Mở SearchFragment từ HomeFragment"] --> Init["initView(): Khởi tạo ViewModel & Adapter"]
    Init --> StateSuggestions["Trạng thái ban đầu: Hiện Gợi ý (scrollSuggestions)"]
    
    StateSuggestions --> ActionUser{"Người dùng tương tác"}
    
    ActionUser -->|Gõ từ khóa vào ô tìm kiếm| TextWatcher["TextWatcher: viewModel.setKeyword(query)"]
    ActionUser -->|Chạm phím tắt Đại học / TOP 24h| FillText["Điền từ khóa tự động -> viewModel.setKeyword()"]
    ActionUser -->|Bấm icon Bộ lọc trên TopBar| OpenSheet["openFilterBottomSheet(): Mở Filter Dialog"]
    
    TextWatcher --> Execute["SearchViewModel.executeSearch()"]
    FillText --> Execute
    OpenSheet -->|Áp dụng lọc| ApplyFilter["SearchViewModel.applyFilter() -> executeSearch()"]
    
    Execute --> StateResults["hasActiveSearch = true -> Hiện layoutSearchResults"]
    StateResults --> CheckCount{"Số lượng phòng trả về?"}
    CheckCount -->|> 0 phòng| ShowList["rvSearchResults.setVisibility(VISIBLE): Hiện danh sách phòng"]
    CheckCount -->|0 phòng| ShowEmpty["layoutEmptyState.setVisibility(VISIBLE): Hiện thông báo rỗng"]
```

#### 2. Các bước thực thi theo thứ tự thời gian:
* **Bước 1 (Nhận dữ liệu & Khởi tạo):**
  * Fragment được tạo, ViewModel tự động nạp danh sách lịch sử tìm kiếm gần đây (`recentSearches`) và kết nối với `RoomRepository`.
  * `hasActiveSearch` ban đầu mang giá trị `false`, Fragment hiển thị phân vùng gợi ý `scrollSuggestions` (Gợi ý trường ĐH, từ khóa HOT 24h, cẩm nang mẹo tìm nhanh).
* **Bước 2 (Xử lý & Biến đổi dữ liệu):**
  * Khi người dùng nhập ký tự hoặc bấm vào thẻ trường ĐH (vd: "HUBT"), `TextWatcher` kích hoạt `viewModel.setKeyword("HUBT")`.
  * `SearchViewModel` gọi `RoomRepository.searchAndFilterRooms()` để duyệt và lọc phòng theo từ khóa.
  * Cờ `hasActiveSearch` chuyển sang `true`, giao diện tự động ẩn phân vùng gợi ý và hiển thị phân vùng kết quả `layoutSearchResults`.
* **Bước 3 (Kết thúc & Trả về):**
  * Dữ liệu danh sách phòng sau khi lọc được bắn về qua `viewModel.searchResults`.
  * `resultAdapter.setData(rooms)` cập nhật giao diện `RecyclerView`.
  * Tiêu đề kết quả cập nhật số lượng (vd: "Kết quả tìm kiếm (6 phòng)").

---

### ⚠️ CẢNH BÁO TIỀM ẨN (EDGE CASES & NOTES)

1. **Rủi ro spam truy vấn khi gõ nhanh (Debounce issue):**
   * *Nguy cơ:* Mỗi lần người dùng gõ một ký tự, hàm `onTextChanged` đều gọi `viewModel.setKeyword()`. Nếu người dùng gõ nhanh 10 ký tự liên tục, 10 lệnh lọc sẽ được kích hoạt cùng lúc gây tiêu tốn CPU.
   * *Giải pháp tối ưu hóa:* Trong tương lai có thể bổ sung toán tử `debounce(300ms)` hoặc `Handler.removeCallbacksAndMessages()` để chỉ kích hoạt tìm kiếm sau khi người dùng ngừng gõ 300 millisecond.
2. **Xử lý chuỗi rỗng và khoảng trắng thừa:**
   * Khi người dùng xóa trắng ô nhập liệu, `setKeyword("")` tự động đưa `hasActiveSearch` về `false`, giao diện mượt mà trở lại trạng thái Gợi ý ban đầu mà không bị đơ.
