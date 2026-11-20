# 📄 Giải Thích Mã Nguồn: Category.java

**Đường dẫn file code:** [`Category.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/Category.java)  
**Package:** `com.project.homefinder.core.data.model`  
**Phân loại:** Data Model (Thực thể Danh mục loại phòng)  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Định nghĩa mô hình dữ liệu cho các danh mục phân loại phòng trọ hiển thị ở thanh cuộn ngang tại Trang chủ (`HomeFragment`) và bộ lọc tìm kiếm (`FilterBottomSheetDialogFragment`).
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Sinh viên HUBT lọc phòng theo loại hình mong muốn: Tất cả (`all`), Phòng trọ đơn (`phong_tro`), Chung cư mini (`chung_cu_mini`), Căn hộ (`can_ho`), Ở ghép (`o_ghep`).
  * **Where (Nhận/Gọi dữ liệu):** Được khởi tạo trong `HomeViewModel` hoặc `RoomRepositoryImpl` và nạp vào `CategoryAdapter`.
  * **Why (Tại sao cần):** Giúp sinh viên dễ dàng thu hẹp phạm vi tìm kiếm theo phân khúc loại hình phòng một cách trực quan bằng icon và hiệu ứng chọn tab.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`private String id`**:
  * **Kiểu dữ liệu:** `String`.
  * **Ý nghĩa:** Mã định danh của loại phòng (ví dụ: `"all"`, `"phong_tro"`, `"chung_cu_mini"`, `"can_ho"`, `"o_ghep"`). Dùng làm khóa lọc trong truy vấn danh sách phòng.
* **`private String name`**:
  * **Kiểu dữ liệu:** `String`.
  * **Ý nghĩa:** Tên hiển thị bằng tiếng Việt trên giao diện thẻ (ví dụ: `"Tất cả"`, `"Phòng trọ"`, `"Chung cư mini"`, `"Căn hộ"`, `"Ở ghép"`).
* **`private int iconRes`**:
  * **Kiểu dữ liệu:** `int` (Resource ID trong thư mục `res/drawable`).
  * **Ý nghĩa:** Mã tài nguyên hình ảnh icon tương ứng của từng danh mục (ví dụ: `R.drawable.ic_category_all`, `R.drawable.ic_room_house`, v.v.).
* **`private boolean isSelected`**:
  * **Kiểu dữ liệu:** `boolean`.
  * **Ý nghĩa:** Cờ trạng thái đánh dấu danh mục này có đang được người dùng bấm chọn hay không. Nếu `true`, giao diện thẻ chip sẽ đổi màu nền sang xanh tím đậm (`bg_chip_selected`) và đổi màu chữ sang trắng.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

* **`public Category()`:** Constructor mặc định rỗng.
* **`public Category(String id, String name, int iconRes, boolean isSelected)`:**
  * Constructor đầy đủ tham số giúp khởi tạo nhanh danh sách các danh mục cố định tại ViewModel.
* **`isSelected()` và `setSelected(boolean selected)`:**
  * Cặp getter/setter điều khiển trạng thái UI highlight khi người dùng click vào thẻ trên RecyclerView.

---

## 🔗 4. Sơ Đồ Trạng Thái UI (State Flow)

```mermaid
flowchart LR
    Init["Khởi tạo danh sách danh mục (Mặc định 'Tất cả' có isSelected = true)"] --> Display["Hiển thị trên CategoryAdapter"]
    Display --> Click["Người dùng click vào danh mục 'Chung cư mini'"]
    Click --> UpdateState["Danh mục cũ: isSelected = false<br/>Danh mục mới: isSelected = true"]
    UpdateState --> Redraw["CategoryAdapter cập nhật màu nền & icon"]
    Redraw --> FilterTrigger["HomeViewModel lọc lại danh sách phòng theo categoryId"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Kiểm tra id rỗng hoặc "all":**
   * Khi thực hiện lọc phòng bằng `category.getId()`, nếu giá trị là `"all"` hoặc rỗng, hệ thống phải hiển thị toàn bộ phòng trọ mà không áp dụng điều kiện so sánh bằng `room.getCategory().equalsIgnoreCase(id)`.
