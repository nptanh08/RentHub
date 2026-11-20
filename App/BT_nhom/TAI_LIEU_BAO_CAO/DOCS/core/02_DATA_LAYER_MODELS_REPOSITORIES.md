# 📦 TẦNG CORE: DỮ LIỆU (MODELS & REPOSITORIES)

Tài liệu này giải thích chi tiết mục đích, vai trò, cấu trúc trường dữ liệu và các phương thức xử lý trong gói `com.project.homefinder.core.data`.

---

## 📌 Tổng quan Tầng Data
Tầng Data chịu trách nhiệm toàn bộ về dữ liệu trong ứng dụng RentHub, hoạt động theo **Mô hình Repository Pattern** kết hợp giữa lưu trữ Đám mây (**Cloud Firestore**, **Firebase Auth**, **Cloudinary**) và Cơ chế Dự phòng Ngoại tuyến (**Offline Fallback** từ Assets).

```mermaid
flowchart TD
    VM["ViewModel (Login, Home, Search)"] -->|Gọi phương thức nghiệp vụ| Repo["Repository Interface (AuthRepository, RoomRepository)"]
    Repo -->|Triển khai thực tế| Impl["Repository Implementation"]
    Impl -->|Đọc/Ghi dữ liệu mạng| Firestore["Cloud Firestore (users, rooms)"]
    Impl -->|Xác thực tài khoản| FirebaseAuth["Firebase Authentication"]
    Impl -->|Tải & Nén ảnh| Cloudinary["Cloudinary CDN"]
    Impl -->|Dự phòng khi mất mạng| Assets["Local Assets (sample_rooms.json)"]
```

---

## 📑 Danh mục các File Models (`core.data.model`)

| Tên File Model | Vai trò | Mục đích sử dụng |
|---|---|---|
| [`Room.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/Room.java) | Thực thể Phòng trọ | Chứa toàn bộ thông tin chi tiết của 1 phòng trọ / căn hộ |
| [`User.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/User.java) | Thực thể Người dùng | Lưu thông tin hồ sơ, vai trò (`TENANT`, `LANDLORD`, `ADMIN`) |
| [`Category.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/Category.java) | Danh mục phòng | Phân loại phòng: Phòng trọ, Chung cư mini, Căn hộ, Ở ghép |
| [`FilterCriteria.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/FilterCriteria.java) | Tiêu chí bộ lọc | Gom nhóm tất cả điều kiện lọc phòng từ BottomSheet |
| [`OnboardingSlide.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/OnboardingSlide.java) | Dữ liệu giới thiệu | Chứa tiêu đề, nội dung và ảnh minh họa màn hình Onboarding |

### Chi tiết các trường dữ liệu cốt lõi trong [`Room.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/Room.java):
* `id` (`String`): Mã định danh duy nhất của phòng trên Firestore (vd: `room_001`).
* `landlordId` (`String`): Mã định danh chủ trọ sở hữu phòng (liên kết với `User.uid`).
* `title` (`String`): Tiêu đề bài đăng hiển thị trên thẻ và chi tiết.
* `price` (`double`): Giá thuê phòng/tháng (VNĐ). Kèm hàm `getFormattedPrice()` tự động định dạng `3.500.000 đ/tháng` hoặc `3.5 triệu/tháng`.
* `deposit` (`double`): Tiền đặt cọc phòng.
* `area` (`double`): Diện tích phòng ($m^2$). Kèm hàm `getFormattedArea()` hiển thị `$28 m^2$`.
* `address` (`String`): Địa chỉ cụ thể (vd: "Số 25 Ngõ 156 Lạc Trung, P. Vĩnh Tuy, Q. Hai Bà Trưng, Hà Nội").
* `distanceFromHubt` (`String`): Khoảng cách tính toán tới cổng trường HUBT (vd: "600m", "1.2km").
* `category` (`String`): Thuộc 1 trong các hằng số: `PHONG_TRO`, `CHUNG_CU_MINI`, `CAN_HO`, `O_GHEP`.
* `images` (`List<String>`): Danh sách URL ảnh thực tế trên Cloudinary.
* `amenities` (`List<String>`): Danh sách các tiện ích có sẵn (Điều hòa, Nóng lạnh, Giờ giấc tự do, Ban công, Thang máy...).
* `latitude` / `longitude` (`double`): Tọa độ GPS phục vụ tích hợp Google Maps định vị chính xác vị trí phòng trọ so với trường HUBT (Lat: `20.998327`, Lng: `105.877832`).
* `isVerified` (`boolean`): Cờ kiểm duyệt phòng chính chủ (`true` = Đã xác minh).
* `rating` (`double`) & `reviewCount` (`int`): Điểm đánh giá sao trung bình và số lượt đánh giá của sinh viên.

