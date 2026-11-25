<div align="center">

**BỘ GIÁO DỤC VÀ ĐÀO TẠO**  
**TRƯỜNG ĐẠI HỌC KINH DOANH VÀ CÔNG NGHỆ HÀ NỘI**  
**KHOA CÔNG NGHỆ THÔNG TIN**  

---

# BÁO CÁO ĐỒ ÁN MÔN HỌC / ĐỒ ÁN CHUYÊN NGÀNH

### ĐỀ TÀI:
## XÂY DỰNG HỆ THỐNG TÌM KIẾM VÀ QUẢN LÝ PHÒNG TRỌ SINH VIÊN ĐA TRƯỜNG TẠI NHIỀU KHU VỰC – RENTHUB TRÊN NỀN TẢNG CLOUD

</div>

| Thông tin | Chi tiết |
|---|---|
| **Giảng viên hướng dẫn** | ThS. Trần Thị Huê *(chỉnh sửa nếu cần)* |
| **Nhóm thực hiện** | Nhóm 1 – Lớp TH28.08 *(chỉnh sửa nếu cần)* |
| **Khóa đào tạo** | Khóa 28 (2023 – 2027) |
| **Sản phẩm triển khai** | Ứng dụng Android Native (Java) & Cổng Quản trị Web Admin (React + Vite) |

<div align="center">

*Hà Nội, tháng 11 năm 2026*

</div>

---

# DANH SÁCH THÀNH VIÊN NHÓM THỰC HIỆN

> **Ghi chú:** Điền bổ sung đầy đủ họ tên, mã sinh viên và tỷ lệ đóng góp thực tế của các thành viên Nhóm 1 vào bảng dưới đây trước khi xuất bản in ấn.

| STT | Họ và tên | Mã sinh viên | Lớp | Vai trò | Nhiệm vụ đảm nhận | Đánh giá đóng góp |
| :-: | :--- | :---: | :---: | :--- | :--- | :---: |
| 1 | Nguyễn Phạm Tuấn Anh | 2823152480 | TH28.08 | Nhóm trưởng | Phân tích hệ thống, kiến trúc MVVM + Firebase Cloud Firestore, phát triển phân hệ Khách thuê & Chủ trọ (Android), tích hợp Web Admin Portal & kiểm thử hệ thống | 100% |
| 2 | *[Điền họ tên thành viên 2]* | *[Điền MSV]* | TH28.08 | Thành viên | Thiết kế giao diện UI/UX, phát triển phân hệ Xác thực (Auth), Hồ sơ cá nhân & Tìm kiếm/Bộ lọc phòng trọ | ...% |
| 3 | *[Điền họ tên thành viên 3]* | *[Điền MSV]* | TH28.08 | Thành viên | Phát triển chức năng Bản đồ GPS, Đặt lịch hẹn xem phòng, Đánh giá phòng & Báo cáo vi phạm | ...% |
| 4 | *[Điền họ tên thành viên 4]* | *[Điền MSV]* | TH28.08 | Thành viên | Phát triển Web Admin Portal (Kiểm duyệt tin, Ký duyệt Bảo lãnh KYC, Quản lý người dùng, Thống kê) | ...% |
| 5 | *[Điền họ tên thành viên 5]* | *[Điền MSV]* | TH28.08 | Thành viên | Soạn thảo tài liệu báo cáo, vẽ biểu đồ UML/ERD, xây dựng kịch bản kiểm thử (Test Cases) & kiểm thử giao diện | ...% |

---

# LỜI NÓI ĐẦU

Trong bối cảnh chuyển đổi số diễn ra mạnh mẽ trên mọi lĩnh vực của đời sống kinh tế – xã hội, các nền tảng ứng dụng di động kết hợp điện toán đám mây đã trở thành công cụ thiết yếu giúp giải quyết hiệu quả nhiều bài toán thực tiễn. Tại Hà Nội – trung tâm giáo dục đại học lớn nhất cả nước với hàng trăm nghìn sinh viên theo học tại hơn 50 trường đại học, học viện và cao đẳng – nhu cầu tìm kiếm phòng trọ an toàn, minh bạch về chi phí và thuận tiện di chuyển tới giảng đường luôn là bài toán cấp thiết.

Thực tế cho thấy việc tìm phòng trọ hiện nay của sinh viên vẫn còn tồn tại nhiều bất cập như thông tin rời rạc trên các hội nhóm mạng xã hội, tin đăng ảo, hình ảnh sai lệch so với thực tế, chi phí điện nước thiếu minh bạch và nguy cơ lừa đảo tiền đặt cọc. Về phía các chủ nhà trọ, việc đăng tin thủ công, quản lý danh sách phòng trống, theo dõi lịch hẹn xem phòng, lập hợp đồng và tính hóa đơn điện nước hàng tháng vẫn tốn nhiều thời gian và dễ xảy ra sai sót.

Xuất phát từ thực tế đó, nhóm chúng em đã lựa chọn đề tài **“Xây dựng hệ thống tìm kiếm và quản lý phòng trọ sinh viên đa trường tại nhiều khu vực – RentHub trên nền tảng Cloud”**. Mục tiêu của đồ án là xây dựng một hệ sinh thái hoàn chỉnh gồm **Ứng dụng di động Android Native** (phục vụ Khách thuê và Chủ nhà trọ) và **Cổng Quản trị Web Admin Portal** (phục vụ Quản trị viên), vận hành đồng bộ theo thời gian thực trên nền tảng **Firebase Cloud Firestore** và **Cloudinary Media CDN**.

Thông qua đề tài này, nhóm có cơ hội vận dụng tổng hợp các kiến thức chuyên ngành về phân tích thiết kế hệ thống hướng đối tượng (UML), lập trình Android Native (Java, kiến trúc MVVM, Dagger Hilt, Jetpack Navigation), phát triển Web hiện đại (React, Vite, Tailwind CSS), thiết kế cơ sở dữ liệu NoSQL đám mây và kiểm thử phần mềm tự động (JUnit).

Bài báo cáo này tổng hợp toàn bộ quá trình khảo sát, phân tích, thiết kế, cài đặt và kiểm thử hệ thống RentHub, đồng thời đánh giá những kết quả đạt được và định hướng phát triển trong tương lai.

Nhóm chúng em xin gửi lời cảm ơn chân thành đến **cô ThS. Trần Thị Huê** – giảng viên hướng dẫn, cùng các thầy cô trong Khoa Công nghệ Thông tin, Trường Đại học Kinh doanh và Công nghệ Hà Nội đã tận tình giảng dạy, định hướng và góp ý trong suốt quá trình thực hiện đồ án. Chúng em cũng xin cảm ơn sự hỗ trợ, đồng hành của gia đình và bạn bè để nhóm có thể hoàn thiện sản phẩm này.

<div align="right">

*Hà Nội, ngày …… tháng …… năm 2026*

</div>

| Giáo Viên Hướng Dẫn | Đại Diện Nhóm Sinh Viên Thực Hiện |
| :---: | :---: |
| *(Ký và ghi rõ họ tên)* | *(Ký và ghi rõ họ tên)* |
| | |
| **ThS. Trần Thị Huê** | **Nguyễn Phạm Tuấn Anh** |

---

# MỤC LỤC

- **DANH SÁCH THÀNH VIÊN NHÓM THỰC HIỆN**
- **LỜI NÓI ĐẦU**
- **MỤC LỤC**
- **DANH MỤC HÌNH VẼ, BẢNG BIỂU**
- **CHƯƠNG I: KHẢO SÁT HỆ THỐNG**
  - 1.1. Mô tả về môi trường hoạt động
  - 1.2. Khảo sát bài toán
    - 1.2.1. Phương pháp khảo sát
    - 1.2.2. Thực trạng hiện tại
    - 1.2.3. Bài toán đặt ra
    - 1.2.4. Phạm vi đề tài
  - 1.3. Ưu điểm, nhược điểm của các hệ thống trên thị trường
  - 1.4. Yêu cầu của đề tài
    - 1.4.1. Yêu cầu chức năng
    - 1.4.2. Yêu cầu phi chức năng
  - 1.5. Công nghệ sử dụng
- **CHƯƠNG II: PHÂN TÍCH HỆ THỐNG**
  - 2.1. Biểu đồ Use case tổng quát
  - 2.2. Biểu đồ Use case phân rã và Đặc tả Use case
    - 2.2.1 – 2.2.2. Đăng ký tài khoản (UC-01)
    - 2.2.3 – 2.2.4. Đăng nhập hệ thống & Phân quyền (UC-02)
    - 2.2.5 – 2.2.6. Chọn trường Đại học mốc & Tìm kiếm phòng trọ (UC-03)
    - 2.2.7 – 2.2.8. Lọc phòng trọ nâng cao & Xem trên bản đồ GPS (UC-04)
    - 2.2.9 – 2.2.10. Quản lý danh sách phòng yêu thích (UC-05)
    - 2.2.11 – 2.2.12. Đặt lịch hẹn xem phòng (UC-06)
    - 2.2.13 – 2.2.14. Xác nhận, Hoàn thành & Hủy lịch hẹn 2 chiều (UC-07)
    - 2.2.15 – 2.2.16. Đánh giá phòng trọ & Báo cáo tin đăng vi phạm (UC-08)
    - 2.2.17 – 2.2.18. Đăng tin, Chỉnh sửa, Nhân bản & Ẩn/Xóa phòng trọ (UC-09)
    - 2.2.19 – 2.2.20. Quản lý Hợp đồng thuê điện tử 2 chiều & Xuất PDF (UC-10)
    - 2.2.21 – 2.2.22. Quản lý Hóa đơn điện nước hàng tháng (UC-11)
    - 2.2.23 – 2.2.24. Khảo sát thị trường & So sánh giá đối thủ (UC-12)
    - 2.2.25 – 2.2.26. Kiểm duyệt bài đăng phòng trọ & Ký duyệt Bảo lãnh KYC (UC-13)
    - 2.2.27 – 2.2.28. Xử lý Báo cáo tin vi phạm (UC-14)
    - 2.2.29 – 2.2.30. Quản trị người dùng & Khóa/Mở khóa tài khoản (UC-15)
  - 2.3. Xây dựng biểu đồ hoạt động (Activity Diagrams)
    - 2.3.1. Biểu đồ hoạt động chức năng Đăng nhập phân quyền
    - 2.3.2. Biểu đồ hoạt động chức năng Tìm kiếm & Lọc phòng theo trường Đại học
    - 2.3.3. Biểu đồ hoạt động chức năng Đặt lịch hẹn xem phòng
    - 2.3.4. Biểu đồ hoạt động chức năng Đăng tin phòng trọ & Upload ảnh Cloudinary
    - 2.3.5. Biểu đồ hoạt động chức năng Lập hợp đồng thuê 2 chiều & Hóa đơn hàng tháng
    - 2.3.6. Biểu đồ hoạt động chức năng Kiểm duyệt bài đăng & Ký Bảo lãnh KYC (Admin)
    - 2.3.7. Biểu đồ hoạt động chức năng Xử lý báo cáo vi phạm (Admin)
  - 2.4. Xây dựng biểu đồ trạng thái (State Machine Diagrams)
    - 2.4.1. Biểu đồ trạng thái bài đăng phòng trọ (Room Lifecycle)
    - 2.4.2. Biểu đồ trạng thái lịch hẹn xem phòng (Appointment Lifecycle)
    - 2.4.3. Biểu đồ trạng thái hợp đồng thuê phòng (RentalRecord Lifecycle)
    - 2.4.4. Biểu đồ trạng thái hóa đơn hàng tháng (MonthlyBill Lifecycle)
    - 2.4.5. Biểu đồ trạng thái báo cáo vi phạm (ViolationReport Lifecycle)
  - 2.5. Xây dựng biểu đồ lớp tổng quát
    - 2.5.1. Danh sách các lớp thực thể dự kiến
    - 2.5.2. Xác định thuộc tính cho từng lớp
    - 2.5.3. Xác định phương thức cho từng lớp
    - 2.5.4. Xác định mối quan hệ giữa các lớp
  - 2.6. Xây dựng biểu đồ tuần tự (Sequence Diagrams)
    - 2.6.1. Biểu đồ tuần tự chức năng Đăng ký tài khoản
    - 2.6.2. Biểu đồ tuần tự chức năng Đăng nhập hệ thống
    - 2.6.3. Biểu đồ tuần tự chức năng Đăng tin phòng trọ mới
    - 2.6.4. Biểu đồ tuần tự chức năng Đặt lịch hẹn xem phòng
    - 2.6.5. Biểu đồ tuần tự chức năng Xác nhận cho thuê & Ký hợp đồng điện tử 2 chiều
    - 2.6.6. Biểu đồ tuần tự chức năng Admin duyệt tin & Ký duyệt Bảo lãnh KYC
    - 2.6.7. Biểu đồ tuần tự chức năng Gửi & Xử lý báo cáo vi phạm tin đăng
  - 2.7. Biểu đồ lớp chi tiết (Detailed Class Diagram)
- **CHƯƠNG III: THIẾT KẾ HỆ THỐNG**
  - 3.1. Thiết kế cơ sở dữ liệu Cloud Firestore (NoSQL)
    - 3.1.1. Thiết kế chi tiết các Collection và Subcollection
    - 3.1.2. Sơ đồ quan hệ dữ liệu (ERD / Firestore Architecture)
  - 3.2. Xây dựng, thiết kế biểu đồ thành phần (Component Diagram)
  - 3.3. Xây dựng, thiết kế biểu đồ triển khai (Deployment Diagram)
  - 3.4. Thiết kế giao diện (Phân chia chi tiết theo từng Role)
    - 3.4.1. Giao diện Chung & Xác thực (Guest / Dùng chung các Role – Mobile App)
    - 3.4.2. Giao diện Vai trò Khách thuê / Sinh viên (Role TENANT – Mobile App)
    - 3.4.3. Giao diện Vai trò Chủ nhà trọ (Role LANDLORD – Mobile App)
    - 3.4.4. Giao diện Vai trò Quản trị viên (Role ADMIN – Web Admin Portal & Mobile App)
    - 3.4.5. Bảng tổng hợp Checklist ảnh giao diện cần dán theo từng Role
- **CHƯƠNG IV: CÀI ĐẶT VÀ CHẠY KIỂM THỬ**
  - 4.1. Cài đặt
    - 4.1.1. Các công cụ và môi trường cần cài đặt
    - 4.1.2. Các bước cài đặt và khởi chạy hệ thống (Mobile App & Web Admin)
  - 4.2. Kiểm thử
    - 4.2.1. Tổng hợp kết quả kiểm thử tự động (Unit Test với JUnit)
    - 4.2.2. Test Cases chức năng Đăng ký & Đăng nhập phân quyền
    - 4.2.3. Test Cases chức năng Tìm kiếm, Chọn trường ĐH, Lọc & Bản đồ (Tenant)
    - 4.2.4. Test Cases chức năng Đặt lịch hẹn & Quản lý lịch hẹn 2 chiều
    - 4.2.5. Test Cases chức năng Đăng phòng, Hợp đồng điện tử & Hóa đơn hàng tháng (Landlord)
    - 4.2.6. Test Cases chức năng Kiểm duyệt, Bảo lãnh KYC, Báo cáo vi phạm & Khóa tài khoản (Admin)
    - 4.2.7. Test Cases kiểm thử Giao diện, Đa chế độ & Kết nối mạng
- **KẾT LUẬN**
- **TÀI LIỆU THAM KHẢO**

---

# DANH MỤC HÌNH VẼ, BẢNG BIỂU

### Danh mục Hình vẽ
- **Hình 2.1.** Biểu đồ Use case tổng quát hệ thống RentHub
- **Hình 2.2.** Biểu đồ Use case phân rã chức năng Đăng ký & Đăng nhập
- **Hình 2.3.** Biểu đồ Use case phân rã phân hệ Khách thuê (Tenant)
- **Hình 2.4.** Biểu đồ Use case phân rã phân hệ Chủ nhà trọ (Landlord)
- **Hình 2.5.** Biểu đồ Use case phân rã phân hệ Quản trị viên (Admin)
- **Hình 2.6.** Biểu đồ hoạt động chức năng Đăng nhập phân quyền
- **Hình 2.7.** Biểu đồ hoạt động chức năng Tìm kiếm & Lọc phòng theo trường Đại học
- **Hình 2.8.** Biểu đồ hoạt động chức năng Đặt lịch hẹn xem phòng
- **Hình 2.9.** Biểu đồ hoạt động chức năng Đăng tin phòng trọ & Upload Cloudinary
- **Hình 2.10.** Biểu đồ hoạt động chức năng Lập hợp đồng thuê 2 chiều & Hóa đơn hàng tháng
- **Hình 2.11.** Biểu đồ hoạt động chức năng Kiểm duyệt bài đăng & Ký Bảo lãnh KYC
- **Hình 2.12.** Biểu đồ hoạt động chức năng Xử lý báo cáo vi phạm tin đăng
- **Hình 2.13.** Biểu đồ trạng thái bài đăng phòng trọ (Room Lifecycle)
- **Hình 2.14.** Biểu đồ trạng thái lịch hẹn xem phòng (Appointment Lifecycle)
- **Hình 2.15.** Biểu đồ trạng thái hợp đồng thuê phòng (RentalRecord Lifecycle)
- **Hình 2.16.** Biểu đồ trạng thái hóa đơn hàng tháng (MonthlyBill Lifecycle)
- **Hình 2.17.** Biểu đồ trạng thái báo cáo vi phạm (ViolationReport Lifecycle)
- **Hình 2.18.** Biểu đồ tuần tự chức năng Đăng ký tài khoản
- **Hình 2.19.** Biểu đồ tuần tự chức năng Đăng nhập hệ thống
- **Hình 2.20.** Biểu đồ tuần tự chức năng Đăng tin phòng trọ mới
- **Hình 2.21.** Biểu đồ tuần tự chức năng Đặt lịch hẹn xem phòng
- **Hình 2.22.** Biểu đồ tuần tự chức năng Xác nhận cho thuê & Ký hợp đồng điện tử 2 chiều
- **Hình 2.23.** Biểu đồ tuần tự chức năng Admin duyệt tin & Ký duyệt Bảo lãnh KYC
- **Hình 2.24.** Biểu đồ tuần tự chức năng Gửi & Xử lý báo cáo vi phạm
- **Hình 2.25.** Biểu đồ lớp chi tiết hệ thống RentHub
- **Hình 3.1.** Sơ đồ quan hệ dữ liệu (ERD / Cloud Firestore Architecture)
- **Hình 3.2.** Biểu đồ thành phần hệ thống (Component Diagram)
- **Hình 3.3.** Biểu đồ triển khai hệ thống (Deployment Diagram)
- **Hình 3.4 – Hình 3.9.** Nhóm giao diện Chung & Xác thực (Guest / Dùng chung)
- **Hình 3.10 – Hình 3.19.** Nhóm giao diện vai trò Khách thuê / Sinh viên (`TENANT`)
- **Hình 3.20 – Hình 3.30.** Nhóm giao diện vai trò Chủ nhà trọ (`LANDLORD`)
- **Hình 3.31 – Hình 3.37.** Nhóm giao diện vai trò Quản trị viên (`ADMIN` – Web Admin Portal & Mobile App)

### Danh mục Bảng biểu
- **Bảng 1.1.** So sánh ưu điểm, nhược điểm giữa RentHub và các hệ thống trên thị trường
- **Bảng 1.2.** Danh mục công nghệ, thư viện và phiên bản sử dụng trong dự án
- **Bảng 2.1.** Danh sách các tác nhân (Actors) sử dụng hệ thống RentHub
- **Bảng 2.2 – Bảng 2.16.** Các bảng đặc tả chi tiết Use Case (UC-01 đến UC-15)
- **Bảng 3.1 – Bảng 3.8.** Thiết kế chi tiết các Collection / Subcollection trên Cloud Firestore
- **Bảng 3.9.** Bảng tổng hợp Checklist ảnh giao diện cần dán theo từng Role
- **Bảng 4.1.** Danh mục các bộ kiểm thử đơn vị tự động (Unit Tests – JUnit)
- **Bảng 4.2 – Bảng 4.7.** Các bảng Test Cases kiểm thử chức năng và giao diện hệ thống

---

# CHƯƠNG I: KHẢO SÁT HỆ THỐNG

## 1.1. Mô tả về môi trường hoạt động

Hệ thống **RentHub** hoạt động trong hệ sinh thái dịch vụ bất động sản cho thuê dành riêng cho sinh viên và người đi làm trẻ tại khu vực đô thị lớn (trọng tâm là địa bàn Thành phố Hà Nội). Hệ thống được thiết kế theo mô hình **kiến trúc đa nền tảng đồng bộ đám mây (Cross-Platform Cloud-Synced Architecture)** gồm 3 thành phần vận hành liên kết thời gian thực:

1. **Ứng dụng Di động Bản địa (Android Mobile App – Java Native):**
   - Vận hành trên các thiết bị điện thoại chạy hệ điều hành **Android 8.0 (API 26) trở lên** (mục tiêu Android 14 – API 34).
   - Phục vụ trực tiếp hai nhóm người dùng chính: **Khách thuê / Sinh viên (`TENANT`)** và **Chủ nhà trọ (`LANDLORD`)**, đồng thời cung cấp màn hình giám sát nhanh cho **Quản trị viên (`ADMIN`)**.
   - Ứng dụng có khả năng nhận diện trạng thái mạng toàn cục (hiển thị thanh cảnh báo Offline/Online Banner tức thời) và duy trì thông báo đẩy thời gian thực giữa các thiết bị.
2. **Cổng Quản trị Web (RentHub Web Admin Portal – React + Vite):**
   - Vận hành trên các trình duyệt máy tính hiện đại (Google Chrome, Microsoft Edge, Firefox, Safari) với giao diện rộng (widescreen responsive).
   - Phục vụ **Quản trị viên hệ thống (`ADMIN`)** thực hiện kiểm duyệt bài đăng phòng trọ, ký duyệt Bảo lãnh An tâm Cư trú & xác minh KYC cho chủ trọ, xử lý báo cáo vi phạm từ sinh viên, quản trị người dùng và phân tích số liệu thị trường (kèm xuất file CSV).
3. **Hạ tầng Đám mây (Firebase Cloud & Cloudinary Media CDN):**
   - **Google Cloud Firestore (NoSQL):** Lưu trữ toàn bộ dữ liệu tài khoản, hồ sơ chủ trọ, danh sách phòng, lịch hẹn, hợp đồng thuê 2 chiều, hóa đơn hàng tháng, báo cáo vi phạm và thông báo; hỗ trợ đồng bộ 2 chiều thời gian thực (`onSnapshot`) giữa Mobile App và Web Admin Portal.
   - **Firebase Authentication:** Quản lý đăng ký, đăng nhập Email/Mật khẩu, đăng nhập nhanh bằng Google Sign-In và khôi phục mật khẩu an toàn.
   - **Cloudinary Media Cloud Platform:** Lưu trữ, nén tối ưu và phân phối toàn bộ hình ảnh phòng trọ và ảnh đại diện thông qua đường dẫn HTTPS công khai (CDN), giúp tốc độ tải ảnh nhanh và tiết kiệm dữ liệu di động cho sinh viên.

## 1.2. Khảo sát bài toán

### 1.2.1. Phương pháp khảo sát
Để nắm bắt chính xác nhu cầu thực tế và quy trình nghiệp vụ của cả sinh viên thuê trọ lẫn chủ cơ sở cho thuê, nhóm đã áp dụng kết hợp 4 phương pháp khảo sát:
- **Khảo sát trực tuyến bằng bảng hỏi (Google Forms):** Thu thập ý kiến từ sinh viên tại các cụm trường đại học lớn ở Hà Nội (HUBT, Bách Khoa, Kinh tế Quốc dân, Xây dựng, Ngoại thương, Quốc gia, Thương mại...) về thói quen tìm trọ, ngân sách trung bình, các tiêu chí ưu tiên và những rủi ro từng gặp phải.
- **Phỏng vấn trực tiếp chủ nhà trọ:** Trao đổi với các chủ cơ sở cho thuê tại khu vực Vĩnh Tuy, Minh Khai, Lạc Trung, Cầu Giấy và Đống Đa về quy trình đăng tin, quản lý phòng trống/đang thuê, tiếp nhận lịch hẹn xem phòng, lập hợp đồng và ghi chỉ số điện nước hàng tháng.
- **Quan sát thực tế quy trình thuê – cho thuê:** Theo dõi toàn bộ vòng đời từ lúc sinh viên tìm kiếm phòng, đi xem thực tế, chốt hợp đồng, đóng tiền phòng hàng tháng đến khi gia hạn hoặc trả phòng.
- **Phân tích các hệ thống sẵn có trên thị trường:** Nghiên cứu giao diện và nghiệp vụ của các nền tảng như Batdongsan.com.vn, Phongtro123, Chợ Tốt Nhà và các hội nhóm tìm trọ trên Facebook để rút kinh nghiệm và khắc phục những điểm yếu còn tồn đọng.

### 1.2.2. Thực trạng hiện tại
Qua quá trình khảo sát thực tế, nhóm ghi nhận nhiều hạn chế lớn của quy trình tìm kiếm và quản lý phòng trọ hiện nay:
- **Về phía Sinh viên / Khách thuê:**
  - *Tin ảo và lừa đảo cọc:* Nhiều bài đăng trên mạng xã hội sử dụng hình ảnh không đúng thực tế, ghi giá ảo để câu tương tác hoặc xuất hiện môi giới giả mạo lừa tiền đặt cọc.
  - *Khó đánh giá khoảng cách tới trường học:* Thông tin địa chỉ thiếu trực quan, không đo lường được khoảng cách thực tế từ phòng trọ đến cổng trường đại học đang theo học.
  - *Chi phí phát sinh thiếu minh bạch:* Không công khai rõ giá điện, giá nước, phí dịch vụ và tiền đặt cọc trước khi đi xem phòng.
  - *Thiếu công cụ theo dõi hợp đồng & hóa đơn:* Hợp đồng giấy dễ thất lạc, việc thanh toán tiền phòng – điện nước hàng tháng thiếu lịch sử đối chiếu minh bạch.
