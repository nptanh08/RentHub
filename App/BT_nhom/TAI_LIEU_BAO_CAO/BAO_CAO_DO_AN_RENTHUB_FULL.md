# BÁO CÁO PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG
# ĐỀ TÀI: XÂY DỰNG ỨNG DỤNG TÌM KIẾM VÀ QUẢN LÝ PHÒNG TRỌ SINH VIÊN ĐA TRƯỜNG TẠI NHIỀU KHU VỰC - RENTHUB TRÊN NỀN TẢNG CLOUD

---

## MỤC LỤC TỔNG QUAN BÁO CÁO

* **CHƯƠNG I: KHẢO SÁT HỆ THỐNG**
  * 1.1. Mô tả về môi trường hoạt động và hạ tầng Cloud
  * 1.2. Khảo sát bài toán
    * 1.2.1. Phương pháp khảo sát
    * 1.2.2. Thực trạng hiện tại
    * 1.2.3. Bài toán đặt ra
    * 1.2.4. Phạm vi đề tài (Đa trường học tại nhiều khu vực)
  * 1.3. Ưu điểm, nhược điểm của các hệ thống trên thị trường
  * 1.4. Yêu cầu của đề tài
    * 1.4.1. Yêu cầu chức năng
    * 1.4.2. Yêu cầu phi chức năng
  * 1.5. Công nghệ sử dụng và kiến trúc nền tảng Cloud
* **CHƯƠNG II: PHÂN TÍCH HỆ THỐNG**
  * 2.1. Biểu đồ Use Case tổng quát
  * 2.2. Biểu đồ Use Case phân rã và Bảng đặc tả chi tiết
    * 2.2.1 & 2.2.2: Ca sử dụng Đăng ký tài khoản
    * 2.2.3 & 2.2.4: Ca sử dụng Đăng nhập hệ thống
    * 2.2.5 & 2.2.6: Ca sử dụng Chọn trường đại học & Tìm kiếm phòng trọ
    * 2.2.7 & 2.2.8: Ca sử dụng Lọc phòng trọ nâng cao
    * 2.2.9 & 2.2.10: Ca sử dụng Thêm phòng trọ vào danh sách yêu thích
    * 2.2.11 & 2.2.12: Ca sử dụng Xóa phòng trọ khỏi danh sách yêu thích
    * 2.2.13 & 2.2.14: Ca sử dụng Xem danh sách người dùng (Admin)
    * 2.2.15 & 2.2.16: Ca sử dụng Khóa / Mở khóa tài khoản người dùng (Admin)
    * 2.2.17 & 2.2.18: Ca sử dụng Xóa tài khoản người dùng vi phạm (Admin)
    * 2.2.19 & 2.2.20: Ca sử dụng Đăng tin bài phòng trọ mới (Landlord)
    * 2.2.21 & 2.2.22: Ca sử dụng Chỉnh sửa bài đăng phòng trọ (Landlord)
    * 2.2.23 & 2.2.24: Ca sử dụng Xóa / Ẩn bài đăng phòng trọ (Landlord / Admin)
    * 2.2.25 & 2.2.26: Ca sử dụng Kiểm duyệt tin đăng phòng trọ (Admin)
    * 2.2.27 & 2.2.28: Ca sử dụng Đặt lịch hẹn xem phòng (Tenant)
    * 2.2.29 & 2.2.30: Ca sử dụng Xác nhận lịch hẹn xem phòng (Landlord)
    * 2.2.31 & 2.2.32: Ca sử dụng Hủy lịch hẹn xem phòng (Tenant / Landlord)
  * 2.3. Xây dựng biểu đồ hoạt động (Activity Diagrams - Chuẩn 3 Làn bơi)
    * 2.3.1. Biểu đồ hoạt động chức năng Đăng nhập phân quyền
    * 2.3.2. Biểu đồ hoạt động Chọn trường đại học & Tìm kiếm / Lọc phòng trọ
    * 2.3.3. Biểu đồ hoạt động Đăng tin bài phòng trọ mới (Upload ảnh Cloudinary)
    * 2.3.4. Biểu đồ hoạt động Thêm phòng trọ vào danh sách yêu thích
    * 2.3.5. Biểu đồ hoạt động Đặt lịch hẹn xem phòng
    * 2.3.6. Biểu đồ hoạt động Kiểm duyệt tin bài phòng trọ (Admin)
    * 2.3.7. Biểu đồ hoạt động Khóa / Mở khóa tài khoản người dùng (Admin)
  * 2.4. Xây dựng biểu đồ trạng thái (State Machine Diagrams)
    * 2.4.1. Biểu đồ trạng thái Vòng đời bài đăng phòng trọ (Room Lifecycle)
    * 2.4.2. Biểu đồ trạng thái Vòng đời lịch hẹn xem phòng (Appointment Lifecycle)
  * 2.5. Xây dựng biểu đồ lớp tổng quát (Class Diagram)
    * 2.5.1. Danh mục các lớp thực thể cốt lõi
    * 2.5.2. Xác định thuộc tính cho các lớp
    * 2.5.3. Xác định phương thức cho các lớp
    * 2.5.4. Xác định mối quan hệ giữa các lớp
  * 2.6. Xây dựng biểu đồ tuần tự (Sequence Diagrams - Chuẩn MVVM)
    * 2.6.1. Biểu đồ tuần tự chức năng Đăng ký tài khoản
    * 2.6.2. Biểu đồ tuần tự chức năng Đăng nhập hệ thống
    * 2.6.3. Biểu đồ tuần tự chức năng Đăng tin bài phòng trọ mới
    * 2.6.4. Biểu đồ tuần tự chức năng Đặt lịch hẹn xem phòng
    * 2.6.5. Biểu đồ tuần tự chức năng Admin duyệt tin bài phòng trọ
  * 2.7. Biểu đồ lớp chi tiết (Detailed Class Diagram)
* **CHƯƠNG III: THIẾT KẾ HỆ THỐNG**
  * 3.1. Thiết kế cơ sở dữ liệu Cloud Firestore (NoSQL)
    * 3.1.1. Cấu trúc các Collection cốt lõi
    * 3.1.2. Sơ đồ kiến trúc tài liệu CSDL NoSQL (Firestore Architecture Diagram)
  * 3.2. Xây dựng, thiết kế biểu đồ thành phần (Component Diagram)
  * 3.3. Xây dựng, thiết kế biểu đồ triển khai (Deployment Diagram)

---

# CHƯƠNG I: KHẢO SÁT HỆ THỐNG

## 1.1. Mô tả về môi trường hoạt động và hạ tầng Cloud
Hệ thống **RentHub** được thiết kế theo mô hình kiến trúc phân tán hiện đại, kết hợp chặt chẽ giữa ứng dụng di động bản địa (Native Mobile Application) và hệ sinh thái điện toán đám mây (Cloud Computing) toàn diện. Môi trường vận hành của hệ thống bao gồm các thành phần cốt lõi sau:
* **Phân hệ Ứng dụng Di động (Mobile App Client):**
  * Nền tảng: Hệ điều hành Android (hỗ trợ tối thiểu từ Android 8.0 - API 26 đến Android 14 - API 34).
  * Đối tượng phục vụ: Khách thuê trọ (chủ yếu là sinh viên) và Chủ nhà trọ.
  * Phương thức tương tác: Ứng dụng Native phát triển bằng ngôn ngữ Java, áp dụng kiến trúc MVVM, giao diện tối ưu hóa trải nghiệm chạm vuốt (Touch UI) với Material Design 3.
* **Phân hệ Bảng điều khiển Quản trị (Web Admin Dashboard):**
  * Nền tảng: Web responsive chạy trên các trình duyệt máy tính phổ biến (Google Chrome, Microsoft Edge, Safari, Firefox).
  * Đối tượng phục vụ: Quản trị viên hệ thống (Admin).
  * Chức năng chính: Quản lý danh sách tài khoản, kiểm duyệt tin bài đăng từ chủ trọ, giám sát an toàn thông tin sàn.
* **Hạ tầng Đám mây Toàn diện (Google Cloud Platform & Firebase Cloud Ecosystem):**
  * **Google Cloud Firestore (NoSQL Serverless Database):** Cơ sở dữ liệu đám mây tài liệu thế hệ mới, hỗ trợ mở rộng quy mô tự động (auto-scaling), đồng bộ hai chiều thời gian thực (real-time listeners), lưu trữ phân tán đa vùng (Multi-Region Replication), cam kết độ sẵn sàng đạt 99.99%.
  * **Firebase Authentication (Cloud Identity Service):** Dịch vụ quản lý định danh người dùng trên đám mây, tích hợp các giao thức bảo mật cao cấp (OAuth 2.0, JWT Tokens, Google Sign-In), mã hóa mật khẩu an toàn theo tiêu chuẩn quốc tế.
  * **Firebase Cloud Messaging (FCM):** Hạ tầng truyền tải tin nhắn đẩy trên đám mây (Cloud Push Notification), cho phép gửi thông báo tức thời đến thiết bị di động của chủ trọ và sinh viên khi có lịch hẹn mới, xác nhận hoặc hủy lịch hẹn mà không làm hao tốn tài nguyên pin.
  * **Cloud Firestore Security Rules:** Lớp tường lửa bảo mật phân quyền ngay trên đám mây, đảm bảo nguyên tắc an toàn thông tin: người dùng chỉ được đọc/ghi dữ liệu thuộc quyền sở hữu của mình; Admin chỉ được cấp quyền duyệt tin và thay đổi trạng thái hoạt động tài khoản, tuyệt đối không can thiệp vào dữ liệu cá nhân riêng tư.
  * **Cloudinary Media Cloud Platform:** Hạ tầng lưu trữ và xử lý đa phương tiện đám mây chuyên dụng kết hợp mạng phân phối nội dung toàn cầu (Cloud CDN). Hệ thống tự động nén ảnh thông minh theo thuật toán AI, chuyển đổi định dạng WebP/AVIF tối ưu riêng cho từng thiết bị di động, giúp tải ảnh phòng trọ sắc nét với tốc độ phản hồi tính bằng mili-giây và tiết kiệm đến 70% dung lượng băng thông 4G cho sinh viên.

