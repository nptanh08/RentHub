# 📄 Giải Thích Mã Nguồn: FirebaseModule.java

**Đường dẫn file code:** [`FirebaseModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/FirebaseModule.java)  
**Package:** `com.project.homefinder.core.di`  
**Phân loại:** Dependency Injection / Dagger Hilt Module  
**Annotations:** `@Module`, `@InstallIn(SingletonComponent.class)`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Khởi tạo và cung cấp các phiên bản duy nhất (Singleton Instances) của bộ ba dịch vụ cốt lõi Firebase SDK: `FirebaseAuth`, `FirebaseFirestore`, và `FirebaseStorage`.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Được Dagger Hilt tiêm vào `SplashFragment`, `AuthRepositoryImpl`, và `RoomRepositoryImpl`.
  * **Where (Nhận/Gọi dữ liệu):** Gọi trực tiếp phương thức `getInstance()` của các thư viện Firebase chính chủ.
  * **Why (Tại sao cần):** Tập trung hóa cấu hình Firebase vào một module duy nhất; cho phép thay thế hoặc mock các đối tượng Firebase khi viết Unit Test mà không làm ảnh hưởng đến mã nguồn logic thực thi.

---

## 🔍 2. Giải Thích Chi Tiết Các Phương Thức Cung Cấp (Providers)

### 2.1. Phương thức `provideFirebaseAuth()`
```java
@Provides
@Singleton
public FirebaseAuth provideFirebaseAuth() {
    return FirebaseAuth.getInstance();
}
```
* **Ý nghĩa:** Cung cấp đối tượng quản lý xác thực tài khoản `FirebaseAuth`. Dùng để kiểm tra trạng thái đăng nhập tại `SplashFragment` và thực hiện đăng nhập, đăng ký, đăng xuất, đặt lại mật khẩu tại `AuthRepositoryImpl`.

---

### 2.2. Phương thức `provideFirebaseFirestore()`
```java
@Provides
@Singleton
public FirebaseFirestore provideFirebaseFirestore() {
    return FirebaseFirestore.getInstance();
}
```
* **Ý nghĩa:** Cung cấp đối tượng cơ sở dữ liệu NoSQL đám mây `FirebaseFirestore`. Dùng để truy vấn danh sách phòng trọ (`rooms`), tài khoản người dùng (`users`), lịch hẹn xem phòng và đánh giá.

---

### 2.3. Phương thức `provideFirebaseStorage()`
```java
@Provides
@Singleton
public FirebaseStorage provideFirebaseStorage() {
    return FirebaseStorage.getInstance();
}
```
* **Ý nghĩa:** Cung cấp đối tượng quản lý lưu trữ tệp đám mây `FirebaseStorage` (dùng làm giải pháp lưu trữ hình ảnh phụ bên cạnh Cloudinary).

---

## 🔗 4. Sơ Đồ Tiêm Phụ Thuộc (Dependency Graph)

```mermaid
flowchart TD
    FirebaseModule["FirebaseModule (@Module)"]
    
    FirebaseModule -->|provideFirebaseAuth| Auth["FirebaseAuth.getInstance()"]
    FirebaseModule -->|provideFirebaseFirestore| Firestore["FirebaseFirestore.getInstance()"]
    FirebaseModule -->|provideFirebaseStorage| Storage["FirebaseStorage.getInstance()"]
    
    Auth -->|@Inject| AuthRepo["AuthRepositoryImpl"]
    Auth -->|@Inject| Splash["SplashFragment"]
    Firestore -->|@Inject| AuthRepo
    Firestore -->|@Inject| RoomRepo["RoomRepositoryImpl"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Yêu cầu tệp `google-services.json`:**
   * Các lệnh `getInstance()` của Firebase yêu cầu phải có tệp cấu hình `google-services.json` hợp lệ trong thư mục `app/`. Nếu tệp này bị thiếu hoặc sai `package_name`, ứng dụng sẽ bị crash ngay khi module này được khởi tạo.
