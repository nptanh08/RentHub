# 📅 BÁO CÁO CÔNG VIỆC - NGÀY 4 (DAY 4)
**Ngày thực hiện:** 29/10/2026  
**Dự án:** Ứng dụng Tìm kiếm & Thuê phòng trọ **RentHub**  
**Nền tảng:** Android Java (Native) | **Kiến trúc:** Enterprise Clean MVVM + Single Activity  
**Package:** `com.project.homefinder`  

---

## 🎯 Mục tiêu Ngày 4
Xây dựng hoàn chỉnh giao diện **SCR_06: Màn hình Trang chủ Khách thuê (Tenant Home Screen)** chuẩn Material 3 dựa trên bản thiết kế HTML/Tailwind và Mockup Mobile của RentHub:
1. **Thanh vị trí & Tiêu đề:** Hiển thị vị trí gần Đại học Kinh doanh & Công nghệ (HUBT) + Chuông thông báo có chấm đỏ unread.
2. **Thanh Tìm kiếm nhanh:** Ô nhập tìm kiếm đường/trường/quận + Nút mở bộ lọc nâng cao (`ic_tune`).
3. **Danh mục loại phòng:** Thanh cuộn ngang (`RecyclerView` Horizontal) gồm 5 danh mục: Tất cả, Phòng trọ, Chung cư mini, Căn hộ, Ở ghép.
4. **Banner Chiến dịch Ưu đãi Tân sinh viên HUBT:** Thẻ bo góc gradient từ Xanh dương (`#005EA4`) sang Tím (`#4858AB`), huy hiệu "Ưu đãi tân sinh viên", "Mùa tựu trường", "Giảm 10% tháng đầu" và nút "Xem ngay".
5. **Section 1 - Phòng mới đăng:** Thanh cuộn ngang (`RecyclerView` Horizontal) thẻ tỷ lệ 16:10, nhãn giá tối màu, nút tim yêu thích, khoảng cách HUBT và diện tích/tiện ích.
6. **Section 2 - Gợi ý cho bạn:** Danh sách thẻ dọc (`RecyclerView` Vertical) tỷ lệ 16:9, huy hiệu "Đã xác thực", giá thuê, chip tiện ích (Gác lửng, Điều hòa,...), đánh giá sao và phương tiện di chuyển (Đi bộ / Đi xe).
7. **Thanh Điều hướng Dưới đáy (Bottom Navigation Bar):** 4 Tab chuẩn: Trang chủ (Active), Yêu thích, Lịch hẹn, Tài khoản.
8. **Placeholder Hình ảnh Trọ:** Bộ Vector Drawable chuyên dụng làm hình mẫu tạm thời theo yêu cầu.

---

## 🛠️ Các công việc đã hoàn thành

### 1. Mô hình Dữ liệu (Models)
* [`Category.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/Category.java): Model danh mục loại phòng (id, name, iconRes, isSelected).
* [`Room.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/Room.java): Model phòng trọ chuẩn Data Dictionary (id, title, price, area, address, distanceFromHubt, category, highlightTag, amenities, isVerified, isFavorite, rating, reviewCount, commuteType).

---

### 2. Tầng ViewModel & Adapter
* [`HomeViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeViewModel.java):
  * Khởi tạo và quản lý LiveData: `categories`, `featuredRooms`, `recommendedRooms`.
  * Hỗ trợ lọc danh sách theo danh mục (Filter by Category) và tìm kiếm theo từ khóa thời gian thực (Filter by Keyword).
* [`CategoryAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/CategoryAdapter.java): Adapter cuộn ngang danh mục, hỗ trợ chuyển đổi trạng thái chọn viền xanh / nền trắng.
* [`FeaturedRoomAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/FeaturedRoomAdapter.java): Adapter phòng mới đăng dạng thẻ ngang, tương tác nút tim yêu thích.
* [`RecommendedRoomAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/RecommendedRoomAdapter.java): Adapter gợi ý phòng dạng thẻ dọc với huy hiệu xác thực và đánh giá sao.

---