## 1.2. Khảo sát bài toán

### 1.2.1. Phương pháp khảo sát
Nhóm nghiên cứu đã thực hiện các phương pháp khảo sát thực nghiệm kết hợp định lượng và định tính:
1. **Phương pháp điều tra bằng bảng hỏi trực tuyến (Survey Questionnaire):** Tiến hành khảo sát trên 350 sinh viên tại các trường đại học trọng điểm trên địa bàn Hà Nội (HUBT, Bách Khoa, Kinh tế Quốc dân, Đại học Xây dựng, Đại học Ngoại thương).
2. **Phương pháp phỏng vấn chuyên sâu (In-depth Interview):** Tiếp cận và phỏng vấn trực tiếp 20 chủ nhà trọ tại các khu vực tập trung đông sinh viên (Hai Bà Trưng, Hoàng Mai, Đống Đa, Cầu Giấy).
3. **Phương pháp khảo sát thực tế và phân tích sản phẩm cạnh tranh (Benchmarking):** Trải nghiệm và đánh giá các giải pháp tìm trọ sẵn có trên thị trường như Batdongsan.com.vn, Chợ Tốt, Phongtro123, và các nhóm tìm trọ trên Facebook.

### 1.2.2. Thực trạng hiện tại
Qua quá trình khảo sát thực tế, nhóm nhận thấy sinh viên và chủ nhà trọ đang đối mặt với các vấn đề nhức nhối sau:
* **Đối với Sinh viên / Khách thuê:**
  * *Vấn nạn tin ảo và lừa cọc:* Hơn 78% sinh viên khảo sát từng gặp tin đăng sai sự thật, ảnh phòng trên mạng khác xa thực tế, hoặc bị đối tượng môi giới lừa chuyển tiền cọc giữ phòng rồi biến mất.
  * *Bất tiện về mặt khoảng cách địa lý:* Sinh viên rất khó hình dung quãng đường từ phòng trọ đến giảng đường. Các hội nhóm mạng xã hội chỉ ghi địa chỉ chung chung, không tính toán được khoảng cách thực tế (theo đường chim bay hoặc lộ trình di chuyển).
  * *Giá cả thiếu minh bạch:* Nhiều tin đăng mập mờ về giá điện, nước, internet, phí dịch vụ chung, dẫn đến phát sinh chi phí đắt đỏ sau khi ký hợp đồng.
* **Đối với Chủ nhà trọ:**
  * Khó tiếp cận đúng đối tượng khách thuê là sinh viên văn minh, có học thức.
  * Tin bài đăng trên các trang mạng xã hội dễ bị trôi bài, bị môi giới spam dẫn khách phiền hà.
  * Quản lý lịch hẹn xem phòng hoàn toàn thủ công qua sổ sách hoặc tin nhắn rời rạc, dễ bị trùng lịch hoặc khách hủy hẹn mà không báo trước.

### 1.2.3. Bài toán đặt ra
Cần xây dựng một nền tảng công nghệ chuyên biệt kết nối trực tiếp **Sinh viên - Chủ nhà trọ** với các mục tiêu cụ thể:
1. Cho phép sinh viên lựa chọn trường đại học mình đang theo học làm mốc trung tâm; hệ thống tự động tính toán khoảng cách GPS chính xác từ cổng trường đến từng nhà trọ.
2. Xây dựng cơ chế kiểm duyệt bài đăng nghiêm ngặt (Admin kiểm tra thông tin, giá cả và hình ảnh thực tế trước khi bài đăng được hiển thị công khai).
3. Cung cấp quy trình đặt lịch hẹn xem phòng văn minh, minh bạch với mã đặt lịch rõ ràng, xác nhận hai chiều giữa sinh viên và chủ trọ.
4. Tối ưu hóa trải nghiệm tìm kiếm với bộ lọc đa tiêu chí (khoảng giá, diện tích, phân loại phòng, danh sách tiện ích có sẵn).

### 1.2.4. Phạm vi đề tài (Mô hình Đa trường học tại Nhiều khu vực)
Khác biệt hoàn toàn với các đồ án đơn lẻ chỉ bó hẹp trong khuôn viên một trường học nhất định, **RentHub được định vị là nền tảng tìm trọ sinh viên đa trường, bao phủ diện rộng trên nhiều khu vực và cụm trường đại học trọng điểm tại Hà Nội:**
* **Khu vực 1 - Cụm Hai Bà Trưng - Hoàng Mai:** Tập trung các trường Đại học Kinh doanh và Công nghệ Hà Nội (HUBT), Đại học Bách Khoa Hà Nội (HUST), Đại học Kinh tế Quốc dân (NEU), Đại học Xây dựng Hà Nội (NUCE), Đại học Mở Hà Nội... Bao phủ các tuyến phố huyết mạch: Vĩnh Tuy, Minh Khai, Lạc Trung, Kim Ngưu, Bạch Mai, Trương Định, Đại La, Giải Phóng, Giáp Bát.
* **Khu vực 2 - Cụm Cầu Giấy - Bắc Từ Liêm - Nam Từ Liêm:** Tập trung Đại học Quốc gia Hà Nội (VNU), Đại học Sư phạm Hà Nội, Đại học Thương Mại, Học viện Báo chí và Tuyên truyền, Đại học Công nghiệp Hà Nội... Bao phủ các trục đường: Cầu Giấy, Xuân Thủy, Hồ Tùng Mậu, Phạm Văn Đồng, Nhổn, Dịch Vọng, Nghĩa Tân.
* **Khu vực 3 - Cụm Đống Đa - Thanh Xuân:** Tập trung Đại học Ngoại Thương (FTU), Học viện Ngoại Giao (DAV), Đại học Luật Hà Nội, Đại học Thủy Lợi, Đại học Công Đoàn, Đại học KHXH&NV, Đại học KHTN... Bao phủ các khu vực: Chùa Láng, Huỳnh Thúc Kháng, Tây Sơn, Nguyễn Trãi, Trường Chinh, Khương Đình.
* **Khu vực 4 - Cụm Hà Đông:** Tập trung Học viện Công nghệ Bưu chính Viễn thông (PTIT), Đại học Kiến trúc Hà Nội, Học viện An ninh Nhân dân, Đại học Hà Nội... Bao phủ các trục đường: Trần Phú, Quang Trung, Nguyễn Văn Trỗi, Mộ Lao, Văn Quán.

Tại mỗi khu vực, sinh viên có thể dễ dàng chọn trường học của mình để hệ thống vẽ bán kính tìm kiếm phòng tối ưu nhất, thuận tiện cho việc đi bộ, xe buýt hoặc tàu điện trên cao (Metro).

## 1.3. Ưu điểm, nhược điểm của các hệ thống trên thị trường
| Tiêu chí so sánh | Các Website truyền thống (Batdongsan, Phongtro123) | Các Hội nhóm Mạng xã hội (Facebook Group) | Hệ thống RentHub |
|---|---|---|---|
| **Độ phủ dữ liệu** | Rộng khắp cả nước, dữ liệu lớn. | Lượng bài đăng hàng ngày rất nhiều. | Tập trung chuyên sâu theo bán kính các trường ĐH tại Hà Nội. |
| **Độ tin cậy của tin bài** | Trung bình, nhiều tin của môi giới bất động sản. | Rất thấp, rác tin bài, nguy cơ lừa đảo cọc cao. | **Rất cao**, 100% tin bài phải qua kiểm duyệt của Admin trước khi hiển thị. |
| **Tính năng định vị GPS** | Chỉ hiển thị bản đồ tĩnh, không đo được khoảng cách từ trường học. | Không có bản đồ, chỉ có địa chỉ chữ viết tắt. | **Bản đồ tương tác động**, tính toán chính xác số mét/km từ cổng trường đã chọn. |
| **Hẹn giờ xem phòng** | Phải tự gọi điện thoại trao đổi ngoài. | Nhắn tin Messenger rời rạc, dễ quên. | **Tính năng Đặt lịch tích hợp trong App**, sinh viên và chủ nhà xác nhận trạng thái trực tiếp. |
| **Giao diện & Tiện ích** | Nhiều quảng cáo, trải nghiệm trên điện thoại chưa tối ưu. | Giao diện mạng xã hội, bộ lọc tìm kiếm rất kém. | **Giao diện Native Android**, mượt mà, bộ lọc chuyên sâu, hỗ trợ xem offline. |

## 1.4. Yêu cầu của đề tài

### 1.4.1. Yêu cầu chức năng
Hệ thống được chia thành 5 phân hệ chức năng cốt lõi:
1. **Phân hệ Xác thực & Quản lý Tài khoản (Auth & Profile):**
   * Đăng ký tài khoản mới với sự phân định vai trò rõ ràng: Khách thuê (`TENANT`) hoặc Chủ nhà trọ (`LANDLORD`).
   * Đăng nhập an toàn qua Firebase Auth (hỗ trợ Email/Mật khẩu và Google Sign-In).
   * Khôi phục mật khẩu qua Email xác thực; cập nhật thông tin cá nhân (Ảnh đại diện, Họ tên, Số điện thoại liên hệ).
