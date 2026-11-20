# 📄 Chi Tiết File Code: RoomRepositoryImpl.java

**Đường dẫn file code:** [\`core/data/repository/RoomRepositoryImpl.java\`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepositoryImpl.java)  
**Package:** \`com.project.homefinder.core.data.repository\`  
**Phân loại:** \`Core Data Repository Implementation\`  
**Interface cài đặt:** [\`RoomRepository.java\`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/repository/RoomRepository.java)  
**Annotation:** \`@Singleton\` (Dagger Hilt)  

---

### PHẦN 1: TỔNG QUAN & PHÂN TÍCH 5W1H (OVERVIEW)

* **What (Chức năng là gì):**  
  Là lớp triển khai thực tế (Implementation) của tầng truy xuất dữ liệu phòng trọ; chịu trách nhiệm đọc/ghi dữ liệu từ Cloud Firestore collection \`rooms\`, thực hiện thuật toán tìm kiếm và lọc đa điều kiện trên bộ nhớ đệm (in-memory multi-criteria filtering), và cung cấp cơ chế dự phòng ngoại tuyến (Offline Fallback) bằng cách nạp dữ liệu từ file JSON nội bộ trong thư mục \`assets/sample_rooms.json\`.
* **Where & Who (Ngữ cảnh):**  
  * **Who:** Đóng vai trò là cầu nối cung cấp dữ liệu phòng trọ cho toàn bộ ứng dụng, được gọi bởi \`HomeViewModel\` (lấy danh sách phòng nổi bật/đề xuất) và \`SearchViewModel\` (tìm kiếm và áp dụng bộ lọc).
  * **Where:** Nằm tại tầng \`core.data.repository\`; giao tiếp với dịch vụ đám mây \`FirebaseFirestore\`, đọc tài nguyên \`Context.getAssets()\` và trả dữ liệu về qua callback \`RoomRepository.Callback<T>\`.
  * **Gọi đến:** Gọi Google Cloud Firestore SDK (\`FirebaseFirestore\`, \`DocumentSnapshot\`, \`Query\`), mô hình \`Room\`, và bộ lọc \`FilterCriteria\`.
* **Why (Mục đích):**  
  * **Mô hình Repository Pattern:** Tách biệt hoàn toàn tầng giao diện (UI) và tầng lưu trữ dữ liệu (Data Source). Nếu sau này dự án chuyển từ Firebase sang RESTful API/Spring Boot hoặc Room Database cục bộ, chỉ cần sửa tại file này mà không phải sửa một dòng code nào trong \`HomeViewModel\` hay \`SearchViewModel\`.
  * **Tính bền vững (Resilience):** Cơ chế fallback đọc file \`assets\` đảm bảo ứng dụng không bao giờ bị trắng trang hay crash khi điện thoại mất kết nối Internet hoặc khi server Firebase hết hạn mức truy vấn (quota limit).

---

### PHẦN 2: BẢNG GIẢI THÍCH CHI TIẾT DÒNG CODE (LINE-BY-LINE)

| Dòng / Đoạn Code | Cú pháp & Logic kỹ thuật | Ý nghĩa nghiệp vụ (Tại sao viết như vậy?) |
| :--- | :--- | :--- |
| `Dòng 22 - 35` | Annotation `@Singleton`, khai báo `COLLECTION_ROOMS = "rooms"`, tiêm `FirebaseFirestore` và `@ApplicationContext Context` qua constructor `@Inject`. | Đảm bảo duy nhất 1 instance của Repository tồn tại trong toàn bộ vòng đời ứng dụng, quản lý tài nguyên mạng và bộ nhớ tối ưu. |
| `Dòng 38 - 57` | Phương thức `getAllRooms`: Gọi `firestore.collection("rooms").orderBy("createdAt", Query.Direction.DESCENDING).get()`. | Lấy toàn bộ danh sách phòng trọ sắp xếp theo thời gian mới đăng lên trước. |
| `Dòng 45 - 51` | Vòng lặp `for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments())`: Chuyển đổi dữ liệu JSON thành đối tượng Java qua `doc.toObject(Room.class)` và gán ID tài liệu bằng `room.setId(doc.getId())`. | Kỹ thuật Mapping tự động của Firebase: Ánh xạ chính xác các trường dữ liệu trên Firestore vào thuộc tính của class `Room`. |
| `Dòng 53 - 56` | Khối `else` khi Firestore trả về danh sách rỗng: Gọi `callback.onSuccess(getFallbackRooms())`. | Đảm bảo trải nghiệm sinh viên: Luôn có dữ liệu mẫu phòng trọ quanh HUBT để trải nghiệm kể cả khi cơ sở dữ liệu trên mây chưa kịp nạp dữ liệu. |
| `Dòng 58 - 64` | `addOnFailureListener`: Bắt ngoại lệ lỗi mạng hoặc lỗi phân quyền Firestore, ghi log lỗi bằng `Log.e` và tự động kích hoạt `getFallbackRooms()`. | Cơ chế chịu lỗi (Fault Tolerance): Ứng dụng tự phục hồi khi mất mạng hoặc timeout mà không làm người dùng bị gián đoạn. |
| `Dòng 102 - 145` | Phương thức `searchAndFilterRooms(FilterCriteria criteria, Callback)`: Lấy toàn bộ phòng rồi chạy thuật toán lọc đa điều kiện trong bộ nhớ. | Tránh việc tạo quá nhiều chỉ mục phức tạp (Composite Indexes) trên Firestore tốn kém chi phí, chuyển sang lọc in-memory siêu tốc. |
| `Dòng 115 - 120` | Thuật toán lọc từ khóa: Kiểm tra `title.toLowerCase().contains(keyword)` hoặc `address.toLowerCase().contains(keyword)`. | Cho phép tìm kiếm linh hoạt theo cả tên phòng và địa chỉ ngõ/phố/phường. |
| `Dòng 122 - 125` | Thuật toán lọc giá: `room.getPrice() >= criteria.getMinPrice() && room.getPrice() <= criteria.getMaxPrice()`. | Đối chiếu chính xác khoảng giá người dùng kéo trên thanh trượt Material RangeSlider. |
| `Dòng 127 - 130` | Thuật toán lọc quận huyện: Kiểm tra `room.getAddress().toLowerCase().contains(district.toLowerCase())`. | Lọc chính xác các phòng nằm trong địa bàn quận sinh viên chọn (Hai Bà Trưng, Hoàng Mai...). |
| `Dòng 132 - 135` | Thuật toán lọc danh mục: `criteria.getCategory().equalsIgnoreCase(room.getCategory())`. | Phân loại đúng nhóm phòng: Phòng khép kín, Chung cư mini, Căn hộ, Ở ghép. |
| `Dòng 137 - 142` | Thuật toán lọc tiện ích: Sử dụng `room.getAmenities().containsAll(criteria.getRequiredAmenities())`. | Điều kiện logic "AND": Đảm bảo căn phòng phải chứa ĐẦY ĐỦ TẤT CẢ các tiện ích bắt buộc mà sinh viên đã tích chọn (ví dụ: vừa có Điều hòa, vừa có Nóng lạnh và Giờ giấc tự do). |
| `Dòng 280 - 320` | Phương thức `loadRoomsFromAssets()`: Mở luồng đọc `context.getAssets().open("sample_rooms.json")`, đọc qua `BufferedReader` và parse chuỗi JSON thành danh sách `List<Room>`. | Đọc trực tiếp tệp dữ liệu mẫu ngoại tuyến được đóng gói sẵn trong tệp APK của ứng dụng. |

---

### PHẦN 3: LUỒNG THỰC THI CHI TIẾT (STEP-BY-STEP EXECUTION FLOW)

#### 1. Sơ đồ luồng truy xuất & lọc dữ liệu (Mermaid Flowchart)
```mermaid
flowchart TD
    Request["ViewModel yêu cầu: searchAndFilterRooms(criteria)"] --> CheckNet["Gửi truy vấn get() lên Firestore /rooms"]
    
    CheckNet -->|Thành công| Parse["Parse DocumentSnapshot -> List<Room>"]
    CheckNet -->|Mất mạng / Lỗi Firestore| Fallback["Kích hoạt loadRoomsFromAssets(): Đọc sample_rooms.json"]
    
    Parse --> FilterStep["Bắt đầu chu trình Lọc đa tiêu chí (In-memory Filtering)"]
    Fallback --> FilterStep
    
    FilterStep --> Cond1{"1. Khớp từ khóa trong title/address?"}
    Cond1 -->|Không| Reject["Bỏ qua phòng này"]
    Cond1 -->|Khớp| Cond2{"2. Nằm trong khoảng minPrice - maxPrice?"}
    
    Cond2 -->|Không| Reject
    Cond2 -->|Khớp| Cond3{"3. Địa chỉ thuộc Quận/Huyện được chọn?"}
    
    Cond3 -->|Không| Reject
    Cond3 -->|Khớp| Cond4{"4. Chứa toàn bộ tiện ích bắt buộc (containsAll)?"}
    
    Cond4 -->|Không| Reject
    Cond4 -->|Đạt đủ mọi điều kiện| Accept["Thêm vào matchedRooms"]
    
    Accept --> ReturnResult["callback.onSuccess(matchedRooms) -> Bắn về ViewModel"]