---

## 📑 Danh mục các File Repositories (`core.data.repository`)

### 1. Quản lý Xác thực & Hồ sơ: [`AuthRepository.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/AuthRepository.java) & [`AuthRepositoryImpl.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/AuthRepositoryImpl.java)
* **Nhiệm vụ:**
  * `loginWithEmail(email, password, callback)`: Đăng nhập tài khoản qua Firebase Auth.
  * `registerWithEmail(email, password, fullName, phone, role, callback)`: Đăng ký tài khoản mới trên Firebase Auth và đồng bộ thông tin chi tiết vào bộ sưu tập `/users/{uid}` trên Cloud Firestore.
  * `loginWithGoogle(idToken, callback)`: Đăng nhập bằng tài khoản Google One-Tap/Credential.
  * `checkEmailExists(email, callback)`: Kiểm tra sự tồn tại của Email trước khi Đăng ký (tránh trùng) và trước khi Quên mật khẩu.
  * `sendPasswordResetEmail(email, callback)`: Gửi đường dẫn khôi phục mật khẩu chính thức qua email từ Firebase.
  * `logout()`: Xóa sạch phiên đăng nhập trong `SharedPreferences` và đăng xuất Firebase Auth.
  * **Hỗ trợ 3 tài khoản Demo đặc biệt (Offline & Demo dự phòng):**
    * 👤 Khách thuê: `khachthue@renthub.com` / `123456`
    * 🏠 Chủ trọ: `chutro@renthub.com` / `123456`
    * 🛡️ Quản trị viên: `admin@renthub.com` / `123456`

### 2. Quản lý Dữ liệu Phòng trọ: [`RoomRepository.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepository.java) & [`RoomRepositoryImpl.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepositoryImpl.java)
* **Nhiệm vụ:**
  * `getAllRooms(callback)`: Lấy toàn bộ danh sách phòng còn trống (`status == "AVAILABLE"`).
  * `getFeaturedRooms(callback)`: Lấy các phòng nổi bật có cờ `isVerified == true` hoặc đánh giá cao.
  * `getRecommendedRooms(callback)`: Lấy danh sách phòng đề xuất gần trường HUBT (< 1.5km).
  * `getRoomsByCategory(category, callback)`: Lọc phòng nhanh theo danh mục (`PHONG_TRO`, `CHUNG_CU_MINI`...).
  * `searchAndFilterRooms(FilterCriteria criteria, callback)`: Logic lọc đa tiêu chí cực mạnh:
    * Lọc theo từ khóa tìm kiếm trong `title` hoặc `address`.
    * Lọc theo khoảng giá tối thiểu (`priceMin`) và tối đa (`priceMax`).
    * Lọc theo quận/huyện (`district`: Hai Bà Trưng, Hoàng Mai...).
    * Lọc theo danh mục phòng.
    * Lọc theo danh sách tiện ích bắt buộc (`amenities`: phòng phải chứa đầy đủ các tiện ích người dùng đã tích chọn).
  * **Cơ chế Fallback thông minh:** Khi mạng gặp sự cố hoặc thiết bị offline, Repository tự động đọc dữ liệu mẫu từ `assets/sample_rooms.json` để giao diện luôn có dữ liệu hiển thị mượt mà.