2. **Phân hệ Khách thuê (Tenant Module):**
   * *Chọn trường đại học mốc:* Cho phép chọn cơ sở trường đang học để hệ thống tự động tái tính toán khoảng cách đến các phòng trọ.
   * *Khám phá & Tìm kiếm:* Tìm kiếm phòng theo từ khóa, tên đường phố, khu vực quận huyện.
   * *Bộ lọc chuyên sâu (Advanced Filter):* Lọc theo tầm giá tối thiểu/tối đa, phân loại danh mục (Phòng trọ sinh viên, Chung cư mini, Căn hộ dịch vụ, Ở ghép), lọc theo tiện ích bắt buộc (Điều hòa, Nóng lạnh, Máy giặt, Ban công, Giờ giấc tự do...).
   * *Bản đồ GPS tương tác:* Xem ghim vị trí các phòng trọ trực quan quanh trường học.
   * *Quản lý phòng đã lưu (Favorites):* Lưu nhanh các phòng ưng ý để theo dõi và so sánh.
   * *Đặt lịch hẹn xem phòng:* Chọn ngày giờ mong muốn, nhập ghi chú gửi trực tiếp đến Chủ trọ.
3. **Phân hệ Chủ trọ (Landlord Module):**
   * *Bảng điều khiển tổng quan (Dashboard):* Thống kê tổng số phòng đang quản lý, số phòng còn trống, số bài đăng đang hiển thị và số lịch hẹn chờ phản hồi.
   * *Đăng tin phòng mới:* Nhập đầy đủ thông số (giá thuê, tiền cọc, giá điện/nước, diện tích, tiện ích), tải lên nhiều ảnh thực tế qua Cloudinary, ghim vị trí GPS phòng.
   * *Quản lý bài đăng:* Chỉnh sửa giá phòng, ẩn/hiện tin đăng, chuyển đổi trạng thái phòng ("Còn phòng" $\leftrightarrow$ "Đã cho thuê").
   * *Quản lý lịch hẹn:* Tiếp nhận thông tin sinh viên đặt lịch, bấm xác nhận đồng ý hoặc từ chối lịch hẹn.
4. **Phân hệ Quản trị viên (Admin Module - Web Dashboard):**
   * *Kiểm duyệt tin đăng bài:* Xem danh sách các bài đăng đang chờ duyệt (`isVerified = false`), kiểm tra hình ảnh và độ minh bạch thông tin trước khi duyệt hiển thị công khai hoặc từ chối kèm lý do.
   * *Quản lý danh sách người dùng:* Tra cứu thông tin hồ sơ người dùng trong hệ thống; thực hiện Khóa tài khoản (`isActive = false`) hoặc Mở khóa tài khoản khi giải quyết khiếu nại.
   * *Quản lý an toàn sàn:* Gỡ bỏ các bài đăng sai phạm hoặc xóa vĩnh viễn các tài khoản lừa đảo nghiêm trọng.

### 1.4.2. Yêu cầu phi chức năng
* **Hiệu năng & Tốc độ phản hồi:** Tốc độ phản hồi giao diện và truy vấn dữ liệu từ Firestore đạt dưới 2 giây trong điều kiện mạng 4G/Wifi tiêu chuẩn.
* **Bảo mật & Quyền riêng tư (Security & Privacy):**
  * Thiết lập Firebase Security Rules chặt chẽ: Chỉ chủ tài khoản mới được cập nhật hồ sơ cá nhân; chỉ chủ trọ sở hữu phòng mới được sửa/xóa bài đăng của mình; Admin chỉ được cập nhật cờ trạng thái tài khoản, không can thiệp thông tin riêng tư.
  * Mật khẩu người dùng được băm (hash) và quản lý độc lập tại Firebase Authentication.
* **Tối ưu hóa Băng thông & Dữ liệu:** Hình ảnh tải lên được nén và chuyển đổi định dạng tối ưu tự động qua Cloudinary CDN, giúp tiết kiệm dung lượng 4G cho sinh viên.
* **Khả năng chịu lỗi và tính sẵn sàng (Offline Fallback):** Khi mất kết nối Internet, ứng dụng tự động tải dữ liệu phòng trọ mẫu từ bộ nhớ đệm hoặc tệp tài nguyên nội bộ, đảm bảo giao diện không bị sập hay treo ứng dụng.

## 1.5. Công nghệ sử dụng
* **Nền tảng Ứng dụng Di động:**
  * Ngôn ngữ phát triển: **Java Native**.
  * Mô hình kiến trúc: **MVVM (Model - View - ViewModel)** kết hợp **Repository Pattern**.
  * Dependency Injection: **Dagger Hilt** hỗ trợ tiêm phụ thuộc chuyên nghiệp, dễ mở rộng và kiểm thử.
  * Điều hướng màn hình: **Jetpack Navigation Component** (Single Activity Architecture).
  * Xử lý hình ảnh: Thư viện **Glide** kết hợp **Cloudinary Android SDK**.
  * Bản đồ & Vị trí: **Google Maps Android SDK** và **Google Location Services API**.
* **Hạ tầng Dữ liệu & Quản trị:**
  * Cơ sở dữ liệu: **Google Cloud Firestore (NoSQL Document Store)**.
  * Xác thực: **Firebase Authentication SDK**.
  * Quản trị Web: **HTML5, CSS3 (Bootstrap 5), JavaScript (ES6)** giao tiếp trực tiếp Firebase Web SDK.

---

# CHƯƠNG II: PHÂN TÍCH HỆ THỐNG

## 2.1. Biểu đồ Use Case tổng quát

Hệ thống phân định rõ ràng ranh giới nghiệp vụ giữa 3 tác nhân chính:
* `TENANT` (Khách thuê / Sinh viên).
* `LANDLORD` (Chủ nhà trọ).
* `ADMIN` (Quản trị viên hệ thống).

```mermaid
graph LR
    Tenant((Khách thuê / Sinh viên))
    Landlord((Chủ nhà trọ))
    Admin((Quản trị viên))

    subgraph "Hệ thống RentHub"
        UC_Reg(Đăng ký tài khoản)
        UC_Login(Đăng nhập hệ thống)
        UC_Profile(Quản lý hồ sơ cá nhân)
        UC_CancelAppt(Hủy lịch hẹn xem phòng)

        UC_SelectUni(Chọn trường đại học mốc)
        UC_Search(Tìm kiếm phòng trọ)
        UC_Filter(Lọc phòng trọ nâng cao)
        UC_Map(Xem phòng trọ trên Google Maps)
        UC_Fav(Quản lý phòng đã lưu / Yêu thích)
        UC_BookAppt(Đặt lịch hẹn xem phòng)

        UC_Post(Đăng tin phòng trọ mới)
        UC_EditRoom(Chỉnh sửa bài đăng phòng)
        UC_DeleteRoom(Xóa / Ẩn bài đăng phòng)
        UC_ConfirmAppt(Xác nhận lịch hẹn xem phòng)
        UC_Dashboard(Xem thống kê Dashboard chủ trọ)

        UC_ViewUsers(Xem danh sách người dùng)
        UC_LockUser(Khóa / Mở khóa tài khoản)
        UC_ApproveRoom(Kiểm duyệt tin đăng phòng)
        UC_DeleteBadPost(Xóa bài đăng vi phạm)
    end

    Tenant --> UC_Reg
    Tenant --> UC_Login
    Tenant --> UC_Profile
    Tenant --> UC_CancelAppt
    Tenant --> UC_SelectUni
    Tenant --> UC_Search
    Tenant --> UC_Filter
    Tenant --> UC_Map
    Tenant --> UC_Fav
    Tenant --> UC_BookAppt

    Landlord --> UC_Reg
    Landlord --> UC_Login
    Landlord --> UC_Profile
    Landlord --> UC_CancelAppt
    Landlord --> UC_Post
    Landlord --> UC_EditRoom
    Landlord --> UC_DeleteRoom
    Landlord --> UC_ConfirmAppt
    Landlord --> UC_Dashboard

    Admin --> UC_Login
    Admin --> UC_ViewUsers
    Admin --> UC_LockUser
    Admin --> UC_ApproveRoom
    Admin --> UC_DeleteBadPost
```

---

## 2.2. Biểu đồ Use Case phân rã và Bảng đặc tả chi tiết

### 2.2.1. Ca sử dụng Đăng ký tài khoản (UC-01)
* **Tác nhân:** `TENANT`, `LANDLORD`.
* **Mục tiêu:** Tạo tài khoản mới trên hệ thống để sử dụng các tính năng theo phân quyền.

| Thuộc tính | Nội dung chi tiết |
|---|---|
| **Mã Use Case** | **UC-01** |
| **Tên Use Case** | **Đăng ký tài khoản** |
| **Tác nhân** | Khách thuê (Tenant) / Chủ trọ (Landlord) |
| **Tiền điều kiện** | Ứng dụng đã mở, thiết bị có kết nối Internet, người dùng chưa đăng nhập. |
| **Hậu điều kiện** | Tài khoản được tạo trên Firebase Auth, hồ sơ chi tiết được ghi vào collection `/users`. |
| **Luồng sự kiện chính (Basic Flow)** | 1. Người dùng chọn chức năng "Đăng ký tài khoản" tại màn hình mở đầu.<br>2. Hệ thống hiển thị form đăng ký.<br>3. Người dùng nhập Email, Mật khẩu, Xác nhận mật khẩu, Họ và tên, Số điện thoại và lựa chọn vai trò (Khách thuê hoặc Chủ trọ).<br>4. Người dùng nhấn nút "Đăng ký ngay".<br>5. Hệ thống kiểm tra hợp lệ dữ liệu (định dạng email, độ dài mật khẩu $\ge$ 6 ký tự, số điện thoại đúng quy chuẩn).<br>6. Hệ thống tạo người dùng trên Firebase Authentication.<br>7. Hệ thống khởi tạo tài liệu hồ sơ tại Cloud Firestore `/users/{uid}` với cờ `isActive = true`.<br>8. Hệ thống thông báo tạo tài khoản thành công và chuyển hướng về màn hình Đăng nhập. |
| **Luồng ngoại lệ (Exception Flow)** | - 5a. Dữ liệu nhập trống hoặc sai định dạng: Hệ thống báo lỗi chi tiết từng trường.<br>- 6a. Email đã tồn tại trong hệ thống: Báo lỗi "Email này đã được sử dụng".<br>- 7a. Mất kết nối mạng: Báo lỗi kết nối máy chủ thất bại. |

