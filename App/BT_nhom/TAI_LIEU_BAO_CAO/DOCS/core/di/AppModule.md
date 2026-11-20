# 📄 Giải Thích Mã Nguồn: AppModule.java

**Đường dẫn file code:** [`AppModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/AppModule.java)  
**Package:** `com.project.homefinder.core.di`  
**Phân loại:** Dependency Injection / Dagger Hilt Module  
**Annotations:** `@Module`, `@InstallIn(SingletonComponent.class)`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Khai báo và cung cấp (provide) các phụ thuộc dùng chung ở cấp độ toàn bộ ứng dụng (Application Scope) cho Dagger Hilt, cụ thể là đối tượng `SharedPreferences`.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Được Dagger Hilt tự động nạp khi ứng dụng khởi chạy và tiêm vào `SplashFragment`, `OnboardingFragment`, và `AuthRepositoryImpl`.
  * **Where (Nhận/Gọi dữ liệu):** Nhận `ApplicationContext` do Hilt quản lý và tạo instance của `SharedPreferences` với tên file `"renthub_prefs"`.
  * **Why (Tại sao cần):** Đảm bảo duy nhất một đối tượng `SharedPreferences` dạng Singleton tồn tại trong suốt vòng đời của app, tiết kiệm tài nguyên và đồng bộ dữ liệu cài đặt.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`private static final String PREF_NAME = "renthub_prefs"`**:
  * **Kiểu dữ liệu:** `String` hằng số tĩnh.
  * **Ý nghĩa:** Tên file XML lưu trữ cấu hình cục bộ của ứng dụng trên thư mục nội bộ `/data/data/com.project.homefinder/shared_prefs/renthub_prefs.xml`.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Phương thức `provideSharedPreferences(@ApplicationContext Context context)`
```java
@Provides
@Singleton
public SharedPreferences provideSharedPreferences(@ApplicationContext Context context) {
    return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
}
```
* **`@Provides`:** Báo cho Dagger Hilt biết đây là phương thức sản xuất dependency.
* **`@Singleton`:** Giới hạn vòng đời của instance này là duy nhất trong toàn bộ tiến trình ứng dụng.
* **`@ApplicationContext Context context`:** Yêu cầu Hilt tiêm Context của Application thay vì Activity Context để tránh Memory Leak khi Activity bị hủy.
* **`Context.MODE_PRIVATE`:** Đảm bảo chỉ có ứng dụng RentHub mới có quyền đọc và ghi vào file cài đặt này, ngăn chặn các ứng dụng khác trên thiết bị truy cập trái phép.

---

## 🔗 4. Sơ Đồ Tiêm Phụ Thuộc (Dependency Graph)

```mermaid
flowchart TD
    AppModule["AppModule (@Module)"] -->|provideSharedPreferences| PrefsInstance["SharedPreferences (renthub_prefs)"]
    PrefsInstance -->|@Inject| Splash["SplashFragment (Kiểm tra is_first_launch)"]
    PrefsInstance -->|@Inject| Onboard["OnboardingFragment (Ghi is_first_launch = false)"]
    PrefsInstance -->|@Inject| AuthRepo["AuthRepositoryImpl (Lưu thông tin phiên đăng nhập)"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Memory Leak từ Context:**
   * Luôn sử dụng `@ApplicationContext` thay vì truyền Activity vào `getSharedPreferences`. Nếu truyền nhầm Activity Context vào một đối tượng Singleton, Activity đó sẽ không bao giờ được giải phóng khỏi RAM khi người dùng thoát màn hình.