- **Về phía Chủ nhà trọ:**
  - *Khó quản lý nhiều cơ sở và nhiều phòng:* Chủ trọ quản lý nhiều dãy nhà thường ghi chép thủ công bằng sổ sách hoặc bảng tính rời rạc, khó nắm bắt tỷ lệ lấp đầy, phòng sắp hết hạn hợp đồng và doanh thu dự kiến.
  - *Quản lý lịch hẹn xem phòng thiếu chuyên nghiệp:* Dễ trùng lịch, khách hủy hẹn đột xuất không báo trước hoặc chủ trọ bỏ sót yêu cầu xem phòng.
  - *Khó định giá cạnh tranh:* Không có công cụ khảo sát mặt bằng giá phòng của các đối thủ xung quanh cùng cụm trường đại học.
  - *Quy trình báo hóa đơn điện nước thủ công:* Phải nhắn tin tính tiền thủ công từng phòng mỗi tháng, dễ nhầm lẫn chỉ số điện cũ – mới và khó xác nhận trạng thái đã thu tiền.

### 1.2.3. Bài toán đặt ra
Từ thực trạng trên, bài toán đặt ra là xây dựng hệ thống **RentHub** giải quyết khép kín toàn bộ quy trình **Tìm phòng → Đặt lịch xem → Ký hợp đồng điện tử → Quản lý hóa đơn hàng tháng → Kiểm duyệt & Bảo lãnh an toàn**:
1. Cung cấp công cụ tìm kiếm theo **mốc trường Đại học**, tự động tính toán khoảng cách GPS (thuật toán Haversine), kết hợp bộ lọc đa tiêu chí và bản đồ trực quan.
2. Thiết lập **cơ chế kiểm duyệt tin đăng chặt chẽ** (`PENDING_REVIEW` → `APPROVED` / `REJECTED` / `HIDDEN`) và chương trình **“Bảo lãnh An tâm Cư trú RentHub & Xác minh KYC”** do Quản trị viên ký duyệt trực tiếp trên Web Admin Portal.
3. Xây dựng quy trình **đặt lịch hẹn xem phòng 2 chiều** có mã đặt lịch, ràng buộc thời hạn hủy trước 2 giờ và tự động hủy nếu quá 2 giờ không được xác nhận.
4. Số hóa nghiệp vụ vận hành cho Chủ trọ: quản lý phòng gom nhóm theo cơ sở/tòa nhà, nhân bản phòng nhanh, lập **hợp đồng thuê điện tử 2 chiều** (khách xác nhận ký, xin gia hạn, báo trả phòng, **xuất file PDF chuẩn A4 có mã QR đối chiếu**), tạo và theo dõi **hóa đơn điện nước hàng tháng** kèm nhắc hạn tự động trước 24 giờ, và công cụ **Khảo sát thị trường (Market Benchmarking)**.
5. Cung cấp cơ chế **Báo cáo vi phạm tin đăng** từ sinh viên kết nối trực tiếp tới Web Admin Portal và đồng bộ cảnh báo thời gian thực tới chủ trọ.

### 1.2.4. Phạm vi đề tài
- **Phạm vi địa lý (Mô hình Đa trường học tại Nhiều khu vực Hà Nội):** Hệ thống hỗ trợ danh sách các cụm trường đại học trọng điểm tại Hà Nội:
  - *Cụm Hai Bà Trưng – Hoàng Mai:* ĐH Kinh doanh và Công nghệ Hà Nội (HUBT), ĐH Bách Khoa Hà Nội (HUST), ĐH Kinh tế Quốc dân (NEU), ĐH Xây dựng Hà Nội (HUCE), khu vực Vĩnh Tuy – Minh Khai – Lạc Trung – Lĩnh Nam.
  - *Cụm Đống Đa – Thanh Xuân:* ĐH Ngoại thương (FTU), Học viện Ngoại giao (DAV), Học viện Ngân hàng (BA), khu vực Chùa Láng – Chùa Bộc – Nguyễn Trãi.
  - *Cụm Cầu Giấy – Bắc Từ Liêm:* ĐH Quốc gia Hà Nội (VNU), ĐH Giao thông Vận tải (UTC), Học viện Tài chính (AOF), ĐH Mỏ - Địa chất (HUMG), khu vực Xuân Thủy – Dịch Vọng – Cổ Nhuế.
- **Phạm vi nền tảng và đối tượng sử dụng:**
  - *Khách thuê / Sinh viên (`TENANT`)* và *Chủ nhà trọ (`LANDLORD`)* sử dụng ứng dụng di động **Android Native**.
  - *Quản trị viên (`ADMIN`)* sử dụng **Web Admin Portal** (quản trị toàn diện) và có thêm giao diện giám sát nhanh trên Mobile App.
- **Giới hạn phạm vi:**
  - Thanh toán hóa đơn hàng tháng trong phiên bản hiện tại áp dụng quy trình xác nhận 2 chiều (Khách báo đã thanh toán → Chủ trọ xác nhận đã thu đủ), chưa tích hợp cổng thanh toán tự động ngân hàng/ví điện tử (VNPay/MoMo).
  - Ứng dụng di động hiện triển khai trên hệ điều hành Android (chưa triển khai bản iOS).

## 1.3. Ưu điểm, nhược điểm của các hệ thống trên thị trường

**Bảng 1.1.** *So sánh ưu điểm, nhược điểm giữa các hệ thống trên thị trường và RentHub*

| Tiêu chí đánh giá | Website rao vặt (Batdongsan, Phongtro123, Chợ Tốt) | Hội nhóm Facebook / Zalo | Hệ thống RentHub |
| :--- | :--- | :--- | :--- |
| **Độ tin cậy & Chống tin ảo** | Trung bình; nhiều tin môi giới đăng trùng lặp, khó xác minh chính chủ. | Rất thấp; nhiều tin ảo, lừa cọc, không có khâu kiểm duyệt. | **Rất cao:** 100% tin đăng qua kiểm duyệt Admin; có chính sách xác minh KYC & **Bảo lãnh An tâm Cư trú RentHub** cấp tích xanh chính chủ. |
| **Tìm kiếm theo Trường ĐH & GPS** | Chỉ lọc theo Quận/Phường; bản đồ tĩnh, không đo khoảng cách tới cổng trường. | Không hỗ trợ bản đồ hay khoảng cách; phải đọc thủ công. | **Tối ưu cho sinh viên:** Chọn mốc trường ĐH (HUBT, HUST, NEU, FTU, VNU...), tự động tính khoảng cách GPS & hiển thị bản đồ tương tác. |
| **Đặt lịch xem phòng** | Không tích hợp; phải tự gọi điện hoặc nhắn tin ngoài hệ thống. | Nhắn tin rời rạc, dễ quên giờ hoặc trùng lịch. | **Tích hợp 2 chiều:** Có mã lịch hẹn, tự động hủy nếu chủ không duyệt sau 2h, quy định hủy trước 2h rõ ràng và thông báo Realtime. |
| **Quản lý vận hành (Hợp đồng & Hóa đơn)** | Không hỗ trợ nghiệp vụ sau khi thuê phòng. | Không có. | **Khép kín:** Lập hợp đồng điện tử 2 chiều, xuất file **PDF kèm mã QR**, quản lý chỉ số điện nước & hóa đơn hàng tháng, nhắc hạn tự động 24h. |
| **Hỗ trợ định giá cho Chủ trọ** | Không có công cụ phân tích đối thủ quanh trường học. | Không có. | **Có tính năng Market Benchmarking:** So sánh giá đối thủ theo cụm trường ĐH và gợi ý giá thuê tối ưu. |
| **Phản ánh vi phạm** | Phản hồi chậm, ít minh bạch kết quả xử lý. | Không kiểm soát được tin vi phạm. | **Quy trình khép kín Realtime:** Sinh viên báo cáo trên App → Admin xác minh trên Web → Cảnh cáo/Ẩn bài → Chủ trọ sửa tin gửi duyệt lại. |

## 1.4. Yêu cầu của đề tài

### 1.4.1. Yêu cầu chức năng
Hệ thống RentHub được phân chia rõ ràng theo 4 nhóm chức năng tương ứng với các vai trò:

1. **Nhóm chức năng Chung & Xác thực (Guest / Dùng chung):**
   - Màn hình khởi động (Splash) tự động kiểm tra phiên đăng nhập và điều hướng đúng vai trò (`TENANT`, `LANDLORD`, `ADMIN`).
   - Màn hình giới thiệu tính năng (Onboarding) khi người dùng mở ứng dụng lần đầu.
   - Đăng ký tài khoản mới (chọn vai trò Khách thuê hoặc Chủ trọ), đăng nhập bằng Email/Mật khẩu hoặc Google Sign-In, khôi phục mật khẩu (Quên mật khẩu → Xác thực OTP → Đặt lại mật khẩu).
   - Xem và cập nhật thông tin cá nhân (họ tên, số điện thoại, ảnh đại diện upload lên Cloudinary), đổi mật khẩu, cài đặt giao diện Sáng/Tối (Dark Mode) và ngôn ngữ (Tiếng Việt / English).
   - Trung tâm thông báo Realtime đa thiết bị (`NotificationsFragment`).
2. **Nhóm chức năng Khách thuê / Sinh viên (`TENANT`):**
   - Chọn trường Đại học mốc làm tâm tính khoảng cách; xem danh sách phòng nổi bật, phòng gợi ý theo khu vực và danh mục (Phòng trọ, Chung cư mini, Căn hộ, Ở ghép).
   - Tìm kiếm phòng theo từ khóa tiếng Việt không dấu/có dấu (`VietnameseTextUtils`), lọc nâng cao theo khoảng giá, diện tích, loại phòng, tiện nghi, và tìm kiếm trực quan trên Bản đồ tương tác.
   - Xem chi tiết phòng trọ: bộ sưu tập ảnh slider & chế độ toàn màn hình (Gallery), bảng chi phí minh bạch (giá thuê, cọc, điện, nước, phí dịch vụ), tiện nghi, thông tin chủ trọ, gọi điện trực tiếp.
   - Lưu/bỏ lưu phòng vào danh sách Yêu thích (`Favorites`).
   - Đặt lịch hẹn xem phòng (chọn ngày, khung giờ, ghi chú); theo dõi danh sách lịch hẹn, gửi yêu cầu hủy/xác nhận hủy lịch 2 chiều.
   - Gửi đánh giá xếp hạng sao (1–5★) & bình luận cho phòng trọ; gửi **Báo cáo tin đăng vi phạm** kèm phân loại lỗi.
   - Quản lý Hợp đồng thuê của bản thân (xác nhận ký hợp đồng điện tử, yêu cầu gia hạn, báo trả phòng, xuất bản sao hợp đồng PDF) và xem/xác nhận đã thanh toán Hóa đơn điện nước hàng tháng.
3. **Nhóm chức năng Chủ nhà trọ (`LANDLORD`):**
   - Bảng điều khiển Tổng quan (`LandlordDashboard`): thống kê tổng số phòng, số phòng trống, số phòng đang thuê, tỷ lệ lấp đầy (%), doanh thu dự kiến, số lịch hẹn chờ duyệt, truy cập nhanh Danh sách hợp đồng và Danh sách khách đang thuê.
   - Quản lý danh sách phòng trọ gom nhóm theo cơ sở/tòa nhà (`LandlordRooms`): tìm kiếm, lọc theo trạng thái (Tất cả, Còn trống, Đang thuê, Sắp hết hạn, Bị báo cáo), bật/tắt hiển thị tin tìm khách, nhân bản phòng nhanh (`Duplicate Room`).
   - Đăng tin cho thuê phòng mới và chỉnh sửa phòng (`LandlordPostRoom`): nhập thông số chi tiết, chọn tiện ích, ghim tọa độ GPS, tải nhiều ảnh thực tế lên Cloudinary.
   - Quản lý lịch hẹn xem phòng (`LandlordAppointments`): duyệt lịch hẹn, xác nhận hoàn thành xem phòng, xử lý yêu cầu hủy lịch 2 chiều, chuyển nhanh từ khách xem phòng sang tạo hợp đồng thuê.
   - Quản lý hợp đồng điện tử 2 chiều (`ConfirmRental`), lịch sử lưu trú (`RentalHistory`), duyệt yêu cầu gia hạn/trả phòng, xuất hợp đồng PDF và lập **Hóa đơn điện nước hàng tháng** (`MonthlyBills`) kèm xác nhận thu tiền.
   - **Khảo sát thị trường (`MarketBenchmarking`):** Thống kê mặt bằng giá đối thủ theo từng cụm trường ĐH, sắp xếp theo giá/khoảng cách/độ hot và cập nhật giá đề xuất.
   - Quản lý hồ sơ Chủ trọ (`LandlordProfile`): hiển thị **Mã QR định danh chủ trọ**, nộp thông tin định danh KYC (CCCD, GPKD, cơ sở quản lý) & đăng ký **Bảo lãnh An tâm Cư trú RentHub**, xem danh sách cơ sở hoạt động và xử lý các tin bị báo cáo vi phạm.
4. **Nhóm chức năng Quản trị viên (`ADMIN` – Web Admin Portal & Mobile App):**
   - **Kiểm duyệt bài đăng phòng trọ:** Lọc phòng theo trạng thái (`ALL`, `PENDING_REVIEW`, `APPROVED`, `HIDDEN`, `REJECTED`), xem chi tiết kiểm định, Phê duyệt / Mở lại tin, Từ chối kèm lý do cụ thể hoặc Tạm ẩn bài đăng; tự động gửi thông báo Realtime về máy Chủ trọ.
   - **Ký duyệt Bảo lãnh An tâm Cư trú & KYC:** Kiểm tra thông tin CCCD, GPKD, cơ sở quản lý của Chủ trọ, xem trước hiển thị huy hiệu trên Mobile App và bấm ký duyệt cấp tích xanh chính chủ.
   - **Xử lý Báo cáo vi phạm từ Sinh viên:** Đối chiếu trực tiếp ảnh & thông tin phòng ngay trên phiếu phản ánh; thực hiện *Cảnh cáo chủ trọ & buộc sửa tin*, *Tạm ẩn bài đăng*, hoặc *Bác bỏ báo cáo*; theo dõi tiến độ chủ trọ sửa tin (`LANDLORD_FIXED`) và đóng phiếu tự động khi duyệt lại.
   - **Quản trị người dùng:** Tìm kiếm theo tên, email, số điện thoại; lọc theo vai trò (`TENANT`, `LANDLORD`, `ADMIN`); thực hiện **Khóa (Ban)** hoặc **Mở khóa (Unban)** tài khoản vi phạm tức thời trên Firestore.
   - **Phân tích & Báo cáo thống kê (BI Analytics):** Thống kê KPI theo thời gian thực (tổng số phòng, tỷ lệ duyệt tin, tổng người dùng theo vai trò, số chủ trọ có bảo lãnh), bảng giá thuê trung bình & tỷ lệ phòng trống theo từng khu vực và **Xuất báo cáo CSV**.

### 1.4.2. Yêu cầu phi chức năng
- **Giao diện & Trải nghiệm người dùng (UI/UX):** Thiết kế hiện đại theo chuẩn Material Design 3 (Android) và Tailwind CSS (Web Admin), bố cục khoa học, hỗ trợ chế độ Sáng/Tối (Light/Dark Mode) và đa ngôn ngữ (Tiếng Việt / English).
- **Hiệu suất & Đồng bộ thời gian thực:** Tốc độ tải danh sách và đồng bộ thay đổi giữa Web Admin Portal và Android App qua Firestore `onSnapshot` dưới 2 giây; hình ảnh phòng trọ tối ưu qua Cloudinary CDN và Glide Cache.
- **Bảo mật & Toàn vẹn dữ liệu:** Mật khẩu được quản lý và mã hóa bằng Firebase Authentication; tài khoản bị khóa (`status == "BANNED"`) bị chặn đăng nhập ngay lập tức; áp dụng các ràng buộc nghiệp vụ chặt chẽ (ngăn chủ trọ tự đặt lịch xem phòng của chính mình, chống tạo trùng hóa đơn trong cùng kỳ `MM/yyyy`, bắt buộc xác nhận 2 chiều khi ký hợp đồng và hủy lịch).
- **Khả năng chịu lỗi (Reliability & Offline Handling):** Tích hợp `NetworkMonitor` phát hiện mất kết nối mạng tức thời, hiển thị thanh cảnh báo toàn cục trên Android và tự động khôi phục khi có mạng trở lại.
- **Khả năng bảo trì & mở rộng:** Áp dụng kiến trúc phân lớp MVVM + Repository + Dependency Injection (Dagger Hilt) cùng bộ 26 Unit Test (JUnit) đảm bảo dễ bảo trì, mở rộng tính năng và kiểm soát chất lượng mã nguồn.

## 1.5. Công nghệ sử dụng

**Bảng 1.2.** *Tổng hợp công nghệ, nền tảng và thư viện sử dụng trong dự án RentHub*

| Thành phần | Công nghệ / Thư viện | Phiên bản | Vai trò trong hệ thống |
| :--- | :--- | :---: | :--- |
| **Android Native** | Java (Android Gradle Plugin) | Java 11 / AGP 9.4.1 | Ngôn ngữ lập trình chính cho ứng dụng di động (minSdk 26, targetSdk 34) |
| **Kiến trúc Mobile** | MVVM + Repository Pattern + ViewBinding | Lifecycle 2.8.7 | Tách biệt giao diện, trạng thái (`LiveData`/`ViewModel`) và tầng truy xuất dữ liệu |
| **Dependency Injection** | Dagger Hilt | 2.59.2 | Tiêm phụ thuộc tự động cho Repository, Firebase và các tiện ích |
| **Điều hướng Mobile** | Jetpack Navigation Component | 2.8.5 | Kiến trúc Single Activity (`MainActivity`) quản lý 22 Fragment trong `nav_graph.xml` |
| **UI Mobile** | Material Components, ConstraintLayout, ViewPager2, CircleImageView | Material 1.14.0 | Xây dựng giao diện Material Design 3, slider ảnh, BottomSheet, Dialog chuẩn hóa |
| **Bản đồ & Vị trí** | Google Play Services Maps & Location | Maps 19.0.0 / Loc 21.3.0 | Định vị GPS, tính khoảng cách Haversine, hiển thị bản đồ tìm kiếm phòng |
| **Ảnh & Media Cloud** | Glide + Cloudinary Android SDK | Glide 4.16.0 / Cloudinary 3.0.2 | Tải ảnh mượt mà, upload ảnh không cần secret (Unsigned Preset) lên CDN |
| **QR Code & Xuất PDF** | ZXing Core + Android `PdfDocument` | ZXing 3.5.3 | Sinh mã QR định danh chủ trọ, QR đối chiếu hợp đồng & xuất hợp đồng PDF chuẩn A4 |
| **Web Admin Portal** | React + Vite + Tailwind CSS + Lucide React | React 19.3.1 / Vite 8.3.6 | Xây dựng Cổng Quản trị Web tốc độ cao, giao diện trực quan |
| **Cơ sở dữ liệu & Auth** | Firebase BOM (Android) & Firebase Web SDK | BOM 33.7.0 / Web 13.4.0 | Cloud Firestore (NoSQL Realtime), Firebase Authentication (Email + Google Sign-In) |
| **Kiểm thử & Quản lý mã nguồn** | JUnit 4, Espresso, Git & GitHub | JUnit 4.13.2 | Kiểm thử đơn vị 26 test suite tự động, quản lý phiên bản mã nguồn nhóm |

---

# CHƯƠNG II: PHÂN TÍCH HỆ THỐNG

## 2.1. Biểu đồ Use case tổng quát

**Bảng 2.1.** *Danh sách các tác nhân (Actors) sử dụng hệ thống RentHub*

| STT | Tác nhân (Actor) | Mô tả vai trò và quyền hạn |
| :-: | :--- | :--- |
| 1 | **Khách vãng lai (Guest)** | Người dùng chưa đăng nhập tài khoản; có thể xem màn hình giới thiệu (Onboarding), đăng ký tài khoản mới theo vai trò hoặc thực hiện đăng nhập/khôi phục mật khẩu. |
| 2 | **Khách thuê / Sinh viên (`TENANT`)** | Người dùng đã đăng nhập với vai trò khách thuê trên Mobile App; có quyền chọn trường Đại học mốc, tìm kiếm/lọc phòng, xem bản đồ, xem chi tiết phòng, lưu yêu thích, đặt lịch hẹn xem phòng, đánh giá phòng, báo cáo tin vi phạm, xác nhận hợp đồng điện tử 2 chiều, xuất PDF hợp đồng và xác nhận thanh toán hóa đơn hàng tháng. |
| 3 | **Chủ nhà trọ (`LANDLORD`)** | Người dùng đã đăng nhập với vai trò chủ trọ trên Mobile App; có quyền xem Dashboard thống kê, đăng/sửa/nhân bản/ẩn/xóa phòng, quản lý phòng theo cơ sở, duyệt/hủy/hoàn thành lịch hẹn xem phòng, lập hợp đồng thuê 2 chiều, quản lý hóa đơn điện nước hàng tháng, khảo sát thị trường đối thủ, nộp hồ sơ KYC & Bảo lãnh RentHub và khắc phục tin bị báo cáo. |
| 4 | **Quản trị viên (`ADMIN`)** | Người quản trị toàn hệ thống trên **Web Admin Portal** (và giám sát nhanh trên Mobile App); có quyền kiểm duyệt bài đăng phòng (Duyệt/Từ chối/Tạm ẩn/Mở lại), ký duyệt Bảo lãnh An tâm Cư trú & KYC cho chủ trọ, xử lý báo cáo vi phạm từ sinh viên, quản trị danh sách người dùng (Khóa/Mở khóa tài khoản) và xem/xuất báo cáo thống kê thị trường. |

```mermaid
flowchart LR
    Guest([Khách vãng lai])
    Tenant([Khách thuê / Sinh viên])
    Landlord([Chủ nhà trọ])
    Admin([Quản trị viên])

    subgraph RentHub["Hệ thống RentHub (Android Mobile App & Web Admin Portal)"]
        direction LR
        subgraph Col1["Xác thực & Khách thuê"]
            direction TB
            UC_Auth(("Đăng ký / Đăng nhập / Quên MK"))
            UC_Profile(("Hồ sơ, Cài đặt & Thông báo Realtime"))
            UC_Search(("Chọn trường ĐH, Tìm kiếm & Lọc GPS"))
            UC_Detail(("Chi tiết, Yêu thích, Đánh giá & Báo cáo"))
            UC_Book(("Đặt & Quản lý lịch hẹn xem phòng"))
            UC_TLease(("Ký hợp đồng 2 chiều & Thanh toán hóa đơn"))
        end
        subgraph Col2["Chủ nhà trọ & Quản trị viên"]
            direction TB
            UC_Dash(("Dashboard & Quản lý phòng theo cơ sở"))
            UC_Post(("Đăng, Sửa, Nhân bản & Khảo sát giá"))
            UC_LLease(("Duyệt lịch hẹn, Lập HĐ PDF & Hóa đơn"))
            UC_KYC(("Nộp KYC, Bảo lãnh & Mã QR định danh"))
            UC_AdminMod(("Kiểm duyệt tin, Ký Bảo lãnh & Báo cáo"))
            UC_AdminUser(("Quản trị User, Khóa/Mở & Thống kê CSV"))
        end
    end

    Guest --> UC_Auth
    Tenant --> UC_Auth
    Tenant --> UC_Profile
    Tenant --> UC_Search
    Tenant --> UC_Detail
    Tenant --> UC_Book
    Tenant --> UC_TLease

    Landlord --> UC_Auth
    Landlord --> UC_Profile
    Landlord --> UC_Dash
    Landlord --> UC_Post
    Landlord --> UC_LLease
    Landlord --> UC_KYC

    Admin --> UC_Auth
    Admin --> UC_AdminMod
    Admin --> UC_AdminUser
```

*Hình 2.1. Biểu đồ Use case tổng quát hệ thống RentHub*

---

## 2.2. Biểu đồ Use case phân rã và Đặc tả Use case

### Biểu đồ Use case phân rã nhóm Xác thực (UC-01, UC-02)

```mermaid
flowchart LR
    Actor([Khách vãng lai / Tenant / Landlord / Admin])
    subgraph Auth["Phân hệ Xác thực"]
        UC1(("Đăng ký tài khoản"))
        UC1a(("Chọn vai trò Tenant/Landlord"))
        UC2(("Đăng nhập hệ thống"))
        UC2a(("Đăng nhập Email & Mật khẩu"))
        UC2b(("Đăng nhập Google Sign-In"))
        UC3(("Quên mật khẩu & Xác thực OTP"))
        UC1a -. "<<include>>" .-> UC1
        UC2a -. "<<extend>>" .-> UC2
        UC2b -. "<<extend>>" .-> UC2
        UC3 -. "<<extend>>" .-> UC2
    end
    Actor --> UC1
    Actor --> UC2
```

*Hình 2.2. Biểu đồ Use case phân rã chức năng Đăng ký & Đăng nhập*

#### 2.2.1 – 2.2.2. Đặc tả Use case Đăng ký tài khoản (UC-01)

