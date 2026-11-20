# 💉 TẦNG CORE: DEPENDENCY INJECTION (DAGGER HILT)

Tài liệu này giải thích chi tiết mục đích, vai trò và cơ chế tiêm phụ thuộc (Dependency Injection) bằng thư viện **Dagger Hilt** trong gói `com.project.homefinder.core.di`.

---

## 📌 Dependency Injection (DI) là gì? Tại sao RentHub cần Hilt?
* **Khái niệm:** Thay vì một lớp phải tự tay khởi tạo đối tượng nó phụ thuộc bằng từ khóa `new` (ví dụ: `new AuthRepositoryImpl()`, `FirebaseAuth.getInstance()`), thư viện Hilt sẽ đóng vai trò là "người vận chuyển", tự động tạo và cung cấp (inject) các đối tượng này vào nơi cần sử dụng.
* **Lợi ích trong dự án RentHub:**
  1. **Loose Coupling (Giảm sự phụ thuộc chặt):** `ViewModel` chỉ giao tiếp qua `interface` (`AuthRepository`), không cần biết chi tiết bên trong `AuthRepositoryImpl` dùng Firestore hay Retrofit.
  2. **Singleton Management:** Đảm bảo các đối tượng nặng như `FirebaseFirestore`, `FirebaseAuth`, `SharedPreferences` chỉ được tạo 1 lần duy nhất trong toàn bộ vòng đời ứng dụng.
  3. **Dễ dàng Unit Test & Mocking:** Có thể dễ dàng tráo đổi sang `FakeAuthRepository` khi chạy Unit Test mà không cần sửa 1 dòng code nào trong `ViewModel`.

---

## 📑 Danh mục các File trong `core.di`

| STT | Tên File Module | Scope | Mục đích cung cấp |
|:---:|---|---|---|
| 1 | [`AppModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/AppModule.java) | `@Singleton` | Cung cấp `Context`, `SharedPreferences` quản lý phiên |
| 2 | [`FirebaseModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/FirebaseModule.java) | `@Singleton` | Cung cấp các Instance chính thức của Firebase SDK |
| 3 | [`RepositoryModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/RepositoryModule.java) | `@Singleton` | Ràng buộc Interface Repository với Class Implementation thực tế |

---

## 🔍 Chi tiết từng File Code

### 1. [`AppModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/AppModule.java)
```java
@Module
@InstallIn(SingletonComponent.class)
public class AppModule {
    @Provides
    @Singleton
    public Context provideApplicationContext(@ApplicationContext Context context) {
        return context;
    }

    @Provides
    @Singleton
    public SharedPreferences provideSharedPreferences(@ApplicationContext Context context) {
        return context.getSharedPreferences("renthub_prefs", Context.MODE_PRIVATE);
    }
}
```
* `@InstallIn(SingletonComponent.class)`: Đảm bảo các phụ thuộc do Module này cung cấp sẽ tồn tại xuyên suốt vòng đời của ứng dụng.
* `provideSharedPreferences`: Cung cấp tệp cấu hình `renthub_prefs` để lưu thông tin phiên đăng nhập (`USER_UID`, `USER_ROLE`, `IS_LOGGED_IN`) an toàn.

---

### 2. [`FirebaseModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/FirebaseModule.java)
```java
@Module
@InstallIn(SingletonComponent.class)
public class FirebaseModule {
    @Provides
    @Singleton
    public FirebaseAuth provideFirebaseAuth() {
        return FirebaseAuth.getInstance();
    }

    @Provides
    @Singleton
    public FirebaseFirestore provideFirebaseFirestore() {
        return FirebaseFirestore.getInstance();
    }

    @Provides
    @Singleton
    public FirebaseStorage provideFirebaseStorage() {
        return FirebaseStorage.getInstance();
    }
}
```
* **Ý nghĩa:** Tránh việc gọi rải rác `FirebaseAuth.getInstance()` ở khắp mọi nơi trong mã nguồn. Toàn bộ các dịch vụ đám mây của Firebase được tập trung hóa tại đây, giúp kiểm soát phiên làm việc và bảo mật tối đa.

---

### 3. [`RepositoryModule.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/di/RepositoryModule.java)
```java
@Module
@InstallIn(SingletonComponent.class)
public abstract class RepositoryModule {
    @Binds
    @Singleton
    public abstract AuthRepository bindAuthRepository(AuthRepositoryImpl impl);

    @Binds
    @Singleton
    public abstract RoomRepository bindRoomRepository(RoomRepositoryImpl impl);
}
```
* **Tại sao dùng `@Binds` thay vì `@Provides`?**
  * `@Binds` là từ khóa tối ưu hiệu năng của Dagger Hilt dành riêng cho việc liên kết giữa một `interface` trừu tượng và một lớp thực thi (`Implementation`). Nó không sinh thêm code trung gian thừa thãi, giúp tốc độ biên dịch nhanh hơn.
* **Cơ chế hoạt động:** Bất cứ khi nào một `ViewModel` yêu cầu `@Inject AuthRepository`, Hilt sẽ tự động cung cấp một đối tượng `AuthRepositoryImpl` duy nhất (Singleton).

---

## 🚀 Cách các Annotation Hilt được áp dụng trong Dự án:
1. **Tại `RentHubApplication.java`:** Đánh dấu `@HiltAndroidApp` để kích hoạt bộ khởi tạo Dagger Hilt trên toàn app.
2. **Tại `MainActivity.java` và các `Fragment`:** Đánh dấu `@AndroidEntryPoint` để cho phép tiêm (inject) các phụ thuộc hoặc khởi tạo `ViewModelProvider`.
3. **Tại các `ViewModel`:** Đánh dấu `@HiltViewModel` và sử dụng `@Inject` trên Constructor để nhận Repository tương ứng.
