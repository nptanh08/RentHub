# 📄 FavoritesFragment.java

**Đường dẫn file code:** [`feature/tenant/favorites/FavoritesFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/favorites/FavoritesFragment.java)  
**Package:** `com.project.homefinder.feature.tenant.favorites`  
**Phân loại:** Feature Tenant (SCR_13 - Tab 2 Bottom Navigation)  
**Layout XML tương ứng:** `res/layout/fragment_favorites.xml`  
**Kế thừa & Annotation:** `BaseFragment<FragmentFavoritesBinding>`, `@AndroidEntryPoint`  

---

🎯 **Mục đích tổng quát:**  
Màn hình Danh sách phòng trọ Yêu thích (Favorites Screen - SCR_13) là Tab thứ 2 trên thanh điều hướng Bottom Navigation của Khách thuê. Màn hình quản lý các phòng trọ mà người dùng đã lưu lại để theo dõi giá cả, tình trạng phòng (`Còn phòng` vs `Đã cho thuê`), hỗ trợ lọc nhanh bằng horizontal chips, sắp xếp theo giá hoặc thời gian lưu, và cung cấp các thao tác gọi điện trực tiếp (`ACTION_DIAL`), xem chi tiết phòng (`RoomDetailFragment`) hoặc hủy lưu với animation Snackbar hoàn tác. Khi danh sách trống, hiển thị Empty State kèm nút khám phá chuyển về Trang chủ.

---

## 📌 1. Tổng quan & Vị trí trong Kiến trúc

* **Vị trí trong dự án:** Nằm trong package `com.project.homefinder.feature.tenant.favorites`, thuộc tầng Presentation (Giao diện Khách thuê) theo mô hình MVVM và kiến trúc Single Activity.
* **Màn hình:** `SCR_13: Favorites` - Được điều hướng từ `HomeFragment` khi người dùng chạm vào Tab 2 ("Yêu thích") trên Bottom Navigation Bar qua Action `action_home_to_favorites`.
* **Kế thừa:** `BaseFragment<FragmentFavoritesBinding>`, tự động giải phóng ViewBinding khi `onDestroyView()`, hỗ trợ phương thức điều hướng an toàn `navigate()` và hiển thị Dialog xoay tròn `showLoading()`.
* **Annotation:** `@AndroidEntryPoint` giúp Dagger Hilt tiêm ViewModel và các phụ thuộc tự động.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* `private FavoritesViewModel viewModel;`:
  * **Kiểu dữ liệu:** `FavoritesViewModel`.
  * **Ý nghĩa:** ViewModel quản lý trạng thái dữ liệu danh sách phòng yêu thích, bộ đếm số lượng, bộ lọc danh mục và trạng thái sắp xếp.
* `private FavoritesAdapter adapter;`:
  * **Kiểu dữ liệu:** `FavoritesAdapter`.
  * **Ý nghĩa:** Adapter phụ trách kết nối dữ liệu danh sách phòng yêu thích vào `RecyclerView` với DiffUtil để cập nhật mượt mà khi xóa hoặc lọc.

---

## ⚙️ 3. Các Phương Thức & Logic Cốt Lõi (Methods & Logic)

### 3.1. Phương thức `inflateViewBinding`
```java
@Override
protected FragmentFavoritesBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
    return FragmentFavoritesBinding.inflate(inflater, container, false);
}
```
* **Nhiệm vụ:** Nạp layout XML `fragment_favorites.xml` thành ViewBinding và gắn vào container của NavHostFragment.

---

### 3.2. Phương thức `initView()` - Khởi tạo giao diện
```java
@Override
protected void initView() {
    viewModel = new ViewModelProvider(this).get(FavoritesViewModel.class);
    setupRecyclerView();
    setupBottomNav();
}
```
* **Nhiệm vụ:** Khởi tạo ViewModel từ `ViewModelProvider`, cấu hình `RecyclerView` với `FavoritesAdapter` và thiết lập thanh điều hướng Bottom Navigation.

---

### 3.3. Phương thức `setupRecyclerView()` - Cấu hình danh sách & xử lý sự kiện
* **Lắng nghe sự kiện:**
  * `onRoomClick(Room room)`: Đóng gói đối tượng `Room` vào `Bundle` với key `ARG_ROOM` và gọi `navigate(R.id.action_favorites_to_room_detail, bundle)` để mở màn hình chi tiết.
  * `onCallClick(Room room)`: Nếu phòng còn trống, mở Intent `ACTION_DIAL` với số điện thoại chủ trọ. Nếu phòng đã cho thuê, chuyển sang chế độ tìm phòng tương tự.
  * `onFavoriteToggle(Room room, int position)`: Hiển thị Dialog xác nhận bỏ lưu bằng `MaterialAlertDialogBuilder`, sau đó cập nhật qua `viewModel.removeFavorite()` và hiển thị `Snackbar` có nút "Hoàn tác".

---

### 3.4. Phương thức `setupFilterChips()` & `updateFilterChipsUI()`
* Quản lý 4 Horizontal Chips lọc nhanh:
  1. `Tất cả`: Hiển thị toàn bộ phòng đã lưu.
  2. `Còn phòng`: Chỉ hiển thị phòng có trạng thái `AVAILABLE`.
  3. `Gần trường HUBT`: Lọc phòng trong khu vực Vĩnh Tuy, Lĩnh Nam hoặc gần trường HUBT.
  4. `Giá dưới 3.5 tr`: Lọc các phòng có giá thuê $\le 3.500.000$ đ/tháng.
* Cập nhật màu sắc nền và kiểu chữ `BOLD` cho chip đang được chọn, đảm bảo tính trực quan cao.

---

## 🔄 4. Sơ Đồ Luồng Tương Tác (Sequence Diagram)

```mermaid
sequenceDiagram
    autonumber
    actor Tenant as Khách thuê
    participant FavFragment as FavoritesFragment
    participant FavVM as FavoritesViewModel
    participant Repo as RoomRepository
    participant Detail as RoomDetailFragment

    Tenant->>FavFragment: Chạm vào Tab 2 "Yêu thích"
    FavFragment->>FavVM: loadFavoriteRooms()
    FavVM->>Repo: getFavoriteRooms(callback)
    Repo-->>FavVM: Trả về danh sách 4 phòng mẫu
    FavVM-->>FavFragment: LiveData favoriteRooms cập nhật
    FavFragment->>FavFragment: Render thẻ phòng qua FavoritesAdapter
    Tenant->>FavFragment: Chạm vào nút "Chi tiết →"
    FavFragment->>Detail: navigate(R.id.action_favorites_to_room_detail, bundle)
```

---

## 🛡️ 5. Edge Cases & Tối Ưu Hóa

* **Danh sách yêu thích trống (Empty State):** Khi người dùng chưa lưu phòng nào hoặc đã bỏ lưu hết, giao diện ẩn `RecyclerView` và hiển thị `layoutEmptyState` với minh họa icon và nút "Khám phá phòng ngay" đưa về `HomeFragment`.
* **Phòng đã cho thuê (`RENTED`):** Tự động chuyển đổi giao diện badge thành `⚪ Đã cho thuê` và đổi nút thành "Phòng tương tự" cùng "Xem lại →", tránh tình trạng người dùng gọi điện cho chủ phòng đã hết chỗ.
* **Hoàn tác khi bỏ lưu:** Tích hợp `Snackbar.make(...).setAction("Hoàn tác", ...)` cho phép người dùng khôi phục lại phòng vừa xóa mà không cần tìm lại.