**Bảng 2.2.** *Đặc tả Use case Đăng ký tài khoản*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Đăng ký tài khoản hệ thống (`UC-01`) |
| **Tên Actor** | Khách vãng lai (đăng ký làm `TENANT` hoặc `LANDLORD`) |
| **Mô tả** | Cho phép người dùng tạo tài khoản mới trên hệ thống RentHub bằng Họ tên, Email, Số điện thoại, Mật khẩu và lựa chọn vai trò sử dụng (Khách thuê hoặc Chủ nhà trọ). |
| **Tiền điều kiện** | Thiết bị có kết nối Internet; người dùng đang ở màn hình Đăng ký (`RegisterFragment`). |
| **Hậu điều kiện** | Tài khoản được khởi tạo thành công trên Firebase Authentication và lưu hồ sơ tại collection `users/{uid}` trên Cloud Firestore với trạng thái `ACTIVE`. |
| **Luồng sự kiện chính** | 1. Người dùng nhấn nút “Đăng ký” tại màn hình Đăng nhập.<br>2. Hệ thống hiển thị biểu mẫu đăng ký tài khoản.<br>3. Người dùng chọn vai trò (`TENANT` hoặc `LANDLORD`), nhập Họ tên, Email, Số điện thoại, Mật khẩu và Xác nhận mật khẩu.<br>4. Người dùng nhấn nút “Đăng ký ngay”.<br>5. Hệ thống kiểm tra hợp lệ dữ liệu đầu vào (định dạng email, độ dài mật khẩu ≥ 6 ký tự, mật khẩu khớp nhau, SĐT hợp lệ).<br>6. Hệ thống gọi Firebase Authentication để tạo tài khoản và ghi tài liệu hồ sơ `User` lên Firestore `users/{uid}`.<br>7. Hệ thống lưu phiên làm việc và điều hướng về màn hình tương ứng vai trò (`HomeFragment` hoặc `LandlordDashboardFragment`). |
| **Luồng sự kiện phụ** | - *Luồng phụ 1 (Dữ liệu không hợp lệ):* Để trống trường bắt buộc, email sai định dạng, mật khẩu < 6 ký tự hoặc không khớp → Hệ thống hiển thị thông báo lỗi ngay tại trường nhập tương ứng.<br>- *Luồng phụ 2 (Email đã tồn tại):* Firebase trả về lỗi trùng email → Hệ thống thông báo “Email đã được đăng ký” và yêu cầu nhập email khác. |
| **Điều kiện đầu ra** | 1. **Thành công:** Tài khoản được lưu trên Firebase Auth & Firestore, chuyển hướng vào giao diện chính theo vai trò.<br>2. **Thất bại:** Hiển thị thông báo lỗi cụ thể, giữ nguyên màn hình đăng ký để người dùng chỉnh sửa. |

#### 2.2.3 – 2.2.4. Đặc tả Use case Đăng nhập hệ thống & Phân quyền (UC-02)

**Bảng 2.3.** *Đặc tả Use case Đăng nhập hệ thống & Phân quyền*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Đăng nhập hệ thống & Phân quyền (`UC-02`) |
| **Tên Actor** | `TENANT`, `LANDLORD`, `ADMIN` |
| **Mô tả** | Cho phép người dùng đăng nhập vào ứng dụng bằng Email/Mật khẩu hoặc tài khoản Google, đồng thời kiểm tra trạng thái tài khoản (`ACTIVE`/`BANNED`) và tự động điều hướng đúng phân hệ theo vai trò. |
| **Tiền điều kiện** | Người dùng đã có tài khoản hợp lệ; màn hình `LoginFragment` đang hiển thị. |
| **Hậu điều kiện** | Phiên đăng nhập được lưu vào `SharedPreferences` (`renthub_prefs`), kích hoạt `NotificationHelper.startRealtimeListener()` và điều hướng đúng màn hình phân quyền. |
| **Luồng sự kiện chính** | 1. Người dùng nhập Email và Mật khẩu (Cách 1) hoặc nhấn “Đăng nhập với Google” (Cách 2).<br>2. Nhấn nút “Đăng nhập”.<br>3. Hệ thống kiểm tra tính hợp lệ cơ bản của thông tin nhập và gửi yêu cầu xác thực tới Firebase Authentication.<br>4. Sau khi xác thực thành công, hệ thống truy vấn tài liệu người dùng tại `users/{uid}` trên Cloud Firestore.<br>5. Hệ thống kiểm tra trường `status`: nếu là `ACTIVE`, tiến hành đọc trường `role`.<br>6. Hệ thống điều hướng tương ứng:<br>&nbsp;&nbsp;• `TENANT` → `HomeFragment`.<br>&nbsp;&nbsp;• `LANDLORD` → `LandlordDashboardFragment`.<br>&nbsp;&nbsp;• `ADMIN` → `AdminDashboardFragment` (hoặc truy cập trực tiếp Web Admin Portal). |
| **Luồng sự kiện phụ** | - *Luồng phụ 1 (Sai thông tin):* Sai email hoặc mật khẩu → Hiển thị thông báo lỗi xác thực.<br>- *Luồng phụ 2 (Tài khoản bị khóa):* Nếu `status == "BANNED"` → Hệ thống lập tức đăng xuất, chặn truy cập và hiển thị cảnh báo tài khoản đã bị quản trị viên khóa.<br>- *Mở rộng:* Người dùng chọn “Quên mật khẩu” để thực hiện chuỗi `ForgotPassword` → `OtpVerification` → `ResetPassword`. |
| **Điều kiện đầu ra** | 1. **Thành công:** Điều hướng vào đúng phân hệ và đồng bộ thông báo Realtime.<br>2. **Thất bại:** Hiển thị thông báo lỗi rõ ràng trên màn hình đăng nhập. |

---

### Biểu đồ Use case phân rã Phân hệ Khách thuê (UC-03 đến UC-08)

```mermaid
flowchart LR
    Tenant([Khách thuê / Sinh viên])
    subgraph TenantMod["Phân hệ Khách thuê (Mobile App)"]
        UC3(("Chọn trường ĐH & Tìm kiếm"))
        UC4(("Lọc nâng cao & Bản đồ GPS"))
        UC5(("Quản lý phòng yêu thích"))
        UC6(("Đặt lịch hẹn xem phòng"))
        UC7(("Quản lý & Hủy lịch hẹn"))
        UC8(("Đánh giá phòng & Báo cáo vi phạm"))
        UC10t(("Xác nhận hợp đồng & Hóa đơn"))
        UC4 -. "<<extend>>" .-> UC3
        UC6 -. "<<include>>" .-> UC3
    end
    Tenant --> UC3
    Tenant --> UC5
    Tenant --> UC6
    Tenant --> UC7
    Tenant --> UC8
    Tenant --> UC10t
```

*Hình 2.3. Biểu đồ Use case phân rã phân hệ Khách thuê (Tenant)*

#### 2.2.5 – 2.2.6. Đặc tả Use case Chọn trường Đại học mốc & Tìm kiếm phòng trọ (UC-03)

**Bảng 2.4.** *Đặc tả Use case Chọn trường Đại học mốc & Tìm kiếm phòng trọ*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Chọn trường Đại học mốc & Tìm kiếm phòng trọ (`UC-03`) |
| **Tên Actor** | `TENANT` |
| **Mô tả** | Cho phép sinh viên chọn trường Đại học đang theo học làm tâm tọa độ GPS để tính khoảng cách thực tế tới các phòng trọ và tìm kiếm phòng theo từ khóa (hỗ trợ tiếng Việt không dấu). |
| **Tiền điều kiện** | Người dùng đã đăng nhập với vai trò Khách thuê, đang ở `HomeFragment` hoặc `SearchFragment`. |
| **Hậu điều kiện** | Danh sách phòng trọ hiển thị đúng các phòng công khai (`APPROVED`, `AVAILABLE`, `listingActive = true`) kèm khoảng cách tính theo mốc trường đã chọn. |
| **Luồng sự kiện chính** | 1. Sinh viên nhấn vào thanh vị trí trường học trên `HomeFragment` → Mở `LocationSelectBottomSheetFragment`.<br>2. Sinh viên chọn trường Đại học (VD: HUBT, HUST, NEU, FTU, VNU...).<br>3. Hệ thống lưu tọa độ `(latitude, longitude)` của trường mốc và tính lại khoảng cách (`distanceMeters`) bằng công thức Haversine.<br>4. Sinh viên chuyển sang `SearchFragment`, nhập từ khóa (tên đường, quận, mã phòng, tiêu đề).<br>5. Hệ thống chuẩn hóa chuỗi qua `VietnameseTextUtils`, truy vấn và hiển thị danh sách phòng khớp tiêu chí. |
| **Luồng sự kiện phụ** | - *Không có kết quả:* Hệ thống hiển thị giao diện trạng thái trống (Empty State) và gợi ý xóa bộ lọc hoặc đổi từ khóa. |
| **Điều kiện đầu ra** | 1. **Thành công:** Hiển thị danh sách phòng kèm giá, diện tích, ảnh, khoảng cách từ trường đã chọn.<br>2. **Không tìm thấy:** Hiển thị thông báo không có phòng phù hợp. |

#### 2.2.7 – 2.2.8. Đặc tả Use case Lọc phòng trọ nâng cao & Xem trên bản đồ GPS (UC-04)

**Bảng 2.5.** *Đặc tả Use case Lọc phòng trọ nâng cao & Xem trên bản đồ GPS*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Lọc phòng trọ nâng cao & Xem trên bản đồ GPS (`UC-04`) |
| **Tên Actor** | `TENANT` |
| **Mô tả** | Cho phép sinh viên kết hợp nhiều tiêu chí lọc (khoảng giá, diện tích, phân loại phòng, tiện nghi) và trực quan hóa vị trí các phòng trọ xung quanh trường học trên màn hình bản đồ tương tác. |
| **Tiền điều kiện** | Người dùng đang ở `SearchFragment` hoặc `MapSearchFragment`. |
| **Hậu điều kiện** | Danh sách phòng hoặc các điểm ghim giá trên bản đồ được cập nhật đúng theo bộ lọc `FilterCriteria`. |
| **Luồng sự kiện chính** | 1. Người dùng nhấn nút “Bộ lọc” mở `FilterBottomSheetDialogFragment`.<br>2. Chọn khoảng giá mong muốn, phân loại (`PHONG_TRO`, `CHUNG_CU_MINI`, `CAN_HO`, `O_GHEP`), diện tích và danh sách tiện nghi (Điều hòa, Nóng lạnh, Máy giặt, Ban công, Giờ giấc tự do...).<br>3. Nhấn “Áp dụng bộ lọc” → Hệ thống lọc danh sách phòng theo `FilterCriteria`.<br>4. Người dùng có thể chuyển sang tab Bản đồ (`MapSearchFragment`) để xem các ghim phòng, tìm kiếm địa điểm gợi ý và nhấn vào từng ghim để xem thẻ xem trước (`item_map_room_preview`) rồi mở Chi tiết phòng. |
| **Luồng sự kiện phụ** | - *Đặt lại bộ lọc:* Người dùng nhấn “Đặt lại” để xóa toàn bộ điều kiện lọc và hiển thị lại toàn bộ danh sách phòng khả dụng. |
| **Điều kiện đầu ra** | 1. **Thành công:** Danh sách phòng và bản đồ phản ánh chính xác bộ lọc.<br>2. **Không có phòng thỏa mãn:** Thông báo 0 kết quả và gợi ý nới rộng tiêu chí. |

#### 2.2.9 – 2.2.10. Đặc tả Use case Quản lý danh sách phòng yêu thích (UC-05)

**Bảng 2.6.** *Đặc tả Use case Quản lý danh sách phòng yêu thích*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Quản lý danh sách phòng yêu thích (`UC-05`) |
| **Tên Actor** | `TENANT` |
| **Mô tả** | Cho phép khách thuê lưu các phòng trọ quan tâm vào danh sách yêu thích, xem lại danh sách đã lưu và xóa bỏ khi không còn nhu cầu. |
| **Tiền điều kiện** | Người dùng đã đăng nhập với vai trò `TENANT`. |
| **Hậu điều kiện** | Trạng thái yêu thích được đồng bộ trên Firestore subcollection `users/{uid}/favorites/{roomId}` và cập nhật bộ đếm trên màn hình Hồ sơ. |
| **Luồng sự kiện chính** | 1. Trên thẻ phòng ở Trang chủ, Tìm kiếm hoặc màn hình Chi tiết phòng (`RoomDetailFragment`), khách thuê nhấn biểu tượng trái tim.<br>2. Nếu phòng chưa lưu → Hệ thống ghi bản ghi vào `users/{uid}/favorites/{roomId}`, đổi màu biểu tượng và thông báo đã lưu.<br>3. Nếu phòng đã lưu → Hệ thống xóa khỏi subcollection `favorites` và cập nhật lại giao diện.<br>4. Khách thuê mở tab Yêu thích (`FavoritesFragment`) để xem, so sánh hoặc nhấn vào phòng để xem chi tiết / đặt lịch. |
| **Luồng sự kiện phụ** | - *Danh sách trống:* Hiển thị màn hình trống kèm nút điều hướng quay lại khám phá phòng. |
| **Điều kiện đầu ra** | 1. **Thành công:** Danh sách yêu thích đồng bộ nhất quán giữa mọi màn hình và Cloud Firestore.<br>2. **Thất bại (lỗi mạng):** Hiển thị thông báo lỗi và hoàn tác trạng thái nút yêu thích. |

#### 2.2.11 – 2.2.12. Đặc tả Use case Đặt lịch hẹn xem phòng (UC-06)

**Bảng 2.7.** *Đặc tả Use case Đặt lịch hẹn xem phòng*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Đặt lịch hẹn xem phòng (`UC-06`) |
| **Tên Actor** | `TENANT` |
| **Mô tả** | Cho phép sinh viên chọn ngày, khung giờ mong muốn và gửi yêu cầu hẹn xem phòng trực tiếp cho chủ nhà trọ. |
| **Tiền điều kiện** | Người dùng đăng nhập vai trò `TENANT`; phòng đang có trạng thái `AVAILABLE` và đã được duyệt hiển thị; không phải chủ sở hữu phòng đó. |
| **Hậu điều kiện** | Tạo tài liệu mới trên collection `appointments` với mã đặt lịch (`#LH-xxxx`), trạng thái `pending` và gửi thông báo Realtime tới chủ trọ. |
| **Luồng sự kiện chính** | 1. Từ `RoomDetailFragment`, khách thuê nhấn nút “Đặt lịch xem phòng” để mở `BookAppointmentFragment`.<br>2. Khách thuê chọn ngày xem phòng, khung giờ cụ thể (phải ở tương lai), nhập số người ở dự kiến và ghi chú cho chủ trọ.<br>3. Nhấn “Xác nhận đặt lịch”.<br>4. Hệ thống kiểm tra hợp lệ: phòng chưa bị cho thuê (`!RENTED`), thời gian hẹn hợp lệ, người đặt không phải chủ phòng.<br>5. Hệ thống sinh mã đặt lịch `#LH-xxxx`, ghi bản ghi vào Firestore `appointments` với trạng thái `pending` (có hạn tự động hủy sau 2 giờ nếu chủ nhà chưa duyệt).<br>6. Hệ thống gửi thông báo Realtime đến chủ trọ qua collection `notifications` và chuyển khách thuê đến màn hình `AppointmentsFragment`. |
| **Luồng sự kiện phụ** | - *Chọn thời gian quá khứ hoặc thiếu thông tin:* Báo lỗi và yêu cầu chọn lại.<br>- *Phòng vừa chuyển sang đã cho thuê:* Hệ thống chặn đặt lịch và thông báo phòng không còn trống. |
| **Điều kiện đầu ra** | 1. **Thành công:** Lịch hẹn hiển thị trong mục “Chờ xác nhận” của cả Khách thuê và Chủ trọ.<br>2. **Thất bại:** Không tạo lịch hẹn, hiển thị thông báo nguyên nhân rõ ràng. |

#### 2.2.13 – 2.2.14. Đặc tả Use case Xác nhận, Hoàn thành & Hủy lịch hẹn 2 chiều (UC-07)

**Bảng 2.8.** *Đặc tả Use case Xác nhận, Hoàn thành & Hủy lịch hẹn 2 chiều*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Xác nhận, Hoàn thành & Hủy lịch hẹn 2 chiều (`UC-07`) |
| **Tên Actor** | `LANDLORD`, `TENANT` |
| **Mô tả** | Quản lý toàn bộ vòng đời lịch hẹn xem phòng giữa chủ trọ và khách thuê, bao gồm duyệt lịch, xác nhận hoàn thành xem phòng, quy trình yêu cầu hủy có xác nhận 2 bên và cơ chế tự động hủy sau 2 giờ. |
| **Tiền điều kiện** | Tồn tại lịch hẹn hợp lệ trong collection `appointments`. |
| **Hậu điều kiện** | Trạng thái lịch hẹn được cập nhật đồng bộ trên Firestore và bắn thông báo Realtime cho bên còn lại. |
| **Luồng sự kiện chính** | 1. **Duyệt lịch (Landlord):** Chủ trọ xem lịch hẹn trạng thái `pending` trên `LandlordAppointmentsFragment` (hoặc Dashboard) → Nhấn “Duyệt lịch” (`LandlordConfirmAppointmentBottomSheet`) → Trạng thái chuyển sang `confirmed`.<br>2. **Hoàn thành (Landlord):** Sau khi khách đến xem phòng, chủ trọ nhấn “Hoàn thành” → Trạng thái chuyển sang `completed` (mở quyền cho khách thuê đánh giá phòng và cho chủ trọ chuyển nhanh sang lập hợp đồng thuê).<br>3. **Hủy lịch (Tenant / Landlord):**<br>&nbsp;&nbsp;• Nếu lịch đang `pending`: Hủy trực tiếp sang `cancelled` kèm lý do (≥ 5 ký tự).<br>&nbsp;&nbsp;• Nếu lịch đã `confirmed`: Chỉ được yêu cầu hủy trước giờ hẹn tối thiểu **2 giờ** (`CANCEL_DEADLINE_HOURS = 2`). Lịch chuyển sang `cancel_requested` chờ bên còn lại bấm “Đồng ý hủy” → `cancelled`. |
| **Luồng sự kiện phụ** | - *Quá hạn chờ duyệt:* Nếu lịch ở trạng thái `pending` quá **2 giờ** (hoặc đã qua giờ hẹn) mà chủ trọ chưa phản hồi, hệ thống tự động chuyển sang `cancelled` với `cancelRequestedBy = "SYSTEM"`.<br>- *Hủy quá sát giờ hẹn (< 2 giờ):* Hệ thống chặn thao tác hủy và gợi ý gọi điện trực tiếp. |
| **Điều kiện đầu ra** | 1. **Thành công:** Trạng thái cập nhật tức thời trên cả 2 thiết bị.<br>2. **Thất bại:** Hiển thị thông báo vi phạm quy tắc thời gian/trạng thái. |

#### 2.2.15 – 2.2.16. Đặc tả Use case Đánh giá phòng trọ & Báo cáo tin đăng vi phạm (UC-08)

**Bảng 2.9.** *Đặc tả Use case Đánh giá phòng trọ & Báo cáo tin đăng vi phạm*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Đánh giá phòng trọ & Báo cáo tin đăng vi phạm (`UC-08`) |
| **Tên Actor** | `TENANT` |
| **Mô tả** | Cho phép khách thuê gửi đánh giá sao/nhận xét cho phòng trọ và gửi báo cáo phản ánh các tin đăng có dấu hiệu sai sự thật, báo sai giá hoặc lừa đảo tới Quản trị viên. |
| **Tiền điều kiện** | Khách thuê đã đăng nhập và đang xem màn hình `RoomDetailFragment`. |
| **Hậu điều kiện** | Đánh giá được lưu tại `rooms/{roomId}/reviews` và tự động tính lại `rating`, `reviewCount` của phòng; Báo cáo vi phạm được lưu tại collection `reports` trạng thái `PENDING` để hiển thị ngay trên Web Admin Portal. |
| **Luồng sự kiện chính** | **Nhánh A – Đánh giá phòng:**<br>1. Khách thuê nhấn “Viết đánh giá” (hoặc đi từ lịch hẹn đã hoàn thành).<br>2. Chọn số sao (1–5★) và nhập nội dung nhận xét.<br>3. Hệ thống lưu vào `rooms/{roomId}/reviews` và cập nhật điểm trung bình `rating` của phòng.<br>**Nhánh B – Báo cáo vi phạm:**<br>1. Khách thuê nhấn nút “Báo cáo tin đăng” trên `RoomDetailFragment`.<br>2. Chọn danh mục vi phạm (Sai lệch ảnh/thông tin, Báo sai giá điện nước, Phòng đã thuê chưa gỡ, Dấu hiệu lừa đảo, Lý do khác) và nhập mô tả chi tiết (≥ 10 ký tự).<br>3. Hệ thống lưu phiếu vào Firestore collection `reports` (`status = "PENDING"`), đồng thời thông báo Realtime hiển thị ngay trên Web Admin Portal. |
| **Luồng sự kiện phụ** | - *Lý do báo cáo quá ngắn (< 10 ký tự):* Hệ thống yêu cầu bổ sung mô tả rõ ràng trước khi gửi. |
| **Điều kiện đầu ra** | 1. **Thành công:** Đánh giá hiển thị ngay dưới bài đăng; Báo cáo vi phạm xuất hiện trong hàng đợi xử lý của Admin.<br>2. **Thất bại:** Báo lỗi kết nối hoặc dữ liệu không hợp lệ. |

---

### Biểu đồ Use case phân rã Phân hệ Chủ nhà trọ (UC-09 đến UC-12)

```mermaid
flowchart LR
    Landlord([Chủ nhà trọ])
    subgraph LandlordMod["Phân hệ Chủ nhà trọ (Mobile App)"]
        UC9(("Quản lý & Đăng tin phòng trọ"))
        UC9a(("Đăng mới / Sửa phòng"))
        UC9b(("Nhân bản phòng"))
        UC9c(("Ẩn/Hiện & Xóa phòng"))
        UC10(("Lập Hợp đồng 2 chiều & Xuất PDF"))
        UC11(("Quản lý Hóa đơn điện nước"))
        UC12(("Khảo sát thị trường & Định giá"))
        UC_KYC2(("Nộp KYC, Bảo lãnh & Xem QR"))
        UC9a -. "<<extend>>" .-> UC9
        UC9b -. "<<extend>>" .-> UC9
        UC9c -. "<<extend>>" .-> UC9
    end
    Landlord --> UC9
    Landlord --> UC10
    Landlord --> UC11
    Landlord --> UC12
    Landlord --> UC_KYC2
```

*Hình 2.4. Biểu đồ Use case phân rã phân hệ Chủ nhà trọ (Landlord)*

#### 2.2.17 – 2.2.18. Đặc tả Use case Đăng tin, Chỉnh sửa, Nhân bản & Ẩn/Xóa phòng trọ (UC-09)

**Bảng 2.10.** *Đặc tả Use case Quản lý & Đăng tin phòng trọ*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Đăng tin, Chỉnh sửa, Nhân bản & Ẩn/Xóa phòng trọ (`UC-09`) |
| **Tên Actor** | `LANDLORD` |
| **Mô tả** | Cho phép chủ trọ tạo bài đăng phòng mới (tải ảnh lên Cloudinary), chỉnh sửa thông tin phòng, nhân bản nhanh phòng tương tự trong cùng tòa nhà, bật/tắt hiển thị tin tìm khách hoặc xóa phòng. |
| **Tiền điều kiện** | Đăng nhập vai trò `LANDLORD`; thiết bị có kết nối Internet. |
| **Hậu điều kiện** | Dữ liệu phòng được cập nhật trên collection `rooms`; phòng mới tạo hoặc phòng chỉnh sửa sau vi phạm có `moderationStatus = "PENDING_REVIEW"` chờ Admin phê duyệt. |
| **Luồng sự kiện chính** | 1. Chủ trọ vào tab Phòng của tôi (`LandlordRoomsFragment`) và nhấn “+ Đăng phòng mới” (hoặc chọn Sửa / Nhân bản từ danh sách gom nhóm theo tòa nhà).<br>2. Nhập tên cơ sở (`buildingName`), mã phòng (`roomCode`), tiêu đề, loại phòng, giá thuê, tiền cọc, diện tích, tầng, sức chứa, giá điện/nước/dịch vụ, địa chỉ, tọa độ GPS và chọn danh sách tiện nghi.<br>3. Chọn một hoặc nhiều hình ảnh từ thiết bị → `CloudinaryHelper` tải ảnh lên Cloudinary trả về URL HTTPS công khai.<br>4. Nhấn “Đăng tin” / “Lưu thay đổi” → Hệ thống kiểm tra ràng buộc (giá > 0, diện tích > 0, không trùng mã phòng trong cùng cơ sở).<br>5. Lưu tài liệu lên Firestore `rooms`. Nếu sửa tin đang bị báo cáo vi phạm, hệ thống đồng thời cập nhật phiếu báo cáo sang `LANDLORD_FIXED` để Admin duyệt lại. |
| **Luồng sự kiện phụ** | - *Upload ảnh thất bại:* Thông báo lỗi tải ảnh Cloudinary và cho phép thử lại.<br>- *Nhân bản phòng (`LandlordDuplicateRoomBottomSheet`):* Tự động sao chép toàn bộ tiện ích, giá, địa chỉ và ảnh sang mã phòng mới (VD: P.201 → P.202).<br>- *Xóa phòng đang có hợp đồng thuê:* Hệ thống chặn xóa phòng đang ở trạng thái `RENTED` để bảo vệ dữ liệu hợp đồng. |
| **Điều kiện đầu ra** | 1. **Thành công:** Phòng hiển thị ngay trong danh sách quản lý của Chủ trọ và đẩy lên Web Admin Portal để kiểm duyệt.<br>2. **Thất bại:** Hiển thị lỗi kiểm tra dữ liệu hoặc ràng buộc nghiệp vụ. |

#### 2.2.19 – 2.2.20. Đặc tả Use case Quản lý Hợp đồng thuê điện tử 2 chiều & Xuất PDF (UC-10)

