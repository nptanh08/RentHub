# 📄 Chi Tiết File Code: Room.java

**Đường dẫn file code:** [\`core/data/model/Room.java\`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/data/model/Room.java)  
**Package:** \`com.project.homefinder.core.data.model\`  
**Phân loại:** \`Core Data Model Entity\`  
**Cơ sở dữ liệu tương ứng:** Cloud Firestore Collection \`/rooms/{roomId}\`  
**Giao diện cài đặt:** \`implements Serializable\`  

---

### PHẦN 1: TỔNG QUAN & PHÂN TÍCH 5W1H (OVERVIEW)

* **What (Chức năng là gì):**  
  Là thực thể dữ liệu (Data Entity Model) trung tâm của toàn bộ dự án RentHub; đại diện cho một bài đăng phòng trọ, chung cư mini hoặc căn hộ cho thuê; lưu trữ đầy đủ các thông số về giá cả, diện tích, địa chỉ, khoảng cách tới trường HUBT, tiện ích, ảnh Cloudinary, tọa độ GPS bản đồ và trạng thái kiểm duyệt chính chủ.
* **Where & Who (Ngữ cảnh):**  
  * **Who:** Do Chủ trọ (\`LANDLORD\`) khởi tạo khi đăng tin, Quản trị viên (\`ADMIN\`) kiểm duyệt (\`isVerified\`) và Khách thuê (\`TENANT\`) xem, tìm kiếm và đặt lịch hẹn.
  * **Where:** Lưu trữ trên Cloud Firestore collection \`rooms\`. Được ánh xạ tự động qua \`doc.toObject(Room.class)\` trong \`RoomRepositoryImpl\`, truyền qua lại giữa các màn hình bằng \`Bundle\`, và đổ dữ liệu vào các Adapter (\`FeaturedRoomAdapter\`, \`RecommendedRoomAdapter\`).
  * **Gọi đến:** Gọi \`DecimalFormat\` để định dạng giá tiền tệ và diện tích hiển thị.
* **Why (Mục đích):**  
  * **Toàn vẹn dữ liệu:** Gom nhóm toàn bộ thuộc tính của một căn phòng trọ vào một đối tượng hướng đối tượng (OOP) duy nhất, loại bỏ việc truyền các biến rời rạc.
  * **Khả năng tuần tự hóa (Serialization):** Cài đặt \`Serializable\` giúp truyền cả đối tượng phòng trọ sang màn hình Chi tiết phòng (SCR_09) qua Navigation SafeArgs/Bundle mà không cần gọi lại mạng Firestore.

---

### PHẦN 2: BẢNG GIẢI THÍCH CHI TIẾT DÒNG CODE (LINE-BY-LINE)

| Dòng / Đoạn Code | Cú pháp & Logic kỹ thuật | Ý nghĩa nghiệp vụ (Tại sao viết như vậy?) |
| :--- | :--- | :--- |
| `Dòng 8` | Khai báo class: `public class Room implements Serializable`. | Triển khai giao diện `Serializable` để hỗ trợ tuần tự hóa đối tượng thành luồng byte truyền qua `Intent` hoặc `Bundle`. |
| `Dòng 10 - 14` | Khai báo 5 hằng số danh mục tĩnh: `CAT_ALL = "all"`, `CAT_PHONG_TRO = "PHONG_TRO"`, `CAT_CHUNG_CU_MINI = "CHUNG_CU_MINI"`, `CAT_CAN_HO = "CAN_HO"`, `CAT_O_GHEP = "O_GHEP"`. | Tránh việc "hardcode" chuỗi ký tự rải rác trong code, đảm bảo tính đồng bộ danh mục giữa Home, Search và BottomSheet. |
| `Dòng 16 - 22` | Khai báo các trường cơ bản: `id`, `landlordId`, `title`, `description`, `price` (double), `deposit` (double), `area` (double). | Lưu trữ thông tin định danh bài đăng, chủ sở hữu, tiêu đề phòng, mô tả chi tiết, giá thuê hàng tháng và diện tích m². |
| `Dòng 23 - 25` | `address`, `distanceInfo`, `category`. | Lưu địa chỉ ngõ/phố/quận, khoảng cách ước tính tới địa điểm quan trọng (vd: "300m gần ĐH Quốc Gia", "Cách trung tâm 1km") và loại hình phòng. Hỗ trợ cả `getDistanceInfo()` và alias tương thích ngược `getDistanceFromHubt()`. |
| `Dòng 26 - 27` | `List<String> images`, `String imageUrl`. | Lưu danh sách URL ảnh chất lượng cao trên CDN Cloudinary và ảnh đại diện chính của căn phòng. |
| `Dòng 28 - 29` | `String highlightTag`, `List<String> amenities`. | Tag nổi bật (vd: "Gần trung tâm", "Ưu đãi mới", "Tự do giờ giấc") và mảng các tiện nghi (Điều hòa, Nóng lạnh, Giờ tự do, Thang máy...). |
| `Dòng 30 - 34` | `boolean isVerified`, `boolean isFavorite`, `double rating`, `int reviewCount`, `String commuteType`. | Cờ chính chủ đã kiểm duyệt, cờ đánh dấu yêu thích, điểm sao đánh giá trung bình, số lượt đánh giá và phương tiện ("walk", "bike"). |
| `Dòng 35 - 39` | `double latitude`, `double longitude`, `String status`, `long createdAt`. | Tọa độ GPS phục vụ Google Maps định vị khoảng cách, trạng thái phòng ("AVAILABLE", "RENTED") và thời gian đăng bài. |
| `Dòng 40 - 45` | Constructor mặc định rỗng (`public Room()`): Khởi tạo sẵn `images = new ArrayList<>()`, `amenities = new ArrayList<>()`, `status = "AVAILABLE"`, `createdAt = System.currentTimeMillis()`. | **Bắt buộc đối với Firebase Firestore:** Firestore SDK yêu cầu constructor không tham số để có thể tự động parse dữ liệu từ JSON sang Object. Khởi tạo sẵn ArrayList tránh lỗi NullPointerException khi duyệt mảng rỗng. |
| `Dòng 65 - 75` | Phương thức `getFormattedPrice()`: Sử dụng `DecimalFormat("#,###")` để chuyển đổi số thực `3500000` thành chuỗi `"3.500.000 đ/tháng"`. Nếu lớn hơn 10 triệu có thể hiển thị `"10.5 triệu/tháng"`. | Tự động định dạng tiền tệ chuẩn tiếng Việt trực quan, không bắt các Adapter phải viết mã định dạng lặp đi lặp lại. |
| `Dòng 77 - 82` | Phương thức `getFormattedArea()`: Trả về chuỗi định dạng `"28 m²"`. | Định dạng hiển thị diện tích phòng chuẩn. |

---

### PHẦN 3: LUỒNG THỰC THI CHI TIẾT (STEP-BY-STEP EXECUTION FLOW)

#### 1. Sơ đồ vòng đời của đối tượng Room (Mermaid Flowchart)
```mermaid
flowchart TD
    Create["Chủ trọ đăng bài / Seed dữ liệu Firestore"] --> Store["Lưu trữ trên Cloud Firestore: /rooms/{roomId}"]
    
    Store --> Fetch["RoomRepository.getAllRooms() / searchAndFilterRooms()"]
    Fetch --> Parse["doc.toObject(Room.class): Tự động nạp các trường dữ liệu"]
    
    Parse --> ModelList["Tập hợp thành List<Room>"]
    ModelList --> Distribute{"Phân phối dữ liệu"}
    
    Distribute -->|Phòng Verified / Rating >= 4.8| Featured["FeaturedRoomAdapter: Hiển thị thẻ ngang lớn 16:10"]
    Distribute -->|Phòng gần HUBT| Recommended["RecommendedRoomAdapter: Hiển thị thẻ dọc 16:9"]
    Distribute -->|Phòng khớp bộ lọc| SearchResults["SearchFragment: Hiển thị danh sách kết quả"]
    
    Featured --> ClickItem["Người dùng bấm vào thẻ phòng"]
    Recommended --> ClickItem
    SearchResults --> ClickItem
    
    ClickItem --> PassBundle["Bundle.putSerializable('room', room) -> Chuyển sang màn Chi tiết phòng"]
```

#### 2. Các bước thực thi theo thứ tự thời gian:
* **Bước 1 (Nhận dữ liệu & Khởi tạo):**
  * Đối tượng `Room` được Firestore SDK khởi tạo thông qua constructor mặc định rỗng.
  * Các trường dữ liệu từ tài liệu JSON được nạp vào thông qua reflection (tự động ánh xạ `price`, `address`, `amenities`...).
* **Bước 2 (Xử lý & Biến đổi dữ liệu):**
  * `RoomRepositoryImpl` gán thêm ID tài liệu bằng `room.setId(doc.getId())`.
  * Trong Adapter, khi chuẩn bị vẽ lên giao diện, các hàm tiện ích `room.getFormattedPrice()` và `room.getFormattedArea()` được gọi để tạo ra các chuỗi hiển thị thân thiện với người dùng.
* **Bước 3 (Kết thúc & Trả về):**
  * Đối tượng `Room` được truyền vào ViewBinding của ViewHolder để hiển thị hình ảnh từ Cloudinary và các thông số chi tiết lên màn hình điện thoại.

---

### ⚠️ CẢNH BÁO TIỀM ẨN (EDGE CASES & NOTES)

1. **Rủi ro thiếu Constructor rỗng:**
   * *Nguy cơ:* Nếu vô tình xóa constructor mặc định `public Room() {}`, hàm `doc.toObject(Room.class)` của Firebase sẽ ném ra ngoại lệ `RuntimeException: Could not deserialize object. Does your class have a public zero-argument constructor?` làm sập app ngay lập tức khi tải danh sách phòng.
2. **Xử lý danh sách tiện ích hoặc ảnh bị null:**
   * Trong một số tài liệu cũ hoặc khi tạo bài đăng chưa có ảnh, trường `images` hoặc `amenities` có thể bị `null`. Constructor mặc định đã chủ động gán `new ArrayList<>()` để bảo đảm các vòng lặp `for (String a : room.getAmenities())` không bao giờ bị văng app do NullPointer.
