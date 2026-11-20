# 📋 Kế Hoạch Triển Khai: SCR_09 (Room Detail) & SCR_10 (Gallery Ảnh)

**Mã công việc:** D6 (Sprint Task D6)  
**Tên tính năng:** Màn hình Chi tiết phòng trọ (`SCR_09: Room Detail`) & Trình xem bộ sưu tập ảnh toàn màn hình (`SCR_10: Gallery Ảnh`)  
**Mục tiêu:** Xây dựng giao diện bám sát 100% bản thiết kế HTML Mockup, hoàn thiện trải nghiệm xem ảnh, kiểm tra bảng chi phí minh bạch, định vị bản đồ và nút gọi điện trực tiếp cho chủ trọ.

---

## 🎯 Phase 0: Phân Tích 5W1H & Đánh Giá Tác Động (Impact Analysis)

1. **What:** 
   - `SCR_09 (Room Detail)`: Màn hình chi tiết toàn diện của phòng trọ: Slider ảnh phòng với số đếm (1/5) và dot indicators, thông tin giá & cọc, thẻ 3 chỉ số (diện tích, tầng, sức chứa), bảng chi phí chi tiết (tiền phòng, điện, nước, dịch vụ chung, cọc), lưới tiện ích, bản đồ mini & khoảng cách, thẻ chủ trọ (avatar, tên, tỉ lệ phản hồi), và thanh nút cố định đáy màn hình (Gọi chủ nhà & Đặt lịch xem).
   - `SCR_10 (Gallery Ảnh)`: Trình xem ảnh toàn màn hình (Fullscreen Photo Gallery) nền đen, hỗ trợ vuốt chuyển ảnh mượt mà, hiển thị số thứ tự ảnh (`Ảnh X/Y`) và nút quay lại.
2. **Why:** Cung cấp thông tin trực quan, minh bạch và đầy đủ nhất giúp người thuê ra quyết định nhanh chóng và liên hệ ngay với chủ nhà qua cuộc gọi hoặc đặt lịch xem phòng.
3. **Who:** `TENANT` (Khách thuê) xem thông tin và liên hệ với `LANDLORD` (Chủ trọ).
4. **Where:**
   - Model: `core.data.model.Room.java`
   - Repository: `core.data.repository.RoomRepositoryImpl.java`
   - Feature: `feature.tenant.detail`
     - `RoomDetailActivity.java`
     - `ImageSliderAdapter.java`
     - `ImageGalleryActivity.java`
     - `GalleryPagerAdapter.java`
   - Layout XML:
     - `activity_room_detail.xml`
     - `item_image_slider.xml`
     - `activity_image_gallery.xml`
     - `item_gallery_image.xml`
   - Manifest: `AndroidManifest.xml`
   - Navigation Linking: `HomeFragment.java`, `SearchFragment.java`
5. **When:** Được kích hoạt khi người dùng nhấn vào bất kỳ thẻ phòng nào trên Trang chủ (`HomeFragment`) hoặc Tìm kiếm (`SearchFragment`).
6. **How:** MVVM, ViewBinding, ViewPager2, Glide, Material 3, Android Intent (`ACTION_DIAL`, `ACTION_SEND`, `ACTION_VIEW`).

---

## 📝 Phase 1: Danh Sách Công Việc Cụ Thể (Atomic Tasks)

- [ ] **Task 1: Cập nhật Model & Repository:**
  - Cập nhật `Room.java` bổ sung các trường chi tiết: `floor`, `capacity`, `electricityPrice`, `waterPrice`, `serviceFee`, `landlordName`, `landlordPhone`, `landlordAvatar`, `landlordResponseRate`, và danh sách 5 ảnh mẫu chất lượng cao.
  - Cập nhật `RoomRepositoryImpl.java` nạp dữ liệu phong phú cho 8 phòng trọ mẫu.
- [ ] **Task 2: Xây dựng Layout XML:**
  - `item_image_slider.xml`: Layout cho từng trang ảnh trong ViewPager2 slider.
  - `activity_room_detail.xml`: Layout chi tiết phòng trọ chuẩn Material 3 bám sát 100% Tailwind HTML mockup.
  - `item_gallery_image.xml`: Layout hiển thị ảnh phóng to toàn màn hình.
  - `activity_image_gallery.xml`: Layout trình xem ảnh toàn màn hình SCR_10.
- [ ] **Task 3: Triển khai Code Adapter:**
  - `ImageSliderAdapter.java`: Quản lý nạp ảnh slider, lắng nghe click mở SCR_10 Gallery.
  - `GalleryPagerAdapter.java`: Quản lý hiển thị ảnh phóng to toàn màn hình trong SCR_10.
- [ ] **Task 4: Triển khai Activity:**
  - `RoomDetailActivity.java`: Logic hiển thị đầy đủ dữ liệu phòng, slider tự động đếm trang `X/Y`, toggle like trái tim, chia sẻ tin đăng, gọi chủ nhà qua `ACTION_DIAL`, đặt lịch xem phòng qua Dialog & Toast.
  - `ImageGalleryActivity.java`: Logic toàn màn hình, chuyển ảnh, hiển thị chỉ số trang.
- [ ] **Task 5: Đăng ký Manifest & Liên kết Giao diện:**
  - Khai báo 2 Activity trong `AndroidManifest.xml`.
  - Kết nối sự kiện click item tại `HomeFragment.java` và `SearchFragment.java` để mở `RoomDetailActivity`.
- [ ] **Task 6: Viết Tài Liệu Chi Tiết Mã Nguồn:**
  - Tạo các file `.md` giải thích biến, phương thức và sơ đồ Mermaid trong `DOCS/feature/tenant/detail/`.
- [ ] **Task 7: Build & Kiểm Thử Pass 100%:**
  - Chạy biên dịch kiểm tra `compileDebugJavaWithJavac`, bảo đảm không có lỗi cú pháp hoặc xung đột tài nguyên.