**Bảng 2.11.** *Đặc tả Use case Quản lý Hợp đồng thuê điện tử 2 chiều & Xuất PDF*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Quản lý Hợp đồng thuê điện tử 2 chiều & Xuất PDF (`UC-10`) |
| **Tên Actor** | `LANDLORD`, `TENANT` |
| **Mô tả** | Hỗ trợ chủ trọ tạo hợp đồng thuê phòng gửi cho khách thuê xác nhận ký điện tử, theo dõi gia hạn/trả phòng 2 chiều và xuất bản sao hợp đồng PDF chuẩn A4 kèm mã QR đối chiếu. |
| **Tiền điều kiện** | Phòng ở trạng thái trống (`AVAILABLE`); khách thuê có tài khoản trên hệ thống. |
| **Hậu điều kiện** | Bản ghi `RentalRecord` được lưu trên collection `rental_records`; trạng thái phòng đồng bộ sang `RENTED` khi hợp đồng có hiệu lực và trở lại `AVAILABLE` khi thanh lý. |
| **Luồng sự kiện chính** | 1. Chủ trọ chọn phòng trống → Mở `LandlordConfirmRentalBottomSheet`, nhập/chọn thông tin khách thuê (tên, SĐT, ngày hết hạn hợp đồng, tiền đặt cọc, ghi chú) → Tạo hợp đồng ở trạng thái `PENDING_CONFIRM`.<br>2. Hệ thống gửi thông báo Realtime cho Khách thuê.<br>3. Khách thuê vào Hồ sơ → mục Hợp đồng → Kiểm tra điều khoản và nhấn “Xác nhận ký hợp đồng” → Trạng thái chuyển sang `ACTIVE`, phòng chuyển sang `RENTED`.<br>4. Trong quá trình thuê, khách thuê có thể gửi yêu cầu **Gia hạn** (`RENEWAL_REQUESTED`) hoặc **Báo trả phòng** (`CHECKOUT_REQUESTED`) để chủ trọ phê duyệt.<br>5. Cả hai bên có thể nhấn “Xuất PDF” → `ContractPdfExporter` tạo file PDF chuẩn A4 có nhúng **Mã QR đối chiếu** lưu vào thư mục `Downloads/RentHub/`. |
| **Luồng sự kiện phụ** | - *Khách từ chối ký hợp đồng:* Hợp đồng chuyển sang `REJECTED`, phòng giữ nguyên trạng thái `AVAILABLE`. |
| **Điều kiện đầu ra** | 1. **Thành công:** Hợp đồng đồng bộ 2 chiều giữa Chủ trọ & Khách thuê, xuất file PDF thành công.<br>2. **Thất bại:** Thông báo lỗi nếu thiếu thông tin hoặc lỗi quyền ghi tệp. |

#### 2.2.21 – 2.2.22. Đặc tả Use case Quản lý Hóa đơn điện nước hàng tháng (UC-11)

**Bảng 2.12.** *Đặc tả Use case Quản lý Hóa đơn điện nước hàng tháng*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Quản lý Hóa đơn điện nước hàng tháng (`UC-11`) |
| **Tên Actor** | `LANDLORD`, `TENANT` |
| **Mô tả** | Cho phép chủ trọ tạo hóa đơn tiền phòng – điện – nước – dịch vụ hàng tháng cho từng phòng đang thuê, hệ thống tự tính tổng tiền, tự động nhắc hạn trước 24h và xác nhận thanh toán 2 chiều. |
| **Tiền điều kiện** | Phòng đang có hợp đồng hiệu lực (`ACTIVE`). |
| **Hậu điều kiện** | Hóa đơn được lưu tại collection `monthly_bills` với mã xác định `BILL_{roomId}_{MM}_{yyyy}` (chống trùng lặp trong cùng kỳ). |
| **Luồng sự kiện chính** | 1. Chủ trọ mở `LandlordMonthlyBillsBottomSheet` từ thẻ phòng đang thuê.<br>2. Chọn kỳ hóa đơn (`MM/yyyy`), ngày đến hạn, nhập chỉ số điện cũ – mới, đơn giá điện, số khối/người nước, đơn giá nước, phí dịch vụ.<br>3. Hệ thống tự động tính tiền điện, tiền nước và tổng cộng (`recalculateTotals()`), lưu lên `monthly_bills` với trạng thái `UNPAID` và gửi thông báo tới khách thuê.<br>4. Trước hạn 24 giờ hoặc khi đến/quá hạn, `MonthlyBillRepository` tự động gửi nhắc nhở (chu kỳ cooldown 20 giờ).<br>5. Khách thuê chuyển khoản và nhấn “Báo đã thanh toán” → Trạng thái chuyển `PAID_PENDING_CONFIRM`.<br>6. Chủ trọ kiểm tra và nhấn “Xác nhận đã thu đủ” → Trạng thái chuyển `PAID`. |
| **Luồng sự kiện phụ** | - *Chỉ số điện mới < chỉ số điện cũ hoặc trùng kỳ hóa đơn:* Hệ thống cảnh báo và yêu cầu kiểm tra lại. |
| **Điều kiện đầu ra** | 1. **Thành công:** Hóa đơn được ghi nhận rõ ràng từng hạng mục và lịch sử thanh toán.<br>2. **Thất bại:** Không lưu hóa đơn sai dữ liệu, hiển thị cảnh báo. |

#### 2.2.23 – 2.2.24. Đặc tả Use case Khảo sát thị trường & So sánh giá đối thủ (UC-12)

**Bảng 2.13.** *Đặc tả Use case Khảo sát thị trường & So sánh giá đối thủ*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Khảo sát thị trường & So sánh giá đối thủ (`UC-12`) |
| **Tên Actor** | `LANDLORD` |
| **Mô tả** | Hỗ trợ chủ trọ phân tích mặt bằng giá phòng của đối thủ xung quanh từng trường Đại học, so sánh phòng của mình với thị trường và áp dụng mức giá đề xuất tối ưu. |
| **Tiền điều kiện** | Chủ trọ đã đăng nhập và mở màn hình `LandlordMarketBenchmarkingFragment`. |
| **Hậu điều kiện** | Hiển thị báo cáo giá trung bình/thấp nhất/cao nhất và cập nhật giá phòng nếu chủ trọ áp dụng giá mới. |
| **Luồng sự kiện chính** | 1. Chủ trọ mở mục “Khảo sát thị trường” từ Dashboard hoặc Hồ sơ chủ trọ.<br>2. Chọn cụm trường Đại học khảo sát (HUBT, HUST, NEU, FTU, DAV, BA, UTC, VNU, AOF...).<br>3. Hệ thống truy vấn dữ liệu thực tế từ `rooms`, tính toán thống kê `MarketInsights`, hiển thị danh sách phòng đối thủ và giá gợi ý.<br>4. Chủ trọ lọc theo loại phòng, sắp xếp (Giá tăng/giảm, Gần trường nhất, Hot nhất) hoặc nhấn “So sánh” / “Áp dụng giá gợi ý” để điều chỉnh giá phòng của mình. |
| **Luồng sự kiện phụ** | - *Khu vực chưa có dữ liệu đối thủ:* Hệ thống hiển thị thông báo khu vực chưa có đủ mẫu phân tích. |
| **Điều kiện đầu ra** | 1. **Thành công:** Hiển thị biểu đồ/thông số thị trường rõ ràng và cập nhật giá phòng mới lên Firestore nếu được xác nhận. |

---

### Biểu đồ Use case phân rã Phân hệ Quản trị viên (UC-13 đến UC-15)

```mermaid
flowchart LR
    Admin([Quản trị viên - Admin])
    subgraph AdminMod["Phân hệ Quản trị viên (Web Admin Portal & Mobile)"]
        UC13(("Kiểm duyệt bài đăng phòng"))
        UC13a(("Phê duyệt / Mở lại tin"))
        UC13b(("Từ chối kèm lý do"))
        UC13c(("Tạm ẩn bài đăng"))
        UC13k(("Ký duyệt Bảo lãnh & KYC"))
        UC14(("Xử lý báo cáo tin vi phạm"))
        UC15(("Quản trị & Khóa/Mở khóa User"))
        UC16(("Phân tích thị trường & Xuất CSV"))
        UC13a -. "<<extend>>" .-> UC13
        UC13b -. "<<extend>>" .-> UC13
        UC13c -. "<<extend>>" .-> UC13
    end
    Admin --> UC13
    Admin --> UC13k
    Admin --> UC14
    Admin --> UC15
    Admin --> UC16
```

*Hình 2.5. Biểu đồ Use case phân rã phân hệ Quản trị viên (Admin)*

#### 2.2.25 – 2.2.26. Đặc tả Use case Kiểm duyệt bài đăng phòng trọ & Ký duyệt Bảo lãnh KYC (UC-13)

**Bảng 2.14.** *Đặc tả Use case Kiểm duyệt bài đăng phòng trọ & Ký duyệt Bảo lãnh KYC*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Kiểm duyệt bài đăng phòng trọ & Ký duyệt Bảo lãnh KYC (`UC-13`) |
| **Tên Actor** | `ADMIN` |
| **Mô tả** | Cho phép quản trị viên trên Web Admin Portal kiểm duyệt tin đăng phòng (Phê duyệt, Từ chối kèm lý do, Tạm ẩn, Mở lại) và xác nhận ký kết chính sách Bảo lãnh An tâm Cư trú & KYC cho chủ trọ. |
| **Tiền điều kiện** | Web Admin Portal đã kết nối Realtime tới Cloud Firestore (`renthub-d1cd0`). |
| **Hậu điều kiện** | Trạng thái phòng (`moderationStatus`) hoặc hồ sơ chủ trọ (`isVerified`, `isGuaranteeSigned`, `guaranteeStatus`) được cập nhật tức thời lên Firestore và đẩy thông báo về Mobile App của Chủ trọ. |
| **Luồng sự kiện chính** | **Nhánh A – Kiểm duyệt phòng:**<br>1. Admin mở Tab “1. Duyệt Tin & Bảo Lãnh” → Sub-tab “Kiểm duyệt bài đăng phòng”.<br>2. Lọc theo trạng thái (`Chờ duyệt`, `Đã duyệt`, `Đã tạm ẩn`, `Bị từ chối`) và bấm “Chi tiết” để kiểm tra ảnh, giá, điện/nước, địa chỉ.<br>3. Nhấn **Phê Duyệt** (`APPROVED`, tự động đóng các báo cáo đã khắc phục), **Từ Chối** (nhập lý do cụ thể vào Modal → `REJECTED`), hoặc **Tạm Ẩn** (`HIDDEN`).<br>4. Hệ thống ghi Firestore và tự động tạo thông báo Realtime tới Chủ trọ.<br>**Nhánh B – Ký duyệt Bảo lãnh KYC:**<br>1. Chuyển sang Sub-tab “Ký duyệt Bảo lãnh An tâm Cư trú & KYC”.<br>2. Đối chiếu số CCCD (12 số), GPKD/MST và cơ sở quản lý của Chủ trọ.<br>3. Nhấn “Xác Nhận Ký Kết Bảo Lãnh & Cấp Tích Xanh” → Cập nhật đồng thời `users/{id}` và `landlords/{id}`, bật huy hiệu Chính chủ đã xác minh trên App Chủ trọ. |
| **Luồng sự kiện phụ** | - *Từ chối mà bỏ trống lý do:* Hệ thống yêu cầu nhập lý do cụ thể trước khi xác nhận.<br>- *Chủ trọ không tồn tại trên Firestore:* Hiển thị thông báo lỗi và không ghi đè. |
| **Điều kiện đầu ra** | 1. **Thành công:** Hiển thị Toast xác nhận; App Mobile của Chủ trọ và Khách thuê tự động đồng bộ tức thời.<br>2. **Thất bại:** Thông báo lỗi ghi Firestore. |

#### 2.2.27 – 2.2.28. Đặc tả Use case Xử lý Báo cáo tin vi phạm (UC-14)

**Bảng 2.15.** *Đặc tả Use case Xử lý Báo cáo tin vi phạm*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Xử lý Báo cáo tin vi phạm (`UC-14`) |
| **Tên Actor** | `ADMIN` |
| **Mô tả** | Cho phép Admin tiếp nhận phản ánh từ sinh viên theo thời gian thực, đối chiếu ảnh và thông tin phòng liên kết, sau đó đưa ra quyết định xử lý phù hợp. |
| **Tiền điều kiện** | Có phiếu báo cáo vi phạm trong collection `reports`. |
| **Hậu điều kiện** | Trạng thái báo cáo được cập nhật, bài đăng vi phạm bị tạm ẩn nếu cần, đồng thời gửi thông báo phản hồi đến cả Chủ trọ và Sinh viên báo cáo. |
| **Luồng sự kiện chính** | 1. Admin mở Tab “2. Báo Cáo Tin Vi Phạm” (khi có báo cáo mới từ Mobile App, Web tự động nổi Toast cảnh báo).<br>2. Lọc theo `Chờ xử lý` / `Lịch sử đã xử lý` / `Tất cả`.<br>3. Xem nội dung phản ánh và khối đối chiếu ảnh/giá phòng thực tế ngay trên phiếu.<br>4. Chọn một trong ba hành động:<br>&nbsp;&nbsp;• **Cảnh Cáo Chủ Trọ & Buộc Sửa Tin** (`RESOLVED_WARNED`).<br>&nbsp;&nbsp;• **Tạm Ẩn Bài Đăng** (`HIDDEN_ROOM`, đồng thời cập nhật phòng sang `HIDDEN`).<br>&nbsp;&nbsp;• **Bác Bỏ Báo Cáo** (`DISMISSED`).<br>5. Hệ thống cập nhật Firestore và gửi thông báo Realtime tới cả Chủ trọ và Sinh viên đã phản ánh. |
| **Luồng sự kiện phụ** | - *Chủ trọ đã sửa tin (`LANDLORD_FIXED`):* Trên phiếu hiển thị nút chuyển nhanh sang Tab Kiểm duyệt bài đăng để Admin duyệt mở lại phòng. |
| **Điều kiện đầu ra** | 1. **Thành công:** Phiếu chuyển sang Lịch sử đã xử lý, trạng thái tin phòng đồng bộ tức thời.<br>2. **Thất bại:** Báo lỗi kết nối Firestore. |

#### 2.2.29 – 2.2.30. Đặc tả Use case Quản trị người dùng & Khóa/Mở khóa tài khoản (UC-15)

**Bảng 2.16.** *Đặc tả Use case Quản trị người dùng & Khóa/Mở khóa tài khoản*

| Mục | Nội dung đặc tả |
| :--- | :--- |
| **Tên Use case** | Quản trị người dùng & Khóa/Mở khóa tài khoản (`UC-15`) |
| **Tên Actor** | `ADMIN` |
| **Mô tả** | Cho phép Admin tra cứu toàn bộ tài khoản người dùng trên hệ thống, lọc theo vai trò và khóa hoặc mở khóa các tài khoản vi phạm chính sách. |
| **Tiền điều kiện** | Admin đang truy cập Tab “3. Quản Trị Người Dùng” trên Web Admin Portal. |
| **Hậu điều kiện** | Trường `status` của tài khoản trên `users/{uid}` chuyển đổi giữa `ACTIVE` và `BANNED`. |
| **Luồng sự kiện chính** | 1. Hệ thống tải danh sách người dùng thời gian thực từ collection `users`.<br>2. Admin nhập từ khóa (tên, email, SĐT) vào ô tìm kiếm hoặc lọc theo vai trò (`Tất cả`, `TENANT`, `LANDLORD`, `ADMIN`).<br>3. Admin nhấn nút **Khóa** (hoặc **Mở Khóa**) tại dòng người dùng không phải Admin.<br>4. Hệ thống cập nhật trường `status` trên Cloud Firestore và hiển thị thông báo thành công. |
| **Luồng sự kiện phụ** | - *Tài khoản Admin:* Nút khóa bị ẩn để tránh tự khóa tài khoản quản trị viên. |
| **Điều kiện đầu ra** | 1. **Thành công:** Trạng thái người dùng đổi tức thời; nếu bị `BANNED`, người dùng sẽ bị chặn đăng nhập trên Mobile App.<br>2. **Thất bại:** Thông báo lỗi cập nhật Firestore. |

---

## 2.3. Xây dựng biểu đồ hoạt động (Activity Diagrams)

### 2.3.1. Biểu đồ hoạt động chức năng Đăng nhập phân quyền

```mermaid
flowchart TD
    Start((Bắt đầu)) --> Input[Người dùng nhập Email/Mật khẩu hoặc chọn Google Sign-In]
    Input --> Validate{Dữ liệu đầu vào hợp lệ?}
    Validate -- Không --> ErrInput[Hiển thị lỗi định dạng] --> Input
    Validate -- Có --> Auth[Gửi xác thực tới Firebase Authentication]
    Auth --> AuthOK{Xác thực thành công?}
    AuthOK -- Không --> ErrAuth[Hiển thị lỗi sai tài khoản/mật khẩu] --> Input
    AuthOK -- Có --> Fetch[Truy vấn hồ sơ User tại Cloud Firestore]
    Fetch --> CheckBan{status == ACTIVE?}
    CheckBan -- Không / BANNED --> ShowBan[Đăng xuất & Thông báo tài khoản bị khóa] --> End((Kết thúc))
    CheckBan -- Có --> CheckRole{Kiểm tra vai trò Role}
    CheckRole -- TENANT --> Home[Chuyển đến Trang chủ Khách thuê] --> End
    CheckRole -- LANDLORD --> LandDash[Chuyển đến Dashboard Chủ trọ] --> End
    CheckRole -- ADMIN --> AdminDash[Chuyển đến Bảng điều khiển Admin] --> End
```

*Hình 2.6. Biểu đồ hoạt động chức năng Đăng nhập phân quyền*

### 2.3.2. Biểu đồ hoạt động chức năng Tìm kiếm & Lọc phòng theo trường Đại học

```mermaid
flowchart TD
    Start((Bắt đầu)) --> SelectUni[Khách thuê chọn trường Đại học mốc]
    SelectUni --> SaveGPS[Lưu tọa độ GPS trường mốc]
    SaveGPS --> Query[Nhập từ khóa / Chọn bộ lọc nâng cao FilterCriteria]
    Query --> FetchRooms[Truy vấn phòng công khai APPROVED & AVAILABLE từ Firestore]
    FetchRooms --> CalcDist[Tính khoảng cách Haversine từ trường mốc & chuẩn hóa tiếng Việt]
    CalcDist --> HasRes{Có phòng phù hợp?}
    HasRes -- Không --> Empty[Hiển thị trạng thái trống & gợi ý điều chỉnh bộ lọc] --> End((Kết thúc))
    HasRes -- Có --> ShowList[Hiển thị danh sách phòng hoặc ghim trên Bản đồ GPS]
    ShowList --> ViewDetail[Khách thuê chọn phòng xem chi tiết] --> End
```

*Hình 2.7. Biểu đồ hoạt động chức năng Tìm kiếm & Lọc phòng theo trường Đại học*

### 2.3.3. Biểu đồ hoạt động chức năng Đặt lịch hẹn xem phòng

```mermaid
flowchart TD
    Start((Bắt đầu)) --> Open[Khách thuê mở màn hình Đặt lịch xem phòng]
    Open --> Pick[Chọn ngày, khung giờ, số người và ghi chú]
    Pick --> Check{Phòng còn trống & giờ hẹn hợp lệ?}
    Check -- Không --> Err[Hiển thị cảnh báo lỗi] --> Pick
    Check -- Có --> Save[Sinh mã #LH-xxxx & lưu Appointment trạng thái pending lên Firestore]
    Save --> Notify[Gửi thông báo Realtime tới Chủ trọ]
    Notify --> Wait[Chờ Chủ trọ xác nhận trong vòng 2 giờ]
    Wait --> View[Chuyển tới danh sách Lịch hẹn của tôi] --> End((Kết thúc))
```

*Hình 2.8. Biểu đồ hoạt động chức năng Đặt lịch hẹn xem phòng*

### 2.3.4. Biểu đồ hoạt động chức năng Đăng tin phòng trọ & Upload ảnh Cloudinary

```mermaid
flowchart TD
    Start((Bắt đầu)) --> Form[Chủ trọ mở Form Đăng phòng mới]
    Form --> Input[Nhập thông tin cơ sở, mã phòng, giá, diện tích, tiện nghi, GPS]
    Input --> PickImg[Chọn hình ảnh phòng từ thiết bị]
    PickImg --> Valid{Thông tin hợp lệ & không trùng mã phòng?}
    Valid -- Không --> ShowErr[Hiển thị thông báo lỗi cụ thể] --> Input
    Valid -- Có --> Upload[Upload ảnh lên Cloudinary Media CDN]
    Upload --> UpOK{Upload thành công?}
    UpOK -- Không --> ErrUp[Thông báo lỗi tải ảnh] --> PickImg
    UpOK -- Có --> SaveDB[Lưu Room kèm HTTPS URLs với trạng thái PENDING_REVIEW lên Firestore]
    SaveDB --> Done[Thông báo chờ Admin duyệt & quay lại Danh sách phòng] --> End((Kết thúc))
```

*Hình 2.9. Biểu đồ hoạt động chức năng Đăng tin phòng trọ & Upload Cloudinary*

### 2.3.5. Biểu đồ hoạt động chức năng Lập hợp đồng thuê 2 chiều & Hóa đơn hàng tháng

```mermaid
flowchart TD
    Start((Bắt đầu)) --> CreateHD[Chủ trọ nhập thông tin khách, tiền cọc, thời hạn tạo hợp đồng]
    CreateHD --> Pending[Lưu RentalRecord trạng thái PENDING_CONFIRM & gửi thông báo khách]
    Pending --> TenantAct{Khách thuê xác nhận ký?}
    TenantAct -- Từ chối --> Rej[Cập nhật hợp đồng REJECTED; phòng vẫn AVAILABLE] --> End((Kết thúc))
    TenantAct -- Đồng ý ký --> Active[Hợp đồng chuyển ACTIVE; phòng chuyển RENTED]
    Active --> ExportPDF[Hai bên có thể xuất Hợp đồng PDF kèm mã QR]
    Active --> Bill[Hàng tháng Chủ trọ nhập chỉ số điện/nước tạo MonthlyBill UNPAID]
    Bill --> Remind[Hệ thống tự động nhắc hạn trước 24h]
    Remind --> Pay[Khách thuê báo đã thanh toán -> PAID_PENDING_CONFIRM]
    Pay --> ConfirmPay[Chủ trọ xác nhận thu đủ -> PAID] --> End
```

*Hình 2.10. Biểu đồ hoạt động chức năng Lập hợp đồng thuê 2 chiều & Hóa đơn hàng tháng*

### 2.3.6. Biểu đồ hoạt động chức năng Kiểm duyệt bài đăng & Ký Bảo lãnh KYC (Admin)

```mermaid
flowchart TD
    Start((Bắt đầu)) --> OpenWeb[Admin mở Web Admin Portal kết nối Firestore Realtime]
    OpenWeb --> Choose{Chọn nghiệp vụ kiểm duyệt}
    Choose -- Duyệt tin phòng --> ViewRoom[Xem danh sách phòng PENDING_REVIEW & đối chiếu chi tiết]
    ViewRoom --> DecRoom{Quyết định duyệt?}
    DecRoom -- Phê duyệt --> AppRoom[Cập nhật APPROVED, listingActive=true & đóng báo cáo cũ] --> Notif1[Gửi thông báo Realtime tới Chủ trọ] --> End((Kết thúc))
    DecRoom -- Từ chối --> Reason[Nhập lý do từ chối] --> RejRoom[Cập nhật REJECTED & lưu rejectReason] --> Notif1
    Choose -- Duyệt Bảo lãnh KYC --> ViewKYC[Đối chiếu CCCD, GPKD, cơ sở của Chủ trọ]
    ViewKYC --> SignKYC[Bấm Xác nhận Ký kết Bảo lãnh & Cấp tích xanh]
    SignKYC --> UpdUser[Cập nhật isVerified=true, isGuaranteeSigned=true trên users & landlords] --> Notif1
```

*Hình 2.11. Biểu đồ hoạt động chức năng Kiểm duyệt bài đăng & Ký Bảo lãnh KYC*

### 2.3.7. Biểu đồ hoạt động chức năng Xử lý báo cáo vi phạm (Admin)

```mermaid
flowchart TD
    Start((Bắt đầu)) --> Receive[Web Admin nhận báo cáo vi phạm mới từ Sinh viên qua Realtime Listener]
    Receive --> Inspect[Admin đối chiếu lý do phản ánh với ảnh & thông tin phòng liên kết]
    Inspect --> Action{Lựa chọn biện pháp xử lý}
    Action -- Cảnh cáo --> Warn[Cập nhật report = RESOLVED_WARNED & yêu cầu Chủ trọ sửa tin]
    Action -- Tạm ẩn tin --> Hide[Cập nhật report = HIDDEN_ROOM & đặt room = HIDDEN]
    Action -- Bác bỏ --> Dismiss[Cập nhật report = DISMISSED]
    Warn --> NotifBoth[Gửi thông báo kết quả tới cả Chủ trọ và Sinh viên]
    Hide --> NotifBoth
    Dismiss --> NotifBoth
    NotifBoth --> FixCheck{Chủ trọ sửa tin gửi duyệt lại?}
    FixCheck -- Có --> Fixed[Report -> LANDLORD_FIXED; Room -> PENDING_REVIEW chờ duyệt lại] --> End((Kết thúc))
    FixCheck -- Không --> End
```

*Hình 2.12. Biểu đồ hoạt động chức năng Xử lý báo cáo vi phạm tin đăng*

---

## 2.4. Xây dựng biểu đồ trạng thái (State Machine Diagrams)

### 2.4.1. Biểu đồ trạng thái bài đăng phòng trọ (Room Lifecycle)

