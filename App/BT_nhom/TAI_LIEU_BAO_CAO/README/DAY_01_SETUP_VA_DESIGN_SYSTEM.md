# 📅 BÁO CÁO CÔNG VIỆC - NGÀY 1 (DAY 1)
**Ngày thực hiện:** 26/10/2026  
**Dự án:** Ứng dụng Tìm kiếm & Thuê phòng trọ **RentHub**  
**Nền tảng:** Android Java (Native) | **Kiến trúc:** MVVM + Single Activity  
**Package:** `com.project.homefinder`  

---

## 🎯 Mục tiêu Ngày 1
Khởi tạo cấu trúc dự án, thống nhất tài liệu phân tích nghiệp vụ (SRS, ERD, Data Dictionary, Test Cases), thiết lập toàn bộ Design System (tokens màu sắc, kích thước, giao diện) và cấu hình hệ thống build Gradle.

---

## 🛠️ Các công việc đã hoàn thành

### 1. Tài liệu Đặc tả Kỹ thuật & Nghiệp vụ (SRS & Database)
* **Phân tích 3 vai trò (Roles):**
  * **Khách thuê (Tenant):** Tìm kiếm, lọc theo tiêu chí, xem chi tiết phòng, lưu yêu thích, đặt lịch xem phòng, đánh giá chủ trọ.
  * **Chủ trọ (Landlord):** Đăng tin cho thuê, quản lý danh sách phòng, duyệt/hủy lịch hẹn xem phòng, cập nhật trạng thái phòng (Còn trống / Đã thuê).
  * **Quản trị viên (Admin):** Quản lý người dùng, duyệt/từ chối bài đăng vi phạm, xem thống kê hệ thống.
* **Mô hình Dữ liệu (Cloud Firestore ERD):**
  * `users`: `userId`, `email`, `fullName`, `phoneNumber`, `role`, `avatarUrl`, `createdAt`
  * `rooms`: `roomId`, `landlordId`, `title`, `description`, `price`, `deposit`, `area`, `address`, `district`, `city`, `latitude`, `longitude`, `images`, `amenities`, `status`, `viewCount`, `createdAt`
  * `appointments`: `appointmentId`, `roomId`, `tenantId`, `landlordId`, `appointmentDate`, `appointmentTime`, `note`, `status`, `createdAt`
  * `reviews`: `reviewId`, `roomId`, `tenantId`, `rating`, `comment`, `createdAt`
* **Mock Data & Test Cases:** Soạn thảo 5 bản ghi mẫu JSON cho từng collection và 8 bộ Test Case kiểm thử chức năng.

---

### 2. Thiết lập Hệ thống Design System (Resource Tokens)
Toàn bộ mã màu, khoảng cách và giao diện được định nghĩa theo chuẩn Material Design 3 tại `app/src/main/res/values/`:

* **Bảng màu hệ thống (`colors.xml`):**
  * Màu chủ đạo (Primary): `#1E88E5` (Xanh dương hiện đại)
  * Màu phụ (Secondary / Accent): `#FF6F00` (Cam tạo điểm nhấn)
  * Màu nền (Background): `#F8F9FA` (Sáng sủa, sạch sẽ)
  * Trạng thái phòng:
    * `status_available`: `#4CAF50` (Còn trống - Xanh lá)
    * `status_pending`: `#FF9800` (Chờ duyệt - Cam)
    * `status_rejected`: `#F44336` (Từ chối - Đỏ)
    * `status_rented`: `#9E9E9E` (Đã thuê - Xám)
  * Tương tác: `rating_star` (`#FFC107` - Vàng sao), `favorite_red` (`#E91E63` - Tim đỏ).
* **Khoảng cách & Kích thước (`dimens.xml`):**
  * Spacing chuẩn: `space_xs (4dp)`, `space_sm (8dp)`, `space_md (16dp)`, `space_lg (24dp)`, `space_xl (32dp)`.
  * Corner radius bo góc: `radius_sm (8dp)`, `radius_md (12dp)`, `radius_lg (16dp)`, `radius_full (9999dp)`.
  * Typography text size: `text_xs (11sp)` đến `text_display (32sp)`.
* **Themes giao diện (`themes.xml` & `values-night/themes.xml`):**
  * Kế thừa: `Theme.Material3.DayNight.NoActionBar`.
  * Cấu hình thanh trạng thái sáng (`windowLightStatusBar = true`) đồng bộ với nền app.

---

### 3. Cấu hình Gradle & Thư viện (Version Catalog)
* **Quản lý tập trung qua `gradle/libs.versions.toml`:**
  * Android Gradle Plugin: `9.4.1`
  * Gradle Wrapper: `9.6.0`
  * Dagger Hilt (Dependency Injection): `2.59.2`
  * Firebase BoM: `33.7.0` (`firebase-auth`, `firebase-firestore`, `firebase-storage`)
  * Jetpack Navigation Component: `2.8.5` (`navigation-fragment`, `navigation-ui`)
  * Jetpack UI: `appcompat 1.8.0`, `material 1.14.0`, `constraintlayout 2.2.2`, `viewpager2 1.1.0`, `recyclerview 1.4.0`, `cardview 1.0.0`
  * Image Loading & Utils: `glide 4.16.0`, `gson 2.11.0`, `circleimageview 3.1.0`
  * Google Maps & Location: `play-services-maps 19.0.0`, `play-services-location 21.3.0`
* **Kích hoạt ViewBinding:** Bật `buildFeatures.viewBinding = true` trong `app/build.gradle.kts`.
* **Firebase Configuration:** Thêm file `app/google-services.json` chuẩn package `com.project.homefinder`.

---

## 📌 Kết quả đạt được trong Ngày 1
* Dự án sẵn sàng về mặt tài liệu, kiến trúc dữ liệu và Design Tokens.
* Không còn code rác thừa, các thư viện cần thiết đã sẵn sàng tải về.
