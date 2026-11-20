# 📄 Giải Thích Mã Nguồn: CategoryAdapter.java

**Đường dẫn file code:** [`CategoryAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/CategoryAdapter.java)  
**Package:** `com.project.homefinder.feature.tenant.home.adapter`  
**Phân loại:** Feature Adapter (Adapter hiển thị thanh danh mục loại phòng)  
**Kế thừa:** `BaseAdapter<Category, ItemCategoryChipBinding>`  
**Layout Item:** `res/layout/item_category_chip.xml`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Adapter quản lý danh sách thẻ danh mục cuộn ngang (Category Chips) tại Trang chủ RentHub. Hiển thị các loại hình phòng trọ kèm biểu tượng (icon) và quản lý trạng thái chọn đơn vị (Single Selection), tự động đổi màu nền và màu icon khi người dùng bấm vào danh mục.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Sinh viên HUBT lọc nhanh phòng trọ theo danh mục mong muốn (Tất cả, Phòng trọ, Chung cư mini, Căn hộ, Ở ghép).
  * **Where (Nhận/Gọi dữ liệu):** Nhận danh sách các đối tượng `Category` từ `HomeViewModel._categories`; phản hồi sự kiện click về `HomeFragment`.
  * **Why (Tại sao cần):** Tạo hiệu ứng chọn thẻ trực quan, tối ưu hóa việc vẽ lại giao diện chỉ trên 2 phần tử (thẻ cũ bị bỏ chọn và thẻ mới được chọn) mà không cần vẽ lại toàn bộ danh sách.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`private int selectedPosition = 0`**:
  * **Kiểu dữ liệu:** `int` (mặc định là `0` - tương ứng với danh mục đầu tiên: "Tất cả").
  * **Ý nghĩa nghiệp vụ:** Lưu trữ chỉ số vị trí (index) của danh mục đang được người dùng bấm chọn.
* **`ItemCategoryChipBinding binding` (trong `bindData`)**:
  * Quản lý các thành phần giao diện của từng thẻ chip:
    * `binding.layoutCategoryChip`: Layout container bọc thẻ chip (đổi background drawable).
    * `binding.tvCategoryName`: TextView hiển thị tên danh mục.
    * `binding.ivCategoryIcon`: ImageView hiển thị biểu tượng của loại hình phòng trọ.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Phương thức đổ dữ liệu `bindData(...)`
```java
@Override
protected void bindData(@NonNull ItemCategoryChipBinding binding, Category item, int position) {
    binding.tvCategoryName.setText(item.getName());
    binding.ivCategoryIcon.setImageResource(item.getIconRes());

    boolean isSelected = (position == selectedPosition);
    if (isSelected) {
        binding.layoutCategoryChip.setBackgroundResource(R.drawable.bg_chip_selected);
        binding.tvCategoryName.setTextColor(ContextCompat.getColor(binding.getRoot().getContext(), R.color.white));
        binding.ivCategoryIcon.setColorFilter(ContextCompat.getColor(binding.getRoot().getContext(), R.color.white));
    } else {
        binding.layoutCategoryChip.setBackgroundResource(R.drawable.bg_chip_unselected);
        binding.tvCategoryName.setTextColor(ContextCompat.getColor(binding.getRoot().getContext(), R.color.text_secondary));
        binding.ivCategoryIcon.setColorFilter(ContextCompat.getColor(binding.getRoot().getContext(), R.color.text_hint));
    }
}
```
* **Gán nội dung:** Đặt tên và icon tương ứng của danh mục.
* **Logic Highlight trạng thái chọn (`isSelected`):**
  * **Nếu đang được chọn (`position == selectedPosition`):**
    * Nền thẻ đổi sang màu xanh tím thương hiệu (`bg_chip_selected`).
    * Chữ và màu icon chuyển sang màu trắng tinh (`R.color.white`).
  * **Nếu không được chọn:**
    * Nền thẻ đổi sang màu xám nhạt (`bg_chip_unselected`).
    * Chữ màu xám đậm (`text_secondary`) và icon màu xám mờ (`text_hint`).

---

### 3.2. Cập nhật vị trí chọn tối ưu `setSelectedPosition(int position)`
```java
public void setSelectedPosition(int position) {
    int oldPosition = selectedPosition;
    selectedPosition = position;
    notifyItemChanged(oldPosition);
    notifyItemChanged(selectedPosition);
}
```
* **Tối ưu hiệu năng xuất sắc:** Thay vì gọi `notifyDataSetChanged()` làm giật toàn bộ danh sách, hàm chỉ gọi `notifyItemChanged()` đúng 2 lần:
  1. Vẽ lại `oldPosition` để bỏ chọn danh mục cũ.
  2. Vẽ lại `selectedPosition` để tô đậm danh mục mới.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    Init["HomeFragment khởi tạo CategoryAdapter"] --> DefaultSelect["selectedPosition = 0 ('Tất cả')"]
    DefaultSelect --> Display["Hiển thị danh sách thẻ danh mục cuộn ngang"]
    
    Display --> UserClick["Người dùng click vào thẻ tại vị trí 'newPos'"]
    UserClick --> CheckPos{"newPos != selectedPosition?"}
    
    CheckPos -->|Có thay đổi| CallSetPos["setSelectedPosition(newPos)"]
    CallSetPos --> NotifyOld["notifyItemChanged(oldPosition) -> Bỏ highlight thẻ cũ"]
    CallSetPos --> NotifyNew["notifyItemChanged(selectedPosition) -> Tô đậm thẻ mới"]
    
    NotifyNew --> TriggerFilter["HomeFragment gọi HomeViewModel.filterByCategory(id)"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Kiểm tra biên khi nạp danh sách rỗng:**
   * Nếu danh sách danh mục nạp vào bị rỗng, việc truy cập `selectedPosition` không làm crash app vì `BaseAdapter.getItemCount()` sẽ trả về 0 và `onBindViewHolder` sẽ không được gọi.
