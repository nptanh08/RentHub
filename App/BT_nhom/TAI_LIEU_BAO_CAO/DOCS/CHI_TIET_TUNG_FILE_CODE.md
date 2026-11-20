# 📖 GIẢI THÍCH CHI TIẾT TỪNG FILE CODE TRONG DỰ ÁN RENTHUB
**Dự án:** Ứng dụng Tìm kiếm & Quản lý Thuê phòng trọ (**HomeFinder / RentHub**)  
**Ngôn ngữ:** Android Java (Native) | **Kiến trúc:** Enterprise MVVM + Single Activity  
**Package:** `com.project.homefinder`  

---

## 📌 MỤC LỤC TẤT CẢ 47 FILE CODE

### A. TẦNG KHỞI TẠO & HOẠT ĐỘNG CHÍNH (ROOT)
1. [`MainActivity.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/MainActivity.java)
2. [`RentHubApplication.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/RentHubApplication.java)

### B. TẦNG CỐT LÕI (CORE)
* **Gói Base (`core.base`):**
  3. [`BaseActivity.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseActivity.java)
  4. [`BaseFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseFragment.java)
  5. [`BaseViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseViewModel.java)
  6. [`BaseAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseAdapter.java)
* **Gói Dữ liệu Thực thể (`core.data.model`):**
  7. [`Room.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/Room.java)
  8. [`User.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/User.java)
  9. [`Category.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/Category.java)
  10. [`FilterCriteria.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/FilterCriteria.java)
  11. [`OnboardingSlide.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/OnboardingSlide.java)
* **Gói Xử lý Dữ liệu (`core.data.repository`):**
  12. [`AuthRepository.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/AuthRepository.java)
  13. [`AuthRepositoryImpl.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/AuthRepositoryImpl.java)
  14. [`RoomRepository.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepository.java)
  15. [`RoomRepositoryImpl.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepositoryImpl.java)
* **Gói Tiêm Phụ thuộc (`core.di`):**
  16. [`AppModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/AppModule.java)
  17. [`FirebaseModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/FirebaseModule.java)
  18. [`RepositoryModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/RepositoryModule.java)
* **Gói Tiện ích Dùng chung (`core.util`):**
  19. [`CloudinaryHelper.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/util/CloudinaryHelper.java)
  20. [`Resource.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/util/Resource.java)

### C. TẦNG TÍNH NĂNG (FEATURE)
* **Phân hệ Xác thực (`feature.auth`):**
  21. [`SplashFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/splash/SplashFragment.java)
  22. [`OnboardingFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/onboarding/OnboardingFragment.java)
  23. [`OnboardingAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/onboarding/OnboardingAdapter.java)
  24. [`LoginFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/login/LoginFragment.java)
  25. [`LoginViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/login/LoginViewModel.java)
  26. [`RegisterFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/register/RegisterFragment.java)
  27. [`RegisterViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/register/RegisterViewModel.java)
  28. [`ForgotPasswordFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ForgotPasswordFragment.java)
  29. [`ForgotPasswordViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ForgotPasswordViewModel.java)
  30. [`OtpVerificationFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/OtpVerificationFragment.java)
  31. [`ResetPasswordFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ResetPasswordFragment.java)
* **Phân hệ Khách tìm phòng (`feature.tenant`):**
  32. [`HomeFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeFragment.java)
  33. [`HomeViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeViewModel.java)
  34. [`CategoryAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/CategoryAdapter.java)
  35. [`FeaturedRoomAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/FeaturedRoomAdapter.java)
  36. [`RecommendedRoomAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/RecommendedRoomAdapter.java)
  37. [`SearchFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchFragment.java)
  38. [`SearchViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchViewModel.java)
  39. [`FilterBottomSheetDialogFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/FilterBottomSheetDialogFragment.java)
  40. [`RoomDetailFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/RoomDetailFragment.java)
  41. [`ImageSliderAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/ImageSliderAdapter.java)
  42. [`ImageGalleryFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/ImageGalleryFragment.java)
  43. [`GalleryPagerAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/GalleryPagerAdapter.java)
  44. [`MapSearchFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/map/MapSearchFragment.java)
  45. [`FavoritesFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/favorites/FavoritesFragment.java)
  46. [`FavoritesViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/favorites/FavoritesViewModel.java)
  47. [`FavoritesAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/favorites/FavoritesAdapter.java)

---

# 📖 PHẦN 1: TẦNG KHỞI TẠO (ROOT)

### 1. [`MainActivity.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/MainActivity.java)
* **Mục đích:** Là Activity duy nhất trong toàn bộ ứng dụng theo kiến trúc **Single Activity**. Đóng vai trò làm "vỏ chứa" (Host Container) để chứa `NavHostFragment`.
* **Kế thừa & Annotation:** Kế thừa [`BaseActivity<ActivityMainBinding>`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseActivity.java), đánh dấu `@AndroidEntryPoint` để Dagger Hilt có thể tiêm phụ thuộc vào Activity này.
* **Các phương thức chính:**
  * `inflateViewBinding(LayoutInflater)`: Nạp layout `activity_main.xml`.
  * `initView()`: Tìm `NavController` từ `NavHostFragment` để thiết lập luồng điều hướng giữa các màn hình.
  * `initListener()` & `initData()`: Sẵn sàng cấu hình thanh điều hướng đáy (BottomNavigationView) khi phát triển các module mở rộng.

