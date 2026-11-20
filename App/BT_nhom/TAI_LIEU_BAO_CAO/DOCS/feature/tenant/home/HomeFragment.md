# 📄 Chi Tiết File Code: HomeFragment.java (SCR_06)

**Đường dẫn file code:** [\`HomeFragment.java\`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeFragment.java)  
**Package:** \`com.project.homefinder.feature.tenant.home\`  
**Phân loại:** \`Feature Tenant Home (SCR_06)\`  
**Layout liên kết:** \`res/layout/fragment_home.xml\`  
**Lớp kế thừa:** \`BaseFragment<FragmentHomeBinding>\`  
**Annotation:** \`@AndroidEntryPoint\` (Dagger Hilt)  

---

### PHẦN 1: TỔNG QUAN & PHÂN TÍCH 5W1H (OVERVIEW)

* **What (Chức năng là gì):**  
  Là màn hình Trang chủ chính (Dashboard) dành cho người thuê trọ; hiển thị thông tin tài khoản, ô tìm kiếm nhanh, thanh cuộn danh mục phòng, băng chuyền phòng nổi bật dạng thẻ ngang lớn, danh sách phòng đề xuất phù hợp dạng dọc, và thanh điều hướng 4 tab dưới đáy màn hình (Bottom Navigation Bar).
* **Where & Who (Ngữ cảnh):**  
  * **Who:** Dành cho đối tượng Khách thuê (người đi làm, sinh viên các trường, gia đình trẻ) sau khi đăng nhập thành công vào ứng dụng.
  * **Where:** Nằm tại gói `feature.tenant.home`. Nhận dữ liệu phòng và thông tin người dùng từ `HomeViewModel`, tiêm `AuthRepository` để lấy phiên đăng nhập, và mở `SearchFragment` khi bấm vào ô tìm kiếm hoặc bộ lọc.
  * **Gọi đến:** Gọi bộ 3 Adapter chuyên dụng (`CategoryAdapter`, `FeaturedRoomAdapter`, `RecommendedRoomAdapter`), thư viện `MaterialAlertDialogBuilder` và `NavController`.
* **Why (Mục đích):**  
  * **Nghiệp vụ:** Cung cấp trải nghiệm khám phá phòng trực quan nhất cho khách thuê: Xem phòng mới nhất, phòng được đánh giá cao và các phòng nằm trong bán kính gần trung tâm, cơ quan hoặc trường học.
  * **Hiệu năng:** Áp dụng bố cục phẳng 100% bằng `ConstraintLayout` lồng trong `ScrollView` để tránh phân cấp View quá sâu (nested views hierarchy), đảm bảo cuộn trang mượt mà 60 FPS.

---

### PHẦN 2: BẢNG GIẢI THÍCH CHI TIẾT DÒNG CODE (LINE-BY-LINE)

| Dòng / Đoạn Code | Cú pháp & Logic kỹ thuật | Ý nghĩa nghiệp vụ (Tại sao viết như vậy?) |
| :--- | :--- | :--- |
| `Dòng 44 - 54` | Annotation `@AndroidEntryPoint`, kế thừa `BaseFragment<FragmentHomeBinding>`, `@Inject AuthRepository authRepository`, khai báo `viewModel` và bộ 3 Adapter. | Hilt tiêm phụ thuộc vào Fragment; khởi tạo cấu trúc MVC/MVVM phân tách rõ ràng giữa giao diện và dữ liệu. |
| `Dòng 56 - 58` | `inflateViewBinding`: `FragmentHomeBinding.inflate(inflater, container, false)`. | Nạp file layout XML `fragment_home.xml` thành ViewBinding. |
| `Dòng 61 - 67` | `initView()`: Lấy `HomeViewModel` và gọi 3 hàm cài đặt danh sách: `setupCategoriesRecyclerView()`, `setupFeaturedRecyclerView()`, `setupRecommendedRecyclerView()`. | Chia nhỏ logic thiết lập các RecyclerView thành các hàm độc lập, dễ bảo trì và đọc hiểu. |
| `Dòng 69 - 78` | `setupCategoriesRecyclerView()`: Cài đặt `LinearLayoutManager.HORIZONTAL`, gán `CategoryAdapter`. Khi bấm item, đổi vị trí `setSelectedPosition(position)` và gọi `viewModel.filterByCategory(item.getId())`. | Cung cấp thanh lọc danh mục dạng chip cuộn ngang: Bấm chip nào, danh sách phòng bên dưới tự lọc theo danh mục đó ngay lập tức. |
| `Dòng 80 - 94` | `setupFeaturedRecyclerView()`: Cài đặt cuộn ngang `HORIZONTAL`, gán `FeaturedRoomAdapter`. Lắng nghe sự kiện click xem chi tiết và click icon trái tim lưu yêu thích. | Trình chiếu các phòng nổi bật có cờ chính chủ hoặc đánh giá cao dạng băng chuyền thẻ ngang lớn (16:10). |
| `Dòng 96 - 104` | `setupRecommendedRecyclerView()`: Cài đặt cuộn dọc `VERTICAL`, gán `RecommendedRoomAdapter`. | Hiển thị danh sách các phòng trọ phù hợp được sắp xếp theo khoảng cách và độ đánh giá. |
| `Dòng 109 - 120` | `addTextChangedListener` trên ô `etSearch`: Gọi `viewModel.filterByKeyword(s.toString())`. | Tìm kiếm nhanh tức thì trên Trang chủ theo tên phòng, địa chỉ hoặc khoảng cách. |
| `Dòng 123 - 130` | Sự kiện click `btnFilter` và `etSearch`: Điều hướng sang màn hình Tìm kiếm qua `Navigation.findNavController(v).navigate(R.id.action_home_to_search)`. | Chạm vào ô tìm kiếm hoặc nút lọc sẽ chuyển mượt sang màn hình tìm kiếm chuyên sâu SCR_07. |
| `Dòng 141 - 146` | Sự kiện click banner ưu đãi `cardPromo` và `btnPromoAction`: Bật thông báo kích hoạt ưu đãi cho khách thuê mới. | Chiến dịch tiếp thị thu hút khách thuê phòng trong đợt đầu. |
| `Dòng 154 - 155` | `btnHeaderProfile.setOnClickListener(v -> showAccountDialog())`. | Cho phép người dùng chạm vào avatar trên thanh Header để xem thông tin cá nhân và đăng xuất. |
| `Dòng 160 - 174` | `setupBottomNavListeners()`: Đăng ký click cho 4 tab điều hướng đáy: Trang chủ (0), Yêu thích (1), Lịch hẹn (2), Hồ sơ (3). | Cung cấp thanh Bottom Navigation Bar điều hướng chuẩn của ứng dụng di động. |
| `Dòng 176 - 195` | Phương thức `updateBottomNavSelection(int selectedIndex)`: Đổi màu icon và màu chữ của tab được chọn sang màu xanh `primaryColor`, các tab khác về màu xám `hintColor`. | Phản hồi trực quan trạng thái tab đang chọn cho người dùng. |
| `Dòng 197 - 215` | Phương thức `showAccountDialog()`: Lấy thông tin từ `authRepository.getCurrentUserSession()`, hiển thị họ tên, email, vai trò trên `MaterialAlertDialogBuilder`. Khi bấm "Đăng xuất", gọi `authRepository.logout()` và `navigate(R.id.action_home_to_login)`. | Đảm bảo quy trình đăng xuất an toàn: Xóa sạch dữ liệu phiên đăng nhập và xóa ngăn xếp để người dùng không thể bấm Back quay lại trang chủ. |
| `Dòng 217 - 236` | `initData()`: Quan sát 3 LiveData `categories`, `featuredRooms`, `recommendedRooms` để nạp dữ liệu vào 3 Adapter tương ứng. | Cập nhật giao diện tự động theo luồng dữ liệu Reactive UI. |

---

### PHẦN 3: LUỒNG THỰC THI CHI TIẾT (STEP-BY-STEP EXECUTION FLOW)

#### 1. Sơ đồ luồng hoạt động (Mermaid Flowchart)
```mermaid
flowchart TD
    Start["Mở HomeFragment sau khi Đăng nhập"] --> Init["initView(): Dựng 3 RecyclerView độc lập"]
    Init --> Observe["initData(): Quan sát categories, featuredRooms, recommendedRooms"]
    
    Observe --> LoadData["HomeViewModel nạp dữ liệu từ Firestore"]
    LoadData --> Populate["Đổ dữ liệu vào CategoryAdapter, FeaturedRoomAdapter, RecommendedRoomAdapter"]
    
    Populate --> Action{"Người dùng thao tác"}
    
    Action -->|Chạm chip danh mục| FilterCat["filterByCategory(catId) -> Lọc phòng in-memory siêu tốc"]
    Action -->|Chạm ô tìm kiếm / nút Lọc| NavigateSearch["Chuyển sang SearchFragment (SCR_07)"]
    Action -->|Chạm thẻ phòng| ViewDetail["Hiển thị Toast / Chuẩn bị mở chi tiết phòng"]
    Action -->|Chạm Tab Hồ sơ / Avatar| AccountDialog["showAccountDialog(): Hiện hộp thoại thông tin & Đăng xuất"]
    
    AccountDialog -->|Bấm Đăng xuất| Logout["authRepository.logout() -> Quay về LoginFragment"]
```

#### 2. Các bước thực thi theo thứ tự thời gian:
* **Bước 1 (Nhận dữ liệu & Khởi tạo):**
  * `HomeFragment` gắn kết vào màn hình, gọi `setupCategoriesRecyclerView()`, `setupFeaturedRecyclerView()`, `setupRecommendedRecyclerView()`.
  * `HomeViewModel` tự động kích hoạt `loadHomeData()`, gửi truy vấn lên Firestore `/rooms`.
* **Bước 2 (Xử lý & Biến đổi dữ liệu):**
  * Dữ liệu trả về được tách thành 2 mảng: Phòng nổi bật (rating cao/đã xác thực) và Phòng đề xuất (gần trường HUBT).
  * 3 Adapter nhận danh sách và vẽ lên các thẻ tương ứng. Glide tự động tải ảnh từ Cloudinary CDN kèm bo góc tròn `RoundedCorners(24dp)`.
* **Bước 3 (Kết thúc & Trả về):**
  * Giao diện sẵn sàng tương tác. Khi người dùng bấm chip danh mục (vd: "Ở ghép"), `HomeViewModel.filterByCategory("O_GHEP")` cập nhật lại 2 danh sách trong vòng 1ms mà không cần tải lại trang.

---

### ⚠️ CẢNH BÁO TIỀM ẨN (EDGE CASES & NOTES)

1. **Rủi ro rò rỉ bộ nhớ từ ViewBinding:**
   * Vì `HomeFragment` kế thừa từ `BaseFragment`, phương thức `onDestroyView()` của lớp cha sẽ tự động gán `binding = null`, ngăn chặn triệt để nguy cơ giữ lại cây View lớn của Trang chủ trong RAM khi chuyển sang màn hình tìm kiếm.
2. **Quản lý danh sách rỗng (Empty List):**
   * Nếu khu vực quanh HUBT chưa có phòng nào thuộc danh mục đã chọn (ví dụ: chưa có phòng "Căn hộ dịch vụ"), Adapter nhận danh sách rỗng `[]` và hiển thị trống mà không bị crash.