```mermaid
stateDiagram-v2
    [*] --> PENDING_REVIEW : Chủ trọ đăng phòng mới
    PENDING_REVIEW --> APPROVED : Admin phê duyệt (AVAILABLE)
    PENDING_REVIEW --> REJECTED : Admin từ chối kèm lý do
    REJECTED --> PENDING_REVIEW : Chủ trọ chỉnh sửa & gửi lại
    APPROVED --> RENTED : Hợp đồng 2 chiều được ký (ACTIVE)
    RENTED --> APPROVED : Thanh lý / Trả phòng (AVAILABLE)
    APPROVED --> HIDDEN : Admin tạm ẩn do vi phạm / Chủ trọ ẩn tin
    HIDDEN --> PENDING_REVIEW : Chủ trọ sửa tin xin duyệt lại
    HIDDEN --> APPROVED : Admin bấm Mở lại tin
    APPROVED --> [*] : Chủ trọ xóa phòng trống
```

*Hình 2.13. Biểu đồ trạng thái bài đăng phòng trọ (Room Lifecycle)*

### 2.4.2. Biểu đồ trạng thái lịch hẹn xem phòng (Appointment Lifecycle)

```mermaid
stateDiagram-v2
    [*] --> pending : Khách thuê đặt lịch hẹn
    pending --> confirmed : Chủ trọ duyệt lịch hẹn
    pending --> cancelled : Hủy trực tiếp / Tự động hủy sau 2 giờ
    confirmed --> completed : Chủ trọ xác nhận đã xem phòng
    confirmed --> cancel_requested : Một bên yêu cầu hủy (trước giờ hẹn >= 2h)
    cancel_requested --> cancelled : Bên còn lại xác nhận đồng ý hủy
    completed --> [*]
    cancelled --> [*]
```

*Hình 2.14. Biểu đồ trạng thái lịch hẹn xem phòng (Appointment Lifecycle)*

### 2.4.3. Biểu đồ trạng thái hợp đồng thuê phòng (RentalRecord Lifecycle)

```mermaid
stateDiagram-v2
    [*] --> PENDING_CONFIRM : Chủ trọ lập đề nghị hợp đồng
    PENDING_CONFIRM --> ACTIVE : Khách thuê xác nhận ký điện tử
    PENDING_CONFIRM --> REJECTED : Khách từ chối / Chủ trọ hủy đề nghị
    ACTIVE --> RENEWAL_REQUESTED : Khách gửi yêu cầu gia hạn
    RENEWAL_REQUESTED --> ACTIVE : Chủ trọ duyệt gia hạn (cộng thêm tháng)
    ACTIVE --> CHECKOUT_REQUESTED : Khách báo trả phòng
    CHECKOUT_REQUESTED --> COMPLETED : Chủ trọ xác nhận thanh lý hợp đồng
    ACTIVE --> COMPLETED : Thanh lý hợp đồng trực tiếp
    REJECTED --> [*]
    COMPLETED --> [*]
```

*Hình 2.15. Biểu đồ trạng thái hợp đồng thuê phòng (RentalRecord Lifecycle)*

### 2.4.4. Biểu đồ trạng thái hóa đơn hàng tháng (MonthlyBill Lifecycle)

```mermaid
stateDiagram-v2
    [*] --> UNPAID : Chủ trọ lập hóa đơn tháng MM/yyyy
    UNPAID --> UNPAID : Tự động nhắc hạn trước 24h / quá hạn
    UNPAID --> PAID_PENDING_CONFIRM : Khách thuê báo đã thanh toán
    PAID_PENDING_CONFIRM --> PAID : Chủ trọ xác nhận đã thu đủ tiền
    PAID --> [*]
```

*Hình 2.16. Biểu đồ trạng thái hóa đơn hàng tháng (MonthlyBill Lifecycle)*

### 2.4.5. Biểu đồ trạng thái báo cáo vi phạm (ViolationReport Lifecycle)

```mermaid
stateDiagram-v2
    [*] --> PENDING : Sinh viên gửi báo cáo vi phạm
    PENDING --> DISMISSED : Admin bác bỏ báo cáo
    PENDING --> RESOLVED_WARNED : Admin cảnh cáo & buộc sửa tin
    PENDING --> HIDDEN_ROOM : Admin tạm ẩn bài đăng vi phạm
    RESOLVED_WARNED --> LANDLORD_FIXED : Chủ trọ chỉnh sửa tin đăng
    HIDDEN_ROOM --> LANDLORD_FIXED : Chủ trọ sửa tin & xin duyệt lại
    LANDLORD_FIXED --> RESOLVED_CLOSED : Admin duyệt mở lại phòng
    LANDLORD_FIXED --> HIDDEN_ROOM : Admin từ chối duyệt lại
    DISMISSED --> [*]
    RESOLVED_CLOSED --> [*]
```

*Hình 2.17. Biểu đồ trạng thái báo cáo vi phạm (ViolationReport Lifecycle)*

---

## 2.5. Xây dựng biểu đồ lớp tổng quát

### 2.5.1. Danh sách các lớp thực thể dự kiến
Hệ thống RentHub được tổ chức dựa trên 8 lớp thực thể nghiệp vụ cốt lõi trong gói `com.project.homefinder.core.data.model`:
1. `User` (Người dùng hệ thống – 3 vai trò `TENANT`, `LANDLORD`, `ADMIN`)
2. `Room` (Phòng trọ & thông tin kiểm duyệt/vận hành)
3. `Appointment` (Lịch hẹn xem phòng 2 chiều)
4. `RentalRecord` (Hợp đồng thuê phòng điện tử & lịch sử lưu trú)
5. `MonthlyBill` (Hóa đơn tiền phòng, điện, nước, dịch vụ hàng tháng)
6. `RoomReview` (Đánh giá & nhận xét phòng trọ)
7. `ViolationReport` (Phiếu báo cáo tin đăng vi phạm)
8. `UniversityLocation` (Tọa độ mốc các trường Đại học tại Hà Nội)

### 2.5.2. Xác định thuộc tính cho từng lớp
- **`User`**: `userId`, `email`, `fullName`, `phoneNumber`, `role`, `avatarUrl`, `isVerified`, `isGuaranteeSigned`, `guaranteeSignedDate`, `guaranteeStatus`, `kycVerified`, `cccd`, `gpkd`, `facilities`, `status`, `createdAt`.
- **`Room`**: `id`, `landlordId`, `roomCode`, `buildingName`, `title`, `description`, `price`, `deposit`, `area`, `address`, `distanceInfo`, `category`, `images`, `imageUrl`, `amenities`, `latitude`, `longitude`, `distanceMeters`, `floor`, `capacity`, `electricityPrice`, `waterPrice`, `serviceFee`, `rating`, `reviewCount`, `status`, `moderationStatus`, `rejectReason`, `listingActive`, `isVerified`, `tenantName`, `tenantPhone`, `leaseEndDate`, `isExpiringSoon`, `createdAt`.
- **`Appointment`**: `id`, `bookingCode`, `roomId`, `roomTitle`, `roomAddress`, `roomPrice`, `tenantId`, `tenantName`, `tenantPhone`, `tenantSchool`, `landlordId`, `landlordName`, `landlordPhone`, `appointmentDate`, `appointmentTime`, `appointmentTimestamp`, `note`, `status`, `cancelReason`, `cancelRequestedBy`, `cancelRequestedAt`, `cancelledAt`, `completedAt`, `createdAt`.
- **`RentalRecord`**: `id`, `roomId`, `roomCode`, `roomTitle`, `buildingName`, `landlordId`, `landlordName`, `landlordPhone`, `tenantId`, `tenantName`, `tenantPhone`, `startDate`, `leaseEndDate`, `actualEndDate`, `monthlyPrice`, `depositAmount`, `utilitiesInfo`, `status`, `note`, `requestedExtendMonths`, `tenantRequestNote`, `confirmedAt`, `createdAt`.
- **`MonthlyBill`**: `id`, `contractId`, `roomId`, `roomCode`, `roomTitle`, `buildingName`, `landlordId`, `tenantId`, `billingMonth`, `dueDayOfMonth`, `dueDateStr`, `dueTimestampMillis`, `roomPrice`, `electricOld`, `electricNew`, `electricUnitPrice`, `electricCost`, `waterUnits`, `waterUnitPrice`, `waterCost`, `serviceFee`, `totalAmount`, `status`, `note`, `reminderSent`, `lastReminderAt`, `tenantReportedPaidAt`, `landlordConfirmedPaidAt`, `createdAt`.
- **`RoomReview`**: `id`, `roomId`, `userId`, `authorName`, `rating`, `comment`, `createdAt`.
- **`ViolationReport`**: `id`, `targetRoomId`, `roomId`, `roomTitle`, `roomCode`, `landlordId`, `landlordName`, `reporterId`, `reporterName`, `reporterPhone`, `reportCategory`, `reportReason`, `status`, `adminNotes`, `createdAt`, `resolvedAt`.
- **`UniversityLocation`**: `id`, `shortName`, `name`, `address`, `district`, `stats`, `searchKeyword`, `latitude`, `longitude`.

### 2.5.3. Xác định phương thức cho từng lớp
- **`User`**: `fromDocumentSnapshot()`, `isVerified()`, `isGuaranteeSigned()`, `isKycVerified()`, các phương thức đăng ký/đăng nhập/cập nhật hồ sơ/khóa-mở khóa qua `AuthRepository`.
- **`Room`**: `getFormattedPrice()`, `getFormattedArea()`, `getFormattedDeposit()`, `getResolvedImages()`, `getModerationStatus()`, `isPubliclyVisibleForTenant()`, các thao tác CRUD/duyệt/ẩn qua `RoomRepository`.
- **`Appointment`**: `resolveAppointmentTimestampMillis()`, `isWithinCancellationWindow()`, `isPendingApprovalExpired()`, `formatPendingAutoCancelHint()`, `isAwaitingCancelConfirmationFrom()`.
- **`RentalRecord`**: `isPendingConfirm()`, `isActive()`, `isOngoingLease()`, `getStatusDisplayLabel()`, `addMonthsToDate()`, `normalizePhone()`, xuất PDF qua `ContractPdfExporter`.
- **`MonthlyBill`**: `calculateElectricCost()`, `calculateWaterCost()`, `calculateTotal()`, `recalculateTotals()`, `isOverdue()`, `isDueForReminder()`, `normalizeBillingMonth()`, `buildDocId()`.
- **`RoomReview`**: Khởi tạo, lấy thông tin đánh giá và tính lại điểm trung bình phòng.
- **`ViolationReport`**: `isPending()`, `isHiddenRoomStatus()`, `isActionRequiredForLandlord()`, `isClosedOrDismissed()`, `getStatusDisplayLabel()`.
- **`UniversityLocation`**: Trả về tọa độ `(latitude, longitude)` và từ khóa tìm kiếm phục vụ tính khoảng cách Haversine.

### 2.5.4. Xác định mối quan hệ giữa các lớp
- **`User` (Landlord) – `Room` (1 – N):** Một chủ trọ có thể sở hữu và quản lý nhiều phòng trọ tại một hoặc nhiều cơ sở.
- **`User` (Tenant) – `Room` qua `Favorites` (N – N):** Một khách thuê có thể lưu nhiều phòng yêu thích và một phòng có thể được nhiều khách thuê lưu.
- **`User` – `Appointment` (1 – N) và `Room` – `Appointment` (1 – N):** Một khách thuê có thể đặt nhiều lịch hẹn; một phòng trọ có thể nhận nhiều lịch hẹn từ các khách khác nhau.
- **`Room` – `RentalRecord` (1 – N):** Một phòng trọ có lịch sử gồm nhiều hợp đồng thuê qua các giai đoạn khác nhau (tại một thời điểm chỉ có tối đa 1 hợp đồng đang hiệu lực).
- **`RentalRecord` – `MonthlyBill` (1 – N):** Một hợp đồng thuê phòng phát sinh nhiều hóa đơn điện nước hàng tháng theo từng kỳ `MM/yyyy`.
- **`Room` – `RoomReview` (1 – N) và `User` – `RoomReview` (1 – N):** Một phòng trọ có nhiều lượt đánh giá từ các khách thuê.
- **`Room` – `ViolationReport` (1 – N) và `User` – `ViolationReport` (1 – N):** Một phòng trọ có thể bị gửi một hoặc nhiều phiếu báo cáo vi phạm từ sinh viên.

---

## 2.6. Xây dựng biểu đồ tuần tự (Sequence Diagrams)

### 2.6.1. Biểu đồ tuần tự chức năng Đăng ký tài khoản

```mermaid
sequenceDiagram
    actor User as Người dùng
    participant UI as RegisterFragment
    participant VM as RegisterViewModel
    participant Repo as AuthRepositoryImpl
    participant Auth as FirebaseAuth
    participant DB as Cloud Firestore

    User->>UI: Nhập Họ tên, Email, SĐT, Mật khẩu, Role & nhấn Đăng ký
    UI->>VM: register(email, password, fullName, phone, role)
    VM->>VM: Kiểm tra hợp lệ dữ liệu đầu vào
    VM->>Repo: registerUser(...)
    Repo->>Auth: createUserWithEmailAndPassword(email, password)
    alt Tạo tài khoản thành công
        Auth-->>Repo: Trả về FirebaseUser (uid)
        Repo->>DB: collection("users").document(uid).set(newUser)
        DB-->>Repo: Ghi hồ sơ thành công
        Repo-->>VM: Resource.Success(user)
        VM-->>UI: Thông báo thành công & điều hướng theo Role
    else Lỗi (Trùng email / Mạng)
        Auth-->>Repo: Exception
        Repo-->>VM: Resource.Error(message)
        VM-->>UI: Hiển thị thông báo lỗi
    end
```

*Hình 2.18. Biểu đồ tuần tự chức năng Đăng ký tài khoản*

### 2.6.2. Biểu đồ tuần tự chức năng Đăng nhập hệ thống

```mermaid
sequenceDiagram
    actor User as Người dùng
    participant UI as LoginFragment
    participant VM as LoginViewModel
    participant Repo as AuthRepositoryImpl
    participant Auth as FirebaseAuth
    participant DB as Cloud Firestore

    User->>UI: Nhập Email, Mật khẩu & nhấn Đăng nhập
    UI->>VM: login(email, password)
    VM->>Repo: login(email, password)
    Repo->>Auth: signInWithEmailAndPassword(email, password)
    Auth-->>Repo: FirebaseUser (uid)
    Repo->>DB: collection("users").document(uid).get()
    DB-->>Repo: DocumentSnapshot (role, status)
    alt status == "BANNED"
        Repo->>Auth: signOut()
        Repo-->>VM: Resource.Error("Tài khoản đã bị khóa")
        VM-->>UI: Hiển thị cảnh báo bị khóa
    else status == "ACTIVE"
        Repo-->>VM: Resource.Success(user)
        VM-->>UI: Điều hướng theo Role (Home / LandlordDashboard / AdminDashboard)
    end
```

*Hình 2.19. Biểu đồ tuần tự chức năng Đăng nhập hệ thống*

### 2.6.3. Biểu đồ tuần tự chức năng Đăng tin phòng trọ mới

```mermaid
sequenceDiagram
    actor Landlord as Chủ nhà trọ
    participant UI as LandlordPostRoomFragment
    participant VM as LandlordPostRoomViewModel
    participant Cloud as CloudinaryHelper
    participant Repo as RoomRepositoryImpl
    participant DB as Cloud Firestore

    Landlord->>UI: Nhập thông tin phòng, chọn ảnh & nhấn Đăng tin
    UI->>VM: submitRoom(room, imageUris)
    VM->>Cloud: uploadImage(uri) (Unsigned Preset)
    Cloud-->>VM: secure_url (HTTPS CDN)
    VM->>Repo: saveRoom(room với moderationStatus = "PENDING_REVIEW")
    Repo->>DB: collection("rooms").document(id).set(room)
    DB-->>Repo: Lưu thành công
    Repo-->>VM: Callback.onSuccess(room)
    VM-->>UI: Thông báo chờ Admin duyệt & quay lại Danh sách phòng
```

*Hình 2.20. Biểu đồ tuần tự chức năng Đăng tin phòng trọ mới*

### 2.6.4. Biểu đồ tuần tự chức năng Đặt lịch hẹn xem phòng

```mermaid
sequenceDiagram
    actor Tenant as Khách thuê
    participant UI as BookAppointmentFragment
    participant VM as AppointmentsViewModel
    participant Repo as AppointmentRepositoryImpl
    participant DB as Cloud Firestore
    participant Notif as NotificationHelper

    Tenant->>UI: Chọn ngày, giờ xem phòng, ghi chú & nhấn Xác nhận
    UI->>VM: bookAppointment(appointment)
    VM->>Repo: createAppointment(appointment)
    Repo->>DB: Kiểm tra phòng còn AVAILABLE & lưu vào collection("appointments")
    DB-->>Repo: Lưu thành công (status = "pending")
    Repo-->>VM: onSuccess(appointment)
    VM->>Notif: sendRealtimeNotification(recipientRole="LANDLORD", landlordId)
    Notif->>DB: collection("notifications").add(notifData)
    VM-->>UI: Hiển thị mã đặt lịch & chuyển sang AppointmentsFragment
```

*Hình 2.21. Biểu đồ tuần tự chức năng Đặt lịch hẹn xem phòng*

### 2.6.5. Biểu đồ tuần tự chức năng Xác nhận cho thuê & Ký hợp đồng điện tử 2 chiều

```mermaid
sequenceDiagram
    actor Landlord as Chủ nhà trọ
    participant LUI as LandlordConfirmRentalBottomSheet
    participant Repo as RentalRecordRepository
    participant DB as Cloud Firestore
    participant TUI as TenantProfileFragment
    actor Tenant as Khách thuê

    Landlord->>LUI: Nhập thông tin khách, cọc, hạn thuê & gửi hợp đồng
    LUI->>Repo: createPendingContract(rentalRecord)
    Repo->>DB: collection("rental_records").set(status="PENDING_CONFIRM")
    Repo->>DB: collection("notifications").add(thông báo cho Tenant)
    DB-->>TUI: Realtime Listener cập nhật số hợp đồng chờ ký
    Tenant->>TUI: Mở hợp đồng & nhấn "Xác nhận ký hợp đồng"
    TUI->>Repo: confirmContractByTenant(contractId, roomId)
    Repo->>DB: Batch update: rental_records -> ACTIVE & rooms -> RENTED
    DB-->>Repo: Thành công
    Repo-->>TUI: Hiển thị hợp đồng hiệu lực (cho phép Xuất PDF + QR)
```

*Hình 2.22. Biểu đồ tuần tự chức năng Xác nhận cho thuê & Ký hợp đồng điện tử 2 chiều*

### 2.6.6. Biểu đồ tuần tự chức năng Admin duyệt tin & Ký duyệt Bảo lãnh KYC

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant Web as Web Admin Portal (App.jsx)
    participant Svc as firebaseService.js
    participant DB as Cloud Firestore
    participant App as Mobile App (Chủ trọ)

    Admin->>Web: Nhấn "Phê Duyệt" phòng hoặc "Ký Kết Bảo Lãnh KYC"
    Web->>Svc: approveRoomInFirestore() / confirmLandlordGuaranteeInFirestore()
    Svc->>DB: updateDoc(rooms / users & landlords)
    Svc->>DB: setDoc(notifications -> LANDLORD)
    DB-->>Svc: Cập nhật thành công
    DB-->>App: onSnapshot Realtime tự động bật huy hiệu / mở tin công khai
    Svc-->>Web: Trả về true & hiển thị Toast thành công
```

*Hình 2.23. Biểu đồ tuần tự chức năng Admin duyệt tin & Ký duyệt Bảo lãnh KYC*

### 2.6.7. Biểu đồ tuần tự chức năng Gửi & Xử lý báo cáo vi phạm

```mermaid
sequenceDiagram
    actor Tenant as Sinh viên
    participant AppT as RoomDetailFragment
    participant DB as Cloud Firestore
    participant Web as Web Admin Portal
    actor Admin as Quản trị viên
    participant AppL as Mobile App (Chủ trọ)

    Tenant->>AppT: Chọn loại vi phạm, nhập lý do & gửi báo cáo
    AppT->>DB: collection("reports").add(status="PENDING")
    DB-->>Web: onSnapshot phát hiện báo cáo mới & nổi Toast cảnh báo
    Admin->>Web: Đối chiếu ảnh/giá phòng & nhấn "Tạm Ẩn Bài Đăng"
    Web->>DB: update reports -> HIDDEN_ROOM & rooms -> HIDDEN
    Web->>DB: Ghi notifications tới cả Chủ trọ và Sinh viên
    DB-->>AppL: Hiện banner cảnh báo vi phạm & cho phép sửa tin xin duyệt lại
```

*Hình 2.24. Biểu đồ tuần tự chức năng Gửi & Xử lý báo cáo vi phạm*

---

## 2.7. Biểu đồ lớp chi tiết (Detailed Class Diagram)

```mermaid
classDiagram
    class User {
        -String userId
        -String email
        -String fullName
        -String phoneNumber
        -String role
        -String avatarUrl
        -boolean isVerified
        -boolean isGuaranteeSigned
        -String guaranteeStatus
        -String cccd
        -String gpkd
        -String status
        +fromDocumentSnapshot(doc) User
        +isVerified() boolean
        +isGuaranteeSigned() boolean
    }

    class Room {
        -String id
        -String landlordId
        -String roomCode
        -String buildingName
        -String title
        -double price
        -double deposit
        -double area
        -String address
        -double latitude
        -double longitude
        -String status
        -String moderationStatus
        -boolean listingActive
        -double rating
        -int reviewCount
        +getFormattedPrice() String
        +getResolvedImages() List~String~
        +isPubliclyVisibleForTenant() boolean
    }

    class Appointment {
        -String id
        -String bookingCode
        -String roomId
        -String tenantId
        -String landlordId
        -String appointmentDate
        -String appointmentTime
        -long appointmentTimestamp
        -String status
        -String cancelReason
        +isWithinCancellationWindow(now) boolean
        +isPendingApprovalExpired(now) boolean
        +formatPendingAutoCancelHint(now) String
    }

    class RentalRecord {
        -String id
        -String roomId
        -String landlordId
        -String tenantId
        -String startDate
        -String leaseEndDate
        -double monthlyPrice
        -double depositAmount
        -String status
        -int requestedExtendMonths
        +isOngoingLease() boolean
        +getStatusDisplayLabel() String
        +addMonthsToDate(base, months) String
    }

    class MonthlyBill {
        -String id
        -String contractId
        -String roomId
        -String billingMonth
        -String dueDateStr
        -double roomPrice
        -int electricOld
        -int electricNew
        -double electricCost
        -double waterCost
        -double serviceFee
        -double totalAmount
        -String status
        +recalculateTotals() void
        +isOverdue(now) boolean
        +isDueForReminder(now) boolean
        +buildDocId(roomId, month) String
    }

    class RoomReview {
        -String id
        -String roomId
        -String userId
        -String authorName
        -int rating
        -String comment
        -long createdAt
    }

    class ViolationReport {
        -String id
        -String targetRoomId
        -String landlordId
        -String reporterId
        -String reportCategory
        -String reportReason
        -String status
        -String adminNotes
        +isPending() boolean
        +isActionRequiredForLandlord() boolean
        +getStatusDisplayLabel() String
    }

    class UniversityLocation {
        -String id
        -String shortName
        -String name
        -String district
        -double latitude
        -double longitude
    }

    User "1" --> "0..*" Room : sở hữu (landlordId)
    User "1" --> "0..*" Appointment : đặt / nhận lịch
    Room "1" --> "0..*" Appointment : được đặt xem
    Room "1" --> "0..*" RentalRecord : hợp đồng thuê
    User "1" --> "0..*" RentalRecord : ký hợp đồng
    RentalRecord "1" --> "0..*" MonthlyBill : phát sinh hóa đơn
    Room "1" --> "0..*" RoomReview : nhận đánh giá
    User "1" --> "0..*" RoomReview : viết đánh giá
    Room "1" --> "0..*" ViolationReport : bị báo cáo
    User "1" --> "0..*" ViolationReport : gửi báo cáo
    Room ..> UniversityLocation : tính khoảng cách GPS