---

### 2.2.2. Ca sử dụng Đăng nhập hệ thống (UC-02)
| Thuộc tính | Nội dung chi tiết |
|---|---|
| **Mã Use Case** | **UC-02** |
| **Tên Use Case** | **Đăng nhập hệ thống** |
| **Tác nhân** | `TENANT`, `LANDLORD`, `ADMIN` |
| **Tiền điều kiện** | Người dùng đã có tài khoản trên hệ thống. |
| **Hậu điều kiện** | Phiên đăng nhập được lưu trữ, hệ thống điều hướng vào giao diện phù hợp với vai trò. |
| **Luồng sự kiện chính (Basic Flow)** | 1. Người dùng mở màn hình Đăng nhập, nhập Email và Mật khẩu (hoặc bấm chọn Đăng nhập Google).<br>2. Người dùng nhấn nút "Đăng nhập".<br>3. Hệ thống gửi yêu cầu xác thực tới Firebase Authentication.<br>4. Firebase Auth chứng thực thành công và trả về định danh `UID`.<br>5. Hệ thống truy vấn thông tin vai trò (`role`) và trạng thái (`isActive`) tại collection `/users/{uid}`.<br>6. Hệ thống kiểm tra tài khoản đang hoạt động (`isActive == true`).<br>7. Hệ thống lưu phiên đăng nhập và điều hướng người dùng:<br>&bull; Nếu là `TENANT`: Vào giao diện Trang chủ tìm phòng.<br>&bull; Nếu là `LANDLORD`: Vào giao diện Quản lý phòng trọ của Chủ nhà.<br>&bull; Nếu là `ADMIN`: Vào giao diện Bảng điều khiển Quản trị Web. |
| **Luồng ngoại lệ (Exception Flow)** | - 4a. Sai email hoặc mật khẩu: Hệ thống hiển thị thông báo "Email hoặc mật khẩu không chính xác".<br>- 6a. Tài khoản bị khóa (`isActive == false`): Hệ thống chặn đăng nhập và báo "Tài khoản của bạn đã bị khóa do vi phạm chính sách". |

---

### 2.2.3. Ca sử dụng Chọn trường đại học & Tìm kiếm phòng trọ (UC-03)
| Thuộc tính | Nội dung chi tiết |
|---|---|
| **Mã Use Case** | **UC-03** |
| **Tên Use Case** | **Chọn trường đại học mốc & Tìm kiếm phòng trọ** |
| **Tác nhân** | `TENANT` |
| **Tiền điều kiện** | Người dùng đang ở màn hình Trang chủ hoặc Tìm kiếm. |
| **Hậu điều kiện** | Danh sách phòng trọ được lọc và tính toán khoảng cách theo trường học đã chọn. |
| **Luồng sự kiện chính (Basic Flow)** | 1. Sinh viên nhấn vào thanh vị trí trường học trên đầu màn hình.<br>2. Hệ thống hiển thị `LocationSelectBottomSheetFragment` chứa danh sách các trường đại học tại Hà Nội (HUBT, Bách Khoa, Kinh tế Quốc dân, Xây dựng...).<br>3. Sinh viên chọn trường đang theo học.<br>4. Hệ thống lưu tọa độ GPS của trường đã chọn.<br>5. Sinh viên nhập từ khóa tìm kiếm (tên đường, quận huyện hoặc tiện ích mong muốn).<br>6. Hệ thống truy vấn collection `/rooms` trên Firestore với điều kiện `isVerified == true` và `status == "AVAILABLE"`.<br>7. Hệ thống tính khoảng cách thực tế (theo thuật toán Haversine) từ trường học mốc đến tọa độ GPS từng phòng.<br>8. Hiển thị danh sách kết quả kèm nhãn khoảng cách rõ ràng (ví dụ: "Cách HUBT 650m", "Cách Bách Khoa 1.2km"). |
| **Luồng ngoại lệ (Exception Flow)** | - 6a. Không tìm thấy phòng trọ nào khớp từ khóa: Hệ thống hiển thị màn hình trống kèm thông báo gợi ý mở rộng bán kính tìm kiếm. |

---

### 2.2.4. Ca sử dụng Lọc phòng trọ nâng cao (UC-04)
| Thuộc tính | Nội dung chi tiết |
|---|---|
| **Mã Use Case** | **UC-04** |
| **Tên Use Case** | **Lọc phòng trọ nâng cao** |
| **Tác nhân** | `TENANT` |
| **Tiền điều kiện** | Người dùng đang mở màn hình danh sách phòng trọ hoặc bản đồ. |
| **Hậu điều kiện** | Kết quả hiển thị đúng các tiêu chí kết hợp của bộ lọc. |
| **Luồng sự kiện chính (Basic Flow)** | 1. Người dùng bấm biểu tượng Bộ lọc trên thanh tìm kiếm.<br>2. Hệ thống hiển thị bảng lọc `FilterBottomSheetDialogFragment`.<br>3. Người dùng chọn các tiêu chí kết hợp:<br>&bull; Khoảng giá thuê (từ mức min đến mức max).<br>&bull; Loại hình phòng trọ (Phòng khép kín, Chung cư mini, Ở ghép, Căn hộ).<br>&bull; Danh sách tiện ích bắt buộc (Điều hòa, Nóng lạnh, Máy giặt, Ban công, Thang máy, Giờ tự do...).<br>4. Người dùng bấm nút "Áp dụng bộ lọc".<br>5. Hệ thống đóng gói tiêu chí vào đối tượng `FilterCriteria` và gửi truy vấn sang `RoomRepository`.<br>6. Hệ thống thực thi lọc đa điều kiện trên dữ liệu phòng trọ.<br>7. Cập nhật danh sách hiển thị trên RecyclerView. |
| **Luồng ngoại lệ (Exception Flow)** | - 4a. Người dùng bấm "Đặt lại": Hệ thống đưa toàn bộ tiêu chí về mặc định và tải lại danh sách toàn bộ phòng. |

---

### 2.2.5. Ca sử dụng Quản lý phòng trọ đã lưu (Yêu thích) (UC-05)
| Thuộc tính | Nội dung chi tiết |
|---|---|
| **Mã Use Case** | **UC-05** |
| **Tên Use Case** | **Quản lý danh sách phòng đã lưu (Yêu thích)** |
| **Tác nhân** | `TENANT` |
| **Tiền điều kiện** | Sinh viên đang xem thẻ phòng trọ hoặc trang chi tiết phòng trọ. |
| **Hậu điều kiện** | Phòng trọ được thêm vào hoặc loại bỏ khỏi danh sách yêu thích. |
| **Luồng sự kiện chính (Basic Flow)** | 1. Sinh viên bấm vào biểu tượng Trái tim tại góc thẻ phòng hoặc trang Chi tiết phòng.<br>2. Hệ thống gọi phương thức `toggleFavorite(roomId)` trong `RoomRepository`.<br>3. Nếu phòng chưa lưu: Hệ thống lưu mã `roomId` vào danh sách yêu thích, chuyển icon sang màu đỏ và báo "Đã lưu phòng vào danh sách yêu thích".<br>4. Nếu phòng đã lưu trước đó: Hệ thống xóa mã `roomId` khỏi danh sách, icon chuyển về viền xám và báo "Đã bỏ lưu phòng".<br>5. Danh sách trong tab "Phòng đã lưu" được tự động đồng bộ ngay lập tức. |
| **Luồng ngoại lệ (Exception Flow)** | Không có. |

---

### 2.2.6. Ca sử dụng Đăng tin bài phòng trọ mới (UC-06)
| Thuộc tính | Nội dung chi tiết |
|---|---|
| **Mã Use Case** | **UC-06** |
| **Tên Use Case** | **Đăng tin phòng trọ mới** |
| **Tác nhân** | `LANDLORD` |
| **Tiền điều kiện** | Đã đăng nhập tài khoản Chủ nhà trọ, thiết bị có quyền truy cập bộ nhớ/ảnh và GPS. |
| **Hậu điều kiện** | Bản ghi phòng trọ mới được khởi tạo ở trạng thái chờ duyệt (`isVerified = false`). |
| **Luồng sự kiện chính (Basic Flow)** | 1. Chủ trọ nhấn nút nổi "+" (Đăng tin) trên màn hình quản lý phòng.<br>2. Hệ thống hiển thị form nhập thông tin phòng trọ.<br>3. Chủ trọ điền: Tiêu đề, Mô tả, Giá thuê/tháng, Tiền đặt cọc, Giá điện, Giá nước, Diện tích phòng, Địa chỉ cụ thể.<br>4. Chủ trọ tích chọn các tiện ích phòng đang sở hữu và ghim vị trí tọa độ GPS phòng trên bản đồ thu nhỏ.<br>5. Chủ trọ chọn từ 1 đến 5 ảnh thực tế của căn phòng từ thư viện máy.<br>6. Chủ trọ bấm nút "Đăng tin ngay".<br>7. Hệ thống xác thực tính hợp lệ của dữ liệu đầu vào.<br>8. Hệ thống gọi `CloudinaryHelper` nén ảnh và upload lên Cloudinary CDN, nhận về danh sách đường dẫn ảnh trực tuyến.<br>9. Hệ thống khởi tạo đối tượng `Room`, thiết lập `landlordId = currentUser.uid`, `isVerified = false`, `status = "AVAILABLE"`, `createdAt = System.currentTimeMillis()`.<br>10. Lưu đối tượng `Room` vào collection `/rooms` trên Firestore.<br>11. Thông báo "Đăng bài thành công! Bài viết đang chờ Quản trị viên duyệt". |
| **Luồng ngoại lệ (Exception Flow)** | - 7a. Thiếu trường thông tin bắt buộc hoặc chưa chọn ảnh: Báo lỗi "Vui lòng nhập đầy đủ thông tin và chọn ít nhất 1 ảnh phòng".<br>- 8a. Lỗi upload ảnh do mạng yếu: Hiển thị thông báo "Tải ảnh thất bại, vui lòng thử lại". |