### 2. [`RentHubApplication.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/RentHubApplication.java)
* **Mục đích:** Là lớp đại diện cho toàn bộ tiến trình ứng dụng (Application Level), chạy đầu tiên trước bất kỳ Activity nào khi người dùng mở app.
* **Kế thừa & Annotation:** Kế thừa `android.app.Application`, đánh dấu `@HiltAndroidApp` - đây là annotation bắt buộc kích hoạt Dagger Hilt sinh mã Dependency Injection toàn cục.
* **Các phương thức chính:**
  * `onCreate()`: Gọi `CloudinaryHelper.init(this)` để khởi tạo SDK Cloudinary 1 lần duy nhất ngay khi mở app, giúp các tính năng tải ảnh sau này hoạt động ngay mà không bị trễ.

---

# 📖 PHẦN 2: TẦNG CỐT LÕI (CORE)

## 🏗️ Gói Base (`core.base`)

### 3. [`BaseActivity.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseActivity.java)
* **Mục đích:** Lớp cha trừu tượng của Activity, gom toàn bộ mã lặp về ViewBinding, hiển thị Dialog Loading, hiển thị Toast và đóng bàn phím ảo.
* **Các phương thức chính:**
  * `onCreate(Bundle)`: Tự động gọi `inflateViewBinding()` ➔ `setContentView()` ➔ `initView()` ➔ `initListener()` ➔ `initData()`.
  * `showLoading(boolean show)`: Hiển thị hoặc ẩn một Dialog xoay tròn trong suốt khi gọi API mạng.
  * `hideKeyboard()`: Đóng bàn phím ảo bằng `InputMethodManager`.

### 4. [`BaseFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseFragment.java)
* **Mục đích:** Lớp cha của toàn bộ các màn hình Fragment. Quản lý ViewBinding, điều hướng Navigation và đặc biệt là **chống rò rỉ bộ nhớ (Memory Leak)**.
* **Các phương thức chính:**
  * `onCreateView(...)`: Khởi tạo `binding = inflateViewBinding(...)`.
  * `onViewCreated(...)`: Tuần tự gọi `initView()` ➔ `initListener()` ➔ `initData()`.
  * `onDestroyView()`: **Bắt buộc gán `binding = null`** để giải phóng bộ nhớ khi Fragment vào ngăn xếp BackStack.
  * `navigate(@IdRes int actionId)` & `popBackStack()`: Các hàm điều hướng an toàn bọc lại `NavController`.