```

*Hình 2.25. Biểu đồ lớp chi tiết hệ thống RentHub*

---

# CHƯƠNG III: THIẾT KẾ HỆ THỐNG

## 3.1. Thiết kế cơ sở dữ liệu Cloud Firestore (NoSQL)

Hệ thống **RentHub** sử dụng **Google Cloud Firestore** (cơ sở dữ liệu tài liệu NoSQL theo mô hình Collection – Document – Subcollection) tại dự án Firebase `renthub-d1cd0`. Cơ sở dữ liệu được thiết kế tối ưu cho truy vấn thời gian thực (`onSnapshot`), đồng bộ hai chiều giữa ứng dụng Android Native và cổng quản trị Web Admin Portal.

### 3.1.1. Thiết kế chi tiết các Collection và Subcollection

#### Bảng 3.1. Collection `users` (và Subcollection `users/{uid}/favorites`)

| Trường dữ liệu | Kiểu dữ liệu | Bắt buộc | Mô tả |
| :--- | :---: | :---: | :--- |
| `userId` *(Document ID)* | String | Có | Mã định danh duy nhất UID từ Firebase Authentication |
| `email` | String | Có | Địa chỉ email đăng nhập |
| `fullName` | String | Có | Họ và tên hiển thị |
| `phoneNumber` | String | Có | Số điện thoại liên hệ |
| `role` | String | Có | Vai trò: `TENANT` \| `LANDLORD` \| `ADMIN` |
| `avatarUrl` | String | Không | Đường dẫn ảnh đại diện HTTPS (Cloudinary) |
| `status` | String | Có | Trạng thái tài khoản: `ACTIVE` \| `BANNED` |
| `isVerified` | Boolean | Không | Đã xác minh chính chủ KYC |
| `isGuaranteeSigned` | Boolean | Không | Đã ký kết Bảo lãnh An tâm Cư trú RentHub |
| `guaranteeStatus` | String | Không | `NONE` \| `PENDING` \| `APPROVED` |
| `guaranteeSignedDate` | String | Không | Ngày Admin ký duyệt bảo lãnh (`dd/MM/yyyy`) |
| `cccd`, `gpkd`, `facilities` | String | Không | Số CCCD (12 số), Giấy phép KD/MST và danh sách cơ sở của Chủ trọ |
| `createdAt` | Timestamp | Có | Thời điểm khởi tạo tài khoản (`@ServerTimestamp`) |
| *Subcollection* `favorites/{roomId}` | Subcollection | Không | Lưu danh sách `roomId` và thời điểm khách thuê lưu phòng yêu thích |

#### Bảng 3.2. Collection `landlords` (Hồ sơ định danh KYC & Bảo lãnh Chủ trọ)

| Trường dữ liệu | Kiểu dữ liệu | Bắt buộc | Mô tả |
| :--- | :---: | :---: | :--- |
| `landlordId` *(Document ID)* | String | Có | Khớp 1–1 với `userId` của tài khoản có vai trò `LANDLORD` |
| `fullName`, `phone`, `email` | String | Có | Thông tin chủ cơ sở |
| `cccd`, `gpkd`, `facilities` | String | Không | Hồ sơ giấy tờ định danh KYC & các cơ sở đang quản lý |
| `kycStatus` | String | Có | `UNVERIFIED` \| `PENDING` \| `VERIFIED` |
| `guaranteeStatus` | String | Có | `NONE` \| `PENDING` \| `APPROVED` |
| `guaranteeSignedDate` | String | Không | Ngày xác nhận ký kết Bảo lãnh trên Web Admin Portal |
| `isVerified` | Boolean | Có | Cờ hiển thị huy hiệu tích xanh “Chính chủ đã xác minh” |

#### Bảng 3.3. Collection `rooms` (và Subcollection `rooms/{roomId}/reviews`)

| Trường dữ liệu | Kiểu dữ liệu | Bắt buộc | Mô tả |
| :--- | :---: | :---: | :--- |
| `id` *(Document ID)* | String | Có | Mã phòng duy nhất trên Firestore |
| `landlordId` | String | Có | Tham chiếu `userId` của chủ sở hữu |
| `roomCode`, `buildingName` | String | Có | Mã phòng (VD: `P.201`) và tên tòa nhà/cơ sở gom nhóm |
| `title`, `description` | String | Có | Tiêu đề bài đăng và mô tả chi tiết |
| `category` | String | Có | `PHONG_TRO` \| `CHUNG_CU_MINI` \| `CAN_HO` \| `O_GHEP` |
| `price`, `deposit`, `area` | Number | Có | Giá thuê (VNĐ/tháng), tiền cọc (VNĐ), diện tích (m²) |
| `address`, `latitude`, `longitude` | String / Double | Có | Địa chỉ và tọa độ GPS phục vụ bản đồ & tính khoảng cách Haversine |
| `electricityPrice`, `waterPrice`, `serviceFee` | String | Không | Đơn giá điện, nước, dịch vụ minh bạch |
| `images`, `imageUrl` | Array / String | Có | Danh sách URL HTTPS ảnh phòng lưu trữ trên Cloudinary |
| `amenities` | Array<String> | Không | Danh sách tiện ích (Điều hòa, Nóng lạnh, Máy giặt, Ban công...) |
| `status` | String | Có | Trạng thái khai thác: `AVAILABLE` \| `RENTED` \| `HIDDEN` \| `REJECTED` |
| `moderationStatus` | String | Có | Trạng thái kiểm duyệt: `PENDING_REVIEW` \| `APPROVED` \| `REJECTED` \| `HIDDEN` |
| `rejectReason` | String | Không | Lý do Admin từ chối hoặc tạm ẩn bài đăng |
| `listingActive`, `isVerified` | Boolean | Có | Cờ hiển thị công khai tìm khách và cờ xác thực kiểm duyệt |
| `rating`, `reviewCount` | Number | Có | Điểm trung bình đánh giá (0.0–5.0) và tổng số nhận xét |
| `tenantName`, `tenantPhone`, `leaseEndDate` | String | Không | Thông tin khách thuê hiện tại (đồng bộ khi có hợp đồng `ACTIVE`) |
| *Subcollection* `reviews/{reviewId}` | Subcollection | Không | Lưu các bản ghi `RoomReview` (`userId`, `authorName`, `rating`, `comment`, `createdAt`) |

#### Bảng 3.4. Collection `appointments` (Lịch hẹn xem phòng 2 chiều)

| Trường dữ liệu | Kiểu dữ liệu | Bắt buộc | Mô tả |
| :--- | :---: | :---: | :--- |
| `id` *(Document ID)* | String | Có | Mã tài liệu lịch hẹn |
| `bookingCode` | String | Có | Mã hiển thị rút gọn (VD: `#LH-8824`) |
| `roomId`, `roomTitle`, `roomAddress`, `roomPrice` | String / Number | Có | Tham chiếu và bản chụp thông tin phòng tại thời điểm đặt lịch |
| `tenantId`, `tenantName`, `tenantPhone`, `tenantSchool` | String | Có | Thông tin khách thuê đặt lịch |
| `landlordId`, `landlordName`, `landlordPhone` | String | Có | Thông tin chủ nhà trọ tiếp nhận lịch |
| `appointmentDate`, `appointmentTime`, `appointmentTimestamp` | String / Long | Có | Ngày, giờ xem phòng và mốc thời gian epoch millis |
| `note` | String | Không | Ghi chú của khách thuê gửi chủ nhà |
| `status` | String | Có | `pending` \| `confirmed` \| `cancel_requested` \| `completed` \| `cancelled` |
| `cancelReason`, `cancelRequestedBy` | String | Không | Lý do hủy và bên yêu cầu (`TENANT` \| `LANDLORD` \| `SYSTEM`) |
| `createdAt`, `serverCreatedAt` | Long / Timestamp | Có | Mốc thời gian tạo dùng tính hạn tự động hủy sau 2 giờ |

#### Bảng 3.5. Collection `rental_records` (Hợp đồng thuê phòng điện tử 2 chiều)

| Trường dữ liệu | Kiểu dữ liệu | Bắt buộc | Mô tả |
| :--- | :---: | :---: | :--- |
| `id` *(Document ID)* | String | Có | Mã hợp đồng thuê phòng |
| `roomId`, `roomCode`, `roomTitle`, `buildingName` | String | Có | Thông tin phòng thuộc hợp đồng |
| `landlordId`, `landlordName`, `landlordPhone` | String | Có | Thông tin Bên A (Chủ trọ) |
| `tenantId`, `tenantName`, `tenantPhone` | String | Có | Thông tin Bên B (Khách thuê) |
| `startDate`, `leaseEndDate`, `actualEndDate` | String | Có | Ngày bắt đầu, ngày hết hạn dự kiến và ngày thanh lý thực tế (`dd/MM/yyyy`) |
| `monthlyPrice`, `depositAmount`, `utilitiesInfo` | Number / String | Có | Giá thuê tháng, tiền đặt cọc và điều khoản điện/nước/dịch vụ |
| `status` | String | Có | `PENDING_CONFIRM` \| `ACTIVE` \| `RENEWAL_REQUESTED` \| `CHECKOUT_REQUESTED` \| `COMPLETED` \| `REJECTED` |
| `requestedExtendMonths`, `tenantRequestNote` | Number / String | Không | Số tháng xin gia hạn và ghi chú yêu cầu của khách thuê |
| `confirmedAt`, `createdAt` | Long | Có | Thời điểm ký xác nhận và khởi tạo hợp đồng |

#### Bảng 3.6. Collection `monthly_bills` (Hóa đơn tiền phòng & điện nước hàng tháng)

| Trường dữ liệu | Kiểu dữ liệu | Bắt buộc | Mô tả |
| :--- | :---: | :---: | :--- |
| `id` *(Document ID)* | String | Có | Mã xác định chống trùng kỳ: `BILL_{roomId}_{MM}_{yyyy}` |
| `contractId`, `roomId`, `roomCode`, `buildingName` | String | Có | Tham chiếu hợp đồng và phòng trọ |
| `landlordId`, `tenantId` | String | Có | Tham chiếu Chủ trọ và Khách thuê |
| `billingMonth`, `dueDateStr`, `dueTimestampMillis` | String / Long | Có | Kỳ hóa đơn chuẩn `MM/yyyy`, ngày đến hạn & mốc 00:00:00 |
| `roomPrice` | Number | Có | Tiền thuê phòng cố định tháng |
| `electricOld`, `electricNew`, `electricUnitPrice`, `electricCost` | Number | Có | Chỉ số điện cũ/mới, đơn giá và thành tiền điện |
| `waterUnits`, `waterUnitPrice`, `waterCost` | Number | Có | Số lượng nước (khối/người), đơn giá và thành tiền nước |
| `serviceFee`, `totalAmount` | Number | Có | Phí dịch vụ chung và tổng cộng phải thanh toán |
| `status` | String | Có | `UNPAID` \| `PAID_PENDING_CONFIRM` \| `PAID` |
| `reminderSent`, `lastReminderAt` | Boolean / Long | Không | Trạng thái nhắc hạn tự động (trước 24h, cooldown 20h) |
| `tenantReportedPaidAt`, `landlordConfirmedPaidAt` | Long | Không | Dấu thời gian khách báo chuyển tiền và chủ xác nhận thu đủ |

#### Bảng 3.7. Collection `reports` (Báo cáo vi phạm tin đăng từ Sinh viên)

| Trường dữ liệu | Kiểu dữ liệu | Bắt buộc | Mô tả |
| :--- | :---: | :---: | :--- |
| `id` *(Document ID)* | String | Có | Mã phiếu báo cáo vi phạm |
| `targetRoomId`, `roomId`, `roomTitle`, `roomCode` | String | Có | Thông tin phòng bị báo cáo |
| `landlordId`, `landlordName` | String | Có | Chủ trọ sở hữu bài đăng bị phản ánh |
| `reporterId`, `reporterName`, `reporterPhone` | String | Có | Sinh viên gửi báo cáo vi phạm |
| `reportCategory`, `reportReason` | String | Có | Danh mục vi phạm và nội dung phản ánh chi tiết (≥ 10 ký tự) |
| `status` | String | Có | `PENDING` \| `RESOLVED_WARNED` \| `HIDDEN_ROOM` \| `LANDLORD_FIXED` \| `RESOLVED_CLOSED` \| `DISMISSED` |
| `adminNotes` | String | Không | Ghi chú kết quả xác minh của Quản trị viên |
| `createdAt`, `resolvedAt` | Long | Có | Thời điểm gửi báo cáo và thời điểm Admin xử lý |

#### Bảng 3.8. Collection `notifications` (Thông báo Realtime đa thiết bị)

| Trường dữ liệu | Kiểu dữ liệu | Bắt buộc | Mô tả |
| :--- | :---: | :---: | :--- |
| `id` *(Document ID)* | String | Có | Mã thông báo tự sinh trên Firestore |
| `title`, `message`, `content` | String | Có | Tiêu đề và nội dung thông báo hiển thị trên Android Notification / danh sách |
| `type` | String | Có | Phân loại: `appointment` \| `ROOM_APPROVED` \| `ROOM_REJECTED` \| `GUARANTEE_APPROVED` \| `report` \| `contract` \| `bill` |
| `recipientRole`, `recipientUserId` | String | Có | Vai trò (`TENANT`/`LANDLORD`) và UID người nhận mục tiêu |
| `roomId` | String | Không | Mã phòng liên quan (nếu có) |
| `isRead`, `createdAt` | Boolean / Long | Có | Trạng thái đã đọc và thời gian gửi |

### 3.1.2. Sơ đồ quan hệ dữ liệu (ERD / Cloud Firestore Architecture)

```mermaid
erDiagram
    USERS ||--o| LANDLORDS : "1-1 KYC & Bảo lãnh"
    USERS ||--o{ FAVORITES : "subcollection favorites"
    USERS ||--o{ ROOMS : "sở hữu (landlordId)"
    USERS ||--o{ APPOINTMENTS : "đặt / duyệt lịch"
    USERS ||--o{ RENTAL_RECORDS : "ký hợp đồng 2 chiều"
    USERS ||--o{ REPORTS : "gửi báo cáo vi phạm"
    USERS ||--o{ NOTIFICATIONS : "nhận thông báo Realtime"

    ROOMS ||--o{ FAVORITES : "được yêu thích"
    ROOMS ||--o{ REVIEWS : "subcollection reviews"
    ROOMS ||--o{ APPOINTMENTS : "có lịch xem"
    ROOMS ||--o{ RENTAL_RECORDS : "có hợp đồng thuê"
    ROOMS ||--o{ REPORTS : "bị báo cáo"

    RENTAL_RECORDS ||--o{ MONTHLY_BILLS : "phát sinh hóa đơn tháng"

    USERS {
        string userId PK
        string email
        string fullName
        string phoneNumber
        string role
        string status
        boolean isVerified
        boolean isGuaranteeSigned
    }
    LANDLORDS {
        string landlordId PK
        string cccd
        string gpkd
        string facilities
        string kycStatus
        string guaranteeStatus
    }
    ROOMS {
        string id PK
        string landlordId FK
        string roomCode
        string buildingName
        double price
        double area
        string status
        string moderationStatus
        boolean listingActive
    }
    APPOINTMENTS {
        string id PK
        string bookingCode
        string roomId FK
        string tenantId FK
        string landlordId FK
        long appointmentTimestamp
        string status
    }
    RENTAL_RECORDS {
        string id PK
        string roomId FK
        string landlordId FK
        string tenantId FK
        double monthlyPrice
        double depositAmount
        string status
    }
    MONTHLY_BILLS {
        string id PK
        string contractId FK
        string roomId FK
        string billingMonth
        double totalAmount
        string status
    }
    REPORTS {
        string id PK
        string targetRoomId FK
        string landlordId FK
        string reporterId FK
        string reportCategory
        string status
    }
    NOTIFICATIONS {
        string id PK
        string recipientUserId FK
        string recipientRole
        string type
        boolean isRead
    }
```

*Hình 3.1. Sơ đồ quan hệ dữ liệu (ERD / Cloud Firestore Architecture)*

---

## 3.2. Xây dựng, thiết kế biểu đồ thành phần (Component Diagram)

```mermaid
flowchart TB
    subgraph AndroidApp["Ứng dụng Android Native (com.project.homefinder - Java / MVVM)"]
        direction TB
        UI_Layer["Presentation Layer (MainActivity + 22 Fragments + BottomSheets + Adapters)"]
        VM_Layer["ViewModel Layer (LiveData + State Management)"]
        Repo_Layer["Data & Repository Layer (Auth, Room, Appointment, RentalRecord, MonthlyBill, Report, Market)"]
        Util_Layer["Core Utilities (CloudinaryHelper, ContractPdfExporter, QrCodeGenerator, NetworkMonitor, NotificationHelper)"]
        DI_Layer["Dagger Hilt DI (AppModule, FirebaseModule, RepositoryModule)"]
        UI_Layer --> VM_Layer --> Repo_Layer
        VM_Layer --> Util_Layer
        DI_Layer -.-> VM_Layer
        DI_Layer -.-> Repo_Layer
    end

    subgraph WebAdmin["Cổng Quản trị Web Admin Portal (React 19 + Vite 8 + Tailwind)"]
        direction TB
        Web_UI["App.jsx (4 Tabs: Duyệt tin & Bảo lãnh, Báo cáo vi phạm, Quản trị User, Phân tích CSV)"]
        Web_Svc["firebaseService.js (Realtime onSnapshot Listeners & Write Operations)"]
        Web_UI --> Web_Svc
    end

    subgraph CloudInfra["Hạ tầng Dịch vụ Đám mây (Cloud Services)"]
        FB_Auth["Firebase Authentication (Email/Password & Google Sign-In)"]
        FB_DB["Google Cloud Firestore (8 Collections + 2 Subcollections Realtime)"]
        Cloudinary["Cloudinary Media Cloud CDN (Unsigned Upload & Image Optimization)"]
        GMaps["Google Maps & Location Services API"]
    end

    Repo_Layer --> FB_Auth
    Repo_Layer --> FB_DB
    Util_Layer --> Cloudinary
    UI_Layer --> GMaps
    Web_Svc --> FB_DB
```

*Hình 3.2. Biểu đồ thành phần hệ thống (Component Diagram)*

---

## 3.3. Xây dựng, thiết kế biểu đồ triển khai (Deployment Diagram)

```mermaid
flowchart LR
    subgraph MobileNode["Thiết bị di động Android (API 26 - 34)"]
        APK["RentHub Android App (.apk)<br/>Tenant / Landlord / Admin Quick View<br/>Local SharedPreferences & PDF Downloads"]
    end

    subgraph BrowserNode["Máy tính Quản trị viên (Chrome / Edge / Safari)"]
        SPA["RentHub Web Admin Portal<br/>Vite / React SPA (localhost:5173 hoặc Static Hosting)"]
    end

    subgraph GoogleCloud["Google Cloud Platform / Firebase (renthub-d1cd0)"]
        AuthSvc["Firebase Authentication Service"]
        FirestoreDB[("Cloud Firestore NoSQL<br/>Realtime Sync Engine")]
    end

    subgraph ExternalCloud["Dịch vụ Cloud Bên thứ 3"]
        CDN["Cloudinary Cloud CDN<br/>(cloud_name: qkafpqwk)"]
        MapsAPI["Google Maps Platform"]
    end

    APK -- "HTTPS / TLS (Firebase SDK)" --> AuthSvc
    APK -- "HTTPS / WebSocket (onSnapshot)" --> FirestoreDB
    APK -- "HTTPS Multipart Upload" --> CDN
    APK -- "HTTPS API" --> MapsAPI
    SPA -- "HTTPS / WebSocket (Firebase Web SDK)" --> FirestoreDB
    SPA -- "HTTPS Load Images" --> CDN
```

*Hình 3.3. Biểu đồ triển khai hệ thống (Deployment Diagram)*

---

## 3.4. Thiết kế giao diện (Phân chia chi tiết theo từng Role)

> **Hướng dẫn dán ảnh báo cáo:** Dưới đây là danh sách **toàn bộ các màn hình giao diện cần chụp và dán ảnh**, đã được phân nhóm khoa học theo **4 nhóm vai trò (Role)** bám sát 100% các màn hình thực tế trong ứng dụng Android và Web Admin Portal của dự án RentHub. Tại mỗi mục `[DÁN ẢNH TẠI ĐÂY]`, sinh viên chụp ảnh màn hình thực tế từ máy ảo/điện thoại Android hoặc trình duyệt Web Admin rồi chèn trực tiếp vào văn bản Word.

---

### 3.4.1. Giao diện Chung & Xác thực (Guest / Dùng chung các Role – Mobile App)

#### 3.4.1.1. Màn hình Khởi động (Splash Screen)
- **Tệp giao diện:** `SplashFragment` (`fragment_splash.xml`)
- **Mô tả:** Hiển thị logo thương hiệu RentHub, kiểm tra phiên đăng nhập hiện có và tự động điều hướng tới Onboarding, Đăng nhập hoặc màn hình chính theo đúng vai trò.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH SPLASH SCREEN TẠI ĐÂY]`  
  > *Hình 3.4. Giao diện màn hình khởi động (Splash Screen)*

#### 3.4.1.2. Màn hình Giới thiệu ứng dụng (Onboarding)
- **Tệp giao diện:** `OnboardingFragment` (`fragment_onboarding.xml`)
- **Mô tả:** Giới thiệu các giá trị cốt lõi của RentHub qua slider vuốt ngang (tìm phòng gần trường ĐH, tin đăng kiểm duyệt, đặt lịch xem phòng nhanh) kèm nút Bỏ qua / Bắt đầu.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH ONBOARDING TẠI ĐÂY]`  
  > *Hình 3.5. Giao diện màn hình giới thiệu (Onboarding)*

#### 3.4.1.3. Màn hình Đăng nhập (Login)
- **Tệp giao diện:** `LoginFragment` (`fragment_login.xml`)
- **Mô tả:** Cho phép nhập Email và Mật khẩu, nút đăng nhập nhanh bằng tài khoản Google Sign-In, liên kết Quên mật khẩu và chuyển sang màn hình Đăng ký.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH ĐĂNG NHẬP TẠI ĐÂY]`  
  > *Hình 3.6. Giao diện màn hình Đăng nhập*

#### 3.4.1.4. Màn hình Đăng ký tài khoản (Register)
- **Tệp giao diện:** `RegisterFragment` (`fragment_register.xml`)
- **Mô tả:** Biểu mẫu đăng ký tài khoản mới cho phép chọn vai trò (**Khách thuê / Sinh viên** hoặc **Chủ nhà trọ**), nhập Họ tên, Email, Số điện thoại và Mật khẩu.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH ĐĂNG KÝ TÀI KHOẢN TẠI ĐÂY]`  
  > *Hình 3.7. Giao diện màn hình Đăng ký tài khoản phân vai trò*

#### 3.4.1.5. Luồng Quên mật khẩu, Xác thực OTP & Đặt lại mật khẩu
- **Tệp giao diện:** `ForgotPasswordFragment`, `OtpVerificationFragment`, `ResetPasswordFragment`
- **Mô tả:** Hỗ trợ người dùng khôi phục mật khẩu qua email xác nhận, nhập mã OTP và thiết lập mật khẩu mới.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH QUÊN MẬT KHẨU / XÁC THỰC OTP / ĐẶT LẠI MẬT KHẨU TẠI ĐÂY]`  
  > *Hình 3.8. Giao diện luồng Quên mật khẩu và Đặt lại mật khẩu*

#### 3.4.1.6. Màn hình Chỉnh sửa thông tin cá nhân & Trung tâm Thông báo Realtime
- **Tệp giao diện:** `EditProfileActivity` (`activity_edit_profile.xml`) & `NotificationsFragment` (`fragment_notifications.xml`)
- **Mô tả:** Cho phép cập nhật ảnh đại diện (Cloudinary), họ tên, số điện thoại và xem danh sách thông báo đồng bộ thời gian thực (lịch hẹn, duyệt tin, hợp đồng, hóa đơn, cảnh báo vi phạm).
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH CHỈNH SỬA HỒ SƠ & DANH SÁCH THÔNG BÁO TẠI ĐÂY]`  
  > *Hình 3.9. Giao diện Chỉnh sửa thông tin cá nhân và Trung tâm thông báo Realtime*

---

### 3.4.2. Giao diện Vai trò Khách thuê / Sinh viên (Role `TENANT` – Mobile App)

#### 3.4.2.1. Màn hình Trang chủ Khách thuê (Home)
- **Tệp giao diện:** `HomeFragment` (`fragment_home.xml`)
- **Mô tả:** Hiển thị thanh chọn trường Đại học mốc, thanh tìm kiếm nhanh, các chip danh mục phòng (Phòng trọ, Chung cư mini, Căn hộ, Ở ghép), danh sách phòng nổi bật ngang và phòng gợi ý kèm khoảng cách từ trường học.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH TRANG CHỦ KHÁCH THUÊ (HOME) TẠI ĐÂY]`  
  > *Hình 3.10. Giao diện Trang chủ Khách thuê (Home)*

#### 3.4.2.2. Bottom Sheet Chọn trường Đại học mốc (Đa trường – Đa khu vực)
- **Tệp giao diện:** `LocationSelectBottomSheetFragment` (`bottom_sheet_location_select.xml`)
- **Mô tả:** Cho phép sinh viên chọn trường đại học (HUBT, HUST, NEU, HUCE, FTU, DAV, BA, VNU, UTC, AOF...) để tính lại khoảng cách GPS tới từng phòng trọ.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP BOTTOM SHEET CHỌN TRƯỜNG ĐẠI HỌC MỐC TẠI ĐÂY]`  
  > *Hình 3.11. Giao diện chọn trường Đại học mốc*

#### 3.4.2.3. Màn hình Tìm kiếm & Bộ lọc phòng nâng cao (Search & Filter)
- **Tệp giao diện:** `SearchFragment` (`fragment_search.xml`) & `FilterBottomSheetDialogFragment` (`bottom_sheet_filter.xml`)
- **Mô tả:** Tìm kiếm từ khóa có dấu/không dấu kết hợp bảng bộ lọc nâng cao theo khoảng giá, diện tích, loại hình phòng và danh sách tiện nghi.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH TÌM KIẾM & BOTTOM SHEET BỘ LỌC NÂNG CAO TẠI ĐÂY]`  
  > *Hình 3.12. Giao diện Tìm kiếm và Bộ lọc phòng trọ nâng cao*

#### 3.4.2.4. Màn hình Tìm kiếm trên Bản đồ tương tác (Map Search)
- **Tệp giao diện:** `MapSearchFragment` (`fragment_map_search.xml`)
- **Mô tả:** Hiển thị vị trí các phòng trọ quanh cụm trường học bằng các ghim giá trực quan, hỗ trợ tìm gợi ý địa điểm và thẻ xem trước phòng ngay dưới đáy màn hình.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH BẢN ĐỒ TÌM KIẾM PHÒNG TRỌ TẠI ĐÂY]`  
  > *Hình 3.13. Giao diện Bản đồ tìm kiếm phòng trọ tương tác*