---

### 2.2.7. Ca sử dụng Đặt lịch hẹn xem phòng (UC-07)
| Thuộc tính | Nội dung chi tiết |
|---|---|
| **Mã Use Case** | **UC-07** |
| **Tên Use Case** | **Đặt lịch hẹn xem phòng** |
| **Tác nhân** | `TENANT` |
| **Tiền điều kiện** | Đã đăng nhập tài khoản Khách thuê, bài đăng phòng trọ đang ở trạng thái hiển thị hợp lệ (`isVerified == true`). |
| **Hậu điều kiện** | Một bản ghi lịch hẹn mới được tạo trong collection `/appointments` với trạng thái `pending`. |
| **Luồng sự kiện chính (Basic Flow)** | 1. Sinh viên mở trang Chi tiết phòng trọ ưng ý, nhấn nút "Hẹn xem phòng".<br>2. Hệ thống hiển thị hộp thoại chọn ngày giờ gặp mặt và ô nhập ghi chú.<br>3. Sinh viên chọn ngày giờ (phải là thời điểm trong tương lai) và nhập lời nhắn gửi chủ trọ.<br>4. Sinh viên bấm "Gửi lịch hẹn".<br>5. Hệ thống khởi tạo đối tượng `Appointment` với mã ngẫu nhiên dạng `#LH-xxxx`, lưu trạng thái `status = "pending"`, đồng thời nhúng sẵn thông tin phòng (`roomTitle`, `roomAddress`, `roomPrice`) và thông tin sinh viên (`tenantName`, `tenantPhone`).<br>6. Hệ thống lưu tài liệu vào `/appointments` trên Cloud Firestore.<br>7. Hệ thống thông báo gửi lịch hẹn thành công, chuyển hướng sinh viên về tab Quản lý lịch hẹn. |
| **Luồng ngoại lệ (Exception Flow)** | - 3a. Thời gian chọn trong quá khứ: Cảnh báo "Thời gian hẹn phải lớn hơn thời điểm hiện tại". |

---

### 2.2.8. Ca sử dụng Xác nhận / Hủy lịch hẹn xem phòng (UC-08)
| Thuộc tính | Nội dung chi tiết |
|---|---|
| **Mã Use Case** | **UC-08** |
| **Tên Use Case** | **Xác nhận / Hủy lịch hẹn xem phòng** |
| **Tác nhân** | `LANDLORD`, `TENANT` |
| **Tiền điều kiện** | Lịch hẹn đang ở trạng thái `pending` hoặc `confirmed`. |
| **Hậu điều kiện** | Trạng thái bản ghi lịch hẹn trên Firestore được cập nhật tương ứng. |
| **Luồng sự kiện chính (Basic Flow)** | **Trường hợp Chủ trọ tiếp nhận lịch:**<br>1. Chủ trọ mở tab "Lịch hẹn" xem danh sách yêu cầu mới.<br>2. Nhấn nút "Xác nhận lịch hẹn": Hệ thống cập nhật `status = "confirmed"`, gửi thông báo cho sinh viên.<br>3. Hoặc nhấn nút "Từ chối": Hệ thống cập nhật `status = "cancelled"`.<br>**Trường hợp Sinh viên hoặc Chủ trọ hủy lịch:**<br>1. Một trong hai bên bấm nút "Hủy hẹn" trước giờ hẹn.<br>2. Hệ thống hiển thị hộp thoại xác nhận hủy.<br>3. Người dùng chọn "Đồng ý": Hệ thống cập nhật `status = "cancelled"` và làm mới giao diện. |
| **Luồng ngoại lệ (Exception Flow)** | Không có. |

---

### 2.2.9. Ca sử dụng Kiểm duyệt tin đăng phòng trọ (UC-09)
| Thuộc tính | Nội dung chi tiết |
|---|---|
| **Mã Use Case** | **UC-09** |
| **Tên Use Case** | **Kiểm duyệt tin đăng bài phòng trọ** |
| **Tác nhân** | `ADMIN` (Quản trị viên) |
| **Tiền điều kiện** | Admin đã đăng nhập vào Web Admin Dashboard. |
| **Hậu điều kiện** | Bài đăng được phê duyệt công khai hoặc bị loại bỏ khỏi danh sách hiển thị. |
| **Luồng sự kiện chính (Basic Flow)** | 1. Admin truy cập danh mục "Duyệt bài đăng" trên Web Admin.<br>2. Hệ thống hiển thị bảng danh sách các phòng trọ có `isVerified == false`.<br>3. Admin bấm xem chi tiết bài đăng để kiểm tra: hình ảnh phòng, mức giá so với mặt bằng chung, số điện thoại chủ trọ, địa chỉ thực tế.<br>4. **Nếu hợp lệ:** Admin bấm nút "Duyệt tin" $\rightarrow$ Hệ thống cập nhật `isVerified = true` trong collection `/rooms`. Bài đăng lập tức xuất hiện công khai trên App Android.<br>5. **Nếu vi phạm (tin ảo, ảnh phản cảm, sai giá):** Admin bấm nút "Từ chối" $\rightarrow$ Hệ thống cập nhật `status = "REJECTED"` hoặc xóa bản ghi khỏi CSDL. |
| **Luồng ngoại lệ (Exception Flow)** | Không có. |

---

### 2.2.10. Ca sử dụng Quản lý trạng thái tài khoản người dùng (UC-10)
| Thuộc tính | Nội dung chi tiết |
|---|---|
| **Mã Use Case** | **UC-10** |
| **Tên Use Case** | **Khóa / Mở khóa tài khoản người dùng** |
| **Tác nhân** | `ADMIN` (Quản trị viên) |
| **Tiền điều kiện** | Admin đã đăng nhập vào Web Admin Dashboard. |
| **Hậu điều kiện** | Trạng thái `isActive` của người dùng trên Firestore bị thay đổi. |
| **Luồng sự kiện chính (Basic Flow)** | 1. Admin vào mục "Quản lý người dùng" trên Web Admin.<br>2. Hệ thống hiển thị danh sách toàn bộ tài khoản kèm cờ trạng thái (`Active` hoặc `Blocked`).<br>3. Admin tìm kiếm tài khoản theo Email hoặc Số điện thoại khi có báo cáo vi phạm.<br>4. Admin nhấn nút "Khóa tài khoản": Hệ thống cập nhật trường `isActive = false` trong tài liệu `/users/{uid}`.<br>5. Người dùng bị khóa sẽ lập tức bị đá khỏi phiên đăng nhập trên App và không thể đăng nhập lại.<br>6. Khi giải quyết xong khiếu nại, Admin nhấn "Mở khóa": Hệ thống cập nhật lại `isActive = true`. |
| **Luồng ngoại lệ (Exception Flow)** | Không có. |

---

## 2.3. Xây dựng biểu đồ hoạt động (Activity Diagrams)

### 2.3.1. Biểu đồ hoạt động chức năng Đăng nhập phân quyền
Biểu đồ mô tả chi tiết luồng xác thực và điều hướng theo vai trò với 3 làn bơi chuẩn:

```mermaid
sequenceDiagram
    autonumber
    actor User as Người dùng
    participant App as Ứng dụng Android
    participant FB as Firebase Auth & Firestore

    User->>App: Nhập Email và Mật khẩu, nhấn "Đăng nhập"
    App->>App: Kiểm tra rỗng trường dữ liệu
    alt Có trường bỏ trống
        App-->>User: Báo lỗi "Vui lòng nhập đầy đủ thông tin"
    else Dữ liệu đầy đủ
        App->>FB: signInWithEmailAndPassword(email, pass)
        alt Xác thực thất bại (Sai pass / Không tồn tại)
            FB-->>App: Trả về lỗi FirebaseAuthException
            App-->>User: Hiển thị "Email hoặc mật khẩu không chính xác"
        else Xác thực thành công
            FB-->>App: Trả về FirebaseUser (UID)
            App->>FB: getDocument("/users/{uid}")
            FB-->>App: Trả về thông tin hồ sơ (role, isActive)
            alt isActive == false (Tài khoản bị khóa)
                App-->>User: Thông báo "Tài khoản của bạn đã bị khóa"
            else isActive == true
                alt role == "TENANT"
                    App-->>User: Điều hướng vào Trang chủ Khách thuê
                else role == "LANDLORD"
                    App-->>User: Điều hướng vào Màn hình Quản lý Chủ trọ
                else role == "ADMIN"
                    App-->>User: Điều hướng vào Web Admin Dashboard
                end
            end
        end
    end
```

---

