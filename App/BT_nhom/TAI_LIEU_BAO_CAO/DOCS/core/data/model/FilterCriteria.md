# 📄 Giải Thích Mã Nguồn: FilterCriteria.java

**Đường dẫn file code:** [`FilterCriteria.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/FilterCriteria.java)  
**Package:** `com.project.homefinder.core.data.model`  
**Phân loại:** Data Model / DTO (Đối tượng chứa thông tin bộ lọc tìm kiếm)  
**Kế thừa/Cài đặt:** `Serializable`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Đóng gói toàn bộ các tham số và điều kiện lọc phòng trọ thành một đối tượng duy nhất. Đối tượng này được truyền qua lại giữa `SearchFragment`, `FilterBottomSheetDialogFragment`, `SearchViewModel`, và `RoomRepositoryImpl`.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Sinh viên HUBT khi tìm phòng theo khoảng giá, vị trí quận, loại phòng và tiện nghi đi kèm (máy lạnh, wifi, máy giặt, gác xép, tự do giờ giấc, v.v.).
  * **Where (Nhận/Gọi dữ liệu):** Nhận giá trị nhập liệu từ BottomSheet bộ lọc; chuyển giao cho ViewModel và Repository thực hiện truy vấn lọc.
  * **Why (Tại sao cần):** Thay vì phải truyền rời rạc 6–7 tham số riêng biệt qua nhiều tầng hàm, gom nhóm vào `FilterCriteria` giúp code gọn gàng, hỗ trợ tính năng reset bộ lọc và kiểm tra trạng thái lọc đang hoạt động (`isFiltered()`).

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

### 2.1. Các hằng số giá mặc định (Price Boundaries)
* **`public static final double DEFAULT_MIN_PRICE = 500_000`**:
  * Giá trị cận dưới mặc định của thanh trượt giá (500 nghìn VNĐ).
* **`public static final double DEFAULT_MAX_PRICE = 15_000_000`**:
  * Giá trị cận trên mặc định của thanh trượt giá (15 triệu VNĐ).

---

### 2.2. Các tiêu chí tìm kiếm cụ thể
* **`private String keyword`**:
  * Từ khóa nhập vào ô tìm kiếm (tìm theo tên phòng, đường phố, trường đại học). Mặc định là `""`.
* **`private double minPrice`**:
  * Mức giá thuê tối thiểu do người dùng kéo thanh trượt (RangeSlider) hoặc chọn nút preset (`< 2tr`, `2tr - 4tr`). Mặc định là `500_000`.
* **`private double maxPrice`**:
  * Mức giá thuê tối đa do người dùng kéo thanh trượt. Mặc định là `15_000_000`.
* **`private String district`**:
  * Tên quận/khu vực được chọn (ví dụ: `"Hai Bà Trưng"`, `"Hoàng Mai"`, `"Đống Đa"`). Mặc định là `""` (toàn Hà Nội).
* **`private String category`**:
  * Loại hình phòng trọ (ví dụ: `Room.CAT_ALL`, `Room.CAT_PHONG_TRO`, `Room.CAT_CHUNG_CU_MINI`). Mặc định là `Room.CAT_ALL`.
* **`private List<String> selectedAmenities`**:
  * Danh sách các tiện ích bắt buộc phải có (ví dụ: `["wifi", "dieu_hoa", "nong_lanh", "tu_do_gio_giac"]`). Mặc định là danh sách rỗng (`ArrayList`).

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Constructor khởi tạo mặc định `FilterCriteria()`
```java
public FilterCriteria() {
    this.keyword = "";
    this.minPrice = DEFAULT_MIN_PRICE;
    this.maxPrice = DEFAULT_MAX_PRICE;
    this.district = "";
    this.category = Room.CAT_ALL;
    this.selectedAmenities = new ArrayList<>();
}
```
* Đảm bảo mọi trường dữ liệu luôn có giá trị ban đầu hợp lệ, không bị `null`, tránh phát sinh `NullPointerException` khi so khớp.

---

### 3.2. Phương thức xóa bộ lọc `reset()`
```java
public void reset() {
    this.keyword = "";
    this.minPrice = DEFAULT_MIN_PRICE;
    this.maxPrice = DEFAULT_MAX_PRICE;
    this.district = "";
    this.category = Room.CAT_ALL;
    this.selectedAmenities.clear();
}
```
* **Ý nghĩa:** Được gọi khi người dùng nhấn nút **"Đặt lại"** trên giao diện lọc hoặc khi xóa tất cả điều kiện tìm kiếm. Đưa toàn bộ tiêu chí về giá trị mặc định ban đầu.

---

### 3.3. Phương thức kiểm tra trạng thái lọc `isFiltered()`
```java
public boolean isFiltered() {
    return (keyword != null && !keyword.trim().isEmpty()) ||
            minPrice > DEFAULT_MIN_PRICE ||
            maxPrice < DEFAULT_MAX_PRICE ||
            (district != null && !district.trim().isEmpty() && !"all".equalsIgnoreCase(district)) ||
            (category != null && !category.trim().isEmpty() && !Room.CAT_ALL.equalsIgnoreCase(category)) ||
            (!selectedAmenities.isEmpty());
}
```
* **Mục đích:** Kiểm tra xem người dùng có đang áp dụng bất kỳ điều kiện lọc nào hay không.
* **Logic kiểm tra:**
  1. Có từ khóa tìm kiếm (`keyword` khác rỗng).
  2. Hoặc giá thấp nhất lớn hơn 500k (`minPrice > DEFAULT_MIN_PRICE`).
  3. Hoặc giá cao nhất nhỏ hơn 15 triệu (`maxPrice < DEFAULT_MAX_PRICE`).
  4. Hoặc đã chọn một quận cụ thể (khác rỗng và khác `"all"`).
  5. Hoặc đã chọn một danh mục cụ thể (khác `Room.CAT_ALL`).
  6. Hoặc danh sách tiện ích không rỗng (`!selectedAmenities.isEmpty()`).
* **Tác động UI:** Nếu hàm trả về `true`, màn hình tìm kiếm sẽ hiển thị chấm đỏ thông báo trên icon Bộ lọc và đổi màu nút lọc để người dùng biết đang có bộ lọc hoạt động.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    UserOpensSheet["Người dùng mở FilterBottomSheet"] --> LoadCurrent["Nạp criteria hiện tại vào View"]
    LoadCurrent --> UserAdjusts["Người dùng kéo giá, chọn quận, bấm tiện ích"]
    UserAdjusts --> Gather["gatherCriteriaFromViews() cập nhật vào FilterCriteria"]
    Gather --> CheckFiltered{"criteria.isFiltered()?"}
    CheckFiltered -->|Có điều kiện| HighlightBtn["Bật hiệu ứng nút Lọc (Active)"]
    CheckFiltered -->|Mặc định| NormalBtn["Nút Lọc ở trạng thái bình thường"]
    Gather --> Apply["applyFilter(criteria) -> Chuyển vào SearchViewModel"]
    Apply --> RepoFilter["RoomRepositoryImpl.searchAndFilterRooms(criteria)"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Ràng buộc giá `minPrice <= maxPrice`:**
   * Khi cập nhật giá trị từ thanh trượt `RangeSlider`, cần bảo đảm giá trị tối thiểu không vượt quá giá trị tối đa để tránh truy vấn trả về danh sách rỗng.
2. **Khả năng Serializable khi truyền qua Bundle:**
   * Vì lớp cài đặt `Serializable`, có thể đóng gói đối tượng vào Bundle bằng `bundle.putSerializable("key", criteria)` khi chuyển màn hình hoặc mở BottomSheet mà không cần thư viện bên thứ ba.
