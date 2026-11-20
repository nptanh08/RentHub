# 📄 Giải Thích Mã Nguồn: BaseAdapter.java

**Đường dẫn file code:** [`BaseAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseAdapter.java)  
**Package:** `com.project.homefinder.core.base`  
**Phân loại:** Core Architecture (Kiến trúc nền tảng tầng Adapter RecyclerView)  
**Kế thừa:** `RecyclerView.Adapter<BaseAdapter.BaseViewHolder<VB>>` với Generic Types `<T, VB extends ViewBinding>`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Là lớp trừu tượng dùng chung cho tất cả các Adapter hiển thị danh sách cuộn (`RecyclerView`) trong toàn bộ ứng dụng RentHub (như danh sách danh mục `CategoryAdapter`, danh sách phòng nổi bật `FeaturedRoomAdapter`, danh sách phòng gợi ý `RecommendedRoomAdapter`, v.v.).
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Các Adapter con kế thừa để hiển thị dữ liệu dạng danh sách.
  * **Where (Nhận/Gọi dữ liệu):** Nhận danh sách thực thể kiểu `T` (như `Room`, `Category`) và liên kết vào ViewBinding kiểu `VB` tương ứng.
  * **Why (Tại sao cần):** Tự động hóa việc giữ ViewHolder, quản lý danh sách `dataList`, giải quyết lỗi vị trí phần tử khi cuộn bằng `getBindingAdapterPosition()`, và chuẩn hóa sự kiện click phần tử qua `OnItemClickListener`.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`protected List<T> dataList = new ArrayList<>()`**:
  * **Kiểu dữ liệu:** `List<T>` (khởi tạo mặc định là một `ArrayList` rỗng).
  * **Ý nghĩa nghiệp vụ:** Nơi lưu trữ tập hợp dữ liệu đang hiển thị trên RecyclerView. Các Adapter con có thể đọc hoặc duyệt qua danh sách này.
* **`protected OnItemClickListener<T> onItemClickListener`**:
  * **Kiểu dữ liệu:** Interface `OnItemClickListener<T>`.
  * **Ý nghĩa nghiệp vụ:** Callback ủy quyền (delegate) xử lý sự kiện khi người dùng nhấn vào bất kỳ một mục nào trong danh sách. Cho phép Fragment/Activity bắt sự kiện mà không làm Adapter bị phụ thuộc vào tầng điều hướng.
* **`public final VB binding` (Bên trong `BaseViewHolder`)**:
  * **Kiểu dữ liệu:** Đối tượng ViewBinding của từng Item (ví dụ: `ItemRoomFeaturedBinding`).
  * **Ý nghĩa nghiệp vụ:** Giữ tham chiếu trực tiếp đến các View bên trong item mà không cần gọi `findViewById`, tăng tốc độ hiển thị và cuộn danh sách (60fps mượt mà).

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Interface `OnItemClickListener<T>`
```java
public interface OnItemClickListener<T> {
    void onItemClick(T item, int position);
}
```
* Cung cấp một phương thức `onItemClick(T item, int position)` mang theo cả dữ liệu đối tượng được bấm (`item`) và vị trí hiển thị (`position`).

---

### 3.2. Hai hàm Hook trừu tượng bắt buộc Adapter con cài đặt
* **`protected abstract VB inflateItemBinding(@NonNull LayoutInflater inflater, @NonNull ViewGroup parent);`**:
  * Nạp file layout XML của Item thành đối tượng `ViewBinding`.
* **`protected abstract void bindData(@NonNull VB binding, T item, int position);`**:
  * Điền dữ liệu từ thực thể `item` vào các View của `binding` (ví dụ: set text cho tiêu đề, giá tiền, nạp ảnh qua Glide).

---

### 3.3. Phương thức `onCreateViewHolder`
```java
@NonNull
@Override
public BaseViewHolder<VB> onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    LayoutInflater inflater = LayoutInflater.from(parent.getContext());
    VB binding = inflateItemBinding(inflater, parent);
    return new BaseViewHolder<>(binding);
}
```
* Tạo `LayoutInflater` từ Context của `parent` RecyclerView.
* Gọi hàm hook `inflateItemBinding` của lớp con để tạo ra đối tượng binding.
* Bọc đối tượng `binding` trong `BaseViewHolder` và trả về.

---

### 3.4. Phương thức `onBindViewHolder` (Gắn dữ liệu & Xử lý Click chuẩn)
```java
@Override
public void onBindViewHolder(@NonNull BaseViewHolder<VB> holder, int position) {
    T item = dataList.get(position);
    bindData(holder.binding, item, position);

    holder.itemView.setOnClickListener(v -> {
        int pos = holder.getBindingAdapterPosition();
        if (onItemClickListener != null && pos != RecyclerView.NO_POSITION) {
            onItemClickListener.onItemClick(item, pos);
        }
    });
}
```
* Lấy đối tượng `item` tại vị trí `position`.
* Gọi `bindData(...)` để nạp dữ liệu vào View.
* **Xử lý Click bằng `holder.getBindingAdapterPosition()`:**
  * Không sử dụng biến `position` truyền từ tham số vì khi danh sách xóa hoặc chèn phần tử, biến `position` cũ có thể bị lệch (stale position).
  * Kiểm tra `pos != RecyclerView.NO_POSITION` để đảm bảo phần tử không nằm trong trạng thái đang bị xóa khỏi layout khi người dùng bấm vào.

---

### 3.5. Các phương thức quản lý dữ liệu danh sách
* **`public void setData(List<T> newData)`**:
  * Xóa sạch dữ liệu cũ (`this.dataList.clear()`).
  * Nếu `newData != null` thì thêm toàn bộ vào danh sách.
  * Gọi `notifyDataSetChanged()` để vẽ lại toàn bộ danh sách.
* **`public void addData(List<T> moreData)`**:
  * Thêm dữ liệu trang tiếp theo (Pagination / Phân trang).
  * Gọi `notifyItemRangeInserted(start, moreData.size())` để tạo hiệu ứng chèn mượt mà thay vì giật toàn màn hình.
* **`public void addItem(T item)`**:
  * Thêm 1 phần tử vào cuối danh sách và gọi `notifyItemInserted`.
* **`public void removeItem(int position)`**:
  * Kiểm tra biên an toàn `position >= 0 && position < this.dataList.size()`.
  * Xóa phần tử và kích hoạt animation biến mất bằng `notifyItemRemoved(position)`.
* **`public T getItem(int position)`**:
  * Lấy đối tượng an toàn theo chỉ mục với kiểm tra biên, trả về `null` nếu vượt ngưỡng.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    Setup["UI khởi tạo Adapter và setOnItemClickListener()"] --> SetData["Gọi adapter.setData(list)"]
    SetData --> ClearList["dataList.clear() -> dataList.addAll(list)"]
    ClearList --> Notify["notifyDataSetChanged()"]
    
    Notify --> CreateVH["onCreateViewHolder() -> inflateItemBinding()"]
    CreateVH --> BindVH["onBindViewHolder() -> bindData()"]
    
    BindVH --> UserClick{"Người dùng click vào Item"}
    UserClick --> CheckPos["Lấy pos = holder.getBindingAdapterPosition()"]
    CheckPos --> ValidPos{"pos != NO_POSITION && listener != null?"}
    ValidPos -->|Đúng| TriggerCallback["listener.onItemClick(item, pos)"]
    ValidPos -->|Sai| Ignore["Bỏ qua sự kiện click"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Tránh lỗi IndexOutOfBoundsException khi click:**
   * Trong các phiên bản RecyclerView cũ, lập trình viên thường dùng `getAdapterPosition()` (đã bị deprecated). Đoạn code này sử dụng `getBindingAdapterPosition()` kết hợp kiểm tra `RecyclerView.NO_POSITION`, ngăn ngừa hoàn toàn hiện tượng văng ứng dụng khi người dùng bấm nhanh vào phần tử đang có animation biến mất.
2. **Hiệu năng cập nhật danh sách:**
   * `setData` sử dụng `notifyDataSetChanged()` phù hợp với danh sách nhỏ hoặc nạp mới ban đầu. Khi cần so sánh danh sách lớn có sự thay đổi cục bộ, có thể mở rộng nâng cấp sang `DiffUtil.ItemCallback` hoặc `ListAdapter`.