### 5. [`BaseViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseViewModel.java)
* **Mục đích:** Lớp cha của toàn bộ các ViewModel. Quản lý trạng thái tải dữ liệu và thông báo lỗi.
* **Các biến & phương thức chính:**
  * `isLoading` (`LiveData<Boolean>`): Phát tín hiệu `true`/`false` để Fragment bật/tắt xoay vòng Loading.
  * `errorMessage` (`LiveData<String>`): Thông điệp lỗi khi gọi Firebase/API thất bại.
  * `successMessage` (`LiveData<String>`): Thông điệp thành công.
  * `setLoading()`, `setErrorMessage()`, `setSuccessMessage()`: Các hàm cập nhật an toàn bằng `.postValue()`.

### 6. [`BaseAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseAdapter.java)
* **Mục đích:** Lớp cha cho tất cả RecyclerView Adapter trong app (`CategoryAdapter`, `FeaturedRoomAdapter`, `RecommendedRoomAdapter`).
* **Các phương thức chính:**
  * `setData(List<T> newList)`: Gán danh sách mới và gọi `notifyDataSetChanged()`.
  * `addData(List<T> moreItems)`: Phục vụ phân trang (Load more).
  * `removeItem(int position)`: Xóa 1 phần tử kèm animation `notifyItemRemoved()`.
  * `setOnItemClickListener(listener)`: Bắt sự kiện người dùng chạm vào thẻ.

---

## 📋 Gói Mô hình Dữ liệu (`core.data.model`)

### 7. [`Room.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/Room.java)
* **Mục đích:** Thực thể đại diện cho 1 phòng trọ / căn hộ cho thuê trong cơ sở dữ liệu Cloud Firestore `/rooms`.
* **Các trường dữ liệu quan trọng:**
  * `id`, `landlordId`, `title`, `description`.
  * `price` (giá thuê VNĐ/tháng), `deposit` (tiền cọc), `area` (diện tích $m^2$).
  * `address` (địa chỉ chi tiết), `distanceFromHubt` (khoảng cách tới cổng trường HUBT: "600m", "1.2km").
  * `category`: Thuộc 1 trong các hằng số: `PHONG_TRO`, `CHUNG_CU_MINI`, `CAN_HO`, `O_GHEP`.
  * `images` & `imageUrl`: Danh sách URL ảnh thực tế lưu trữ trên Cloudinary.
  * `amenities`: Danh sách tiện ích (Điều hòa, Nóng lạnh, Gác lửng, Ban công, Thang máy...).
  * `latitude` & `longitude`: Tọa độ GPS phục vụ Google Maps định vị khoảng cách tới HUBT.
  * `isVerified`: Cờ phòng chính chủ đã kiểm duyệt.
  * `getFormattedPrice()` & `getFormattedArea()`: Phương thức tiện ích tự động định dạng `3.500.000 đ/tháng` và `28 m²`.

### 8. [`User.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/User.java)
* **Mục đích:** Thực thể người dùng lưu trữ trên Cloud Firestore `/users/{uid}`.
* **Các trường dữ liệu quan trọng:**
  * `uid`: Khóa chính khớp với Firebase Auth UID.
  * `email`, `fullName`, `phoneNumber`, `avatarUrl`.
  * `role`: Phân quyền vai trò: `TENANT` (Khách thuê sinh viên), `LANDLORD` (Chủ nhà trọ), `ADMIN` (Quản trị viên).
  * `createdAt`: Thời điểm tạo tài khoản.

### 9. [`Category.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/Category.java)
* **Mục đích:** Dữ liệu cho các chip danh mục trên Trang chủ và Bộ lọc.
* **Các trường dữ liệu:** `id` (vd: `PHONG_TRO`), `name` (vd: "Phòng khép kín"), `iconRes`, `isSelected` (trạng thái đang chọn).

### 10. [`FilterCriteria.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/FilterCriteria.java)
* **Mục đích:** Đối tượng đóng gói toàn bộ điều kiện lọc từ BottomSheet truyền sang `SearchViewModel`.
* **Các trường dữ liệu:** `keyword`, `minPrice`, `maxPrice`, `district` (Quận/Huyện), `category`, `requiredAmenities` (danh sách tiện ích bắt buộc).
* `reset()`: Phương thức đặt lại toàn bộ tiêu chí về mặc định.