```

#### 2. Các bước thực thi theo thứ tự thời gian:
* **Bước 1 (Nhận dữ liệu & Khởi tạo):**
  * `SearchViewModel` truyền đối tượng `FilterCriteria` vào phương thức `searchAndFilterRooms()`.
  * Repository mở kết nối tới Cloud Firestore collection `rooms`. Nếu có mạng, dữ liệu thực tế được tải về; nếu offline, luồng đọc `sample_rooms.json` trong `assets` được kích hoạt thay thế.
* **Bước 2 (Xử lý & Biến đổi dữ liệu):**
  * Khởi tạo mảng kết quả `matchedRooms = new ArrayList<>()`.
  * Duyệt qua từng phòng trong danh sách thô:
    1. So khớp từ khóa không phân biệt hoa thường.
    2. So khớp dải giá: đảm bảo giá thuê nằm trong khoảng `[minPrice, maxPrice]`.
    3. So khớp quận huyện địa bàn sinh viên chọn.
    4. Kiểm tra điều kiện ngặt nghèo về tiện ích thông qua hàm `containsAll()`. Chỉ những phòng có đủ tất cả các tiện ích được yêu cầu mới vượt qua bước này.
* **Bước 3 (Kết thúc & Trả về):**
  * Kích hoạt `callback.onSuccess(matchedRooms)`.
  * `SearchViewModel` nhận danh sách, cập nhật LiveData `searchResults` và số lượng phòng khớp để hiển thị ngay lập tức lên màn hình tìm kiếm.

---

### ⚠️ CẢNH BÁO TIỀM ẨN (EDGE CASES & NOTES)

1. **Rủi ro NullPointerException khi parse JSON từ Firestore:**
   * *Nguy cơ:* Nếu một tài liệu trên Firestore bị thiếu một trường dữ liệu (ví dụ: trường `amenities` hoặc `images` bị `null`), các hàm như `room.getAmenities().containsAll(...)` sẽ ném ra lỗi `NullPointerException` làm chết app.
   * *Giải pháp đã cài đặt:* Trong Constructor mặc định của [`Room.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/Room.java), các danh sách luôn được khởi tạo sẵn: `this.images = new ArrayList<>(); this.amenities = new ArrayList<>();`.
2. **Điểm tối ưu hóa hiệu năng (Scalability):**
   * Hiện tại việc lọc được thực hiện in-memory (tải danh sách về rồi lọc trên CPU của điện thoại). Cách này cực kỳ nhanh khi số lượng phòng từ vài chục đến vài trăm phòng.
   * Trong tương lai khi sàn RentHub mở rộng lên hàng chục nghìn phòng trọ, nên chuyển một phần logic lọc (như lọc theo Quận và khoảng giá) lên truy vấn Firestore Query dạng `whereEqualTo("district", ...).whereGreaterThanOrEqualTo("price", ...)` kết hợp phân trang `limit(20)` để tiết kiệm băng thông.
