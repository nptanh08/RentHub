# 📅 BÁO CÁO CÔNG VIỆC - NGÀY 2 (DAY 2)
**Ngày thực hiện:** 27/10/2026  
**Dự án:** Ứng dụng Tìm kiếm & Thuê phòng trọ **RentHub**  
**Nền tảng:** Android Java (Native) | **Kiến trúc:** Single Activity + NavHostFragment  
**Package:** `com.project.homefinder`  

---

## 🎯 Mục tiêu Ngày 2
Chuyển đổi kiến trúc sang Single Activity theo yêu cầu, tạo mã nguồn và giao diện cho 2 màn hình đầu tiên (SCR_01: Splash Screen & SCR_02: Onboarding Carousel), xây dựng trọn bộ Vector Drawable chuẩn Material Design, và khắc phục lỗi biên dịch AGP 9.4.1.

---

## 🛠️ Các công việc đã hoàn thành

### 1. Kiến trúc Single Activity & Dependency Injection
* **Chuyển đổi hoàn toàn sang Single Activity:**
  * Ứng dụng chỉ sử dụng duy nhất `MainActivity` làm Container chứa `NavHostFragment`.
  * Toàn bộ các màn hình được xây dựng dưới dạng `Fragment`.
  * Định tuyến tập trung qua đồ thị điều hướng `res/navigation/nav_graph.xml`.
* **Khởi tạo Hilt Dependency Injection:**
  * `RentHubApplication.java`: Lớp ứng dụng toàn cục đánh dấu `@HiltAndroidApp` và đăng ký trong `AndroidManifest.xml`.
  * `core/di/AppModule.java`: Cung cấp `@Singleton SharedPreferences` lưu trữ trạng thái khởi động, cache vai trò người dùng.
  * `core/di/FirebaseModule.java`: Cung cấp `@Singleton FirebaseAuth`, `FirebaseFirestore`, `FirebaseStorage`.
* **Định tuyến `nav_graph.xml`:**
  * Điểm bắt đầu (Start Destination): `splashFragment`.
  * Các node màn hình: `splashFragment` ➔ `onboardingFragment` ➔ `homeFragment`.

---

### 2. Màn hình SCR_01: Màn hình chào (Splash Screen)
* **Giao diện (`fragment_splash.xml`):**
  * Thiết kế chính xác theo nguyên mẫu HTML.
  * Logo Card bo góc nổi bật với biểu tượng RentHub.
  * Tên ứng dụng `RentHub` và câu Slogan: *"Nền tảng tìm trọ thông minh, an tâm & nhanh chóng"*.
  * 3 thẻ huy hiệu cam kết: *"Phòng thật"*, *"Giá chuẩn"*, *"Nhanh chóng"*.
  * Thanh loading tiến trình xoay nhẹ nhàng và thông tin phiên bản `Phiên bản 1.0.0`.
* **Mã nguồn Logic (`SplashFragment.java`):**
  * Sử dụng `Handler(Looper.getMainLooper())` tạo hiệu ứng chờ 2.0 giây.
  * Kiểm tra cờ `is_first_launch` trong `SharedPreferences`:
    * Nếu là lần mở đầu tiên ➔ Điều hướng tới `OnboardingFragment`.
    * Nếu đã xem Onboarding và đã đăng nhập Firebase Auth ➔ Vào thẳng `HomeFragment`.
    * Sử dụng `NavController.popBackStack()` để loại bỏ màn Splash khỏi ngăn xếp (Stack), tránh việc người dùng bấm phím Back bị quay lại màn Splash.

---

### 3. Màn hình SCR_02: Giới thiệu tính năng (Onboarding Carousel)
* **Giao diện & Cấu trúc:**
  * `fragment_onboarding.xml`: Gồm nút *"Bỏ qua"* (Skip) ở góc trên, vùng trình chiếu `ViewPager2`, dải chỉ báo chấm tròn (Dots Indicator), nút kêu gọi hành động (CTA Button) và cam kết an toàn *"Bảo vệ quyền lợi người thuê trọ 100%"*.
  * `item_onboarding_slide.xml`: Layout cho từng slide trình chiếu với hình ảnh minh họa lớn và thẻ nổi (Floating Badge) như *"100% Xác thực"*, *"Bán kính 2km"*.