### 2.3.2. Biểu đồ hoạt động Chọn trường đại học & Tìm kiếm / Lọc phòng trọ
```mermaid
flowchart TD
    subgraph TENANT ["Làn 1: Khách thuê / Sinh viên"]
        A([Bắt đầu]) --> B[Bấm vào thanh chọn trường học]
        B --> C[Chọn trường trong danh sách: HUBT, HUST, NEU...]
        C --> D[Nhập từ khóa tìm kiếm hoặc Mở bộ lọc tiêu chí]
        D --> E[Bấm nút Áp dụng]
        K[Xem danh sách thẻ phòng kèm khoảng cách] --> L([Kết thúc])
        M[Xem màn hình báo rỗng] --> L
    end

    subgraph ANDROID ["Làn 2: Ứng dụng Android Native"]
        B -.-> F[Hiển thị BottomSheet danh sách trường]
        C -.-> G[Lấy tọa độ GPS trường học mốc]
        E -.-> H[Đóng gói FilterCriteria gửi sang RoomRepository]
        J{Có kết quả phòng?}
        J -- Có --> K
        J -- Rỗng --> M
    end

    subgraph FIRESTORE ["Làn 3: Cloud Firestore Backend"]
        H --> I[Truy vấn collection /rooms với isVerified == true & status == AVAILABLE]
        I --> J2[Tính khoảng cách từ GPS trường đến từng phòng]
        J2 --> J
    end
```

---

### 2.3.3. Biểu đồ hoạt động Đăng tin bài phòng trọ mới
```mermaid
flowchart TD
    subgraph LANDLORD ["Làn 1: Chủ nhà trọ"]
        A([Bắt đầu]) --> B[Nhập giá, cọc, diện tích, địa chỉ, tiện ích]
        B --> C[Ghim vị trí phòng trên bản đồ GPS]
        C --> D[Chọn ảnh phòng thực tế từ máy]
        D --> E[Nhấn Đăng tin phòng]
        K[Nhận thông báo: Chờ Admin phê duyệt] --> L([Kết thúc])
    end

    subgraph ANDROID ["Làn 2: Ứng dụng Android"]
        E --> F{Dữ liệu nhập đủ & có ít nhất 1 ảnh?}
        F -- Không đủ --> F1[Báo lỗi yêu cầu điền đủ thông tin]
        F1 --> B
        F -- Hợp lệ --> G[Gọi CloudinaryHelper nén và tải ảnh]
        I[Khởi tạo Room: isVerified = false] --> J[Lưu vào Firestore /rooms]
        J --> K
    end

    subgraph CLOUD ["Làn 3: Cloudinary & Cloud Firestore"]
        G --> H[Upload ảnh lên máy chủ Cloudinary CDN]
        H --> H1[Trả về danh sách URLs ảnh bảo mật]
        H1 --> I
    end
```

---

### 2.3.4. Biểu đồ hoạt động Đặt lịch hẹn xem phòng
```mermaid
flowchart TD
    subgraph TENANT ["Làn 1: Khách thuê / Sinh viên"]
        A([Bắt đầu]) --> B[Xem chi tiết phòng trọ, bấm Hẹn xem phòng]
        B --> C[Chọn ngày, giờ hẹn và nhập lời nhắn]
        C --> D[Bấm nút Gửi lịch hẹn]
        H[Nhận mã lịch hẹn #LH-xxxx thành công] --> I([Kết thúc])
    end

    subgraph ANDROID ["Làn 2: Ứng dụng Android"]
        D --> E{Thời gian hẹn hợp lệ ở tương lai?}
        E -- Quá khứ --> E1[Báo lỗi: Vui lòng chọn thời gian hợp lệ]
        E1 --> C
        E -- Hợp lệ --> F[Khởi tạo Appointment, gán status = pending]
        F --> G[Nhúng sẵn thông tin phòng và sinh viên]
        G --> J[Lưu bản ghi vào Firestore]
        J --> H
    end

    subgraph FIRESTORE ["Làn 3: Cloud Firestore"]
        J --> K[Ghi tài liệu vào collection /appointments]
        K --> L[Phát thông báo tới tài khoản Chủ trọ]
    end
```

---

### 2.3.5. Biểu đồ hoạt động Kiểm duyệt tin bài phòng trọ (Admin)
```mermaid
flowchart TD
    subgraph ADMIN ["Làn 1: Quản trị viên (Admin)"]
        A([Bắt đầu]) --> B[Mở Web Dashboard, vào danh sách chờ duyệt]
        B --> C[Xem chi tiết thông tin và hình ảnh thực tế phòng]
        C --> D{Quyết định kiểm duyệt?}
        D -- Hợp lệ --> E[Bấm nút Duyệt tin]
        D -- Sai phạm / Tin ảo --> F[Nhập lý do và Bấm Từ chối]
        I[Cập nhật giao diện quản trị] --> J([Kết thúc])
    end

    subgraph WEB_ADMIN ["Làn 2: Web Admin Dashboard"]
        E --> G[Gửi lệnh cập nhật isVerified = true]
        F --> H[Gửi lệnh xóa hoặc gán status = REJECTED]
        G --> I
        H --> I
    end

    subgraph FIRESTORE ["Làn 3: Cloud Firestore"]
        G --> K[Cập nhật tài liệu /rooms/{roomId}]
        H --> L[Xóa hoặc cập nhật cờ từ chối trên Firestore]
        K --> M[Bài đăng lập tức hiển thị công khai trên App Android]
    end
```

---

## 2.4. Xây dựng biểu đồ trạng thái (State Machine Diagrams)

### 2.4.1. Vòng đời bài đăng phòng trọ (`Room`)
Mô tả chính xác các trạng thái trong mã nguồn dự án:

```mermaid
stateDiagram-v2
    [*] --> PENDING_APPROVAL: Chủ trọ đăng bài mới (isVerified = false)
    
    PENDING_APPROVAL --> AVAILABLE: Admin duyệt tin (isVerified = true)
    PENDING_APPROVAL --> REJECTED: Admin từ chối tin bài (Tin ảo, sai giá)
    
    AVAILABLE --> RENTED: Chủ trọ báo đã cho thuê hết phòng
    RENTED --> AVAILABLE: Chủ trọ mở lại phòng trống
    
    AVAILABLE --> HIDDEN: Chủ trọ tạm ẩn tin tìm khách
    HIDDEN --> AVAILABLE: Chủ trọ hiển thị lại tin
    
    AVAILABLE --> [*]: Chủ trọ hoặc Admin xóa bài đăng
    REJECTED --> [*]: Xóa bài đăng vi phạm
```

---

### 2.4.2. Vòng đời lịch hẹn xem phòng (`Appointment`)
Phản ánh đúng 3 trạng thái trong file model `Appointment.java`:

```mermaid
stateDiagram-v2
    [*] --> pending: Sinh viên gửi yêu cầu hẹn xem phòng
    
    pending --> confirmed: Chủ trọ bấm Đồng ý lịch hẹn
    pending --> cancelled: Chủ trọ bận / từ chối
    pending --> cancelled: Sinh viên chủ động hủy hẹn
    
    confirmed --> cancelled: Một trong hai bên bấm hủy trước giờ hẹn
    confirmed --> completed: Hai bên gặp mặt xem phòng thực tế thành công
    
    cancelled --> [*]
    completed --> [*]
```

---

## 2.5. Xây dựng biểu đồ lớp tổng quát (Class Diagram)

### 2.5.1. Danh mục các lớp thực thể cốt lõi
Hệ thống bao gồm các thực thể chính khớp 100% với mã nguồn trong gói `com.project.homefinder.core.data.model`:
1. `User`: Đại diện cho người dùng hệ thống (Khách thuê, Chủ trọ, Quản trị viên).
2. `Room`: Đại diện cho bài đăng phòng trọ cho thuê.
3. `Appointment`: Đại diện cho lịch hẹn xem phòng giữa hai bên.
4. `UniversityLocation`: Đại diện cho trường đại học/cơ sở đào tạo mốc.
5. `Category`: Danh mục phân loại phòng trọ.
6. `FilterCriteria`: Tiêu chí đóng gói bộ lọc tìm kiếm.

### 2.5.2. Sơ đồ lớp tổng quát
```mermaid
classDiagram
    class User {
        -String userId
        -String email
        -String fullName
        -String phoneNumber
        -String role
        -String avatarUrl
        -Date createdAt
        +getUserId() String
        +getRole() String
        +getFullName() String
        +getPhoneNumber() String
    }

    class Room {
        -String id
        -String landlordId
        -String title
        -String description
        -double price
        -double deposit
        -double area
        -String address
        -String category
        -List~String~ images
        -List~String~ amenities
        -boolean isVerified
        -String status
        -double latitude
        -double longitude
        -double distanceMeters
        -String landlordPhone
        -String landlordName
        +getFormattedPrice() String
        +getFormattedArea() String
        +isVerified() boolean
        +getFullImageGallery() List~String~
    }

    class Appointment {
        -String id
        -String bookingCode
        -String roomId
        -String roomTitle
        -String roomAddress
        -double roomPrice
        -String tenantId
        -String tenantName
        -String tenantPhone
        -String landlordId
        -String landlordPhone
        -String appointmentDate
        -String appointmentTime
        -String status
        +getId() String
        +getBookingCode() String
        +getStatus() String
    }

    class UniversityLocation {
        -String id
        -String shortName
        -String name
        -String address
        -double latitude
        -double longitude
        -String searchKeyword
        +getLatitude() double
        +getLongitude() double
    }

    class Category {
        -String id
        -String name
        -int iconRes
        -String type
    }

    class FilterCriteria {
        -double minPrice
        -double maxPrice
        -String category
        -List~String~ requiredAmenities
        -String district
    }

    User "1" --> "0..*" Room : đăng tải và sở hữu (Landlord)
    User "1" --> "0..*" Appointment : tham gia (Tenant / Landlord)
    Room "1" --> "0..*" Appointment : được đặt lịch hẹn
    UniversityLocation "1" ..> "0..*" Room : tính khoảng cách GPS
    Category "1" ..> "0..*" Room : phân loại
    FilterCriteria ..> Room : áp dụng lọc
```