### 11. [`OnboardingSlide.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/OnboardingSlide.java)
* **Mục đích:** Dữ liệu cho 3 slide giới thiệu tính năng lúc mở app lần đầu.
* **Các trường dữ liệu:** `title`, `description`, `imageRes`.

---

## 🗄️ Gói Repository (`core.data.repository`)

### 12. [`AuthRepository.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/AuthRepository.java)
* **Mục đích:** Interface định nghĩa toàn bộ nghiệp vụ xác thực tài khoản và quản lý thông tin người dùng.
* **Các phương thức:** `loginWithEmail`, `registerWithEmail`, `loginWithGoogle`, `checkEmailExists`, `sendPasswordResetEmail`, `getCurrentUser`, `logout`.

### 13. [`AuthRepositoryImpl.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/AuthRepositoryImpl.java)
* **Mục đích:** Lớp triển khai thực tế của `AuthRepository`.
* **Hoạt động chi tiết:**
  * Tích hợp `FirebaseAuth` để đăng nhập / đăng ký / gửi link đổi mật khẩu.
  * Tích hợp `FirebaseFirestore` để lưu thông tin chi tiết vào bảng `/users`.
  * Lưu trữ phiên trong `SharedPreferences`.
  * **Hỗ trợ 3 tài khoản Demo:** `khachthue@renthub.com`, `chutro@renthub.com`, `admin@renthub.com` để phục vụ demo nhanh hoặc khi mất mạng.
  * Tự động dịch mã lỗi Firebase sang tiếng Việt thân thiện (`translateFirebaseError`).

### 14. [`RoomRepository.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepository.java)
* **Mục đích:** Interface định nghĩa nghiệp vụ lấy dữ liệu, tìm kiếm, lọc và thêm/sửa/xóa phòng trọ.
* **Các phương thức:** `getAllRooms`, `getFeaturedRooms`, `getRecommendedRooms`, `getRoomsByCategory`, `searchAndFilterRooms`, `getRoomById`, `addRoom`, `updateRoom`, `deleteRoom`.

### 15. [`RoomRepositoryImpl.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepositoryImpl.java)
* **Mục đích:** Lớp triển khai thực tế của `RoomRepository`.
* **Hoạt động chi tiết:**
  * Truy vấn trực tiếp từ Cloud Firestore collection `rooms`.
  * Triển khai thuật toán lọc đa tiêu chí `searchAndFilterRooms()`: Lọc không dấu, kiểm tra khoảng giá `minPrice` - `maxPrice`, kiểm tra quận huyện và kiểm tra tiện ích bắt buộc `containsAll()`.
  * **Cơ chế Fallback thông minh:** Khi mạng bị ngắt kết nối, tự động đọc dữ liệu mẫu từ file cục bộ `assets/sample_rooms.json` để ứng dụng luôn có dữ liệu hiển thị.

---

## 💉 Gói Tiêm Phụ thuộc (`core.di`)

### 16. [`AppModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/AppModule.java)
* **Mục đích:** Module Hilt cung cấp `Context` và `SharedPreferences` ("renthub_prefs") ở phạm vi `@Singleton`.

### 17. [`FirebaseModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/FirebaseModule.java)
* **Mục đích:** Module Hilt cung cấp các đối tượng dùng chung `@Singleton`: `FirebaseAuth`, `FirebaseFirestore`, `FirebaseStorage`.

### 18. [`RepositoryModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/RepositoryModule.java)
* **Mục đích:** Sử dụng annotation `@Binds` để gắn `AuthRepository` với `AuthRepositoryImpl` và `RoomRepository` với `RoomRepositoryImpl`.

---

## 🛠️ Gói Tiện ích (`core.util`)

### 19. [`CloudinaryHelper.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/util/CloudinaryHelper.java)
* **Mục đích:** Tiện ích tải ảnh phòng trọ trực tiếp lên dịch vụ Cloudinary CDN miễn phí vĩnh viễn không cần backend trung gian.
* **Cấu hình:** `cloud_name = "qkafpqwk"`, `preset = "renthub_preset"`.
* **Phương thức:** `uploadImage(Uri, UploadListener)` trả về link ảnh bảo mật `https://res.cloudinary.com/...`.