* **Mã nguồn Logic (`OnboardingFragment.java`, `OnboardingAdapter.java`, `OnboardingSlide.java`):**
  * Cung cấp 3 slide giới thiệu tính năng cốt lõi:
    1. *Tìm phòng trọ ưng ý dễ dàng* (Xác thực thực tế, xem ảnh 360).
    2. *Vị trí chính xác quanh bạn* (Lọc theo bán kính, gần trường học/công sở).
    3. *Đặt lịch & Ký hợp đồng an toàn* (Không trung gian, thông tin minh bạch).
  * Lắng nghe sự kiện `OnPageChangeCallback`:
    * Tự động cập nhật thanh chấm tròn đổi màu và kích thước (`bg_indicator_active.xml` vs `bg_indicator_inactive.xml`).
    * Slide 1 & 2 hiển thị nút *"Tiếp tục"*.
    * Slide 3 chuyển sang nút *"Bắt đầu ngay"*.
  * Xử lý lưu `is_first_launch = false` vào `SharedPreferences` khi hoàn tất hoặc bấm "Bỏ qua" để lần sau mở app không lặp lại Onboarding.

---

### 4. Thu thập & Xây dựng Bộ 53 Vector Drawable chuẩn Android
Toàn bộ các biểu tượng SVG được chuyển đổi thành XML Vector Drawable trong thư mục `app/src/main/res/drawable/`:

1. **Thanh điều hướng chính:** `ic_nav_home.xml`, `ic_nav_favorite.xml`, `ic_nav_calendar.xml`, `ic_nav_profile.xml`.
2. **Tiện ích phòng trọ (11 tiện ích):** `ic_wifi.xml`, `ic_ac.xml` (Điều hòa), `ic_heater.xml` (Nóng lạnh), `ic_fridge.xml` (Tủ lạnh), `ic_washer.xml` (Máy giặt), `ic_kitchen.xml` (Kệ bếp), `ic_balcony.xml` (Ban công), `ic_parking.xml` (Bãi xe), `ic_stairs.xml` (Thang máy), `ic_key.xml` (Khóa vân tay), `ic_security.xml` (Bảo vệ 24/7).
3. **Tìm kiếm, Bản đồ & Tương tác:** `ic_search.xml`, `ic_filter.xml`, `ic_location_pin.xml`, `ic_phone_call.xml`, `ic_chat.xml`, `ic_heart_filled.xml`, `ic_heart_outline.xml`, `ic_star.xml`, `ic_share.xml`.
4. **Form Nhập liệu & Xác thực:** `ic_arrow_back.xml`, `ic_mail.xml`, `ic_lock.xml`, `ic_person.xml`, `ic_phone.xml`, `ic_visibility.xml`, `ic_visibility_off.xml`, `ic_clear.xml`, `ic_check_circle.xml`.
5. **Chủ trọ, Quản trị & Media:** `ic_camera.xml`, `ic_image_add.xml`, `ic_add.xml`, `ic_edit.xml`, `ic_delete.xml`, `ic_logout.xml`, `ic_settings.xml`.

---

### 5. Khắc phục lỗi tương thích Android Gradle Plugin (AGP) 9.4.1
* **Lỗi phát sinh:** `com.android.builder.errors.EvalIssueException: The option 'android.enableLegacyVariantApi' is deprecated. It was removed in version 9.0 of the Android Gradle plugin.`
* **Nguyên nhân:** Cấu hình cũ `android.enableLegacyVariantApi=true` trong file `gradle.properties` bị AGP 9.0+ từ chối và chặn build.
* **Cách xử lý:** Đã xóa bỏ hoàn toàn các cờ không còn hỗ trợ khỏi `gradle.properties`.
* **Kết quả nghiệm thu:** Chạy lệnh `./gradlew :app:compileDebugSources --no-daemon`:
  ```text
  BUILD SUCCESSFUL in 2m 38s
  11 actionable tasks: 1 executed, 10 up-to-date
  ```
  Biên dịch thành công 100%, không còn lỗi nào.

---

## 📌 Kết quả đạt được trong Ngày 2
* Hoàn thành trọn vẹn 2 màn hình đầu tiên (Splash + Onboarding) chạy trên mô hình Single Activity.
* Đầy đủ bộ icon tài nguyên đồ họa cho toàn bộ 15 màn hình tiếp theo.
* Hệ sinh thái build Gradle đã được tối ưu hóa, sẵn sàng phát triển luồng tiếp theo.
