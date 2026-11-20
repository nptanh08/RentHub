# 📄 Giải Thích Mã Nguồn: RoomRepository.java

**Đường dẫn file code:** [`RoomRepository.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepository.java)  
**Package:** `com.project.homefinder.core.data.repository`  
**Phân loại:** Repository Interface (Hợp đồng nghiệp vụ Dữ liệu phòng trọ)  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Định nghĩa các phương thức nghiệp vụ thao tác với dữ liệu phòng trọ trong hệ thống RentHub (lấy danh sách phòng nổi bật, phòng gợi ý, lọc theo tiêu chí đa chiều, chi tiết phòng, và các tác vụ CRUD của chủ trọ).
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Được gọi bởi `HomeViewModel`, `SearchViewModel`, và các ViewModel của Chủ trọ / Quản trị viên.
  * **Where (Nhận/Gọi dữ liệu):** Nhận tham số tìm kiếm (`FilterCriteria`), ID phòng (`roomId`), ID chủ trọ (`landlordId`), và trả về danh sách `List<Room>` qua callback.
  * **Why (Tại sao cần):** Trừu tượng hóa nguồn cấp dữ liệu phòng (Firebase Firestore hay tệp dữ liệu mẫu JSON trong thư mục assets khi ngoại tuyến), giúp tầng ViewModel độc lập hoàn toàn với tầng dữ liệu.

---

## 🔍 2. Giải Thích Chi Tiết Cấu Trúc Callback & Các Phương Thức

### 2.1. Generic Interface `Callback<T>`
```java
interface Callback<T> {
    void onSuccess(T result);
    void onError(String errorMessage);
}
```
* Chuẩn hóa việc trả dữ liệu bất đồng bộ:
  * `onSuccess(T result)`: Trả về kết quả kiểu danh sách `List<Room>`, đối tượng đơn `Room`, mã phòng mới `String`, hoặc `Void`.
  * `onError(String errorMessage)`: Thông báo nguyên nhân lỗi.

---

### 2.2. Danh sách các phương thức nghiệp vụ
* **`void getAllRooms(Callback<List<Room>> callback);`**:
  * Lấy toàn bộ danh sách phòng trọ có trong hệ thống.
* **`void getFeaturedRooms(Callback<List<Room>> callback);`**:
  * Lấy danh sách các phòng trọ "Nổi bật" (hiển thị thẻ ngang có nhãn HOT/VIP tại Trang chủ).
* **`void getRecommendedRooms(Callback<List<Room>> callback);`**:
  * Lấy danh sách phòng "Gợi ý cho bạn" (phòng gần trường HUBT dưới 2.5km, giá tốt, đã kiểm duyệt).
* **`void getRoomsByCategory(String category, Callback<List<Room>> callback);`**:
  * Lọc phòng theo danh mục (`PHONG_TRO`, `CHUNG_CU_MINI`, `CAN_HO`, `O_GHEP`).
* **`void searchAndFilterRooms(FilterCriteria criteria, Callback<List<Room>> callback);`**:
  * Tìm kiếm và lọc phòng đa tiêu chí (từ khóa, khoảng giá min-max, quận/huyện, tiện ích kèm theo).
* **`void getRoomById(String roomId, Callback<Room> callback);`**:
  * Lấy thông tin chi tiết một phòng theo mã `roomId` khi người dùng bấm vào xem chi tiết.
* **`void getRoomsByLandlord(String landlordId, Callback<List<Room>> callback);`**:
  * Lấy danh sách các phòng do một chủ trọ cụ thể đăng tin.
* **`void addRoom(Room room, Callback<String> callback);`**:
  * Chủ trọ tạo mới tin đăng phòng trọ. Trả về ID của phòng vừa tạo.
* **`void updateRoom(Room room, Callback<Void> callback);`**:
  * Cập nhật thông tin phòng đã đăng (sửa giá, đổi ảnh, cập nhật trạng thái phòng còn/hết).
* **`void deleteRoom(String roomId, Callback<Void> callback);`**:
  * Xóa bỏ bài đăng phòng trọ.

---

## 🔗 4. Sơ Đồ Kiến Trúc (Architecture Diagram)

```mermaid
flowchart LR
    VMHome["HomeViewModel"] -->|Gọi getFeatured / getRecommended| Repo["RoomRepository"]
    VMSearch["SearchViewModel"] -->|Gọi searchAndFilterRooms| Repo
    VMLandlord["LandlordViewModel"] -->|Gọi addRoom / updateRoom| Repo
    Repo -.->|Triển khai thực tế| RepoImpl["RoomRepositoryImpl"]
    RepoImpl --> Firestore["Firebase Firestore (rooms collection)"]
    RepoImpl --> Assets["Offline JSON Fallback (assets/sample_rooms.json)"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Fallback dữ liệu ngoại tuyến:**
   * Trong trường hợp thiết bị mất mạng hoặc Firestore chưa tạo dữ liệu, lớp triển khai `RoomRepositoryImpl` đã được thiết kế để tự động đọc dữ liệu mẫu từ `assets` để sinh viên bảo vệ đồ án luôn có dữ liệu hiển thị mượt mà.
