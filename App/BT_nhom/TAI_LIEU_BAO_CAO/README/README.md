# 🏠 RentHub - Ứng Dụng Tìm Kiếm & Thuê Phòng Trọ Thông Minh

Hệ thống quản lý tiến độ và tài liệu kỹ thuật dự án **RentHub** (Android Java Native - Kiến trúc Single Activity & MVVM).

---

## 🗂️ Mục lục Nhật ký Công việc (Daily Sprint Log)

| Ngày | Tài liệu chi tiết | Nội dung chính đã hoàn thành | Trạng thái |
| :---: | :--- | :--- | :---: |
| **Ngày 1 (D1)** | [DAY_01_SETUP_VA_DESIGN_SYSTEM.md](./DAY_01_SETUP_VA_DESIGN_SYSTEM.md) | • Phân tích SRS & Database 3 Role (Khách thuê, Chủ trọ, Admin)<br>• Xây dựng Design System (Colors, Dimens, Themes Material 3)<br>• Cấu hình Version Catalog (`libs.versions.toml`), Firebase, Hilt, Navigation |  Hoàn thành |
| **Ngày 2 (D2)** | [DAY_02_SPLASH_ONBOARDING_VA_ICONS.md](./DAY_02_SPLASH_ONBOARDING_VA_ICONS.md) | • Chuyển đổi sang Single Activity (`MainActivity` + `nav_graph.xml`)<br>• Lập trình SCR_01: `SplashFragment` & SCR_02: `OnboardingFragment`<br>• Tạo trọn bộ 53 Android Vector Drawable<br>• Khắc phục lỗi build tương thích AGP 9.4.1 (`compileDebugSources` thành công 100%) |  Hoàn thành |
| **Ngày 3 (D3)** | [DAY_03_AUTHENTICATION_FLOW.md](./DAY_03_AUTHENTICATION_FLOW.md) | • SCR_03: Màn hình Đăng nhập (Login)<br>• SCR_04: Màn hình Đăng ký (Register) phân quyền Khách thuê / Chủ trọ<br>• SCR_05: Màn hình Quên mật khẩu (Forgot Password - In-App OTP & Firebase Link)<br>• Tích hợp Firebase Auth, Firestore `/users/{uid}`, SharedPreferences session |  Hoàn thành |
| **Ngày 4 (D4)** | [DAY_04_HOME_SCREEN_VA_LISTING.md](./DAY_04_HOME_SCREEN_VA_LISTING.md) | • SCR_06: Màn hình Trang chủ Khách thuê (Tenant Home Screen)<br>• Thanh vị trí HUBT & Search bar kèm nút Filter<br>• Danh mục loại phòng cuộn ngang & Banner Tân sinh viên HUBT<br>• 2 RecyclerView chuẩn ConstraintLayout: Phòng mới đăng & Gợi ý cho bạn<br>• Tích hợp Cloudinary Media & Seeding 8 phòng trọ chuẩn lên Firebase Firestore<br>• Tích hợp GPS Map Coordinates (`lat`, `lng`) cho Google Maps Navigation |  Hoàn thành |
| **Ngày 5 (D5)** | [DAY_05_SEARCH_VA_FILTER_BOTTOM_SHEET.md](./DAY_05_SEARCH_VA_FILTER_BOTTOM_SHEET.md) | • SCR_07: Màn hình Tìm kiếm phòng trọ (`SearchFragment`)<br>• SCR_08: Hộp thoại Bộ lọc thông minh (`FilterBottomSheetDialogFragment`)<br>• Lọc theo từ khóa, khoảng giá bằng `RangeSlider` Material 3<br>• Lọc theo Quận (Hai Bà Trưng, Hoàng Mai) & 4 loại phòng đồng bộ với Trang chủ<br>• Tích hợp thẻ trường ĐH quanh HUBT, từ khóa hot & lịch sử tìm kiếm |  Hoàn thành |
| **Ngày 6 (D6)** | *Sắp triển khai* | • SCR_09: Màn hình Chi tiết phòng trọ (Room Detail Screen - ViewPager2 ảnh, bản đồ map chỉ đường, gọi điện chủ trọ) | ⏳ Tiếp theo |

---

## 🏗️ Cấu trúc Thư mục Nguồn (Source Tree)

```text
BT_nhom/
├── README/                                 # Thư mục tài liệu & nhật ký phát triển
│   ├── README.md                           # Mục lục tổng quan
│   ├── DAY_01_SETUP_VA_DESIGN_SYSTEM.md    # Chi tiết công việc Ngày 1
│   ├── DAY_02_SPLASH_ONBOARDING_VA_ICONS.md# Chi tiết công việc Ngày 2
│   └── DAY_03_AUTHENTICATION_FLOW.md       # Chi tiết công việc Ngày 3
├── app/
│   ├── src/main/
│   │   ├── java/com/project/homefinder/
│   │   │   ├── core/
│   │   │   │   ├── base/                   # BaseActivity, BaseFragment, BaseViewModel, BaseAdapter
│   │   │   │   ├── data/                   # Model (User), Repository (AuthRepository, AuthRepositoryImpl)
│   │   │   │   ├── di/                     # Dependency Injection (AppModule, FirebaseModule, RepositoryModule)
│   │   │   │   └── util/                   # CloudinaryHelper, Resource
│   │   │   ├── feature/
│   │   │   │   ├── auth/
│   │   │   │   │   ├── splash/             # SplashFragment (SCR_01)
│   │   │   │   │   ├── onboarding/         # OnboardingFragment, ViewPager2 Adapter (SCR_02)
│   │   │   │   │   ├── login/              # LoginFragment, LoginViewModel (SCR_03)
│   │   │   │   │   ├── register/           # RegisterFragment, RegisterViewModel (SCR_04)
│   │   │   │   │   └── forgot/             # ForgotPasswordFragment, OtpVerificationFragment, ResetPasswordFragment (SCR_05)
│   │   │   │   └── tenant/home/            # HomeFragment (SCR_06)
│   │   │   ├── MainActivity.java           # Single Activity (NavHostFragment)
│   │   │   └── RentHubApplication.java     # Application Class (@HiltAndroidApp)
│   │   └── res/
│   │       ├── drawable/                   # Bộ Vector Drawable & Background Shapes
│   │       ├── layout/                     # Layout XML ViewBinding (login, register, forgot,...)
│   │       ├── navigation/nav_graph.xml    # Jetpack Navigation Graph
│   │       └── values/                     # colors.xml, dimens.xml, themes.xml
│   ├── build.gradle.kts
│   └── google-services.json
├── gradle/
│   └── libs.versions.toml                  # Version Catalog
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

---

## 🚀 Công nghệ sử dụng
* **Ngôn ngữ:** Java (JDK 11)
* **Kiến trúc:** MVVM (Model - View - ViewModel) + Single Activity Architecture
* **Dependency Injection:** Dagger Hilt
* **Backend BaaS:** Firebase Authentication, Cloud Firestore, Firebase Storage
* **Điều hướng:** Jetpack Navigation Component
* **UI Tooling:** ViewBinding, Material 3, ViewPager2, Glide
* **Hệ thống build:** Gradle 9.6.0 + AGP 9.4.1
