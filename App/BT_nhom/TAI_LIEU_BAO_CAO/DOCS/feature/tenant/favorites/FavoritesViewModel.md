# 📄 FavoritesViewModel.java

**Đường dẫn file code:** [`feature/tenant/favorites/FavoritesViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/favorites/FavoritesViewModel.java)  
**Package:** `com.project.homefinder.feature.tenant.favorites`  
**Phân loại:** ViewModel Tenant (SCR_13)  
**Kế thừa & Annotation:** `BaseViewModel`, `@HiltViewModel`  

---

🎯 **Mục đích tổng quát:**  
ViewModel quản lý logic nghiệp vụ và trạng thái dữ liệu của màn hình Phòng trọ Yêu thích (SCR_13). ViewModel chịu trách nhiệm lấy dữ liệu phòng yêu thích từ `RoomRepository`, lưu trữ bộ đệm trên RAM để thực hiện tính toán số lượng phòng (tổng số, còn phòng, gần trường, dưới 3.5 tr), thực thi lọc danh mục và sắp xếp (mới lưu, giá tăng dần, giá giảm dần) tức thì mà không cần gọi lại mạng.

---

## 📌 1. Tổng quan & Vị trí trong Kiến trúc

* **Vị trí trong dự án:** Nằm trong package `com.project.homefinder.feature.tenant.favorites`, thuộc tầng Presentation & State Management theo kiến trúc MVVM.
* **Kế thừa:** `BaseViewModel`, sở hữu các `LiveData` dùng chung như `isLoading`, `errorMessage` và cơ chế quản lý coroutine/scope an toàn.
* **Dependency Injection:** `@HiltViewModel` kết hợp `@Inject` tiêm `RoomRepository`.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* `public static final String FILTER_ALL = "all";`:
  * Hằng số lọc hiển thị tất cả các phòng đã lưu.
* `public static final String FILTER_AVAILABLE = "available";`:
  * Hằng số lọc chỉ hiển thị các phòng còn trống (`status == "AVAILABLE"`).
* `public static final String FILTER_NEAR_HUBT = "near_hubt";`:
  * Hằng số lọc các phòng nằm gần trường ĐH HUBT (khu vực Vĩnh Tuy, Lĩnh Nam).
* `public static final String FILTER_UNDER_35 = "under_35";`:
  * Hằng số lọc các phòng có giá thuê dưới hoặc bằng 3.5 triệu/tháng.
* `public static final String SORT_NEWEST = "Mới lưu";`:
  * Sắp xếp theo thứ tự mới lưu nhất.
* `public static final String SORT_PRICE_ASC = "Giá tăng dần";`:
  * Sắp xếp giá từ thấp đến cao.
* `public static final String SORT_PRICE_DESC = "Giá giảm dần";`:
  * Sắp xếp giá từ cao xuống thấp.
* `public LiveData<List<Room>> favoriteRooms`:
  * Danh sách phòng yêu thích đã qua xử lý lọc và sắp xếp để hiển thị lên giao diện.
* `public LiveData<Integer> totalCount`, `availableCount`, `nearHubtCount`, `under35Count`:
  * Các LiveData chứa số lượng phòng tương ứng với từng chip để hiển thị nhãn số lượng trên tab.

---

## ⚙️ 3. Các Phương Thức & Logic Cốt Lõi (Methods & Logic)

### 3.1. Phương thức `loadFavoriteRooms()`
* Kích hoạt lấy dữ liệu từ `roomRepository.getFavoriteRooms(...)`.
* Sau khi nhận dữ liệu từ Repository, cập nhật vào bộ đệm `allFavoriteRooms`, gọi `calculateCounts()` để đếm số lượng cho các chip, sau đó gọi `applyFilterAndSort()` để phát dữ liệu tới `favoriteRooms`.

---

### 3.2. Phương thức `calculateCounts()`
```java
private void calculateCounts() {
    int total = allFavoriteRooms.size();
    int avail = 0;
    int near = 0;
    int under35 = 0;

    for (Room r : allFavoriteRooms) {
        if ("AVAILABLE".equalsIgnoreCase(r.getStatus())) {
            avail++;
        }
        if (r.getAddress() != null && (r.getAddress().toLowerCase().contains("vĩnh tuy") 
                || r.getAddress().toLowerCase().contains("lĩnh nam")
                || (r.getDistanceInfo() != null && r.getDistanceInfo().toLowerCase().contains("hubt")))) {
            near++;
        }
        if (r.getPrice() <= 3500000) {
            under35++;
        }
    }

    _totalCount.setValue(total);
    _availableCount.setValue(avail);
    _nearHubtCount.setValue(near);
    _under35Count.setValue(under35);
}
```
* **Nhiệm vụ:** Duyệt qua danh sách bộ nhớ đệm và tính toán chính xác số lượng cho từng chip lọc, cập nhật ngay lập tức lên LiveData.

---

### 3.3. Phương thức `cycleSort()`
* Cho phép người dùng chuyển đổi vòng lặp giữa các kiểu sắp xếp:
  $$\text{Mới lưu} \rightarrow \text{Giá tăng dần} \rightarrow \text{Giá giảm dần} \rightarrow \text{Mới lưu}$$
* Tự động gọi `applyFilterAndSort()` để sắp xếp lại danh sách trên bộ nhớ RAM.

---

### 3.4. Phương thức `removeFavorite(Room room, Callback<Boolean> callback)`
* Gọi `roomRepository.toggleFavorite(room.getId(), ...)` để cập nhật trạng thái trên Firestore và Local Cache.
* Xóa phòng khỏi `allFavoriteRooms`, tính lại số lượng và cập nhật giao diện mượt mà.

---

## 🛡️ 4. Hiệu Năng & Tối Ưu Bộ Nhớ

* **Lọc trên RAM (In-Memory Processing):** Toàn bộ thao tác chuyển chip lọc và đổi kiểu sắp xếp diễn ra trong $\sim 1\text{ms}$ trên danh sách RAM, không tạo network request lên Firebase Firestore, giúp tiết kiệm triệt để quota đọc và phản hồi mượt mà cho người dùng.
