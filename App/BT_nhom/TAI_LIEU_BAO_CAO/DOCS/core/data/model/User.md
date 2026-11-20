# 📄 Giải Thích Mã Nguồn: User.java

**Đường dẫn file code:** [`User.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/User.java)  
**Package:** `com.project.homefinder.core.data.model`  
**Phân loại:** Data Model (Thực thể dữ liệu Tài khoản người dùng)  
**Kế thừa/Cài đặt:** `Serializable`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Là Model Java định nghĩa cấu trúc dữ liệu người dùng được lưu trữ trên Firebase Firestore (collection `"users"`).
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Dành cho cả 3 nhóm đối tượng: Sinh viên / Khách thuê (`ROLE_TENANT`), Chủ nhà trọ (`ROLE_LANDLORD`), và Quản trị viên (`ROLE_ADMIN`).
  * **Where (Nhận/Gọi dữ liệu):** Được khởi tạo và mapping tự động bởi Firebase Firestore SDK (`documentSnapshot.toObject(User.class)`) và `AuthRepositoryImpl`.
  * **Why (Tại sao cần):** Phân quyền vai trò (Role-based Access Control - RBAC) và lưu trữ thông tin cá nhân (email, họ tên, số điện thoại, ảnh đại diện, ngày tạo tài khoản).

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

### 2.1. Các hằng số phân quyền (Role Constants)
* **`public static final String ROLE_TENANT = "TENANT"`**:
  * Đại diện cho vai trò Khách thuê / Sinh viên HUBT.
* **`public static final String ROLE_LANDLORD = "LANDLORD"`**:
  * Đại diện cho vai trò Chủ trọ (đăng bài cho thuê, quản lý phòng).
* **`public static final String ROLE_ADMIN = "ADMIN"`**:
  * Đại diện cho vai trò Quản trị viên hệ thống (duyệt phòng, quản lý tài khoản).

---

### 2.2. Các trường dữ liệu tài khoản
* **`private String userId`**:
  * **Kiểu dữ liệu:** `String`.
  * **Ý nghĩa:** Khóa chính định danh duy nhất (UUID) lấy từ Firebase Auth UID (`firebaseUser.getUid()`). Trùng khớp với Document ID trong collection `"users"`.
* **`private String email`**:
  * **Kiểu dữ liệu:** `String`.
  * **Ý nghĩa:** Địa chỉ email dùng để đăng nhập và nhận liên kết khôi phục mật khẩu.
* **`private String fullName`**:
  * **Kiểu dữ liệu:** `String`.
  * **Ý nghĩa:** Họ và tên đầy đủ hiển thị trên hồ sơ cá nhân và hợp đồng.
* **`private String phoneNumber`**:
  * **Kiểu dữ liệu:** `String`.
  * **Ý nghĩa:** Số điện thoại liên hệ (dùng để chủ trọ và sinh viên liên lạc trực tiếp).
* **`private String role`**:
  * **Kiểu dữ liệu:** `String` (nhận một trong ba giá trị `ROLE_TENANT`, `ROLE_LANDLORD`, hoặc `ROLE_ADMIN`).
  * **Ý nghĩa:** Xác định quyền hạn và điều hướng giao diện tương ứng sau khi đăng nhập.
* **`private String avatarUrl`**:
  * **Kiểu dữ liệu:** `String`.
  * **Ý nghĩa:** Đường link ảnh đại diện (lưu trên Cloudinary hoặc Firebase Storage).
* **`@ServerTimestamp private Date createdAt`**:
  * **Kiểu dữ liệu:** `java.util.Date` gắn annotation `@ServerTimestamp` của Firestore.
  * **Ý nghĩa:** Thời điểm tạo tài khoản. Firebase server tự động điền thời gian chính xác của máy chủ, tránh sự sai lệch múi giờ trên thiết bị người dùng.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

* **`public User()` (Constructor rỗng không tham số):**
  * **Bắt buộc:** Firebase Firestore SDK yêu cầu bắt buộc phải có một default constructor rỗng (no-argument constructor) để có thể dùng phản chiếu (reflection) tự động chuyển đổi từ tài liệu Firestore thành đối tượng Java `User`.
* **`public User(String userId, String email, String fullName, String phoneNumber, String role, String avatarUrl)`:**
  * Constructor tiện ích để khởi tạo nhanh đối tượng khi người dùng đăng ký tài khoản mới tại `RegisterViewModel` hoặc `AuthRepositoryImpl`.
* **Các phương thức `Getter` và `Setter`:**
  * Đảm bảo tính đóng gói (encapsulation), cho phép Firestore SDK đọc/ghi dữ liệu vào các trường private.

---

## 🔗 4. Sơ Đồ Cấu Trúc Thực Thể (Entity Diagram)

```mermaid
classDiagram
    class User {
        +String ROLE_TENANT
        +String ROLE_LANDLORD
        +String ROLE_ADMIN
        -String userId
        -String email
        -String fullName
        -String phoneNumber
        -String role
        -String avatarUrl
        -Date createdAt
        +User()
        +User(userId, email, fullName, phoneNumber, role, avatarUrl)
        +getUserId() String
        +getEmail() String
        +getFullName() String
        +getPhoneNumber() String
        +getRole() String
        +getAvatarUrl() String
        +getCreatedAt() Date
    }
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Lỗi Deserialization của Firestore:**
   * Nếu xóa bỏ constructor rỗng `public User()`, lệnh `snapshot.toObject(User.class)` sẽ ném ngoại lệ `RuntimeException: Could not deserialize object`.
2. **Giá trị `@ServerTimestamp` khi mới tạo:**
   * Khi vừa ghi bản ghi lên Firestore, trường `createdAt` có thể tạm thời là `null` tại client trước khi server đồng bộ timestamp hoàn tất. Khi đọc dữ liệu ngay sau ghi, cần kiểm tra `if (user.getCreatedAt() != null)` để tránh `NullPointerException`.