### 20. [`Resource.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/util/Resource.java)
* **Mục đích:** Lớp generic `Resource<T>` chứa 3 trạng thái của dữ liệu: `Status.SUCCESS` (kèm dữ liệu), `Status.ERROR` (kèm thông báo lỗi), `Status.LOADING`.

---

# 📖 PHẦN 3: TẦNG TÍNH NĂNG (FEATURE)

## 🔐 Phân hệ Xác thực (`feature.auth`)

### 21. [`SplashFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/splash/SplashFragment.java) (SCR_01)
* **Mục đích:** Màn hình chào khi vừa bật ứng dụng. Chạy hiệu ứng logo trong 1.5 giây, sau đó kiểm tra `SharedPreferences`:
  * Nếu lần đầu mở ➔ mở `OnboardingFragment`.
  * Nếu đã đăng nhập trước đó ➔ mở thẳng `HomeFragment`.
  * Nếu chưa ➔ mở `LoginFragment`.

### 22. [`OnboardingFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/onboarding/OnboardingFragment.java) (SCR_02)
* **Mục đích:** Điều khiển trình chiếu 3 slide giới thiệu tính năng RentHub, đồng bộ chấm chỉ số (Dots Indicator) và nút chuyển tiếp sang màn Đăng nhập.

### 23. [`OnboardingAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/onboarding/OnboardingAdapter.java)
* **Mục đích:** Adapter của `ViewPager2`, đổ dữ liệu `OnboardingSlide` vào layout `item_onboarding_slide.xml`.

### 24. [`LoginFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/login/LoginFragment.java) (SCR_03)
* **Mục đích:** Giao diện đăng nhập. Hỗ trợ đăng nhập Email/Password, đăng nhập Google One-Tap và 3 nút đăng nhập nhanh bằng tài khoản Demo. Điều hướng tới `RegisterFragment` và `ForgotPasswordFragment`.

### 25. [`LoginViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/login/LoginViewModel.java)
* **Mục đích:** Xử lý logic đăng nhập, kiểm tra định dạng email và mật khẩu, gọi `AuthRepository` và cập nhật `loginResult`.

### 26. [`RegisterFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/register/RegisterFragment.java) (SCR_04)
* **Mục đích:** Giao diện đăng ký tài khoản mới. Cho phép người dùng chọn vai trò (Khách tìm phòng `TENANT` hoặc Chủ cho thuê `LANDLORD`), kiểm tra dữ liệu đầu vào và chuyển sang màn hình Trang chủ khi đăng ký thành công.

### 27. [`RegisterViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/register/RegisterViewModel.java)
* **Mục đích:** Xử lý xác thực form đăng ký (họ tên, email hợp lệ, sđt 10 số, mật khẩu khớp nhau), kiểm tra email chưa từng tồn tại trên Firestore rồi gọi `authRepository.registerWithEmail`.

### 28. [`ForgotPasswordFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ForgotPasswordFragment.java) (SCR_05)
* **Mục đích:** Giao diện khôi phục mật khẩu. Nhận email người dùng, gọi Firebase gửi liên kết đặt lại mật khẩu và hiển thị hộp thoại mở ứng dụng Email.

### 29. [`ForgotPasswordViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ForgotPasswordViewModel.java)
* **Mục đích:** Kiểm tra sự tồn tại của email trên Firestore. Nếu tồn tại, tiến hành gọi `authRepository.sendPasswordResetEmail` qua Firebase Authentication.

### 30. [`OtpVerificationFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/OtpVerificationFragment.java)
* **Mục đích:** Màn hình nhập mã xác thực OTP 6 ô (Lưu trữ giao diện dự phòng cho đồ án).

### 31. [`ResetPasswordFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ResetPasswordFragment.java)
* **Mục đích:** Màn hình tạo mật khẩu mới trong ứng dụng (Lưu trữ giao diện dự phòng cho đồ án).

---

