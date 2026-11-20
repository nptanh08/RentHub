# 📄 Giải Thích Mã Nguồn: MainActivity.java

**Đường dẫn file code:** [`MainActivity.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/MainActivity.java)  
**Package:** `com.project.homefinder`  
**Phân loại:** Root UI / Single Activity Architecture  
**Kế thừa:** `BaseActivity<ActivityMainBinding>`  
**Annotation:** `@AndroidEntryPoint` (Dagger Hilt)  
**Layout XML tương ứng:** `res/layout/activity_main.xml`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Là Activity duy nhất (Single Activity Architecture) của toàn bộ ứng dụng RentHub. Đóng vai trò là vật chứa (Host Container) lưu giữ `NavHostFragment`, từ đó toàn bộ việc chuyển màn hình giữa các Fragment (`SplashFragment`, `OnboardingFragment`, `LoginFragment`, `HomeFragment`, `SearchFragment`, v.v.) đều diễn ra thông qua Jetpack Navigation Component.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Được hệ điều hành Android kích hoạt đầu tiên khi ứng dụng được mở (theo khai báo trong `AndroidManifest.xml`).
  * **Where (Nhận/Gọi dữ liệu):** Kế thừa toàn bộ tính năng ViewBinding, Dialog loading và ẩn bàn phím từ `BaseActivity`; chứa `androidx.fragment.app.FragmentContainerView` gắn với đồ thị điều hướng `res/navigation/nav_graph.xml`.
  * **Why (Tại sao cần):** Tuân thủ triệt để kiến trúc hiện đại của Google: giảm thiểu tài nguyên tiêu hao khi mở nhiều Activity riêng lẻ, quản lý ngăn xếp màn hình (Back Stack) trực quan và chia sẻ dữ liệu mượt mà giữa các Fragment.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`protected ActivityMainBinding binding` (kế thừa từ `BaseActivity`)**:
  * Đối tượng ViewBinding của `activity_main.xml`, nắm giữ tham chiếu đến thành phần `binding.navHostFragment` (`FragmentContainerView`).
* **`@AndroidEntryPoint`**:
  * Bắt buộc phải có để Dagger Hilt có thể tiêm các phụ thuộc (Dependencies) vào `MainActivity` và các Fragment con được lưu trữ bên trong nó.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Phương thức nạp ViewBinding `inflateViewBinding(LayoutInflater inflater)`
```java
@Override
protected ActivityMainBinding inflateViewBinding(LayoutInflater inflater) {
    return ActivityMainBinding.inflate(inflater);
}
```
* Cung cấp hàm nạp layout `activity_main.xml` cho `BaseActivity.onCreate()`.

---

### 3.2. Ba phương thức Hook: `initView()`, `initListener()`, `initData()`
```java
@Override
protected void initView() {
    // NavHostFragment tự động gắn vào nav_graph.xml
}

@Override
protected void initListener() {
    // Đăng ký các sự kiện toàn cục nếu có
}

@Override
protected void initData() {
    // Khởi tạo cấu hình ban đầu
}
```
* **`initView()`**: `activity_main.xml` chứa thẻ `<androidx.fragment.app.FragmentContainerView>` với thuộc tính `app:navGraph="@navigation/nav_graph"` và `app:defaultNavHost="true"`, do đó Navigation Component sẽ tự động thiết lập đích khởi đầu là `SplashFragment`.
* **`initListener()` & `initData()`**: Điểm mở rộng để xử lý các sự kiện toàn cục như nhận Deep Link từ thông báo đẩy (Firebase Cloud Messaging - FCM) hoặc kiểm tra quyền động.

---

## 🔗 4. Sơ Đồ Kiến Trúc Single Activity (Navigation Flow)

```mermaid
flowchart TD
    OS["Hệ điều hành Android mở App"] --> MainAct["MainActivity (Single Activity)"]
    MainAct --> NavHost["NavHostFragment (nav_graph.xml)"]
    
    NavHost --> Splash["SCR_01: SplashFragment (Khởi đầu)"]
    Splash -->|Mở lần đầu| Onboard["SCR_02: OnboardingFragment"]
    Splash -->|Chưa đăng nhập| Login["SCR_03: LoginFragment"]
    Splash -->|Đã đăng nhập| Home["SCR_06: HomeFragment"]
    
    Home -->|Tìm kiếm| Search["SCR_07: SearchFragment"]
    Login -->|Chưa có tài khoản| Register["SCR_04: RegisterFragment"]
    Login -->|Quên mật khẩu| Forgot["SCR_05: ForgotPasswordFragment"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Quản lý phím Back (System Back Pressed):**
   * Vì toàn bộ app chạy trong 1 Activity duy nhất, việc quay lại giữa các màn hình do `NavController` quản lý thông qua thuộc tính `app:popUpTo` và `app:popUpToInclusive` trong `nav_graph.xml`, giúp người dùng không bao giờ bị quay ngược lại màn hình Splash khi nhấn Back tại Trang chủ.
