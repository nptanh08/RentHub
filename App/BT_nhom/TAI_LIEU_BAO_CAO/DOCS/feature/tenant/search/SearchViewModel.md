# 📄 Chi Tiết File Code: SearchViewModel.java

**Đường dẫn file code nguồn:** [\`SearchViewModel.java\`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchViewModel.java)  
**Package:** \`com.project.homefinder.feature.tenant.search\`  
**Kiến trúc:** ViewModel tầng Presentation (MVVM Architecture)  
**Lớp kế thừa:** \`BaseViewModel\`  
**Annotation:** \`@HiltViewModel\`  

---

## 🎯 1. Bối cảnh & Mục đích của File trong Dự án RentHub
Trong mô hình kiến trúc MVVM, \`SearchViewModel\` đóng vai trò là "Bộ não điều phối" cho màn hình Tìm kiếm (SCR_07) và Bộ lọc (SCR_08):
* Tách biệt hoàn toàn logic tìm kiếm, lọc dữ liệu và quản lý trạng thái ra khỏi UI (\`SearchFragment\`).
* Đảm bảo dữ liệu kết quả tìm kiếm và các chip lịch sử không bị mất khi người dùng xoay màn hình điện thoại hoặc khi mở/đóng BottomSheet.
* Giao tiếp trực tiếp với \`RoomRepository\` để kích hoạt truy vấn dữ liệu theo các điều kiện lọc phức tạp.

---

## 🏷️ 2. Tiêm Phụ Thuộc (Dependency Injection)
\`\`\`java
@HiltViewModel
public class SearchViewModel extends BaseViewModel {
    private final RoomRepository roomRepository;

    @Inject
    public SearchViewModel(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
        loadInitialData();
    }
    ...
}
\`\`\`
* Nhận \`RoomRepository\` (được Hilt tự động cung cấp từ \`RepositoryModule\`) thông qua \`@Inject Constructor\`.
* Ngay khi ViewModel được tạo, hàm \`loadInitialData()\` tự động chạy để nạp lịch sử tìm kiếm mẫu và thực hiện truy vấn ban đầu.

---

## ⚙️ 3. Phân tích Các Luồng Dữ Liệu LiveData

| Tên biến LiveData | Kiểu dữ liệu | Mục đích quản lý |
|---|---|---|
| \`criteria\` | \`LiveData<FilterCriteria>\` | Lưu đối tượng chứa đầy đủ tiêu chí lọc (từ khóa, khoảng giá, quận, tiện ích) |
| \`searchResults\` | \`LiveData<List<Room>>\` | Danh sách các phòng trọ thỏa mãn điều kiện lọc để hiển thị lên RecyclerView |
| \`matchingCount\` | \`LiveData<Integer>\` | Số lượng phòng khớp với tiêu chí tìm kiếm (vd: "Kết quả tìm kiếm (18 phòng)") |
| \`recentSearches\` | \`LiveData<List<String>>\` | Danh sách các từ khóa tìm kiếm gần đây |
| \`hasActiveSearch\` | \`LiveData<Boolean>\` | Cờ nhận biết người dùng có đang thực hiện tìm kiếm/lọc hay không để chuyển trạng thái UI |

---

## 🛠️ 4. Phân tích Chi tiết Từng Phương Thức (Method Walkthrough)

### 4.1. Phương thức \`setKeyword(String keyword)\`
\`\`\`java
public void setKeyword(String keyword) {
    FilterCriteria current = _criteria.getValue();
    if (current == null) current = new FilterCriteria();
    current.setKeyword(keyword);
    _criteria.setValue(current);

    boolean active = current.isFiltered();
    _hasActiveSearch.setValue(active);

    executeSearch();
}
\`\`\`
* **Nhiệm vụ:** Được gọi mỗi khi người dùng nhập ký tự trong ô tìm kiếm của \`SearchFragment\`.
* **Cơ chế:** Cập nhật từ khóa mới vào \`currentCriteria\`, kiểm tra nếu có từ khóa thì bật \`_hasActiveSearch = true\` và tự động kích hoạt hàm \`executeSearch()\`.

### 4.2. Phương thức \`applyFilter(FilterCriteria newCriteria)\`
\`\`\`java
public void applyFilter(FilterCriteria newCriteria) {
    _criteria.setValue(newCriteria);
    _hasActiveSearch.setValue(newCriteria.isFiltered());
    executeSearch();
}
\`\`\`
* **Nhiệm vụ:** Nhận đối tượng tiêu chí mới từ \`FilterBottomSheetDialogFragment\`.
* **Cơ chế:** Ghi đè tiêu chí cũ, đánh dấu cờ lọc và thực thi tìm kiếm ngay lập tức.

### 4.3. Phương thức \`resetFilter()\`
\`\`\`java
public void resetFilter() {
    FilterCriteria current = _criteria.getValue();
    if (current == null) current = new FilterCriteria();
    String currentKeyword = current.getKeyword();
    current.reset();
    current.setKeyword(currentKeyword); // Giữ lại từ khóa đang gõ nếu có
    _criteria.setValue(current);
    _hasActiveSearch.setValue(current.isFiltered());
    executeSearch();
}
\`\`\`
* **Điểm tinh tế:** Khi người dùng bấm "Đặt lại", ViewModel sẽ xóa các bộ lọc về giá, quận, tiện ích nhưng vẫn thông minh giữ lại từ khóa mà người dùng đang gõ trong ô tìm kiếm.

### 4.4. Phương thức \`executeSearch()\`
\`\`\`java
public void executeSearch() {
    setLoading(true);
    FilterCriteria current = _criteria.getValue();
    roomRepository.searchAndFilterRooms(current, new RoomRepository.Callback<List<Room>>() {
        @Override
        public void onSuccess(List<Room> result) {
            setLoading(false);
            _searchResults.setValue(result);
            _matchingCount.setValue(result.size());
        }

        @Override
        public void onError(String errorMessage) {
            setLoading(false);
            setErrorMessage(errorMessage);
        }
    });
}
\`\`\`
* **Luồng xử lý:**
  1. Bật \`setLoading(true)\` để hiển thị thanh ProgressBar.
  2. Gọi \`roomRepository.searchAndFilterRooms()\` truyền vào tiêu chí hiện tại.
  3. Khi thành công (\`onSuccess\`): Ẩn ProgressBar, cập nhật danh sách phòng vào \`_searchResults\` và cập nhật số lượng phòng khớp vào \`_matchingCount\`.
  4. Khi thất bại (\`onError\`): Ẩn ProgressBar và bắn thông báo lỗi ra \`_errorMessage\`.

### 4.5. Quản lý Lịch sử Tìm kiếm Gần đây (Recent Searches)
* \`addRecentSearch(String query)\`: Đưa từ khóa mới lên đầu danh sách, loại bỏ trùng lặp và giới hạn tối đa 8 từ khóa gần nhất.
* \`removeRecentSearch(String query)\`: Xóa 1 từ khóa cụ thể khi bấm icon dấu X trên Chip.
* \`clearAllRecentSearches()\`: Xóa sạch toàn bộ lịch sử khi bấm nút "Xóa tất cả".

---

## 🔗 5. Mối Liên Kết trong Toàn Ứng Dụng
* **UI Lắng nghe:** Được quan sát bởi [`SearchFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchFragment.java).
* **Nguồn dữ liệu:** Gọi nghiệp vụ từ [`RoomRepository.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepository.java) (triển khai bởi \`RoomRepositoryImpl\`).
* **Trao đổi dữ liệu:** Nhận đối tượng \`FilterCriteria\` từ [`FilterBottomSheetDialogFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/FilterBottomSheetDialogFragment.java).