#### 3.4.2.5. Màn hình Chi tiết phòng trọ & Thư viện ảnh toàn màn hình
- **Tệp giao diện:** `RoomDetailFragment` (`fragment_room_detail.xml`) & `ImageGalleryFragment` (`fragment_image_gallery.xml`)
- **Mô tả:** Slider ảnh phòng kèm bộ đếm ảnh, xem ảnh toàn màn hình, thông số diện tích/tầng/sức chứa, bảng chi phí minh bạch (giá thuê, cọc, điện, nước, dịch vụ), tiện nghi, thông tin chủ trọ có tích xanh, đánh giá sao, nút Gọi điện, Lưu yêu thích và Đặt lịch.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH CHI TIẾT PHÒNG TRỌ (PHẦN TRÊN & PHẦN DƯỚI / GALLERY ẢNH) TẠI ĐÂY]`  
  > *Hình 3.14. Giao diện Chi tiết phòng trọ và Thư viện ảnh toàn màn hình*

#### 3.4.2.6. Hộp thoại Đánh giá phòng & Báo cáo tin đăng vi phạm
- **Tệp giao diện:** Dialog trong `RoomDetailFragment`
- **Mô tả:** Cho phép sinh viên đánh giá 1–5 sao kèm nhận xét, hoặc gửi phiếu Báo cáo tin vi phạm theo 5 danh mục lỗi trực tiếp lên Web Admin Portal.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP HỘP THOẠI ĐÁNH GIÁ PHÒNG & BÁO CÁO VI PHẠM TẠI ĐÂY]`  
  > *Hình 3.15. Giao diện Đánh giá phòng trọ và Báo cáo tin đăng vi phạm*

#### 3.4.2.7. Màn hình Đặt lịch hẹn xem phòng (Book Appointment)
- **Tệp giao diện:** `BookAppointmentFragment` (`fragment_book_appointment.xml`)
- **Mô tả:** Cho phép chọn ngày xem, khung giờ hẹn, nhập số người ở dự kiến và lời nhắn gửi chủ trọ.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH ĐẶT LỊCH HẸN XEM PHÒNG TẠI ĐÂY]`  
  > *Hình 3.16. Giao diện Đặt lịch hẹn xem phòng*

#### 3.4.2.8. Màn hình Phòng trọ Yêu thích (Favorites)
- **Tệp giao diện:** `FavoritesFragment` (`fragment_favorites.xml`)
- **Mô tả:** Danh sách các phòng khách thuê đã thả tim lưu lại, hỗ trợ bỏ lưu nhanh hoặc mở chi tiết phòng để so sánh.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH PHÒNG YÊU THÍCH TẠI ĐÂY]`  
  > *Hình 3.17. Giao diện Danh sách phòng trọ yêu thích*

#### 3.4.2.9. Màn hình Lịch hẹn của tôi (Tenant Appointments)
- **Tệp giao diện:** `AppointmentsFragment` (`fragment_appointments.xml`)
- **Mô tả:** Quản lý tất cả lịch hẹn theo trạng thái (Chờ duyệt – kèm bộ đếm tự động hủy sau 2h, Đã xác nhận, Chờ xác nhận hủy, Đã hoàn thành, Đã hủy) cùng thao tác hủy lịch/đánh giá phòng.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH LỊCH HẸN CỦA TÔI (KHÁCH THUÊ) TẠI ĐÂY]`  
  > *Hình 3.18. Giao diện Quản lý lịch hẹn xem phòng của Khách thuê*

#### 3.4.2.10. Màn hình Hồ sơ Khách thuê, Hợp đồng điện tử & Hóa đơn hàng tháng
- **Tệp giao diện:** `TenantProfileFragment` (`fragment_tenant_profile.xml`) & Dialog Hợp đồng / Hóa đơn / Bản PDF xuất ra
- **Mô tả:** Thống kê nhanh dạng Bento (Phòng đã lưu, Lịch hẹn, Hợp đồng & Hóa đơn chưa thanh toán), quản lý ký xác nhận hợp đồng 2 chiều, xin gia hạn/báo trả phòng, xuất hợp đồng PDF có mã QR, báo đã thanh toán hóa đơn hàng tháng, đổi mật khẩu, chuyển chế độ Sáng/Tối và ngôn ngữ.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH HỒ SƠ KHÁCH THUÊ & HỢP ĐỒNG / HÓA ĐƠN / FILE PDF TẠI ĐÂY]`  
  > *Hình 3.19. Giao diện Hồ sơ Khách thuê, Hợp đồng điện tử và Hóa đơn hàng tháng*

---

### 3.4.3. Giao diện Vai trò Chủ nhà trọ (Role `LANDLORD` – Mobile App)

#### 3.4.3.1. Màn hình Bảng điều khiển Tổng quan Chủ trọ (Landlord Dashboard)
- **Tệp giao diện:** `LandlordDashboardFragment` (`fragment_landlord_dashboard.xml`)
- **Mô tả:** Hiển thị lời chào, huy hiệu chính chủ xác minh, tổng số phòng, phòng trống, phòng đang thuê, thanh tiến độ tỷ lệ lấp đầy (%), doanh thu dự kiến tháng, danh sách lịch hẹn chờ duyệt nhanh và lối tắt chức năng.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH DASHBOARD CHỦ TRỌ TẠI ĐÂY]`  
  > *Hình 3.20. Giao diện Bảng điều khiển Tổng quan Chủ trọ (Dashboard)*

#### 3.4.3.2. Danh sách Hợp đồng & Danh sách Khách thuê đang lưu trú
- **Tệp giao diện:** `LandlordContractsBottomSheet` (`bottom_sheet_contracts_list.xml`) & `LandlordTenantsBottomSheet` (`bottom_sheet_tenants_list.xml`)
- **Mô tả:** Hiển thị toàn bộ hợp đồng thuê theo trạng thái (Chờ khách ký, Đang hiệu lực, Xin gia hạn, Báo trả phòng, Đã thanh lý) kèm nút duyệt yêu cầu/xuất PDF và danh sách khách đang thuê.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP BOTTOM SHEET DANH SÁCH HỢP ĐỒNG & KHÁCH THUÊ TẠI ĐÂY]`  
  > *Hình 3.21. Giao diện Danh sách Hợp đồng và Khách thuê của Chủ trọ*

#### 3.4.3.3. Màn hình Quản lý Danh sách Phòng trọ gom nhóm theo Tòa nhà/Cơ sở
- **Tệp giao diện:** `LandlordRoomsFragment` (`fragment_landlord_rooms.xml`)
- **Mô tả:** Gom nhóm phòng theo từng cơ sở (`buildingName`), thanh tìm kiếm nhanh, các chip lọc (Tất cả, Còn trống, Đang thuê, Sắp hết hạn, Bị báo cáo), banner cảnh báo tin vi phạm và nút “+ Đăng phòng mới”.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH QUẢN LÝ PHÒNG TRỌ GOM NHÓM THEO CƠ SỞ TẠI ĐÂY]`  
  > *Hình 3.22. Giao diện Quản lý Danh sách Phòng trọ của Chủ trọ*

#### 3.4.3.4. Màn hình Đăng tin / Chỉnh sửa phòng trọ mới
- **Tệp giao diện:** `LandlordPostRoomFragment` (`fragment_landlord_post_room.xml`)
- **Mô tả:** Biểu mẫu nhập đầy đủ thông số phòng, cơ sở, mã phòng, giá thuê/cọc/điện/nước, tiện nghi, chọn vị trí bản đồ và tải lên nhiều ảnh phòng trực tiếp lên Cloudinary.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH ĐĂNG TIN / CHỈNH SỬA PHÒNG TRỌ TẠI ĐÂY]`  
  > *Hình 3.23. Giao diện Đăng tin và Chỉnh sửa phòng trọ*

#### 3.4.3.5. Bottom Sheet Nhân bản phòng nhanh (Duplicate Room)
- **Tệp giao diện:** `LandlordDuplicateRoomBottomSheet` (`bottom_sheet_landlord_duplicate_room.xml`)
- **Mô tả:** Giúp chủ trọ sao chép nhanh một phòng mẫu thành nhiều phòng mới trong cùng tòa nhà chỉ bằng cách nhập mã phòng mới.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP BOTTOM SHEET NHÂN BẢN PHÒNG NHANH TẠI ĐÂY]`  
  > *Hình 3.24. Giao diện Nhân bản phòng trọ nhanh*

#### 3.4.3.6. Bottom Sheet Xác nhận cho thuê (Lập hợp đồng 2 chiều) & Lịch sử lưu trú
- **Tệp giao diện:** `LandlordConfirmRentalBottomSheet` (`bottom_sheet_landlord_confirm_rental.xml`) & `LandlordRentalHistoryBottomSheet` (`bottom_sheet_rental_history.xml`)
- **Mô tả:** Cho phép chủ trọ nhập thông tin khách thuê, tiền đặt cọc, ngày hết hạn để gửi đề nghị ký hợp đồng 2 chiều; xem toàn bộ lịch sử khách từng thuê phòng.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP BOTTOM SHEET LẬP HỢP ĐỒNG CHO THUÊ & LỊCH SỬ LƯU TRÚ TẠI ĐÂY]`  
  > *Hình 3.25. Giao diện Lập hợp đồng thuê 2 chiều và Lịch sử lưu trú*

#### 3.4.3.7. Bottom Sheet Quản lý Hóa đơn điện nước hàng tháng
- **Tệp giao diện:** `LandlordMonthlyBillsBottomSheet` (`bottom_sheet_landlord_monthly_bills.xml`)
- **Mô tả:** Nhập chỉ số điện cũ – mới, số nước, phí dịch vụ, tự tính tổng tiền phòng tháng `MM/yyyy`, theo dõi trạng thái thanh toán và xác nhận đã thu đủ tiền.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP BOTTOM SHEET HÓA ĐƠN ĐIỆN NƯỚC HÀNG THÁNG TẠI ĐÂY]`  
  > *Hình 3.26. Giao diện Lập và Quản lý Hóa đơn điện nước hàng tháng*

#### 3.4.3.8. Màn hình Quản lý Lịch hẹn xem phòng của Chủ trọ
- **Tệp giao diện:** `LandlordAppointmentsFragment` (`fragment_landlord_appointments.xml`) & `LandlordConfirmAppointmentBottomSheet`
- **Mô tả:** Danh sách yêu cầu xem phòng của sinh viên kèm thông tin trường học, thời gian hẹn, nút Duyệt lịch, Hoàn thành xem phòng, Hủy lịch 2 chiều hoặc chuyển nhanh sang Lập hợp đồng thuê.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH QUẢN LÝ LỊCH HẸN CHỦ TRỌ & BOTTOM SHEET DUYỆT LỊCH TẠI ĐÂY]`  
  > *Hình 3.27. Giao diện Quản lý Lịch hẹn xem phòng của Chủ trọ*

#### 3.4.3.9. Màn hình Khảo sát thị trường & So sánh giá đối thủ (Market Benchmarking)
- **Tệp giao diện:** `LandlordMarketBenchmarkingFragment` (`fragment_landlord_market_benchmarking.xml`)
- **Mô tả:** Chọn cụm trường ĐH khảo sát, xem mức giá trung bình khu vực, giá đề xuất tối ưu, danh sách phòng đối thủ theo bộ lọc/sắp xếp và cập nhật giá phòng trực tiếp.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH KHẢO SÁT THỊ TRƯỜNG & SO SÁNH GIÁ TẠI ĐÂY]`  
  > *Hình 3.28. Giao diện Khảo sát thị trường và So sánh giá đối thủ*

#### 3.4.3.10. Màn hình Hồ sơ Chủ trọ, Trạng thái Bảo lãnh & Mã QR định danh
- **Tệp giao diện:** `LandlordProfileFragment` (`fragment_landlord_profile.xml`)
- **Mô tả:** Hiển thị thông tin tài khoản, số phòng & điểm tín nhiệm, thanh trạng thái **“🛡️ Đã ký kết Bảo lãnh An tâm Cư trú RentHub”**, nộp hồ sơ KYC (CCCD/GPKD), danh sách cơ sở hoạt động và hộp thoại **Mã QR định danh chủ trọ** (ZXing).
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MÀN HÌNH HỒ SƠ CHỦ TRỌ & HỘP THOẠI MÃ QR ĐỊNH DANH / KYC TẠI ĐÂY]`  
  > *Hình 3.29. Giao diện Hồ sơ Chủ trọ, Bảo lãnh An tâm Cư trú và Mã QR định danh*

#### 3.4.3.11. Hộp thoại Xử lý Tin bị báo cáo vi phạm (Landlord Reported Listings)
- **Tệp giao diện:** `LandlordReportedListingsDialog`
- **Mô tả:** Liệt kê các phiếu cảnh cáo hoặc tin bị tạm ẩn từ Admin kèm ghi chú chi tiết, cho phép chủ trọ mở form chỉnh sửa phòng ngay để gửi yêu cầu duyệt lại (`LANDLORD_FIXED`).
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP HỘP THOẠI TIN BỊ BÁO CÁO VI PHẠM CỦA CHỦ TRỌ TẠI ĐÂY]`  
  > *Hình 3.30. Giao diện Danh sách tin bị báo cáo vi phạm cần khắc phục (Chủ trọ)*

---

### 3.4.4. Giao diện Vai trò Quản trị viên (Role `ADMIN` – Web Admin Portal & Mobile App)

#### 3.4.4.1. (Web Admin) Tab 1A – Kiểm duyệt bài đăng phòng trọ
- **Tệp giao diện:** `WEB/src/App.jsx` (`activeTab = 'moderation'`, `moderationSubTab = 'rooms'`)
- **Mô tả:** Hiển thị dạng lưới 3–4 cột tất cả tin đăng đồng bộ Realtime từ Firestore, bộ lọc trạng thái (`Tất cả`, `Chờ duyệt`, `Đã duyệt`, `Đã tạm ẩn`, `Bị từ chối`) cùng các nút Phê Duyệt, Từ Chối, Tạm Ẩn và Mở Lại Tin.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP WEB ADMIN - TAB KIỂM DUYỆT BÀI ĐĂNG PHÒNG TRỌ TẠI ĐÂY]`  
  > *Hình 3.31. Giao diện Web Admin – Kiểm duyệt bài đăng phòng trọ*

#### 3.4.4.2. (Web Admin) Modal Chi tiết kiểm định phòng & Modal Từ chối bài đăng
- **Tệp giao diện:** `WEB/src/App.jsx` (`selectedRoomModal` & `rejectModalRoom`)
- **Mô tả:** Cho phép Admin xem toàn bộ ảnh, giá thuê, diện tích, giá điện/nước, tiện ích trước khi duyệt và nhập lý do từ chối cụ thể gửi thẳng về máy Chủ trọ.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP WEB ADMIN - MODAL CHI TIẾT PHÒNG & MODAL TỪ CHỐI BÀI ĐĂNG TẠI ĐÂY]`  
  > *Hình 3.32. Giao diện Web Admin – Modal Chi tiết kiểm định và Từ chối bài đăng*

#### 3.4.4.3. (Web Admin) Tab 1B – Ký duyệt Bảo lãnh An tâm Cư trú & Xác minh KYC Chủ trọ
- **Tệp giao diện:** `WEB/src/App.jsx` (`activeTab = 'moderation'`, `moderationSubTab = 'kyc_guarantee'`)
- **Mô tả:** Hiển thị banner chính sách Bảo lãnh, danh sách Chủ trọ kèm số CCCD (12 số), GPKD/MST, cơ sở quản lý, khung mô phỏng hiển thị huy hiệu trên Mobile App và nút **“Xác Nhận Ký Kết Bảo Lãnh & Cấp Tích Xanh Cho Chủ Trọ”**.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP WEB ADMIN - TAB KÝ DUYỆT BẢO LÃNH & KYC CHỦ TRỌ TẠI ĐÂY]`  
  > *Hình 3.33. Giao diện Web Admin – Ký duyệt Bảo lãnh An tâm Cư trú và KYC Chủ trọ*

#### 3.4.4.4. (Web Admin) Tab 2 – Xử lý Báo cáo tin vi phạm từ Sinh viên
- **Tệp giao diện:** `WEB/src/App.jsx` (`activeTab = 'reports'`)
- **Mô tả:** Danh sách phiếu báo cáo vi phạm chia theo `Chờ xử lý` / `Lịch sử đã xử lý` / `Tất cả`, hiển thị ảnh & thông tin phòng liên kết ngay trên phiếu cùng 3 nút xử lý: *Cảnh Cáo Chủ Trọ & Buộc Sửa Tin*, *Tạm Ẩn Bài Đăng*, *Bác Bỏ Báo Cáo*.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP WEB ADMIN - TAB XỬ LÝ BÁO CÁO TIN VI PHẠM TẠI ĐÂY]`  
  > *Hình 3.34. Giao diện Web Admin – Xử lý Báo cáo vi phạm tin đăng*

#### 3.4.4.5. (Web Admin) Tab 3 – Quản trị Người dùng & Phân quyền hệ thống
- **Tệp giao diện:** `WEB/src/App.jsx` (`activeTab = 'users'`)
- **Mô tả:** Thanh tìm kiếm theo tên/email/SĐT, bộ lọc vai trò (`Khách thuê`, `Chủ trọ`, `Quản trị viên`), bảng danh sách tài khoản kèm trạng thái Hoạt động/Đã khóa và nút Khóa/Mở Khóa tức thời.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP WEB ADMIN - TAB QUẢN TRỊ NGƯỜI DÙNG TẠI ĐÂY]`  
  > *Hình 3.35. Giao diện Web Admin – Quản trị Người dùng và Phân quyền*

#### 3.4.4.6. (Web Admin) Tab 4 – Phân tích & Báo cáo thống kê thị trường (BI Analytics)
- **Tệp giao diện:** `WEB/src/App.jsx` (`activeTab = 'analytics'`)
- **Mô tả:** 4 thẻ KPI thời gian thực (Tổng phòng, Tỷ lệ duyệt tin, Người dùng hệ thống, Chủ trọ có Bảo lãnh), bảng thống kê mặt bằng giá thuê trung bình & tỷ lệ còn trống theo từng khu vực Hà Nội cùng nút **Xuất Báo Cáo CSV**.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP WEB ADMIN - TAB PHÂN TÍCH & BÁO CÁO THỐNG KÊ TẠI ĐÂY]`  
  > *Hình 3.36. Giao diện Web Admin – Phân tích thị trường và Xuất báo cáo CSV*

#### 3.4.4.7. (Mobile App) Bảng điều khiển giám sát nhanh Admin trên Android
- **Tệp giao diện:** `AdminDashboardFragment` (`fragment_admin_dashboard.xml`)
- **Mô tả:** Màn hình dành cho tài khoản `ADMIN` khi đăng nhập trên ứng dụng Android, cho phép xem nhanh số lượng phòng chờ duyệt, tổng số người dùng theo vai trò, danh sách báo cáo vi phạm Realtime và trạng thái kết nối Firestore.
- **Vị trí dán ảnh:**
  > `[DÁN ẢNH CHỤP MOBILE APP - MÀN HÌNH ADMIN DASHBOARD TRÊN ANDROID TẠI ĐÂY]`  
  > *Hình 3.37. Giao diện Bảng điều khiển nhanh Quản trị viên trên ứng dụng Android*

---

### 3.4.5. Bảng tổng hợp Checklist ảnh giao diện cần dán theo từng Role

**Bảng 3.9.** *Checklist đầy đủ 34 hình giao diện cần chụp và dán vào báo cáo theo từng vai trò*

| Nhóm Role | Mã hình | Tên giao diện cần chụp | Nền tảng | Trạng thái dán |
| :--- | :---: | :--- | :---: | :---: |
| **1. Chung / Guest** | Hình 3.4 | Màn hình Khởi động (`SplashFragment`) | Android | ☐ |
| **1. Chung / Guest** | Hình 3.5 | Màn hình Giới thiệu (`OnboardingFragment`) | Android | ☐ |
| **1. Chung / Guest** | Hình 3.6 | Màn hình Đăng nhập (`LoginFragment`) | Android | ☐ |
| **1. Chung / Guest** | Hình 3.7 | Màn hình Đăng ký phân vai trò (`RegisterFragment`) | Android | ☐ |
| **1. Chung / Guest** | Hình 3.8 | Quên mật khẩu / Xác thực OTP / Đặt lại mật khẩu | Android | ☐ |
| **1. Chung / Guest** | Hình 3.9 | Chỉnh sửa hồ sơ (`EditProfileActivity`) & Thông báo (`NotificationsFragment`) | Android | ☐ |
| **2. Khách thuê (`TENANT`)** | Hình 3.10 | Trang chủ Khách thuê (`HomeFragment`) | Android | ☐ |
| **2. Khách thuê (`TENANT`)** | Hình 3.11 | Chọn trường Đại học mốc (`LocationSelectBottomSheet`) | Android | ☐ |
| **2. Khách thuê (`TENANT`)** | Hình 3.12 | Tìm kiếm & Bộ lọc nâng cao (`SearchFragment` + `FilterBottomSheet`) | Android | ☐ |
| **2. Khách thuê (`TENANT`)** | Hình 3.13 | Bản đồ tìm kiếm phòng trọ (`MapSearchFragment`) | Android | ☐ |
| **2. Khách thuê (`TENANT`)** | Hình 3.14 | Chi tiết phòng trọ (`RoomDetailFragment`) & Gallery toàn màn hình | Android | ☐ |
| **2. Khách thuê (`TENANT`)** | Hình 3.15 | Hộp thoại Đánh giá phòng & Báo cáo tin vi phạm | Android | ☐ |
| **2. Khách thuê (`TENANT`)** | Hình 3.16 | Đặt lịch hẹn xem phòng (`BookAppointmentFragment`) | Android | ☐ |
| **2. Khách thuê (`TENANT`)** | Hình 3.17 | Danh sách phòng Yêu thích (`FavoritesFragment`) | Android | ☐ |
| **2. Khách thuê (`TENANT`)** | Hình 3.18 | Lịch hẹn xem phòng của tôi (`AppointmentsFragment`) | Android | ☐ |
| **2. Khách thuê (`TENANT`)** | Hình 3.19 | Hồ sơ Khách thuê, Hợp đồng điện tử, Hóa đơn & Bản PDF xuất ra | Android | ☐ |
| **3. Chủ trọ (`LANDLORD`)** | Hình 3.20 | Bảng điều khiển Tổng quan Chủ trọ (`LandlordDashboardFragment`) | Android | ☐ |
| **3. Chủ trọ (`LANDLORD`)** | Hình 3.21 | Danh sách Hợp đồng & Danh sách Khách thuê (Bottom Sheets) | Android | ☐ |
| **3. Chủ trọ (`LANDLORD`)** | Hình 3.22 | Quản lý Danh sách Phòng gom nhóm theo cơ sở (`LandlordRoomsFragment`) | Android | ☐ |
| **3. Chủ trọ (`LANDLORD`)** | Hình 3.23 | Đăng tin / Chỉnh sửa phòng trọ (`LandlordPostRoomFragment`) | Android | ☐ |
| **3. Chủ trọ (`LANDLORD`)** | Hình 3.24 | Nhân bản phòng nhanh (`LandlordDuplicateRoomBottomSheet`) | Android | ☐ |
| **3. Chủ trọ (`LANDLORD`)** | Hình 3.25 | Lập hợp đồng thuê 2 chiều & Lịch sử lưu trú | Android | ☐ |
| **3. Chủ trọ (`LANDLORD`)** | Hình 3.26 | Lập & Quản lý Hóa đơn điện nước hàng tháng | Android | ☐ |
| **3. Chủ trọ (`LANDLORD`)** | Hình 3.27 | Quản lý Lịch hẹn Chủ trọ & Bottom Sheet xác nhận lịch | Android | ☐ |
| **3. Chủ trọ (`LANDLORD`)** | Hình 3.28 | Khảo sát thị trường & So sánh giá đối thủ (`MarketBenchmarking`) | Android | ☐ |
| **3. Chủ trọ (`LANDLORD`)** | Hình 3.29 | Hồ sơ Chủ trọ, Huy hiệu Bảo lãnh, KYC & Mã QR định danh | Android | ☐ |
| **3. Chủ trọ (`LANDLORD`)** | Hình 3.30 | Hộp thoại Tin bị báo cáo vi phạm cần khắc phục | Android | ☐ |
| **4. Quản trị viên (`ADMIN`)** | Hình 3.31 | Tab 1A – Kiểm duyệt bài đăng phòng trọ | Web Admin | ☐ |
| **4. Quản trị viên (`ADMIN`)** | Hình 3.32 | Modal Chi tiết kiểm định phòng & Modal Từ chối bài đăng | Web Admin | ☐ |
| **4. Quản trị viên (`ADMIN`)** | Hình 3.33 | Tab 1B – Ký duyệt Bảo lãnh An tâm Cư trú & KYC Chủ trọ | Web Admin | ☐ |
| **4. Quản trị viên (`ADMIN`)** | Hình 3.34 | Tab 2 – Xử lý Báo cáo tin vi phạm từ Sinh viên | Web Admin | ☐ |
| **4. Quản trị viên (`ADMIN`)** | Hình 3.35 | Tab 3 – Quản trị Người dùng & Khóa/Mở khóa tài khoản | Web Admin | ☐ |
| **4. Quản trị viên (`ADMIN`)** | Hình 3.36 | Tab 4 – Phân tích thống kê thị trường & Xuất báo cáo CSV | Web Admin | ☐ |
| **4. Quản trị viên (`ADMIN`)** | Hình 3.37 | Bảng điều khiển giám sát nhanh Admin trên Mobile (`AdminDashboardFragment`) | Android | ☐ |

---

# CHƯƠNG IV: CÀI ĐẶT VÀ CHẠY KIỂM THỬ

## 4.1. Cài đặt

### 4.1.1. Các công cụ và môi trường cần cài đặt
- **Đối với phân hệ Ứng dụng Android (`App/BT_nhom`):**
  - **Android Studio** phiên bản mới nhất hỗ trợ Android Gradle Plugin `9.4.1`.
  - **JDK (Java Development Kit):** Phiên bản **Java 11** trở lên.
  - **Android SDK:** `minSdk = 26` (Android 8.0), `targetSdk = 34` (Android 14), `compileSdk = 37`.
  - Thiết bị thật Android hoặc máy ảo **Android Emulator (AVD)** có Google Play Services.
- **Đối với phân hệ Cổng Quản trị Web (`WEB`):**
  - **Node.js** phiên bản 18 LTS trở lên và trình quản lý gói **npm**.
  - Trình duyệt Web hiện đại (Google Chrome / Microsoft Edge).
- **Công cụ quản lý mã nguồn & Hạ tầng Cloud:**
  - **Git** để đồng bộ mã nguồn.
  - Dự án **Firebase** (`renthub-d1cd0`) đã kích hoạt Firebase Authentication & Cloud Firestore (tệp `app/google-services.json` cho Android và cấu hình trong `WEB/src/firebase.js` cho Web).
  - Tài khoản **Cloudinary** đã cấu hình Unsigned Upload Preset (`cloud_name = qkafpqwk`, `preset = renthub_preset`).

### 4.1.2. Chạy các thao tác để cài đặt và khởi chạy chương trình

#### Phần A: Cài đặt và chạy Ứng dụng Android (Mobile App)
1. **Sao chép mã nguồn dự án:**
   ```bash
   git clone <đường-dẫn-repository-nhóm-1>
   cd Nhom_1
   ```
2. **Mở dự án Android:** Mở thư mục `App/BT_nhom` bằng Android Studio.
3. **Kiểm tra cấu hình Firebase:** Đảm bảo tệp `App/BT_nhom/app/google-services.json` đã được đặt đúng thư mục module `app`.
4. **Đồng bộ Gradle & Build ứng dụng:** Chọn **Sync Project with Gradle Files**, sau đó chạy lệnh build kiểm tra:
   ```bash
   cd App/BT_nhom
   ./gradlew assembleDebug
   ```
5. **Chạy ứng dụng:** Kết nối thiết bị Android hoặc khởi động Emulator rồi nhấn **Run (Shift + F10)** để cài đặt ứng dụng `com.project.homefinder`.

#### Phần B: Cài đặt và chạy Cổng Quản trị Web Admin Portal
1. **Di chuyển vào thư mục `WEB` và cài đặt các gói phụ thuộc:**
   ```bash
   cd WEB
   npm install
   ```
2. **Khởi động máy chủ phát triển (Vite Dev Server):**
   ```bash
   npm run dev -- --host
   ```
   *(Hoặc nhấp đúp trực tiếp tệp kịch bản tự động `WEB/start_web_admin.bat` trên Windows).*
3. **Truy cập giao diện quản trị:** Mở trình duyệt tại địa chỉ **`http://localhost:5173`**. Hệ thống tự động kết nối Live Realtime tới Firebase Cloud Firestore (`renthub-d1cd0`).
4. **Đóng gói bản phát hành (Production Build):**
   ```bash
   npm run build
   ```

