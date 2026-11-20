# 📄 Giải Thích Mã Nguồn: OnboardingFragment.java

**Đường dẫn file code:** [`OnboardingFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/onboarding/OnboardingFragment.java)  
**Package:** `com.project.homefinder.feature.auth.onboarding`  
**Màn hình:** SCR_02 - Màn hình Giới thiệu tính năng (Onboarding Slider)  
**Layout XML tương ứng:** `res/layout/fragment_onboarding.xml`  
**Annotation:** `@AndroidEntryPoint` (Dagger Hilt)  

---

## 🎯 1. Vai Trò & Mục Đích (Overview 5W1H)
* **What (Chức năng chính):** Quản lý trình chiếu 3 trang slide giới thiệu giá trị cốt lõi của RentHub (Tìm phòng gần trường HUBT < 2km, giá cả minh bạch không phụ phí ẩn, đặt lịch hẹn an tâm trực tiếp với chủ trọ), đồng bộ thanh chỉ số trang (Dots Indicator) và điều hướng sang màn hình Đăng nhập.
* **Who (Ai sử dụng):** Tân sinh viên trường HUBT hoặc người dùng lần đầu cài đặt ứng dụng.
* **Where (Ngữ cảnh):** Được mở sau `SplashFragment` khi biến `is_first_launch == true`. Gọi `OnboardingAdapter` để nạp dữ liệu vào `ViewPager2` và lưu cờ vào `SharedPreferences`.
* **Why (Mục đích):** Giúp người dùng nắm bắt nhanh các ưu điểm nổi bật và tạo ấn tượng chuyên nghiệp trước khi bước vào đăng nhập/đăng ký.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`@Inject SharedPreferences sharedPreferences`**:
  * **Kiểu dữ liệu:** `SharedPreferences` (tiêm từ `AppModule`).
  * **Ý nghĩa:** Dùng để cập nhật cờ `"is_first_launch"` thành `false` khi người dùng hoàn thành hoặc bỏ qua giới thiệu, giúp các lần mở app sau không bị lặp lại màn hình này.
* **`private FragmentOnboardingBinding binding`**:
  * **Kiểu dữ liệu:** `FragmentOnboardingBinding` (sinh từ `fragment_onboarding.xml`).
  * **Ý nghĩa:** Truy cập trực tiếp các view: `viewPagerOnboarding`, `btnSkip`, `btnNextOrStart`, `dot1`, `dot2`, `dot3`.
* **`private OnboardingAdapter adapter`**:
  * **Kiểu dữ liệu:** `OnboardingAdapter`.
  * **Ý nghĩa:** Bộ chuyển đổi dữ liệu kết nối danh sách `slides` với giao diện từng trang của `ViewPager2`.
* **`private List<OnboardingSlide> slides`**:
  * **Kiểu dữ liệu:** `List<OnboardingSlide>` (`ArrayList`).
  * **Ý nghĩa:** Chứa danh sách 3 đối tượng mô hình dữ liệu slide bao gồm: link ảnh minh họa, huy hiệu tag, tiêu đề và nội dung mô tả chi tiết.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Phương thức `setupSlideData()`
* **Nhiệm vụ:** Khởi tạo danh sách `slides = new ArrayList<>()` và thêm 3 slide với nội dung thực tế:
  * **Slide 1:** Tag *"Bán kính 2km"* - Tiêu đề *"Tìm trọ gần bạn nhất"*.
  * **Slide 2:** Tag *"Tiết kiệm chi phí"* - Tiêu đề *"Giá cả minh bạch"*.
  * **Slide 3:** Tag *"Chủ trọ uy tín"* - Tiêu đề *"Đặt lịch hẹn an tâm"*.

### 3.2. Phương thức `setupViewPager()` & Sự kiện trượt trang
```java
binding.viewPagerOnboarding.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
    @Override
    public void onPageSelected(int position) {
        super.onPageSelected(position);
        updateIndicators(position);

        if (position == slides.size() - 1) {
            binding.btnNextOrStart.setText("Bắt đầu ngay");
        } else {
            binding.btnNextOrStart.setText("Tiếp tục");
        }
    }
});
```
* **`onPageSelected(int position)`:** Được kích hoạt mỗi khi người dùng vuốt tay sang trái/phải để đổi trang slide.
* **`updateIndicators(position)`:** Gọi hàm cập nhật lại kích thước và màu sắc của 3 dấu chấm tròn tương ứng với trang hiện tại.
* **Cấu trúc rẽ nhánh đổi nút bấm (`if / else`):**
  * Nếu `position == slides.size() - 1` (đang ở trang slide cuối cùng): Đổi text của nút bấm `btnNextOrStart` thành **"Bắt đầu ngay"** để người dùng biết bước tiếp theo là vào app.
  * Nếu đang ở trang 0 hoặc 1: Giữ nguyên text nút là **"Tiếp tục"**.

### 3.3. Phương thức `updateIndicators(int activePosition)` & `updateSingleDot()`
```java
private void updateSingleDot(View dot, boolean isActive) {
    LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) dot.getLayoutParams();
    if (isActive) {
        params.width = (int) (24 * getResources().getDisplayMetrics().density);
        dot.setBackgroundResource(R.drawable.bg_indicator_active);
    } else {
        params.width = (int) (8 * getResources().getDisplayMetrics().density);
        dot.setBackgroundResource(R.drawable.bg_indicator_inactive);
    }
    dot.setLayoutParams(params);
}
```
* **Hiệu ứng chuyển động (Animation Effect):** Khi một dấu chấm chuyển sang trạng thái `isActive == true`, chiều rộng của nó được kéo dãn từ `8dp` thành thanh viên thuốc dài `24dp` và đổi sang màu xanh thương hiệu `bg_indicator_active`. Dấu chấm cũ tự động thu ngắn lại về `8dp` màu xám.

### 3.4. Phương thức `setupListeners()` & `completeOnboarding()`
* `binding.btnSkip.setOnClickListener(v -> completeOnboarding())`: Bấm nút "Bỏ qua" góc trên bên phải lập tức kết thúc Onboarding.
* `binding.btnNextOrStart.setOnClickListener(...)`:
  * Nếu chưa đến trang cuối (`current < slides.size() - 1`): Tự động trượt sang trang kế tiếp bằng `setCurrentItem(current + 1, true)`.
  * Nếu đang ở trang cuối: Gọi `completeOnboarding()`.
* **`completeOnboarding()`:**
  * `sharedPreferences.edit().putBoolean("is_first_launch", false).apply()`: Lưu vĩnh viễn cờ đã xem Onboarding vào bộ nhớ máy.
  * `navController.navigate(R.id.action_onboarding_to_login)`: Chuyển sang màn hình Đăng nhập `LoginFragment`.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    Start["SplashFragment chuyển sang OnboardingFragment"] --> InitData["setupSlideData(): Nạp 3 slide"]
    InitData --> BindViewPager["setupViewPager(): Gán OnboardingAdapter"]
    BindViewPager --> DisplaySlide1["Hiển thị Slide 1: Dot 1 dãn dài 24dp, nút hiện 'Tiếp tục'"]
    
    DisplaySlide1 --> UserAction{"Người dùng tương tác"}
    UserAction -->|Vuốt trang / Bấm Tiếp tục| NextSlide["ViewPager chuyển sang Slide 2 & 3"]
    UserAction -->|Bấm Bỏ qua (Skip)| Finish["completeOnboarding()"]
    
    NextSlide --> CheckEnd{"Đã tới Slide cuối cùng?"}
    CheckEnd -->|Chưa| KeepNext["Nút giữ text 'Tiếp tục'"]
    CheckEnd -->|Đúng| ChangeBtn["Nút chuyển thành 'Bắt đầu ngay'"]
    ChangeBtn -->|Bấm Bắt đầu ngay| Finish
    
    Finish --> SavePref["sharedPreferences: is_first_launch = false"]
    SavePref --> NavLogin["navigate(action_onboarding_to_login) -> Chuyển sang Login"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Kiểm tra an toàn Fragment Lifecycle:**
   * Trong hàm `completeOnboarding()`, lệnh `if (!isAdded()) return;` đảm bảo không bị crash nếu người dùng bấm nút back nhanh đúng lúc đang kích hoạt chuyển trang.
2. **Kích thước mật độ điểm ảnh (Density Scaling):**
   * Trong hàm `updateSingleDot()`, kích thước phải được nhân với `density` (`24 * density`) để đảm bảo thanh dot hiển thị đúng tỷ lệ trên các màn hình có độ phân giải khác nhau (mdpi, hdpi, xxhdpi).
