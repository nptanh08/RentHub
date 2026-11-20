# 📚 HỆ THỐNG TÀI LIỆU GIẢI THÍCH MÃ NGUỒN DỰ ÁN RENTHUB
**Dự án:** Ứng dụng Tìm kiếm & Quản lý Thuê phòng trọ (**HomeFinder / RentHub**)  
**Ngôn ngữ:** Android Java (Native) | **Kiến trúc:** Enterprise MVVM + Single Activity  
**Package:** `com.project.homefinder`  

> 💡 **Cấu trúc tài liệu 1:1:** Mỗi file code `.java` trong dự án tương ứng với **đúng 1 file tài liệu `.md` độc lập** nằm trong cấu trúc thư mục phản chiếu tương ứng bên trong thư mục `DOCS/`.

---

## 📑 BẢNG MỤC LỤC TOÀN BỘ 47 FILE GIẢI THÍCH ĐỘC LẬP

### 🚀 1. Tầng Khởi tạo & Vỏ chứa (Root)
| STT | File Code Nguồn | File Tài Liệu Giải Thích Riêng | Vai Trò |
|:---:|---|---|---|
| 1 | [`MainActivity.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/MainActivity.java) | [📄 `MainActivity.md`](file:///d:/HUBT/BT_nhom/DOCS/MainActivity.md) | Single Host Container chứa NavHost |
| 2 | [`RentHubApplication.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/RentHubApplication.java) | [📄 `RentHubApplication.md`](file:///d:/HUBT/BT_nhom/DOCS/RentHubApplication.md) | Kích hoạt Hilt toàn cục & Cloudinary |

---

### 🏛️ 2. Tầng Cốt lõi (`core`)

#### 🏗️ Gói Base (`core.base`)
| STT | File Code Nguồn | File Tài Liệu Giải Thích Riêng | Vai Trò |
|:---:|---|---|---|
| 3 | [`BaseActivity.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseActivity.java) | [📄 `core/base/BaseActivity.md`](file:///d:/HUBT/BT_nhom/DOCS/core/base/BaseActivity.md) | Khung sườn Activity & Dialog |
| 4 | [`BaseFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseFragment.java) | [📄 `core/base/BaseFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/core/base/BaseFragment.md) | Khung sườn Fragment & Chống leak |
| 5 | [`BaseViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseViewModel.java) | [📄 `core/base/BaseViewModel.md`](file:///d:/HUBT/BT_nhom/DOCS/core/base/BaseViewModel.md) | Quản lý Loading, Error, Success |
| 6 | [`BaseAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseAdapter.java) | [📄 `core/base/BaseAdapter.md`](file:///d:/HUBT/BT_nhom/DOCS/core/base/BaseAdapter.md) | Khung RecyclerView Adapter dùng chung |

#### 📋 Gói Mô hình Dữ liệu (`core.data.model`)
| STT | File Code Nguồn | File Tài Liệu Giải Thích Riêng | Vai Trò |
|:---:|---|---|---|
| 7 | [`Room.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/Room.java) | [📄 `core/data/model/Room.md`](file:///d:/HUBT/BT_nhom/DOCS/core/data/model/Room.md) | Thực thể phòng trọ & GPS (/rooms) |
| 8 | [`User.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/User.java) | [📄 `core/data/model/User.md`](file:///d:/HUBT/BT_nhom/DOCS/core/data/model/User.md) | Hồ sơ & phân quyền vai trò (/users) |
| 9 | [`Category.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/Category.java) | [📄 `core/data/model/Category.md`](file:///d:/HUBT/BT_nhom/DOCS/core/data/model/Category.md) | Dữ liệu danh mục phòng |
| 10 | [`FilterCriteria.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/FilterCriteria.java) | [📄 `core/data/model/FilterCriteria.md`](file:///d:/HUBT/BT_nhom/DOCS/core/data/model/FilterCriteria.md) | Tiêu chí bộ lọc đa năng |
| 11 | [`OnboardingSlide.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/OnboardingSlide.java) | [📄 `core/data/model/OnboardingSlide.md`](file:///d:/HUBT/BT_nhom/DOCS/core/data/model/OnboardingSlide.md) | Dữ liệu slide giới thiệu |

#### 🗄️ Gói Repository (`core.data.repository`)
| STT | File Code Nguồn | File Tài Liệu Giải Thích Riêng | Vai Trò |
|:---:|---|---|---|
| 12 | [`AuthRepository.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/AuthRepository.java) | [📄 `core/data/repository/AuthRepository.md`](file:///d:/HUBT/BT_nhom/DOCS/core/data/repository/AuthRepository.md) | Interface xác thực & người dùng |
| 13 | [`AuthRepositoryImpl.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/AuthRepositoryImpl.java) | [📄 `core/data/repository/AuthRepositoryImpl.md`](file:///d:/HUBT/BT_nhom/DOCS/core/data/repository/AuthRepositoryImpl.md) | Firebase Auth, Firestore & 3 Demo |
| 14 | [`RoomRepository.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepository.java) | [📄 `core/data/repository/RoomRepository.md`](file:///d:/HUBT/BT_nhom/DOCS/core/data/repository/RoomRepository.md) | Interface truy xuất phòng trọ |
| 15 | [`RoomRepositoryImpl.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepositoryImpl.java) | [📄 `core/data/repository/RoomRepositoryImpl.md`](file:///d:/HUBT/BT_nhom/DOCS/core/data/repository/RoomRepositoryImpl.md) | Truy vấn Firestore & Fallback Assets |

#### 💉 Gói Tiêm Phụ thuộc (`core.di`)
| STT | File Code Nguồn | File Tài Liệu Giải Thích Riêng | Vai Trò |
|:---:|---|---|---|
| 16 | [`AppModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/AppModule.java) | [📄 `core/di/AppModule.md`](file:///d:/HUBT/BT_nhom/DOCS/core/di/AppModule.md) | Cung cấp Context & SharedPreferences |
| 17 | [`FirebaseModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/FirebaseModule.java) | [📄 `core/di/FirebaseModule.md`](file:///d:/HUBT/BT_nhom/DOCS/core/di/FirebaseModule.md) | Cung cấp Auth, Firestore, Storage |
| 18 | [`RepositoryModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/RepositoryModule.java) | [📄 `core/di/RepositoryModule.md`](file:///d:/HUBT/BT_nhom/DOCS/core/di/RepositoryModule.md) | @Binds Interface với Implementation |

#### 🛠️ Gói Tiện ích (`core.util`)
| STT | File Code Nguồn | File Tài Liệu Giải Thích Riêng | Vai Trò |
|:---:|---|---|---|
| 19 | [`CloudinaryHelper.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/util/CloudinaryHelper.java) | [📄 `core/util/CloudinaryHelper.md`](file:///d:/HUBT/BT_nhom/DOCS/core/util/CloudinaryHelper.md) | Tải ảnh lên CDN Cloudinary |
| 20 | [`Resource.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/util/Resource.java) | [📄 `core/util/Resource.md`](file:///d:/HUBT/BT_nhom/DOCS/core/util/Resource.md) | Wrapper trạng thái (Loading, Success, Error) |

---

### 🧩 3. Tầng Tính năng (`feature`)

#### 🔐 Phân hệ Xác thực (`feature.auth`)
| STT | File Code Nguồn | File Tài Liệu Giải Thích Riêng | Vai Trò |
|:---:|---|---|---|
| 21 | [`SplashFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/splash/SplashFragment.java) | [📄 `feature/auth/splash/SplashFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/auth/splash/SplashFragment.md) | Khởi động & kiểm tra phiên (SCR_01) |
| 22 | [`OnboardingFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/onboarding/OnboardingFragment.java) | [📄 `feature/auth/onboarding/OnboardingFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/auth/onboarding/OnboardingFragment.md) | Giới thiệu 3 bước (SCR_02) |
| 23 | [`OnboardingAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/onboarding/OnboardingAdapter.java) | [📄 `feature/auth/onboarding/OnboardingAdapter.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/auth/onboarding/OnboardingAdapter.md) | ViewPager2 Adapter |
| 24 | [`LoginFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/login/LoginFragment.java) | [📄 `feature/auth/login/LoginFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/auth/login/LoginFragment.md) | Đăng nhập Email, Google, Demo (SCR_03) |
| 25 | [`LoginViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/login/LoginViewModel.java) | [📄 `feature/auth/login/LoginViewModel.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/auth/login/LoginViewModel.md) | Xử lý logic đăng nhập |
| 26 | [`RegisterFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/register/RegisterFragment.java) | [📄 `feature/auth/register/RegisterFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/auth/register/RegisterFragment.md) | Đăng ký & chọn vai trò (SCR_04) |
| 27 | [`RegisterViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/register/RegisterViewModel.java) | [📄 `feature/auth/register/RegisterViewModel.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/auth/register/RegisterViewModel.md) | Xử lý logic đăng ký |
| 28 | [`ForgotPasswordFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ForgotPasswordFragment.java) | [📄 `feature/auth/forgot/ForgotPasswordFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/auth/forgot/ForgotPasswordFragment.md) | Gửi link đổi mật khẩu (SCR_05) |
| 29 | [`ForgotPasswordViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ForgotPasswordViewModel.java) | [📄 `feature/auth/forgot/ForgotPasswordViewModel.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/auth/forgot/ForgotPasswordViewModel.md) | Kiểm tra tài khoản & gửi Firebase |
| 30 | [`OtpVerificationFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/OtpVerificationFragment.java) | [📄 `feature/auth/forgot/OtpVerificationFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/auth/forgot/OtpVerificationFragment.md) | Màn hình OTP 6 ô (Giao diện phụ) |
| 31 | [`ResetPasswordFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/forgot/ResetPasswordFragment.java) | [📄 `feature/auth/forgot/ResetPasswordFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/auth/forgot/ResetPasswordFragment.md) | Đặt lại mật khẩu mới (Giao diện phụ) |

#### 🏠 Phân hệ Khách thuê (`feature.tenant`)
| STT | File Code Nguồn | File Tài Liệu Giải Thích Riêng | Vai Trò |
|:---:|---|---|---|
| 32 | [`HomeFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeFragment.java) | [📄 `feature/tenant/home/HomeFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/home/HomeFragment.md) | Trang chủ khách thuê (SCR_06) |
| 33 | [`HomeViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeViewModel.java) | [📄 `feature/tenant/home/HomeViewModel.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/home/HomeViewModel.md) | Quản lý dữ liệu trang chủ |
| 34 | [`CategoryAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/CategoryAdapter.java) | [📄 `feature/tenant/home/adapter/CategoryAdapter.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/home/adapter/CategoryAdapter.md) | Adapter danh mục phòng |
| 35 | [`FeaturedRoomAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/FeaturedRoomAdapter.java) | [📄 `feature/tenant/home/adapter/FeaturedRoomAdapter.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/home/adapter/FeaturedRoomAdapter.md) | Adapter phòng nổi bật |
| 36 | [`RecommendedRoomAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/adapter/RecommendedRoomAdapter.java) | [📄 `feature/tenant/home/adapter/RecommendedRoomAdapter.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/home/adapter/RecommendedRoomAdapter.md) | Adapter phòng đề xuất phù hợp |
| 37 | [`SearchFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchFragment.java) | [📄 `feature/tenant/search/SearchFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/search/SearchFragment.md) | Tìm kiếm tức thì & 2 UX States (SCR_07) |
| 38 | [`SearchViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/SearchViewModel.java) | [📄 `feature/tenant/search/SearchViewModel.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/search/SearchViewModel.md) | Xử lý lọc phòng đa tiêu chí |
| 39 | [`FilterBottomSheetDialogFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/search/FilterBottomSheetDialogFragment.java) | [📄 `feature/tenant/search/FilterBottomSheetDialogFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/search/FilterBottomSheetDialogFragment.md) | BottomSheet RangeSlider giá & lọc (SCR_08) |
| 40 | [`RoomDetailFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/RoomDetailFragment.java) | [📄 `feature/tenant/detail/RoomDetailFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/detail/RoomDetailFragment.md) | Chi tiết phòng trọ & gọi chủ trọ (SCR_09) |
| 41 | [`ImageSliderAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/ImageSliderAdapter.java) | [📄 `feature/tenant/detail/ImageSliderAdapter.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/detail/ImageSliderAdapter.md) | ViewPager2 Hero Slider ảnh phòng |
| 42 | [`ImageGalleryFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/ImageGalleryFragment.java) | [📄 `feature/tenant/detail/ImageGalleryFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/detail/ImageGalleryFragment.md) | Gallery ảnh toàn màn hình (SCR_10) |
| 43 | [`GalleryPagerAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/GalleryPagerAdapter.java) | [📄 `feature/tenant/detail/GalleryPagerAdapter.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/detail/GalleryPagerAdapter.md) | ViewPager2 phóng to ảnh Gallery |
| 44 | [`MapSearchFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/map/MapSearchFragment.java) | [📄 `feature/tenant/map/MapSearchFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/map/MapSearchFragment.md) | Bản đồ tìm kiếm phòng trọ tương tác (SCR_11) |
| 45 | [`FavoritesFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/favorites/FavoritesFragment.java) | [📄 `feature/tenant/favorites/FavoritesFragment.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/favorites/FavoritesFragment.md) | Danh sách phòng yêu thích Tab 2 (SCR_13) |
| 46 | [`FavoritesViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/favorites/FavoritesViewModel.java) | [📄 `feature/tenant/favorites/FavoritesViewModel.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/favorites/FavoritesViewModel.md) | Quản lý trạng thái & lọc phòng yêu thích |
| 47 | [`FavoritesAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/favorites/FavoritesAdapter.java) | [📄 `feature/tenant/favorites/FavoritesAdapter.md`](file:///d:/HUBT/BT_nhom/DOCS/feature/tenant/favorites/FavoritesAdapter.md) | Adapter hiển thị danh sách phòng đã lưu |