## 🏠 Phân hệ Khách thuê (`feature.tenant`)

### 32. [`HomeFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeFragment.java) (SCR_06)
* **Mục đích:** Màn hình Trang chủ chính của ứng dụng.
* **Hoạt động:** Hiển thị thông tin người dùng, nút Đăng xuất an toàn, ô tìm kiếm, danh mục phòng, danh sách phòng nổi bật dạng ngang và danh sách phòng đề xuất gần trường HUBT dạng dọc.

### 33. [`HomeViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeViewModel.java)
* **Mục đích:** Lấy dữ liệu hồ sơ người dùng, danh mục phòng và gọi `RoomRepository` để nạp danh sách `featuredRooms` và `recommendedRooms`.

### 34. [`CategoryAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/CategoryAdapter.java)
* **Mục đích:** Kế thừa `BaseAdapter`, hiển thị các chip/pill danh mục phòng trên Trang chủ với hiệu ứng chuyển đổi trạng thái khi click chọn.

### 35. [`FeaturedRoomAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/FeaturedRoomAdapter.java)
* **Mục đích:** Kế thừa `BaseAdapter`, nạp dữ liệu vào thẻ ngang lớn `item_featured_room.xml` (ảnh Cloudinary, giá, diện tích, huy hiệu chính chủ).

### 36. [`RecommendedRoomAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/RecommendedRoomAdapter.java)
* **Mục đích:** Kế thừa `BaseAdapter`, nạp dữ liệu vào thẻ dọc `item_room_recommendation.xml` (hiển thị khoảng cách tới HUBT, loại phương tiện đi bộ/xe máy, đánh giá sao).

### 37. [`SearchFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchFragment.java) (SCR_07)
* **Mục đích:** Màn hình Tìm kiếm phòng trọ.
* **Hoạt động:** Tự động chuyển đổi giữa 2 trạng thái: **Gợi ý** (Lịch sử tìm kiếm, phím tắt các trường ĐH quanh HUBT, top 24h) và **Kết quả** (Danh sách phòng tìm được hoặc Thẻ trống Empty State).

### 38. [`SearchViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchViewModel.java)
* **Mục đích:** Quản lý đối tượng `FilterCriteria`, thực hiện tìm kiếm tức thì theo từ khóa và áp dụng các tiêu chí lọc đa năng từ BottomSheet.

### 39. [`FilterBottomSheetDialogFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/FilterBottomSheetDialogFragment.java) (SCR_08)
* **Mục đích:** Modal BottomSheet bộ lọc nâng cao.
* **Hoạt động:** Chứa thanh trượt kéo dải giá `RangeSlider` (500k đến 15tr), 4 preset giá nhanh, chọn Quận/Huyện, chọn loại phòng và chọn lưới tiện ích bắt buộc. Khi nhấn "Áp dụng", truyền dữ liệu về cho `SearchViewModel` lọc phòng.

### 40. [`RoomDetailFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/RoomDetailFragment.java) (SCR_09)
* **Mục đích:** Màn hình Chi tiết phòng trọ (Room Listing Detail Fragment) trong Single Activity (`MainActivity`).
* **Hoạt động:** ViewPager2 hero slider ảnh phòng kèm bộ đếm `X/Y` và dynamic dot indicator; 3 thông số phòng nhanh (diện tích, số tầng, sức chứa); bảng chi phí minh bạch không mập mờ (tiền thuê, điện, nước, dịch vụ, tiền cọc); 8 tiện ích nổi bật; bản đồ thu nhỏ xem vị trí; thông tin chủ trọ và thanh Sticky Bottom Bar gồm nút **"Gọi chủ nhà"** (`Intent.ACTION_DIAL`) và **"Đặt lịch xem phòng"**.

### 41. [`ImageSliderAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/ImageSliderAdapter.java)
* **Mục đích:** Adapter ViewPager2 cho Hero Image Slider ở đầu màn hình Chi tiết phòng trọ.
* **Hoạt động:** Nạp ảnh bất đồng bộ với Glide, tự động resize `centerCrop()`, bắt sự kiện chạm vào ảnh để kích hoạt callback mở trình xem ảnh toàn màn hình `ImageGalleryFragment` (SCR_10).