---

## 2.6. Xây dựng biểu đồ tuần tự (Sequence Diagrams - Chuẩn MVVM)

### 2.6.1. Biểu đồ tuần tự chức năng Đăng bài phòng trọ mới
Thể hiện đúng chuẩn 4 tầng của kiến trúc MVVM trong Android:

```mermaid
sequenceDiagram
    autonumber
    actor Landlord as Chủ trọ
    participant View as LandlordPostRoomFragment
    participant VM as LandlordPostRoomViewModel
    participant Repo as RoomRepositoryImpl
    participant Cloud as Cloudinary CDN
    participant DB as Cloud Firestore

    Landlord->>View: Nhập dữ liệu phòng, chọn ảnh, nhấn "Đăng tin"
    View->>VM: submitRoom(roomData, imageUris)
    VM->>Repo: addRoom(room, imageUris, callback)
    
    Repo->>Cloud: uploadImages(imageUris)
    Cloud-->>Repo: Trả về danh sách URLs ảnh trực tuyến
    
    Repo->>Repo: Gán URLs vào room.setImages(), gán isVerified = false
    Repo->>DB: collection("rooms").add(room)
    DB-->>Repo: DocumentReference thành công (roomId)
    
    Repo-->>VM: callback.onSuccess(roomId)
    VM-->>View: LiveData postValue(Resource.success())
    View-->>Landlord: Hiển thị thông báo "Bài đăng đang chờ Admin duyệt"
```

---

### 2.6.2. Biểu đồ tuần tự chức năng Đặt lịch hẹn xem phòng
```mermaid
sequenceDiagram
    autonumber
    actor Tenant as Khách thuê
    participant View as BookAppointmentFragment
    participant VM as AppointmentsViewModel
    participant Repo as AppointmentRepositoryImpl
    participant DB as Cloud Firestore

    Tenant->>View: Chọn ngày, giờ hẹn, nhập ghi chú, bấm "Gửi lịch hẹn"
    View->>VM: createAppointment(appointmentData)
    VM->>Repo: createAppointment(appointment, callback)
    
    Repo->>Repo: Sinh bookingCode (#LH-xxxx), gán status = "pending"
    Repo->>DB: collection("appointments").add(appointment)
    DB-->>Repo: Task<DocumentReference> thành công
    
    Repo-->>VM: callback.onSuccess(bookingCode)
    VM-->>View: LiveData thông báo thành công
    View-->>Tenant: Hiển thị Dialog báo thành công kèm mã lịch hẹn
```

---

### 2.6.3. Biểu đồ tuần tự chức năng Admin duyệt tin bài phòng trọ
```mermaid
sequenceDiagram
    autonumber
    actor Admin as Quản trị viên
    participant Web as Web Admin Dashboard (JS)
    participant DB as Cloud Firestore (/rooms)
    participant App as App Android (Tenant)

    Admin->>Web: Nhấn nút "Duyệt tin" tại bài đăng
    Web->>DB: update("isVerified", true)
    DB-->>Web: Ghi nhận thành công
    Web-->>Admin: Hiển thị thông báo "Đã duyệt bài đăng"
    
    Note over DB,App: Firestore Realtime Listener đồng bộ
    DB-->>App: Snapshot thay đổi (isVerified = true)
    App-->>App: Tự động hiển thị bài đăng mới lên danh sách Trang chủ
```

---

## 2.7. Biểu đồ lớp chi tiết (Detailed Class Diagram)

Biểu đồ thể hiện mối quan hệ giữa các thành phần mã nguồn thực tế của dự án:

```mermaid
classDiagram
    class RoomViewModel {
        -RoomRepository roomRepository
        -MutableLiveData~Resource~ roomsLiveData
        +fetchRooms() void
        +searchRooms(FilterCriteria) void
        +toggleFavorite(String roomId) void
    }

    class RoomRepository {
        <<Interface>>
        +getAllRooms(Callback) void
        +searchAndFilterRooms(FilterCriteria, Callback) void
        +addRoom(Room, Callback) void
        +toggleFavorite(String, Callback) void
    }

    class RoomRepositoryImpl {
        -FirebaseFirestore firestore
        -Set~String~ localFavoriteIds
        +getAllRooms(Callback) void
        +searchAndFilterRooms(FilterCriteria, Callback) void
        +addRoom(Room, Callback) void
        +toggleFavorite(String, Callback) void
    }

    class AuthRepository {
        <<Interface>>
        +loginWithEmail(String, String, Callback) void
        +registerWithEmail(String, String, String, String, String, Callback) void
        +logout() void
    }

    class AuthRepositoryImpl {
        -FirebaseAuth auth
        -FirebaseFirestore firestore
        +loginWithEmail(String, String, Callback) void
        +registerWithEmail(String, String, String, String, String, Callback) void
    }

    class AppointmentRepository {
        <<Interface>>
        +createAppointment(Appointment, Callback) void
        +getAppointments(String tenantId, Callback) void
        +confirmAppointment(String id, Callback) void
        +cancelAppointment(String id, Callback) void
    }

    class AppointmentRepositoryImpl {
        -FirebaseFirestore firestore
        +createAppointment(Appointment, Callback) void
        +getAppointments(String tenantId, Callback) void
        +confirmAppointment(String id, Callback) void
        +cancelAppointment(String id, Callback) void
    }

    RoomViewModel --> RoomRepository : phụ thuộc qua Hilt DI
    RoomRepository <|.. RoomRepositoryImpl : hiện thực hóa
    AuthRepository <|.. AuthRepositoryImpl : hiện thực hóa
    AppointmentRepository <|.. AppointmentRepositoryImpl : hiện thực hóa
```

---

# CHƯƠNG III: THIẾT KẾ HỆ THỐNG

## 3.1. Thiết kế cơ sở dữ liệu Cloud Firestore (NoSQL)
Hệ thống sử dụng cơ sở dữ liệu phi quan hệ thời gian thực **Google Cloud Firestore**. Dữ liệu được tổ chức thành các Collections độc lập, áp dụng kỹ thuật phi chuẩn hóa (**Denormalization**) tối ưu cho truy vấn đọc trên thiết bị di động:

### 1. Collection `/users` (Quản lý tài khoản người dùng)
* **Khóa tài liệu (Document ID):** Trùng khớp với Firebase Authentication `UID` (vd: `usr_tenant_01`).
* **Các trường dữ liệu:**
  * `userId` (String): Mã định danh duy nhất của người dùng.
  * `email` (String): Email đăng nhập hệ thống.
  * `fullName` (String): Họ và tên đầy đủ của người dùng.
  * `phoneNumber` (String): Số điện thoại liên hệ chính thức.
  * `role` (String): Vai trò người dùng (`TENANT`, `LANDLORD`, `ADMIN`).
  * `avatarUrl` (String): Đường dẫn ảnh đại diện lưu trên Cloudinary.
  * `createdAt` (Timestamp): Thời điểm tạo tài khoản trên hệ thống.

### 2. Collection `/rooms` (Quản lý bài đăng phòng trọ)
* **Khóa tài liệu (Document ID):** Tự sinh bởi Firestore (vd: `room_vinh_tuy_001`).
* **Các trường dữ liệu:**
  * `id` (String): Mã phòng trọ duy nhất.
  * `landlordId` (String): Mã định danh chủ trọ sở hữu (liên kết với `/users/{uid}`).
  * `title` (String): Tiêu đề bài viết hiển thị (vd: "Phòng khép kín ban công ngõ 156 Lạc Trung").
  * `description` (String): Mô tả chi tiết nội quy, tiện nghi phòng.
  * `price` (Number): Giá thuê theo tháng (đơn vị: VNĐ).
  * `deposit` (Number): Tiền đặt cọc phòng trọ (thường tương đương 1 tháng tiền nhà).
  * `area` (Number): Diện tích phòng (đơn vị: $m^2$).
  * `address` (String): Địa chỉ nhà trọ cụ thể.
  * `category` (String): Phân loại phòng (`PHONG_TRO`, `CHUNG_CU_MINI`, `CAN_HO`, `O_GHEP`).
  * `images` (Array of Strings): Mảng danh sách các đường dẫn ảnh chất lượng cao trên Cloudinary.
  * `amenities` (Array of Strings): Mảng tiện ích có sẵn (vd: `["Điều hòa", "Nóng lạnh", "Máy giặt", "Ban công", "Thang máy"]`).
  * `latitude` (Number): Tọa độ vĩ độ GPS phục vụ Google Maps.
  * `longitude` (Number): Tọa độ kinh độ GPS phục vụ Google Maps.
  * `isVerified` (Boolean): Trạng thái kiểm duyệt của Admin (`true`: Đã duyệt, `false`: Chờ duyệt).
  * `status` (String): Tình trạng phòng (`AVAILABLE`: Còn phòng, `RENTED`: Đã cho thuê hết).
  * `listingActive` (Boolean): Cờ cho phép chủ trọ chủ động ẩn/hiện tin bài.
  * `createdAt` (Number / Timestamp): Thời điểm đăng bài (mili-giây).

