# 🏢 TẦNG FEATURE: MODULE CHỦ TRỌ & QUẢN TRỊ VIÊN (LANDLORD & ADMIN MODULES)

Tài liệu này giải thích cấu trúc gói (package structure), định hướng kiến trúc và lộ trình triển khai cho hai vai trò: **Chủ trọ (`LANDLORD`)** và **Quản trị viên (`ADMIN`)** trong các gói `com.project.homefinder.feature.landlord` và `com.project.homefinder.feature.admin`.

---

## 📌 Phân quyền Vai trò trong RentHub (Role-Based Access Control)
Ứng dụng RentHub được thiết kế với kiến trúc phân quyền 3 vai trò rõ rệt được xác thực trực tiếp từ Cloud Firestore `/users/{uid}`:

```mermaid
graph TD
    User["Người dùng Đăng nhập"] --> Role{"Kiểm tra Role"}
    Role -->|TENANT| TenantFlow["Không gian Khách thuê (Home, Search, Booking, Detail)"]
    Role -->|LANDLORD| LandlordFlow["Không gian Chủ trọ (Quản lý phòng, Đăng tin, Lịch hẹn)"]
    Role -->|ADMIN| AdminFlow["Không gian Quản trị (Duyệt tin, Báo cáo vi phạm, Quản lý tài khoản)"]
```

---

## 📑 Cấu trúc Module Chủ trọ: `feature.landlord`

| Gói con (Package) | Màn hình dự kiến | Vai trò & Chức năng cốt lõi |
|---|---|---|
| `feature.landlord.home` | `LandlordHomeFragment` | Dashboard tổng quan: Doanh thu tháng, Số phòng đang cho thuê, Số phòng trống, Số lượt yêu cầu xem phòng |
| `feature.landlord.post` | `PostRoomFragment` | Đăng tin phòng mới: Chụp/chọn ảnh tải lên Cloudinary, nhập giá thuê, tiền cọc, tiện ích, ghim vị trí GPS trên Google Map |
| `feature.landlord.manage` | `ManageRoomsFragment` | Danh sách các phòng đã đăng: Sửa giá, cập nhật trạng thái (`AVAILABLE`, `RENTED`, `MAINTENANCE`), xóa phòng |
| `feature.landlord.appointments` | `LandlordAppointmentsFragment` | Quản lý lịch hẹn xem phòng của sinh viên: Duyệt lịch, từ chối, gọi điện thoại/nhắn tin trực tiếp với khách |

---

## 📑 Cấu trúc Module Quản trị viên: `feature.admin`

| Gói con (Package) | Màn hình dự kiến | Vai trò & Chức năng cốt lõi |
|---|---|---|
| `feature.admin.dashboard` | `AdminDashboardFragment` | Báo cáo thống kê toàn sàn: Tổng số phòng, Tổng người dùng hoạt động, Biểu đồ tăng trưởng tin đăng |
| `feature.admin.review` | `ReviewRoomsFragment` | Kiểm duyệt tin đăng: Xem xét các phòng mới đăng bởi chủ trọ, duyệt bài (`isVerified = true`) hoặc từ chối nếu có dấu hiệu lừa đảo/sai giá |
| `feature.admin.users` | `ManageUsersFragment` | Quản lý người dùng: Khóa tài khoản vi phạm chính sách, phân quyền quản trị |

---

## 🛠️ Nguyên tắc kế thừa khi triển khai các Màn hình tiếp theo
Mọi màn hình thuộc `feature.landlord` và `feature.admin` khi xây dựng đều bắt buộc tuân thủ bộ khung chung của tầng `core`:
1. Kế thừa [`BaseFragment<FragmentBinding>`](file:///d:/HUBT/BT_nhom/DOCS/core/01_BASE_ARCHITECTURE.md).
2. Sử dụng [`BaseViewModel`](file:///d:/HUBT/BT_nhom/DOCS/core/01_BASE_ARCHITECTURE.md) kết hợp tiêm phụ thuộc qua `@HiltViewModel` và `@Inject RoomRepository`.
3. Tái sử dụng [`CloudinaryHelper`](file:///d:/HUBT/BT_nhom/DOCS/core/04_UTILITIES_HELPERS.md) cho tính năng đăng ảnh phòng trọ.
4. Hiển thị danh sách bằng các Adapter kế thừa từ [`BaseAdapter`](file:///d:/HUBT/BT_nhom/DOCS/core/01_BASE_ARCHITECTURE.md).
