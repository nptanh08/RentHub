# 📄 Giải Thích Mã Nguồn: SplashFragment.java

**Đường dẫn file code:** [\`SplashFragment.java\`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/auth/splash/SplashFragment.java)  
**Package:** \`com.project.homefinder.feature.auth.splash\`  
**Màn hình:** SCR_01 - Màn hình Khởi động (Splash Screen)  
**Layout XML tương ứng:** \`res/layout/fragment_splash.xml\`  
**Annotation:** \`@AndroidEntryPoint\` (Dagger Hilt)  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Là màn hình đầu tiên xuất hiện khi người dùng mở ứng dụng RentHub. Chịu trách nhiệm hiển thị logo nhận diện thương hiệu trong khoảng thời gian chờ ngắn, đồng thời kiểm tra trạng thái phiên làm việc của ứng dụng để tự động điều hướng sang màn hình tiếp theo phù hợp.
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Tất cả người dùng khi vừa khởi động ứng dụng trên thiết bị.
  * **Where (Nhận/Gọi dữ liệu):** Nhận \`SharedPreferences\` và \`FirebaseAuth\` được tiêm từ Dagger Hilt; gọi \`NavController\` để chuyển màn hình.
  * **Why (Tại sao cần):** Tránh hiện tượng màn hình trắng (blank screen) khi app đang tải cấu hình; tự động đưa người dùng cũ vào thẳng Trang chủ mà không bắt họ phải đăng nhập lại nhiều lần.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **\`@Inject SharedPreferences sharedPreferences\`**:
  * **Kiểu dữ liệu:** \`SharedPreferences\` (được Dagger Hilt tiêm tự động từ \`AppModule\`).
  * **Ý nghĩa nghiệp vụ:** Dùng để đọc và kiểm tra cờ cấu hình lưu trữ cục bộ trên thiết bị, cụ thể là kiểm tra xem đây có phải lần đầu tiên người dùng mở app hay không thông qua key \`"is_first_launch"\`.
* **\`@Inject FirebaseAuth firebaseAuth\`**:
  * **Kiểu dữ liệu:** \`FirebaseAuth\` (được Dagger Hilt tiêm từ \`FirebaseModule\`).
  * **Ý nghĩa nghiệp vụ:** Dùng để kiểm tra trạng thái phiên đăng nhập của người dùng thông qua hàm \`firebaseAuth.getCurrentUser()\`.
* **\`private FragmentSplashBinding binding\`**:
  * **Kiểu dữ liệu:** \`FragmentSplashBinding\` (lớp ViewBinding tự động sinh ra từ file layout \`fragment_splash.xml\`).
  * **Ý nghĩa nghiệp vụ:** Quản lý truy cập an toàn đến các View trong giao diện (Logo, Slogan, ProgressBar), ngăn ngừa lỗi \`NullPointerException\` so với cách dùng \`findViewById\`.
* **\`private static final int SPLASH_DELAY_MS = 2000\`**:
  * **Kiểu dữ liệu:** Hằng số tĩnh \`int\` có giá trị \`2000\` (tương đương 2 giây).
  * **Ý nghĩa nghiệp vụ:** Thời gian trễ hiển thị logo thương hiệu RentHub đủ để người dùng nhận diện trước khi ứng dụng bắt đầu chuyển trang.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Phương thức \`onCreateView\`
\`\`\`java
@Nullable
@Override
public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
    binding = FragmentSplashBinding.inflate(inflater, container, false);
    return binding.getRoot();
}
\`\`\`
* **Nhiệm vụ:** Nạp file layout XML \`fragment_splash.xml\` thành đối tượng ViewBinding \`binding\` và trả về View gốc (\`binding.getRoot()\`) để hiển thị lên màn hình.

---

### 3.2. Phương thức \`onViewCreated\` (Logic điều hướng cốt lõi)
\`\`\`java
@Override
public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);

    new Handler(Looper.getMainLooper()).postDelayed(() -> {
        if (!isAdded()) return;

        NavController navController = Navigation.findNavController(view);
        boolean isFirstLaunch = sharedPreferences.getBoolean("is_first_launch", true);

        if (isFirstLaunch) {
            navController.navigate(R.id.action_splash_to_onboarding);
        } else {
            if (firebaseAuth.getCurrentUser() != null) {
                navController.navigate(R.id.action_splash_to_home);
            } else {
                navController.navigate(R.id.action_splash_to_login);
            }
        }
    }, SPLASH_DELAY_MS);
}
\`\`\`

* **\`new Handler(Looper.getMainLooper()).postDelayed(..., SPLASH_DELAY_MS)\`:**
  * Tạo một tác vụ chạy trên luồng chính (Main/UI Thread) và thiết lập lịch thực thi sau khoảng thời gian \`SPLASH_DELAY_MS\` (2 giây).
* **\`if (!isAdded()) return;\`:**
  * **Chốt chặn an toàn:** Kiểm tra xem Fragment này có còn đang được gắn kết (attached) vào Activity hay không. Nếu người dùng bấm phím Home hoặc thoát app trong khoảng thời gian 2 giây delay, lệnh này sẽ dừng lại ngay lập tức, ngăn ngừa lỗi crash ứng dụng (\`IllegalStateException\`).
* **\`NavController navController = Navigation.findNavController(view);\`:**
  * Khởi tạo đối tượng điều hướng \`navController\` từ cây giao diện để kích hoạt các Action chuyển màn hình được cấu hình trong \`nav_graph.xml\`.
* **\`boolean isFirstLaunch = sharedPreferences.getBoolean("is_first_launch", true);\`:**
  * Đọc biến cờ \`"is_first_launch"\` từ \`sharedPreferences\`. Nếu là lần đầu mở app (chưa từng lưu key này), giá trị mặc định trả về sẽ là \`true\`.
* **Cấu trúc rẽ nhánh điều hướng (\`if / else\`):**
  * **Trường hợp 1 (\`if (isFirstLaunch)\`):**
    * Ứng dụng xác định đây là người dùng mới ➔ Kích hoạt \`navController.navigate(R.id.action_splash_to_onboarding)\` để mở 3 slide giới thiệu tính năng (\`OnboardingFragment\`).
  * **Trường hợp 2 (\`else\` - Đã từng mở app trước đó):**
    * Tiếp tục kiểm tra điều kiện đăng nhập \`if (firebaseAuth.getCurrentUser() != null)\`:
      * **Nếu đã đăng nhập (\`!= null\`):** Người dùng vẫn còn phiên hợp lệ ➔ Kích hoạt \`navController.navigate(R.id.action_splash_to_home)\` để đưa người dùng vào thẳng Trang chủ (\`HomeFragment\`) mà không cần đăng nhập lại.
      * **Nếu chưa đăng nhập (\`== null\`):** Kích hoạt \`navController.navigate(R.id.action_splash_to_login)\` để chuyển sang màn hình Đăng nhập (\`LoginFragment\`).

---

### 3.3. Phương thức \`onDestroyView\`
\`\`\`java
@Override
public void onDestroyView() {
    super.onDestroyView();
    binding = null;
}
\`\`\`
* **Nhiệm vụ:** Giải phóng tham chiếu của biến \`binding\` khi giao diện của Fragment bị hủy, cho phép bộ thu gom rác (Garbage Collector) thu hồi bộ nhớ, **ngăn chặn rò rỉ RAM (Memory Leak)**.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    Start["Người dùng mở ứng dụng RentHub"] --> ShowSplash["Hiển thị giao diện Splash (Logo & Slogan)"]
    ShowSplash --> Delay["Handler trì hoãn SPLASH_DELAY_MS (2 giây)"]
    Delay --> CheckAttached{"Fragment còn gắn với Activity (isAdded)?"}
    
    CheckAttached -->|Không| Stop["Dừng thực thi (tránh crash app)"]
    CheckAttached -->|Có| ReadPrefs["Đọc biến isFirstLaunch từ sharedPreferences"]
    
    ReadPrefs --> CheckFirst{"isFirstLaunch == true?"}
    CheckFirst -->|Đúng (Mở lần đầu)| NavOnboard["navigate(action_splash_to_onboarding) -> Vào Onboarding"]
    
    CheckFirst -->|Sai (Đã từng mở)| CheckAuth{"firebaseAuth.getCurrentUser() != null?"}
    CheckAuth -->|Đã đăng nhập| NavHome["navigate(action_splash_to_home) -> Vào Trang chủ Home"]
    CheckAuth -->|Chưa đăng nhập| NavLogin["navigate(action_splash_to_login) -> Vào Đăng nhập Login"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Quản lý vòng đời bất đồng bộ (Async Lifecycle Issue):**
   * Sử dụng \`Handler.postDelayed\` luôn tiềm ẩn rủi ro callback được kích hoạt khi Fragment đã bị destroy. Đoạn code đã giải quyết triệt để vấn đề này bằng lệnh kiểm tra \`if (!isAdded()) return;\`.
2. **Yêu cầu bắt buộc của Dagger Hilt:**
   * Vì \`sharedPreferences\` và \`firebaseAuth\` được tiêm bằng annotation \`@Inject\`, lớp \`SplashFragment\` bắt buộc phải được đánh dấu bằng \`@AndroidEntryPoint\`. Nếu thiếu annotation này, cả 2 biến trên sẽ bị \`null\` và gây văng app ngay tại dòng 53.
