---
description: "Quy chuẩn phát triển: Think Before Coding, Quy trình 4 Phase và Quy định ngôn ngữ"
globs: "**/*"
always_on: true
---

# Antigravity Rules - Quy Chuẩn Phát Triển Dự Án

Tài liệu này định nghĩa các nguyên tắc phát triển và quy trình làm việc bắt buộc áp dụng cho Agent và lập trình viên trong toàn bộ dự án.

---

## 1. Nguyên Tắc Cốt Lõi: "Think Before Coding"
* **Bắt buộc phân tích kỹ lưỡng trước khi viết bất kỳ dòng code nào.**
* Tuyệt đối không viết code ngay khi vừa nhận yêu cầu mà chưa hiểu rõ bối cảnh.
* Phải đọc hiểu cấu trúc dự án hiện tại, kiểm tra các file liên quan (`Model`, `Repository`, `ViewModel`, `Activity`/`Fragment`, `Layout XML`, `build.gradle`, v.v.).
* Đánh giá tác động (Impact Analysis): Xem việc thay đổi hoặc thêm mới có ảnh hưởng hay gây breaking changes tới các module hoặc màn hình khác hay không.
* Xác định rõ ràng giải pháp tối ưu và kiến trúc phù hợp trước khi thao tác file.

---

## 2. Quy Trình 4 Giai Đoạn Bắt Buộc (Phases 0 - 3)

Mọi tác vụ kỹ thuật, từ thêm tính năng, tái cấu trúc đến sửa lỗi, đều phải tuân thủ nghiêm ngặt theo đúng 4 giai đoạn tuần tự sau:

### 🔹 Phase 0: Clarify (Làm rõ yêu cầu & Phân tích 5W1H)
* **Phân tích theo mô hình 5W1H:**
  * **What:** Tính năng hoặc chức năng cần xây dựng chính xác là gì?
  * **Why:** Tại sao cần tính năng này? Giải quyết bài toán gì cho người dùng?
  * **Who:** Vai trò nào sử dụng tính năng này (`TENANT` - Khách thuê, `LANDLORD` - Chủ trọ, hay `ADMIN` - Quản trị viên)?
  * **Where:** Tác động vào tầng kiến trúc nào (`UI`, `ViewModel`, `Repository`, `DataSource`/`Database`) và package/file nào?
  * **When:** Thứ tự thực hiện tính năng này trong luồng nghiệp vụ khi nào?
  * **How:** Triển khai bằng công nghệ, thư viện, pattern nào (MVVM, Room/Firebase, Coroutines/LiveData, Navigation Component)?
* **Đặt câu hỏi làm rõ:** Nếu yêu cầu còn điểm chưa rõ ràng, thiếu thông tin hoặc có mâu thuẫn trong logic nghiệp vụ/giao diện, phải chủ động đặt câu hỏi làm rõ với người dùng trước khi chuyển sang bước tiếp theo.

### 🔹 Phase 1: Planning (Lập kế hoạch & Tạo File Plan / To-do list)
* Trước khi chỉnh sửa hay tạo mới code, bắt buộc tạo hoặc cập nhật file Kế hoạch thực hiện (`Plan` / `To-do list`).
* Chia nhỏ tác vụ thành các đầu việc cụ thể, nguyên tử (atomic tasks) có thứ tự ưu tiên:
  1. Định nghĩa hoặc cập nhật Model / Entity / DTO / Enum.
  2. Xử lý tầng Data & Business Logic (DAO, Repository, Service).
  3. Xử lý tầng Presentation & State Management (ViewModel, StateFlow/LiveData).
  4. Xây dựng và liên kết Giao diện (Layout XML / Jetpack Compose, Activity/Fragment).
  5. Viết Unit Test & Kịch bản kiểm thử.
* Xác định rõ danh sách các file cần tạo mới, các file cần chỉnh sửa và các dependency/resource cần thêm.

### 🔹 Phase 2: Do & Review (Thực thi & Review Code Độc Lập)
* **Thực thi (Do):**
  * Triển khai code chuẩn chỉ theo kế hoạch đã vạch ra tại Phase 1.
  * Tuân thủ Clean Code, nguyên lý SOLID và kiến trúc chuẩn của Android (MVVM).
  * Bảo đảm tính toàn vẹn của code và giữ nguyên các comment, docstring không liên quan.
* **Review Code (Review):**
  * Sử dụng một quy trình / Reviewer Agent riêng biệt để kiểm tra, đánh giá độc lập toàn bộ code vừa tạo/sửa:
    * Kiểm tra lỗi cú pháp, memory leak, null-safety trong Kotlin/Java.
    * Kiểm tra sự phù hợp với yêu cầu đã phân tích tại Phase 0 và kế hoạch tại Phase 1.
    * Kiểm tra tính bảo mật (không hardcode credential, validate dữ liệu đầu vào).
    * Kiểm tra tối ưu hiệu năng và vòng đời Android (Lifecycle, Background thread, Coroutine Scope).

### 🔹 Phase 3: Done (Nghiệm thu & Đảm bảo Test Pass)
* **Điều kiện hoàn thành (Definition of Done - DoD):**
  * Tác vụ **CHỈ ĐƯỢC XÁC NHẬN HOÀN THÀNH** khi:
    1. Toàn bộ các bài kiểm thử liên quan (Unit Test, Integration Test hoặc Test Cases nghiệp vụ) đều **PASS 100%**.
    2. Dự án build thành công, không phát sinh lỗi biên dịch (compile error) hay cảnh báo nghiêm trọng.
    3. Không gây ra lỗi hồi quy (regression bugs) lên các chức năng sẵn có.
* Báo cáo kết quả thực thi và bằng chứng kiểm thử thành công trước khi kết thúc tác vụ.

---

## 3. Quy Chuẩn Giao Tiếp & Ngôn Ngữ
* **Ngôn ngữ phản hồi:** Mọi phản hồi, giải thích, báo cáo và trao đổi đều sử dụng **tiếng Việt**.
* **Thuật ngữ kỹ thuật:** Giữ nguyên các thuật ngữ kỹ thuật chuyên ngành bằng tiếng Anh (dùng trong dấu backtick hoặc văn cảnh tự nhiên), tuyệt đối không dịch gượng gạo sang tiếng Việt.
  * *Ví dụ:* `function`, `class`, `variable`, `method`, `interface`, `package`, `model`, `repository`, `viewmodel`, `state`, `callback`, `coroutine`, `adapter`, `fragment`, `activity`, `layout`, `entity`, `dependency`, `build`, `test case`, v.v.
