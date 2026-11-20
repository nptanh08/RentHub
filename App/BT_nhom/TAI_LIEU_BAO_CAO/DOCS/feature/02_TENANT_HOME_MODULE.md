# 🏠 TẦNG FEATURE: TRANG CHỦ KHÁCH THUÊ (TENANT HOME MODULE)

Tài liệu này giải thích chi tiết mục đích, vai trò, cấu trúc giao diện và luồng dữ liệu trong gói `com.project.homefinder.feature.tenant.home`.

---

## 📌 Tổng quan Màn hình Trang chủ (SCR_06)
`HomeFragment` là giao diện trung tâm dành cho sinh viên HUBT và người đi thuê trọ. Màn hình được thiết kế theo phong cách hiện đại với cấu trúc phẳng 100% bằng `ConstraintLayout` lồng trong `ScrollView` mượt mà, bao gồm 5 phân khu chính:
1. **Header Chào mừng & Thông tin người dùng:** Hiển thị Avatar, Tên người dùng, Huy hiệu vai trò (`Khách tìm phòng` / `Chủ trọ`), Nút Đăng xuất và Nút Thông báo.
2. **Thanh Tìm kiếm nhanh (Search Bar trigger):** Chạm vào ô tìm kiếm hoặc nút Lọc sẽ chuyển tiếp mượt mà sang `SearchFragment` hoặc mở `FilterBottomSheet`.
3. **Danh mục loại phòng (Horizontal Category List):** Hiển thị 4 danh mục: Phòng khép kín, Chung cư mini, Căn hộ dịch vụ, Ở ghép.
4. **Phòng trọ Nổi bật (Featured Rooms Carousel):** Danh sách thẻ phòng dạng ngang bo góc lớn, hiển thị ảnh Cloudinary sắc nét, giá thuê, diện tích và huy hiệu "Chính chủ".
5. **Gợi ý dành riêng cho bạn (Recommended Rooms List):** Danh sách các phòng trọ gần HUBT (< 1.5km), giá sinh viên, hiển thị chi tiết số phòng ngủ, khoảng cách đi bộ/xe máy và đánh giá sao.

---

## 📑 Danh mục các File Code trong `feature.tenant.home`

| STT | Tên File | Vai trò | Mục đích chi tiết |
|:---:|---|---|---|
| 1 | [`HomeFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeFragment.java) | Controller Giao diện | Quản lý vòng đời UI, liên kết dữ liệu với ViewModel, điều hướng chuyển màn |
| 2 | [`HomeViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeViewModel.java) | State & Logic | Lấy dữ liệu phòng từ Repository, quản lý danh mục và thông tin người dùng |
| 3 | [`CategoryAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/CategoryAdapter.java) | Adapter Danh mục | Hiển thị các Chip/Pill danh mục phòng với hiệu ứng chọn (Selected State) |
| 4 | [`FeaturedRoomAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/FeaturedRoomAdapter.java) | Adapter Phòng Nổi bật | Đổ dữ liệu vào thẻ ngang lớn `item_featured_room.xml` kèm ảnh bo tròn |
| 5 | [`RecommendedRoomAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/RecommendedRoomAdapter.java) | Adapter Phòng Đề xuất | Đổ dữ liệu vào thẻ dọc `item_room_recommendation.xml` hiển thị khoảng cách tới HUBT |

---

## 🔍 Chi tiết từng Thành phần

### 1. [`HomeViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeViewModel.java)
* **Các luồng `LiveData` quản lý dữ liệu:**
  * `currentUser` (`LiveData<User>`): Thông tin người dùng đang đăng nhập lấy từ Firestore `/users/{uid}`.
  * `categories` (`LiveData<List<Category>>`): Danh sách 4 nhóm danh mục phòng.
  * `featuredRooms` (`LiveData<List<Room>>`): Danh sách các phòng trọ có đánh giá cao hoặc gắn cờ xác minh.
  * `recommendedRooms` (`LiveData<List<Room>>`): Danh sách các phòng trọ sinh viên gần trường HUBT.
* **Cơ chế lọc theo danh mục tức thì:** Khi người dùng bấm vào 1 danh mục (vd: "Chung cư mini"), hàm `filterByCategory(categoryId)` sẽ lọc lại danh sách phòng mà không cần tải lại toàn bộ trang.

---

### 2. [`HomeFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeFragment.java)
* **Cài đặt 3 RecyclerView độc lập:**
  * `rvCategories`: Dạng ngang (`LinearLayoutManager.HORIZONTAL`) dùng `CategoryAdapter`.
  * `rvFeatured`: Dạng ngang (`LinearLayoutManager.HORIZONTAL`) dùng `FeaturedRoomAdapter`.
  * `rvRecommended`: Dạng dọc (`LinearLayoutManager.VERTICAL`) dùng `RecommendedRoomAdapter`.
* **Xử lý Đăng xuất An toàn (`handleLogout`):**
  * Hiển thị hộp thoại xác nhận `MaterialAlertDialogBuilder`.
  * Khi người dùng đồng ý: Gọi `authRepository.logout()`, xóa token phiên trong `SharedPreferences`.
  * Điều hướng quay về `LoginFragment` và thiết lập `popUpTo(R.id.nav_graph, true)` để ngăn người dùng ấn nút Back quay lại trang chủ trái phép.

---

### 3. Bộ 3 Adapter hiển thị chuyên dụng
* Kế thừa từ [`BaseAdapter<T, VB>`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseAdapter.java) giúp code cực kỳ ngắn gọn, không phát sinh boilerplate code:
  * **Glide Image Loading:** Sử dụng thư viện `Glide` tải ảnh trực tiếp từ Cloudinary với hiệu ứng làm mờ placeholder và bo tròn góc ảnh `CenterCrop` + `RoundedCorners(24dp)`.
  * **Định dạng tiền tệ chuẩn:** Tự động gọi `room.getFormattedPrice()` để chuyển đổi `3500000` thành `3.500.000 đ/tháng`.
  * **Sự kiện Click:** Bắt sự kiện khi click vào phòng để chuẩn bị mở Màn hình Chi tiết phòng trọ (SCR_09).