### 42. [`ImageGalleryFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/ImageGalleryFragment.java) (SCR_10)
* **Mục đích:** Màn hình Xem bộ sưu tập ảnh phòng trọ toàn màn hình (Fullscreen Photo Gallery Fragment).
* **Hoạt động:** Giao diện nền đen sâu `#0A0A0A`, hiển thị trượt ảnh khổ lớn mượt mà bằng ViewPager2, tự động nhảy đúng vị trí ảnh người dùng vừa chạm ở màn hình chi tiết, cập nhật chỉ số ảnh thời gian thực (`Ảnh X / Y`) và nút đóng quay lại qua `NavController.navigateUp()`.

### 43. [`GalleryPagerAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/GalleryPagerAdapter.java)
* **Mục đích:** Adapter ViewPager2 cho trình xem ảnh khổ lớn trong `ImageGalleryFragment`.
* **Hoạt động:** Tải ảnh chất lượng cao và hiển thị với chế độ `fitCenter()`, giữ trọn vẹn góc phòng mà không bị crop méo hình, tự động giải phóng tài nguyên đồ họa khi đóng màn hình.

### 44. [`MapSearchFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/map/MapSearchFragment.java) (SCR_11)
* **Mục đích:** Màn hình Tìm kiếm phòng trọ trực quan trên Bản đồ (Interactive Map Search Screen).
* **Hoạt động:** Nạp dữ liệu các căn phòng trọ xung quanh trường HUBT và các quận trung tâm; render các điểm ghim giá tiền động tương tác (`2.8 tr`, `3.2 tr` active với hiệu ứng radar halo, `3.5 tr`, `4.0 tr`, `4.8 tr`, `2.5 tr`); cụm nút điều khiển bản đồ ở lề phải (Layers, La bàn, Zoom In/Out, Định vị vị trí của tôi); Thẻ xem nhanh phòng trọ (Carousel Preview Card) ở chân màn hình hỗ trợ xem khoảng cách đi bộ/xe máy, mở chỉ đường qua Google Maps và mở chi tiết phòng trọ.

### 45. [`FavoritesFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/favorites/FavoritesFragment.java) (SCR_13)
* **Mục đích:** Màn hình Danh sách phòng trọ Yêu thích (Favorites Screen - Tab 2 Bottom Navigation).
* **Hoạt động:** Quản lý và theo dõi danh sách các phòng trọ khách thuê đã bấm lưu; hỗ trợ 4 chip lọc nhanh (Tất cả, Còn phòng, Gần HUBT, Giá dưới 3.5 tr); sắp xếp giá tăng/giảm dần; nút gọi điện trực tiếp cho chủ trọ; nút xem chi tiết; bỏ lưu phòng với Snackbar hoàn tác; hiển thị Empty State khi danh sách trống.

### 46. [`FavoritesViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/favorites/FavoritesViewModel.java)
* **Mục đích:** Quản lý trạng thái và tính toán nghiệp vụ cho màn hình Yêu thích.
* **Hoạt động:** Kết nối với `RoomRepository` để lấy danh sách phòng đã lưu; thực hiện tính toán số lượng cho từng chip lọc; lọc và sắp xếp trực tiếp trên bộ nhớ RAM tốc độ 1ms mà không gọi lại mạng Firestore; quản lý thao tác xóa và khôi phục phòng yêu thích.

### 47. [`FavoritesAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/favorites/FavoritesAdapter.java)
* **Mục đích:** Adapter hiển thị danh sách phòng trọ yêu thích trong `RecyclerView`.
* **Hoạt động:** Tích hợp `DiffUtil` cập nhật danh sách mượt mà; tải ảnh qua Glide với hiệu ứng bo tròn; phân biệt giao diện giữa phòng còn trống (`🟢 Còn phòng`) và phòng đã hết (`⚪ Đã cho thuê` kèm tag cảnh báo `Tạm hết phòng`); xử lý callback click chi tiết, gọi điện và hủy lưu.