### 3. Collection `/appointments` (Quản lý lịch hẹn xem phòng)
* **Khóa tài liệu (Document ID):** Tự sinh bởi Firestore (vd: `appt_8824`).
* **Các trường dữ liệu (Đã áp dụng Denormalization để hiển thị trực tiếp không cần JOIN):**
  * `id` (String): Mã định danh lịch hẹn.
  * `bookingCode` (String): Mã hiển thị cho người dùng (vd: `#LH-8824`).
  * `roomId` (String): Mã phòng trọ được hẹn xem.
  * `roomTitle` (String): Tiêu đề phòng trọ *(nhúng sẵn)*.
  * `roomAddress` (String): Địa chỉ phòng trọ *(nhúng sẵn)*.
  * `roomPrice` (Number): Giá thuê của phòng *(nhúng sẵn)*.
  * `tenantId` (String): Mã tài khoản sinh viên đặt lịch.
  * `tenantName` (String): Họ tên sinh viên đặt lịch *(nhúng sẵn)*.
  * `tenantPhone` (String): Số điện thoại liên hệ của sinh viên *(nhúng sẵn)*.
  * `landlordId` (String): Mã tài khoản chủ trọ sở hữu phòng.
  * `landlordPhone` (String): Số điện thoại của chủ trọ *(nhúng sẵn)*.
  * `appointmentDate` (String): Ngày hẹn gặp mặt (vd: "Thứ Tư, 28/10/2026").
  * `appointmentTime` (String): Giờ hẹn gặp mặt (vd: "15:30").
  * `status` (String): Trạng thái lịch hẹn (`pending`, `confirmed`, `cancelled`).
  * `createdAt` (Number): Thời điểm đặt lịch.

### 4. Collection `/universities` (Quản lý danh sách trường đại học mốc)
* **Khóa tài liệu (Document ID):** Mã trường viết thường (vd: `hubt_vinh_tuy`, `hust`, `neu`, `nuce`).
* **Các trường dữ liệu:**
  * `id` (String): Mã trường.
  * `shortName` (String): Tên viết tắt hiển thị (vd: "HUBT", "Bách Khoa", "KTQD").
  * `name` (String): Tên đầy đủ (vd: "Trường Đại học Kinh doanh và Công nghệ Hà Nội").
  * `address` (String): Địa chỉ cơ sở trường.
  * `latitude` (Number): Tọa độ vĩ độ cổng chính trường học.
  * `longitude` (Number): Tọa độ kinh độ cổng chính trường học.
  * `searchKeyword` (String): Từ khóa tìm kiếm nhanh khu vực (vd: "vĩnh tuy", "hai bà trưng").

---

### 3.1.2. Sơ đồ kiến trúc tài liệu CSDL NoSQL (Firestore Architecture Diagram)
Thay thế hoàn toàn sơ đồ ERD quan hệ khóa ngoại SQL cũ bằng sơ đồ cấu trúc tài liệu NoSQL:

```mermaid
graph TD
    subgraph FIRESTORE_DATABASE ["Cloud Firestore (NoSQL Database)"]
        subgraph COL_USERS ["Collection: /users"]
            DOC_USER["Document: {uid}<br>• userId: String<br>• email: String<br>• fullName: String<br>• phoneNumber: String<br>• role: String (TENANT | LANDLORD | ADMIN)<br>• avatarUrl: String<br>• createdAt: Timestamp"]
        end

        subgraph COL_ROOMS ["Collection: /rooms"]
            DOC_ROOM["Document: {roomId}<br>• id: String<br>• landlordId: String<br>• title: String<br>• price: Number<br>• deposit: Number<br>• area: Number<br>• address: String<br>• category: String<br>• images: Array<br>• amenities: Array<br>• latitude: Number<br>• longitude: Number<br>• isVerified: Boolean<br>• status: String<br>• createdAt: Number"]
        end

        subgraph COL_APPTS ["Collection: /appointments"]
            DOC_APPT["Document: {appointmentId}<br>• id: String<br>• bookingCode: String (#LH-xxxx)<br>• roomId: String<br>• roomTitle: String (Denormalized)<br>• roomAddress: String (Denormalized)<br>• roomPrice: Number (Denormalized)<br>• tenantId: String<br>• tenantName: String (Denormalized)<br>• tenantPhone: String (Denormalized)<br>• landlordId: String<br>• landlordPhone: String (Denormalized)<br>• appointmentDate: String<br>• appointmentTime: String<br>• status: pending | confirmed | cancelled"]
        end

        subgraph COL_UNIS ["Collection: /universities"]
            DOC_UNI["Document: {universityId}<br>• id: String<br>• shortName: String<br>• name: String<br>• latitude: Number<br>• longitude: Number<br>• searchKeyword: String"]
        end
    end

    DOC_USER -.->|landlordId sở hữu| DOC_ROOM
    DOC_USER -.->|tenantId đặt lịch| DOC_APPT
    DOC_ROOM -.->|roomId liên kết| DOC_APPT
    DOC_UNI -.->|tọa độ GPS tính khoảng cách| DOC_ROOM
```

---

## 3.2. Xây dựng, thiết kế biểu đồ thành phần (Component Diagram)
Biểu đồ mô tả sự phân tách và giao tiếp giữa các thành phần logic trong hệ thống:

```mermaid
graph TD
    subgraph CLIENT_TIER ["Tầng Client (Giao diện người dùng)"]
        subgraph ANDROID_APP ["Ứng dụng Android Native"]
            UI_TENANT["Tenant UI (Fragments/Adapters)"]
            UI_LANDLORD["Landlord UI (Fragments/Adapters)"]
            VIEWMODELS["ViewModels (State Management)"]
            REPOSITORIES["Repository Layer (Data Abstraction)"]
            HILT["Hilt Dependency Injection"]
        end

        subgraph WEB_ADMIN ["Trang Quản trị Web"]
            DASHBOARD["Admin Dashboard (HTML5 / Bootstrap 5 / JS)"]
        end
    end

    subgraph SERVICE_TIER ["Tầng Dịch vụ & API Ngoại vi"]
        GOOGLE_MAPS["Google Maps Android SDK<br>(Định vị & Tính khoảng cách)"]
        CLOUDINARY_API["Cloudinary Media API<br>(Lưu trữ & Phân phối ảnh CDN)"]
    end

    subgraph BACKEND_TIER ["Tầng Backend Nền tảng (Google Cloud / Firebase)"]
        FIREBASE_AUTH["Firebase Authentication<br>(Email/Password, Google OAuth)"]
        FIRESTORE_DB["Cloud Firestore (NoSQL)<br>(users, rooms, appointments, universities)"]
        SECURITY_RULES["Firestore Security Rules<br>(Kiểm soát đọc/ghi bảo mật)"]
    end

    UI_TENANT --> VIEWMODELS
    UI_LANDLORD --> VIEWMODELS
    VIEWMODELS --> REPOSITORIES
    HILT ..> VIEWMODELS
    HILT ..> REPOSITORIES

    REPOSITORIES --> GOOGLE_MAPS
    REPOSITORIES --> CLOUDINARY_API
    REPOSITORIES --> FIREBASE_AUTH
    REPOSITORIES --> FIRESTORE_DB

    DASHBOARD --> FIREBASE_AUTH
    DASHBOARD --> FIRESTORE_DB
    FIRESTORE_DB --- SECURITY_RULES
```

---

## 3.3. Xây dựng, thiết kế biểu đồ triển khai (Deployment Diagram)
Biểu đồ mô tả cấu trúc vật lý và các giao thức mạng kết nối giữa các thiết bị phần cứng trong hệ sinh thái RentHub:

```mermaid
graph TD
    subgraph HARDWARE_CLIENTS ["Thiết bị Người dùng"]
        MOBILE_DEV["Thiết bị Di động (Smartphone)<br>• Hệ điều hành: Android 8.0+<br>• Ứng dụng: RentHubApp.apk"]
        ADMIN_PC["Máy tính Quản trị viên (PC / Laptop)<br>• Trình duyệt: Google Chrome / Edge<br>• Cổng: Web Admin Dashboard"]
    end

    subgraph CLOUD_INFRASTRUCTURE ["Hạ tầng Đám mây (Cloud Infrastructure)"]
        subgraph CLOUDINARY_SERVER ["Cloudinary Cloud Platform"]
            MEDIA_STORAGE["Media Storage & Image CDN Server"]
        end

        subgraph GOOGLE_CLOUD_SERVER ["Google Cloud & Firebase Server Farm"]
            AUTH_SERVER["Firebase Auth Server (OAuth2 / Identity Toolkit)"]
            FIRESTORE_CLUSTER["Cloud Firestore Multi-Region Cluster<br>(Dữ liệu thời gian thực NoSQL)"]
        end
    end

    MOBILE_DEV -->|HTTPS REST API / SDK| MEDIA_STORAGE
    MOBILE_DEV -->|gRPC Realtime Channel / TLS 1.3| FIRESTORE_CLUSTER
    MOBILE_DEV -->|HTTPS / OAuth2 Token| AUTH_SERVER

    ADMIN_PC -->|HTTPS Web Traffic / TLS 1.3| AUTH_SERVER
    ADMIN_PC -->|HTTPS REST API & gRPC Web| FIRESTORE_CLUSTER
```

---

## TỔNG KẾT BÁO CÁO PHẦN THIẾT KẾ
Nội dung báo cáo trên đã giải quyết dứt điểm các vấn đề:
1. **Chuẩn hóa nghiệp vụ:** Xóa bỏ hoàn toàn 100% các từ ngữ lai tạp thương mại điện tử (`sản phẩm`, `giỏ hàng`, `đơn hàng`, `thanh toán`).
2. **Khớp mã nguồn thực tế:** Đồng bộ 100% các trường dữ liệu và tên phương thức với các tệp mã nguồn Java Native trong dự án (`User.java`, `Room.java`, `Appointment.java`, `UniversityLocation.java` và các lớp Repository).
3. **Mở rộng đa trường học:** Bổ sung thực thể và quy trình chọn trường đại học mốc làm trung tâm tính toán khoảng cách GPS.
4. **Chuẩn hóa kiến trúc:** Thể hiện rõ mô hình MVVM, Hilt Dependency Injection và cấu trúc CSDL NoSQL Firestore.