---

## 4.2. Kiểm thử

### 4.2.1. Tổng hợp kết quả kiểm thử tự động (Unit Test với JUnit 4)
Dự án Android đã xây dựng **26 bộ Unit Test tự động** trong thư mục `App/BT_nhom/app/src/test` bằng JUnit 4.13.2 để kiểm chứng toàn bộ nghiệp vụ lõi, chạy bằng lệnh `./gradlew testDebugUnitTest`.

**Bảng 4.1.** *Danh mục các nhóm Unit Test tự động tiêu biểu trong dự án RentHub*

| STT | Tên lớp kiểm thử (Unit Test Suite) | Phạm vi nghiệp vụ được kiểm chứng | Kết quả |
| :-: | :--- | :--- | :---: |
| 1 | `AdminLoginRoutingTest` | Phân luồng đăng nhập & điều hướng theo vai trò `TENANT` / `LANDLORD` / `ADMIN` | Pass |
| 2 | `DistanceCalculationTest` & `VietnameseTextUtilsTest` | Tính khoảng cách GPS Haversine và tìm kiếm tiếng Việt không dấu/có dấu | Pass |
| 3 | `RoomListingFilterTest` & `TenantMapSearchLogicTest` | Lọc phòng đa tiêu chí (`FilterCriteria`), ẩn phòng chưa duyệt/đã thuê, tìm kiếm trên bản đồ | Pass |
| 4 | `TenantAppointmentBookingTest` & `LandlordConfirmAppointmentTest` | Quy trình đặt lịch xem phòng, kiểm tra ràng buộc thời gian, xác nhận lịch hẹn | Pass |
| 5 | `AppointmentAutoExpireTest` & `AppointmentCancellationAndRentedRoomTest` | Tự động hủy lịch `pending` quá 2 giờ; quy tắc yêu cầu hủy 2 chiều trước giờ hẹn ≥ 2 giờ | Pass |
| 6 | `RentalContractLifecycleTest` & `LandlordRentalAndDuplicateTest` | Vòng đời hợp đồng 2 chiều (`PENDING_CONFIRM` → `ACTIVE` → `RENEWAL`/`CHECKOUT` → `COMPLETED`) & nhân bản phòng | Pass |
| 7 | `MonthlyBillCalculationAndReminderTest` | Tính tiền điện/nước/tổng hóa đơn, chống trùng mã kỳ `MM/yyyy`, chu kỳ nhắc hạn 24h | Pass |
| 8 | `ViolationReportAndLandlordBookingGuardTest` | Gửi báo cáo vi phạm (≥ 10 ký tự), vòng đời trạng thái báo cáo, chặn chủ trọ tự đặt phòng của mình | Pass |
| 9 | `LandlordDashboardTest`, `LandlordRoomsTest`, `LandlordMarketBenchmarkingTest`, `LandlordPostRoomTest`, `LandlordProfileTest`, `LandlordRoomBusinessConstraintsTest` | Toàn bộ nghiệp vụ thống kê Dashboard, quản lý phòng gom nhóm, định giá đối thủ và ràng buộc không xóa phòng đang thuê | Pass |
| 10 | `TenantProfileTest`, `NetworkMonitorTest`, `UnifiedDataConsistencyTest`, `AppUtilsTest` | Hồ sơ khách thuê, giám sát trạng thái mạng Offline/Online và đồng nhất cấu trúc dữ liệu Mobile – Web | Pass |

---

### 4.2.2. Test Cases chức năng Đăng ký & Đăng nhập phân quyền

**Bảng 4.2.** *Test Cases kiểm thử Đăng ký và Đăng nhập phân quyền*

| STT | Test Cases | Expected Result | Date | Dữ liệu đầu vào (DLĐV) | Tester | Result | Pass/Fail |
| :-: | :--- | :--- | :---: | :--- | :--- | :--- | :---: |
| 1 | Đăng ký tài khoản mới với đầy đủ thông tin hợp lệ (Role `TENANT`) | Tạo tài khoản Firebase Auth & Firestore `users`, điều hướng vào Trang chủ Khách thuê | 20/11/2026 | Họ tên: Nguyễn Văn A; Email: `sv01@hubt.edu.vn`; SĐT: `0987654321`; MK: `12345678`; Role: Khách thuê | Nhóm 1 | Đăng ký thành công, vào màn hình `HomeFragment` | Pass |
| 2 | Đăng ký bỏ trống Email hoặc Mật khẩu dưới 6 ký tự | Hiển thị thông báo lỗi hợp lệ tại trường sai, không gọi tạo tài khoản | 20/11/2026 | Email: *(trống)*; MK: `123` | Nhóm 1 | Báo lỗi định dạng email & mật khẩu tối thiểu 6 ký tự | Pass |
| 3 | Đăng nhập tài khoản Chủ trọ (`LANDLORD`) đúng thông tin | Xác thực thành công và tự động điều hướng vào `LandlordDashboardFragment` | 20/11/2026 | Tài khoản Chủ trọ hợp lệ | Nhóm 1 | Vào đúng Dashboard Chủ trọ, đồng bộ dữ liệu phòng | Pass |
| 4 | Đăng nhập tài khoản đã bị Admin khóa (`status = BANNED`) | Chặn đăng nhập, tự động đăng xuất và thông báo tài khoản bị khóa | 20/11/2026 | Tài khoản có `status = "BANNED"` | Nhóm 1 | Chặn truy cập và hiển thị cảnh báo đúng yêu cầu | Pass |
| 5 | Đăng nhập bằng tài khoản Google Sign-In | Lấy thông tin Google, đồng bộ hồ sơ Firestore và điều hướng theo vai trò | 20/11/2026 | Tài khoản Google hợp lệ trên thiết bị | Nhóm 1 | Đăng nhập thành công, hiển thị đúng tên và avatar | Pass |

---

### 4.2.3. Test Cases chức năng Tìm kiếm, Chọn trường ĐH, Lọc & Bản đồ (`TENANT`)

**Bảng 4.3.** *Test Cases kiểm thử Tìm kiếm, Lọc nâng cao và Bản đồ*

| STT | Test Cases | Expected Result | Date | Dữ liệu đầu vào (DLĐV) | Tester | Result | Pass/Fail |
| :-: | :--- | :--- | :---: | :--- | :--- | :--- | :---: |
| 1 | Chọn trường Đại học mốc (VD: HUBT → HUST) | Tính lại khoảng cách (m/km) của danh sách phòng theo tọa độ trường mới | 21/11/2026 | Chọn mốc `HUST - ĐH Bách Khoa Hà Nội` | Nhóm 1 | Nhãn khoảng cách cập nhật chính xác theo Haversine | Pass |
| 2 | Tìm kiếm từ khóa tiếng Việt không dấu | Trả về đúng các phòng có tiêu đề/địa chỉ khớp không phân biệt dấu | 21/11/2026 | Từ khóa: `"vinh tuy"` | Nhóm 1 | Hiển thị đầy đủ các phòng tại khu vực Vĩnh Tuy | Pass |
| 3 | Lọc nâng cao kết hợp khoảng giá, loại phòng và tiện nghi | Chỉ hiển thị phòng `APPROVED` & `AVAILABLE` thỏa mãn đồng thời mọi tiêu chí | 21/11/2026 | Giá: 2–3.5 tr; Loại: `PHONG_TRO`; Tiện ích: Điều hòa, Nóng lạnh | Nhóm 1 | Lọc chính xác, không hiển thị phòng đang chờ duyệt/đã ẩn | Pass |
| 4 | Xem vị trí phòng trên Bản đồ tương tác (`MapSearchFragment`) | Hiển thị các ghim giá phòng trên bản đồ; chạm ghim mở thẻ xem trước & đi tới chi tiết | 21/11/2026 | Chuyển tab Bản đồ, chọn 1 ghim phòng | Nhóm 1 | Thẻ xem trước hiển thị đúng thông tin và mở `RoomDetailFragment` | Pass |

---

### 4.2.4. Test Cases chức năng Đặt lịch hẹn & Quản lý lịch hẹn 2 chiều

**Bảng 4.4.** *Test Cases kiểm thử Đặt lịch hẹn xem phòng 2 chiều*

| STT | Test Cases | Expected Result | Date | Dữ liệu đầu vào (DLĐV) | Tester | Result | Pass/Fail |
| :-: | :--- | :--- | :---: | :--- | :--- | :--- | :---: |
| 1 | Khách thuê đặt lịch xem phòng trống ở thời điểm tương lai | Sinh mã `#LH-xxxx`, lưu trạng thái `pending`, gửi thông báo Realtime tới Chủ trọ | 22/11/2026 | Ngày mai, 15:30, ghi chú “Xem sau ca 2” | Nhóm 1 | Tạo lịch thành công, máy Chủ trọ nhận thông báo ngay | Pass |
| 2 | Chủ trọ duyệt lịch hẹn (`pending` → `confirmed`) | Cập nhật trạng thái `confirmed` và gửi thông báo xác nhận tới Khách thuê | 22/11/2026 | Nhấn “Duyệt lịch hẹn” trên `LandlordAppointments` | Nhóm 1 | Trạng thái đồng bộ tức thời trên cả 2 thiết bị | Pass |
| 3 | Yêu cầu hủy lịch đã xác nhận khi còn dưới 2 giờ trước giờ hẹn | Hệ thống từ chối hủy và thông báo quy định tối thiểu 2 giờ | 22/11/2026 | Lịch `confirmed` còn 45 phút tới giờ hẹn | Nhóm 1 | Chặn hủy đúng quy tắc, gợi ý gọi điện trực tiếp | Pass |
| 4 | Yêu cầu hủy lịch đã xác nhận trước ≥ 2 giờ và bên kia xác nhận | Chuyển `confirmed` → `cancel_requested` → `cancelled` kèm lý do (≥ 5 ký tự) | 22/11/2026 | Lý do: “Bận lịch thi đột xuất” (trước 5 giờ) | Nhóm 1 | Hoàn tất quy trình hủy xác nhận 2 chiều | Pass |
| 5 | Tự động hủy lịch `pending` quá 2 giờ chưa được chủ trọ duyệt | Hệ thống tự động chuyển trạng thái sang `cancelled` (`cancelRequestedBy = SYSTEM`) | 22/11/2026 | Lịch `pending` tạo quá 120 phút | Nhóm 1 | Tự động hủy và hiển thị lý do quá hạn duyệt | Pass |

---

### 4.2.5. Test Cases chức năng Đăng phòng, Hợp đồng điện tử & Hóa đơn (`LANDLORD`)

**Bảng 4.5.** *Test Cases kiểm thử phân hệ Chủ nhà trọ*

| STT | Test Cases | Expected Result | Date | Dữ liệu đầu vào (DLĐV) | Tester | Result | Pass/Fail |
| :-: | :--- | :--- | :---: | :--- | :--- | :--- | :---: |
| 1 | Đăng tin phòng mới kèm ảnh thực tế | Upload ảnh lên Cloudinary thành công, lưu phòng với `moderationStatus = PENDING_REVIEW` | 23/11/2026 | Cơ sở Vĩnh Tuy, `P.305`, 3.2 tr, 22m², 3 ảnh | Nhóm 1 | Phòng hiển thị chờ duyệt trên App & Web Admin Portal | Pass |
| 2 | Nhân bản phòng nhanh trong cùng tòa nhà | Sao chép tiện ích, giá, địa chỉ và ảnh sang mã phòng mới không trùng lặp | 23/11/2026 | Nhân bản `P.305` → `P.306` | Nhóm 1 | Tạo nhanh `P.306` thành công | Pass |
| 3 | Lập hợp đồng 2 chiều & Khách thuê xác nhận ký | Hợp đồng `PENDING_CONFIRM` → `ACTIVE`; phòng tự chuyển `RENTED`; xuất được file PDF có QR | 23/11/2026 | Cọc 3.2 tr, thời hạn 6 tháng; Khách bấm Ký & Xuất PDF | Nhóm 1 | Đồng bộ 2 chiều chuẩn xác, file PDF lưu tại `Downloads/RentHub/` | Pass |
| 4 | Lập hóa đơn điện nước tháng `11/2026` & xác nhận thanh toán 2 chiều | Tự tính tiền điện/nước/tổng; chống trùng kỳ; chuyển `UNPAID` → `PAID_PENDING_CONFIRM` → `PAID` | 23/11/2026 | Điện: 100→150 kWh (3.800đ); Nước: 100.000đ | Nhóm 1 | Tổng tiền tính chính xác, trạng thái đồng bộ 2 bên | Pass |
| 5 | Thử xóa phòng đang ở trạng thái cho thuê (`RENTED`) | Chặn xóa và cảnh báo cần thanh lý hợp đồng trước | 23/11/2026 | Chọn Xóa trên phòng đang có hợp đồng `ACTIVE` | Nhóm 1 | Chặn xóa thành công, bảo vệ toàn vẹn dữ liệu | Pass |

---

### 4.2.6. Test Cases chức năng Kiểm duyệt, Bảo lãnh KYC, Báo cáo & Quản trị User (`ADMIN`)

**Bảng 4.6.** *Test Cases kiểm thử Web Admin Portal (Đồng bộ Realtime với Mobile App)*

| STT | Test Cases | Expected Result | Date | Dữ liệu đầu vào (DLĐV) | Tester | Result | Pass/Fail |
| :-: | :--- | :--- | :---: | :--- | :--- | :--- | :---: |
| 1 | Admin phê duyệt bài đăng phòng chờ duyệt | Cập nhật `APPROVED`, bài đăng hiển thị công khai trên App Khách thuê & báo Chủ trọ | 24/11/2026 | Nhấn “Phê Duyệt” phòng `P.305` | Nhóm 1 | Đồng bộ Realtime < 2s lên cả App Khách thuê & Chủ trọ | Pass |
| 2 | Admin từ chối bài đăng kèm lý do (và trường hợp bỏ trống lý do) | Bỏ trống lý do sẽ cảnh báo; nhập lý do sẽ lưu `REJECTED` + gửi lý do về máy Chủ trọ | 24/11/2026 | Lý do: “Thiếu ảnh nhà vệ sinh và giá điện” | Nhóm 1 | Hiển thị lý do từ chối rõ ràng trên cả Web & App | Pass |
| 3 | Admin ký duyệt Bảo lãnh An tâm Cư trú & KYC cho Chủ trọ | Cập nhật `isVerified = true`, `isGuaranteeSigned = true`; App Chủ trọ sáng thanh Bảo lãnh & tích xanh | 24/11/2026 | Nhấn “Xác Nhận Ký Kết Bảo Lãnh” cho chủ trọ hợp lệ | Nhóm 1 | Huy hiệu tích xanh bật ngay trên `LandlordProfileFragment` | Pass |
| 4 | Xử lý báo cáo vi phạm từ sinh viên (Tạm ẩn bài đăng) | Report chuyển `HIDDEN_ROOM`, phòng chuyển `HIDDEN`, gửi thông báo tới cả Chủ trọ và Sinh viên | 24/11/2026 | Chọn “Tạm Ẩn Bài Đăng” trên phiếu báo cáo mới | Nhóm 1 | Phòng biến mất khỏi App Khách thuê, Chủ trọ nhận cảnh báo | Pass |
| 5 | Khóa / Mở khóa tài khoản người dùng & Xuất báo cáo thống kê CSV | Trạng thái chuyển `BANNED`/`ACTIVE` tức thời; tải xuống tệp `RentHub_Bao_Cao_Thi_Truong_Live.csv` | 24/11/2026 | Nhấn Khóa 1 tài khoản `TENANT`; nhấn Xuất CSV ở Tab 4 | Nhóm 1 | Tài khoản bị khóa tức thời; tệp CSV xuất đủ số liệu khu vực | Pass |

---

### 4.2.7. Test Cases kiểm thử Giao diện, Đa chế độ & Kết nối mạng

**Bảng 4.7.** *Test Cases kiểm thử Giao diện và Xử lý ngoại tuyến*

| STT | Test Cases | Expected Result | Date | Dữ liệu đầu vào (DLĐV) | Tester | Result | Pass/Fail |
| :-: | :--- | :--- | :---: | :--- | :--- | :--- | :---: |
| 1 | Kiểm tra chuyển đổi chế độ Sáng / Tối (Light / Dark Mode) và Ngôn ngữ (VI / EN) | Giao diện chuyển màu sắc/ngôn ngữ đồng bộ, không mất chữ hay vỡ bố cục | 24/11/2026 | Đổi cài đặt trong `TenantProfileFragment` | Nhóm 1 | Áp dụng mượt mà và lưu bền vững qua `SharedPreferences` | Pass |
| 2 | Kiểm tra ngắt kết nối Internet (Offline Banner) trên Android | Thanh cảnh báo mất mạng hiện tức thời; khi bật lại mạng hiện thông báo đã kết nối lại | 24/11/2026 | Tắt/bật Wi-Fi trên thiết bị thử nghiệm | Nhóm 1 | `NetworkMonitor` phát hiện và phản hồi chính xác | Pass |
| 3 | Kiểm tra độ tương thích Responsive của Web Admin Portal | Lưới phòng co giãn 1–4 cột, bảng dữ liệu cuộn ngang mượt trên các kích thước màn hình | 24/11/2026 | Kiểm tra ở độ rộng 1920px, 1366px và 1024px | Nhóm 1 | Giao diện hiển thị rõ ràng, không tràn khung | Pass |

---

# KẾT LUẬN

## Những điều đã làm được
Sau quá trình nghiên cứu, phân tích, thiết kế và triển khai thực tế, nhóm đã hoàn thiện hệ thống **RentHub** đáp ứng đầy đủ các mục tiêu đặt ra của đồ án:
- **Hoàn thiện đầy đủ tài liệu phân tích thiết kế hướng đối tượng (UML & CSDL):** Xây dựng hệ thống biểu đồ Use case tổng quát/phân rã, bảng đặc tả chi tiết, biểu đồ hoạt động, biểu đồ trạng thái cho 5 vòng đời nghiệp vụ cốt lõi, biểu đồ tuần tự chuẩn MVVM, biểu đồ lớp, mô hình CSDL NoSQL Cloud Firestore, biểu đồ thành phần và biểu đồ triển khai.
- **Triển khai thành công hệ sinh thái đa nền tảng đồng bộ Realtime:**
  - **Ứng dụng Android Native (Java + MVVM + Dagger Hilt + Jetpack Navigation):** Phục vụ đầy đủ 2 phân hệ lớn là **Khách thuê (`TENANT`)** (chọn trường ĐH mốc, tìm kiếm tiếng Việt, lọc đa tiêu chí, bản đồ GPS, yêu thích, đặt lịch hẹn 2 chiều, đánh giá, báo cáo vi phạm, xác nhận hợp đồng, thanh toán hóa đơn) và **Chủ nhà trọ (`LANDLORD`)** (Dashboard thống kê, quản lý phòng gom nhóm theo cơ sở, đăng/sửa/nhân bản phòng kèm upload Cloudinary, quản lý lịch hẹn, hợp đồng điện tử 2 chiều xuất PDF kèm mã QR, hóa đơn điện nước tự động nhắc hạn 24h, khảo sát giá thị trường đối thủ, mã QR định danh & hồ sơ KYC Bảo lãnh).
  - **Cổng Quản trị Web Admin Portal (React 19 + Vite + Tailwind CSS):** Kết nối Live Realtime 100% với Firebase Cloud Firestore, hoàn thiện 4 phân hệ nghiệp vụ: Kiểm duyệt bài đăng phòng, Ký duyệt Bảo lãnh An tâm Cư trú & KYC Chủ trọ, Xử lý Báo cáo vi phạm từ sinh viên, Quản trị người dùng (Khóa/Mở khóa) và Phân tích thống kê thị trường xuất CSV.
- **Đảm bảo chất lượng bằng kiểm thử tự động & thủ công:** Đạt kết quả Pass trên **26 bộ Unit Test (JUnit)** cùng hệ thống Test Cases kiểm thử chức năng và giao diện.

## Hạn chế còn tồn tại
- Chức năng thanh toán hóa đơn tiền phòng hàng tháng hiện dừng ở mức đối chiếu xác nhận 2 chiều, chưa tích hợp cổng thanh toán trực tuyến tự động (VietQR động / VNPay / MoMo).
- Ứng dụng di động hiện chỉ hỗ trợ nền tảng Android, chưa xây dựng phiên bản cho hệ điều hành iOS.
- Chức năng trò chuyện (Chat) trực tiếp trong ứng dụng giữa Khách thuê và Chủ trọ chưa được tích hợp (hiện liên hệ qua gọi điện trực tiếp và ghi chú đặt lịch).

## Hướng phát triển trong tương lai
- Tích hợp thanh toán tự động qua **VietQR / VNPay / MoMo** với webhook tự động đối soát gạch nợ hóa đơn hàng tháng.
- Bổ sung tính năng **Chat thời gian thực** giữa sinh viên và chủ nhà trọ ngay trong ứng dụng.
- Mở rộng thuật toán gợi ý phòng thông minh (Recommendation Engine) và định giá phòng bằng Machine Learning dựa trên lịch sử giao dịch thực tế.
- Phát triển phiên bản ứng dụng cho hệ điều hành **iOS** và mở rộng phạm vi địa lý sang các thành phố lớn khác (TP. Hồ Chí Minh, Đà Nẵng, Hải Phòng).

---

# TÀI LIỆU THAM KHẢO

[1] Nguyễn Tấn Dũng, *Phân tích và thiết kế hệ thống thông tin theo hướng tiếp cận hiện đại*, Nhà xuất bản Thống kê, 2020.  
[2] Đỗ Quốc Bảo, *Giới thiệu mô hình UML và áp dụng trong thiết kế hệ thống phần mềm*, Nhà xuất bản Thông tin và Truyền thông, 2017.  
[3] Google Developers, *Android Developers Documentation – Guide to App Architecture (MVVM, LiveData, ViewModel, Navigation)*, [Trực tuyến]. Có tại: https://developer.android.com/topic/architecture [Truy cập: 11/2026].  
[4] Google Developers, *Dependency Injection with Hilt on Android*, [Trực tuyến]. Có tại: https://developer.android.com/training/dependency-injection/hilt-android [Truy cập: 11/2026].  
[5] Firebase / Google Cloud, *Cloud Firestore & Firebase Authentication Documentation*, [Trực tuyến]. Có tại: https://firebase.google.com/docs/firestore [Truy cập: 11/2026].  
[6] Cloudinary Ltd., *Cloudinary Android SDK & Media Optimization Documentation*, [Trực tuyến]. Có tại: https://cloudinary.com/documentation/android_integration [Truy cập: 11/2026].  
[7] Google Maps Platform, *Maps SDK for Android Documentation*, [Trực tuyến]. Có tại: https://developers.google.com/maps/documentation/android-sdk [Truy cập: 11/2026].  
[8] Meta Open Source, *React 19 Documentation*, [Trực tuyến]. Có tại: https://react.dev/ [Truy cập: 11/2026].  
[9] Vite Team, *Vite Next Generation Frontend Tooling Documentation*, [Trực tuyến]. Có tại: https://vite.dev/guide/ [Truy cập: 11/2026].  
[10] Material Design, *Material Design 3 Guidelines for Android*, [Trực tuyến]. Có tại: https://m3.material.io/ [Truy cập: 11/2026].
