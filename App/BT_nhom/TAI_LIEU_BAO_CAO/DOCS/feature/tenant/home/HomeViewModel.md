# 📄 Chi Tiết File Code: HomeViewModel.java

**Đường dẫn file code nguồn:** [\`HomeViewModel.java\`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeViewModel.java)  
**Package:** \`com.project.homefinder.feature.tenant.home\`  
**Kiến trúc:** ViewModel tầng Presentation (MVVM Architecture)  
**Lớp kế thừa:** \`BaseViewModel\`  
**Annotation:** \`@HiltViewModel\`  

---

## 🎯 1. Bối cảnh & Mục đích của File trong Dự án RentHub
Trong kiến trúc MVVM của màn hình Trang chủ (SCR_06), \`HomeViewModel\` đóng vai trò:
* Quản lý trạng thái dữ liệu hiển thị của Trang chủ, giữ cho dữ liệu phòng không bị tải lại từ đầu mỗi khi người dùng xoay điện thoại hoặc chuyển màn hình.
* Tự động khởi tạo danh sách 5 nhóm danh mục phòng chuẩn sinh viên HUBT.
* Điều phối nạp dữ liệu từ Cloud Firestore thông qua \`RoomRepository\` và phân tách thành 2 luồng danh sách: **Phòng nổi bật (Featured)** và **Phòng đề xuất (Recommended)**.
* Thực hiện thuật toán lọc tức thì (in-memory filtering) theo danh mục và từ khóa nhanh mà không làm phiền server Firestore.

---

## 🏷️ 2. Tiêm Phụ Thuộc (Dependency Injection)
\`\`\`java
@HiltViewModel
public class HomeViewModel extends BaseViewModel {
    private final AuthRepository authRepository;
    private final RoomRepository roomRepository;

    @Inject
    public HomeViewModel(AuthRepository authRepository, RoomRepository roomRepository) {
        this.authRepository = authRepository;
        this.roomRepository = roomRepository;
        loadHomeData();
    }
    ...
}
\`\`\`
* Nhận \`AuthRepository\` và \`RoomRepository\` thông qua \`@Inject Constructor\`.
* Tự động kích hoạt hàm \`loadHomeData()\` ngay khi ViewModel được sinh ra.

---

## ⚙️ 3. Phân tích Các Luồng Dữ Liệu LiveData

| Tên biến LiveData | Kiểu dữ liệu | Mục đích quản lý |
|---|---|---|
| \`categories\` | \`LiveData<List<Category>>\` | Danh sách 5 danh mục phòng (Tất cả, Phòng trọ, CCMN, Căn hộ, Ở ghép) |
| \`featuredRooms\` | \`LiveData<List<Room>>\` | Danh sách phòng nổi bật có cờ chính chủ hoặc rating >= 4.8 sao |
| \`recommendedRooms\` | \`LiveData<List<Room>>\` | Danh sách các phòng trọ sinh viên gần trường HUBT (< 1.5km) |

---

## 🛠️ 4. Phân tích Chi tiết Từng Phương Thức (Method Walkthrough)

### 4.1. Phương thức \`loadHomeData()\`
\`\`\`java
public void loadHomeData() {
    setLoading(true);
    // 1. Khởi tạo danh mục phòng
    List<Category> categoryList = new ArrayList<>();
    categoryList.add(new Category("all", "Tất cả", R.drawable.ic_sparkle, true));
    categoryList.add(new Category(Room.CAT_PHONG_TRO, "Phòng trọ", R.drawable.ic_cottage, false));
    categoryList.add(new Category(Room.CAT_CHUNG_CU_MINI, "Chung cư mini", R.drawable.ic_apartment, false));
    categoryList.add(new Category(Room.CAT_CAN_HO, "Căn hộ", R.drawable.ic_domain, false));
    categoryList.add(new Category(Room.CAT_O_GHEP, "Ở ghép", R.drawable.ic_groups, false));
    _categories.setValue(categoryList);

    // 2. Tải dữ liệu phòng trọ từ Firebase Firestore
    roomRepository.getAllRooms(new RoomRepository.Callback<List<Room>>() {
        @Override
        public void onSuccess(List<Room> result) {
            setLoading(false);
            allRecommendedList = new ArrayList<>(result);
            _recommendedRooms.setValue(new ArrayList<>(allRecommendedList));

            // Lọc danh sách phòng mới / nổi bật (rating cao hoặc đã xác thực)
            allFeaturedList = new ArrayList<>();
            for (Room r : result) {
                if (r.isVerified() || r.getRating() >= 4.8) {
                    allFeaturedList.add(r);
                }
            }
            if (allFeaturedList.isEmpty() && !result.isEmpty()) {
                allFeaturedList.addAll(result.subList(0, Math.min(3, result.size())));
            }
            _featuredRooms.setValue(new ArrayList<>(allFeaturedList));
        }

        @Override
        public void onError(String errorMessage) {
            setLoading(false);
            setErrorMessage(errorMessage);
        }
    });
}
\`\`\`
* **Thuật toán phân loại thông minh:**
  * Lấy danh sách toàn bộ phòng từ kho dữ liệu Firestore gán vào \`allRecommendedList\`.
  * Duyệt danh sách, phòng nào có cờ kiểm duyệt \`r.isVerified() == true\` hoặc điểm đánh giá sinh viên \`r.getRating() >= 4.8\` thì đưa vào danh sách **Phòng nổi bật** (\`allFeaturedList\`) để trình chiếu trên băng chuyền thẻ ngang lớn.

### 4.2. Phương thức \`filterByCategory(String categoryId)\` (Lọc tức thì)
\`\`\`java
public void filterByCategory(String categoryId) {
    this.currentSelectedCategoryId = categoryId;
    if ("all".equalsIgnoreCase(categoryId)) {
        _featuredRooms.setValue(new ArrayList<>(allFeaturedList));
        _recommendedRooms.setValue(new ArrayList<>(allRecommendedList));
        return;
    }
    // Lọc theo Category ID mà không gọi lại mạng
    ...
}
\`\`\`
* **Ưu điểm tối ưu tốc độ:** Khi người dùng chạm vào các chip danh mục (vd: bấm "Chung cư mini"), hàm lọc trực tiếp trên bộ nhớ RAM (\`allFeaturedList\` và \`allRecommendedList\`) và phát kết quả về cho LiveData ngay lập tức trong 1 millisecond. Không cần gửi request lên Firestore, giúp tiết kiệm chi phí đọc (read quota) của Firebase.

### 4.3. Phương thức \`filterByKeyword(String query)\`
* Tìm kiếm nhanh tức thì trên Trang chủ khi người dùng gõ vào ô tìm kiếm: So sánh từ khóa với tiêu đề phòng (`title`), địa chỉ (`address`) và khoảng cách địa điểm (`distanceInfo`).

---

## 🔗 5. Mối Liên Kết trong Toàn Ứng Dụng
* **UI Lắng nghe:** Được quan sát bởi [`HomeFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/home/HomeFragment.java).
* **Nguồn dữ liệu:** Gọi nghiệp vụ từ [`RoomRepository.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepository.java).