### 3. Tầng Giao diện (Layout XML & Vector Drawables)
* **Chuẩn hóa 100% bằng ConstraintLayout phẳng (Flat View Hierarchy):**
  * [`item_category_chip.xml`](file:///d:/HUBT/BT_nhom/app/src/main/res/layout/item_category_chip.xml): Thẻ chip danh mục căn chỉnh phẳng bằng constraints.
  * [`item_room_featured.xml`](file:///d:/HUBT/BT_nhom/app/src/main/res/layout/item_room_featured.xml): Thẻ phòng tỷ lệ `app:layout_constraintDimensionRatio="16:10"`, neo badge giá, tim yêu thích, khoảng cách HUBT trực tiếp không cần `FrameLayout`.
  * [`item_room_recommendation.xml`](file:///d:/HUBT/BT_nhom/app/src/main/res/layout/item_room_recommendation.xml): Thẻ gợi ý tỷ lệ `app:layout_constraintDimensionRatio="16:9"` phẳng hoàn toàn, neo badge xác thực, giá thuê, hàng tiện ích và footer đánh giá/khoảng cách.
* **Giao diện Trang chủ:**
  * [`fragment_home.xml`](file:///d:/HUBT/BT_nhom/app/src/main/res/layout/fragment_home.xml): Tối ưu bằng `ConstraintLayout` gốc, phân phối không gian `0dp` (`match_constraint`) giữa TopAppBar và BottomNavBar, loại bỏ hoàn toàn RelativeLayout lồng nhau.
* **Bộ Vector Drawables bổ sung:**
  * `ic_notifications.xml`, `ic_expand_more.xml`, `ic_tune.xml`, `ic_sparkle.xml`, `ic_cottage.xml`, `ic_domain.xml`, `ic_groups.xml`, `ic_square_foot.xml`, `ic_directions_walk.xml`, `ic_directions_bike.xml`, `ic_chevron_right.xml`, `placeholder_room.xml`.
  * Background shapes: `bg_banner_gradient.xml`, `bg_chip_selected.xml`, `bg_chip_unselected.xml`, `bg_badge_price_dark.xml`, `bg_badge_distance.xml`, `bg_badge_verified.xml`, `bg_tag_chip.xml`, `bg_badge_secondary_fixed.xml`.

---

### 4. Tầng Dữ liệu & Cloud Backend (Firebase Firestore & Cloudinary)
* **Tích hợp Media Cloudinary:**
  * Tải 24 bức ảnh thực tế của phòng trọ lên tài khoản Cloudinary chính thức (`qkafpqwk`) với Unsigned preset `renthub_preset`.
  * Cấu hình [CloudinaryHelper.java](file:///D:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/util/CloudinaryHelper.java) phục vụ upload ảnh phía ứng dụng.
* **Cơ sở dữ liệu Cloud Firestore:**
  * Đẩy thành công 8 phòng trọ mẫu thực tế quanh khu vực ĐH HUBT (Vĩnh Tuy, Minh Khai, Lạc Trung, Kim Ngưu, Tam Trinh, Dương Văn Bé) lên collection `/rooms` (`room_001` đến `room_008`).
  * Khởi tạo tài khoản Chủ trọ chuẩn mẫu tại Firestore `/users/landlord_001` (Cô Hoàng Thị Lan - `chutro@renthub.com`).
  * Bổ sung tọa độ GPS Map chính xác (`latitude`, `longitude`) cho toàn bộ 8 phòng trọ và trường HUBT (`20.998327, 105.877832`).
  * Thêm hàm `getGoogleMapsUrl()` trong `Room.java` sẵn sàng cho tính năng điều hướng 1 chạm qua Google Maps.
* **Tầng Repository & Dagger Hilt:**
  * [RoomRepository.java](file:///D:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepository.java) & [RoomRepositoryImpl.java](file:///D:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepositoryImpl.java): Thực hiện truy vấn dữ liệu từ Firestore, tích hợp cơ chế Offline Fallback từ 75 ảnh trong `assets/sample_rooms/`.
  * [RepositoryModule.java](file:///D:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/RepositoryModule.java): Liên kết Hilt Dependency Injection.
  * [HomeViewModel.java](file:///D:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeViewModel.java): Kết nối trực tiếp dữ liệu Realtime từ Firestore.

---

### 5. Kết quả nghiệm thu (Build Verification)
* Chạy lệnh kiểm tra biên dịch:
  ```bash
  .\gradlew.bat :app:compileDebugSources --no-daemon
  ```
* **Kết quả:** **`BUILD SUCCESSFUL in 55s`** (100% không lỗi).
