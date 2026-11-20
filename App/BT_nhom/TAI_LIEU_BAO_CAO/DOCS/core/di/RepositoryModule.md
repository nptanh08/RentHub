# 📄 Giải Thích Mã Nguồn: RepositoryModule.java

**Đường dẫn file code:** [`RepositoryModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/RepositoryModule.java)  
**Package:** `com.project.homefinder.core.di`  
**Phân loại:** Dependency Injection / Dagger Hilt Module  
**Annotations:** `@Module`, `@InstallIn(SingletonComponent.class)`  
**Khai báo class:** `public abstract class RepositoryModule`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Liên kết (bind) giữa các Interface hợp đồng nghiệp vụ (`AuthRepository`, `RoomRepository`) với các lớp triển khai cụ thể của chúng (`AuthRepositoryImpl`, `RoomRepositoryImpl`).
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Được Dagger Hilt sử dụng để tiêm repository vào các ViewModel (`LoginViewModel`, `RegisterViewModel`, `ForgotPasswordViewModel`, `HomeViewModel`, `SearchViewModel`) thông qua annotation `@Inject`.
  * **Where (Nhận/Gọi dữ liệu):** Nhận lớp triển khai thực tế có gắn `@Inject Constructor` và ánh xạ thành kiểu Interface tương ứng.
  * **Why (Tại sao cần):** Tuân thủ triệt để nguyên lý Dependency Inversion (chữ D trong SOLID): ViewModel không bao giờ phụ thuộc trực tiếp vào lớp cài đặt cụ thể mà chỉ phụ thuộc vào Interface trừu tượng.

---

## ⚙️ 2. Giải Thích Chi Tiết Các Phương Thức Ràng Buộc (@Binds)

### 2.1. Phương thức `bindAuthRepository(AuthRepositoryImpl impl)`
```java
@Binds
@Singleton
public abstract AuthRepository bindAuthRepository(AuthRepositoryImpl impl);
```
* **`@Binds`:** Chỉ thị tối ưu hóa của Dagger Hilt dành riêng cho việc ánh xạ một lớp con/cài đặt (`AuthRepositoryImpl`) vào Interface cha (`AuthRepository`). Khác với `@Provides`, `@Binds` là một abstract method không chứa thân hàm, giúp Hilt sinh mã nguồn ngắn hơn và khởi chạy nhanh hơn mà không tốn chi phí gọi phương thức.
* **`@Singleton`:** Đảm bảo duy nhất một đối tượng `AuthRepository` tồn tại trong toàn bộ ứng dụng.

---

### 2.2. Phương thức `bindRoomRepository(RoomRepositoryImpl impl)`
```java
@Binds
@Singleton
public abstract RoomRepository bindRoomRepository(RoomRepositoryImpl impl);
```
* **Ý nghĩa:** Ánh xạ thực thể `RoomRepositoryImpl` thành Interface `RoomRepository`, cung cấp cho `HomeViewModel` và `SearchViewModel`.

---

## 🔗 3. Sơ Đồ Tiêm Phụ Thuộc (Dependency Graph)

```mermaid
flowchart LR
    subgraph Dagger Hilt
        RepoModule["RepositoryModule (@Binds)"]
    end
    
    AuthImpl["AuthRepositoryImpl"] -->|Gắn vào| RepoModule
    RoomImpl["RoomRepositoryImpl"] -->|Gắn vào| RepoModule
    
    RepoModule -->|Cung cấp AuthRepository| AuthVMs["LoginViewModel / RegisterViewModel / ForgotPasswordViewModel"]
    RepoModule -->|Cung cấp RoomRepository| RoomVMs["HomeViewModel / SearchViewModel"]
```

---

## ⚠️ 4. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Yêu cầu lớp trừu tượng `abstract class`:**
   * Module sử dụng `@Binds` bắt buộc phải được khai báo là `abstract class` (hoặc `interface`). Các phương thức `@Binds` bên trong cũng phải là `abstract` và chỉ nhận đúng 1 tham số duy nhất là lớp triển khai.
