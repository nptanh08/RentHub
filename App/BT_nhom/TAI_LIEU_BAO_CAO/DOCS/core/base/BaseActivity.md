# 📄 Giải Thích Mã Nguồn: BaseActivity.java

**Đường dẫn file code:** [`BaseActivity.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseActivity.java)  
**Package:** `com.project.homefinder.core.base`  
**Phân loại:** Core Architecture (Kiến trúc nền tảng tầng UI)  
**Kế thừa:** `AppCompatActivity` với Generic Type `<VB extends ViewBinding>`  

---

## 🎯 1. Vai Trò & Mục Đích (Overview)
* **Chức năng chính:** Là lớp cha trừu tượng (abstract base class) cho tất cả các Activity trong ứng dụng RentHub. Đóng gói sẵn cơ chế tích hợp ViewBinding tự động, vòng đời khởi tạo chuẩn (View, Listener, Data), hộp thoại tải (`loadingDialog`), hiển thị `Toast`, và hàm tiện ích ẩn bàn phím mềm (`hideKeyboard`).
* **Ngữ cảnh & Phân tích 5W1H:**
  * **Who (Ai sử dụng):** Tất cả các Activity trong dự án (như `MainActivity`) đều kế thừa lớp này.
  * **Where (Nhận/Gọi dữ liệu):** Nhận `LayoutInflater` để inflate `ViewBinding`; điều khiển trực tiếp Window và hệ thống quản lý bàn phím `InputMethodManager`.
  * **Why (Tại sao cần):** Loại bỏ mã lặp (boilerplate code), tránh rò rỉ bộ nhớ (dismiss Dialog khi Activity destroy), và chuẩn hóa quy trình khởi tạo giao diện trên toàn hệ thống.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* **`protected VB binding`**:
  * **Kiểu dữ liệu:** Kiểu generic `VB` bị ràng buộc bởi `ViewBinding` (ví dụ: `ActivityMainBinding`).
  * **Phạm vi truy cập:** `protected` để các Activity con có thể truy cập trực tiếp các view (như `binding.navHostFragment`, `binding.toolbar`) mà không cần `findViewById`.
* **`private Dialog loadingDialog`**:
  * **Kiểu dữ liệu:** `android.app.Dialog`.
  * **Ý nghĩa nghiệp vụ:** Lưu trữ tham chiếu của hộp thoại hiển thị thanh xoay vòng tròn (`ProgressBar`) trong suốt thời gian thực hiện tác vụ mạng/bất đồng bộ. Được thiết lập `setCancelable(false)` và `Color.TRANSPARENT` để tránh người dùng thao tác nhầm khi đang xử lý dữ liệu.

---

## ⚙️ 3. Giải Thích Chi Tiết Các Hàm & Khối Logic (Methods & Logic Flow)

### 3.1. Các phương thức trừu tượng (Hook Methods bắt buộc Activity con cài đặt)
* **`protected abstract VB inflateViewBinding(LayoutInflater inflater);`**:
  * **Mục đích:** Yêu cầu Activity con cung cấp hàm nạp layout (ví dụ: `ActivityMainBinding::inflate`).
* **`protected abstract void initView();`**:
  * **Mục đích:** Khởi tạo cấu hình các View, Toolbar, StatusBar, Navigation Host.
* **`protected abstract void initListener();`**:
  * **Mục đích:** Đăng ký các sự kiện tương tác (`setOnClickListener`, cử chỉ vuốt, lắng nghe sự thay đổi giao diện).
* **`protected abstract void initData();`**:
  * **Mục đích:** Nhận dữ liệu truyền từ `Intent` hoặc bắt đầu kích hoạt nạp dữ liệu ban đầu từ `ViewModel`.

---

### 3.2. Vòng đời `onCreate(Bundle savedInstanceState)`
```java
@Override
protected void onCreate(@Nullable Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    binding = inflateViewBinding(getLayoutInflater());
    setContentView(binding.getRoot());

    initLoadingDialog();
    initView();
    initListener();
    initData();
}
```
* **Thứ tự thực thi:**
  1. `inflateViewBinding(getLayoutInflater())`: Tạo đối tượng ViewBinding.
  2. `setContentView(binding.getRoot())`: Gắn cây giao diện vào Activity.
  3. `initLoadingDialog()`: Chuẩn bị sẵn hộp thoại Loading trong suốt để có thể dùng ngay khi cần.
  4. Tuần tự gọi `initView()` ➔ `initListener()` ➔ `initData()` để đảm bảo giao diện luôn được khởi tạo trước khi lắng nghe sự kiện và nạp dữ liệu.

---

### 3.3. Phương thức khởi tạo `initLoadingDialog()`
```java
private void initLoadingDialog() {
    loadingDialog = new Dialog(this);
    loadingDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
    ProgressBar progressBar = new ProgressBar(this);
    loadingDialog.setContentView(progressBar);
    if (loadingDialog.getWindow() != null) {
        loadingDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    }
    loadingDialog.setCancelable(false);
}
```
* Tạo một Dialog đơn giản chứa một `ProgressBar`. Nền được đặt thành trong suốt (`Color.TRANSPARENT`) để chỉ hiển thị vòng quay loading giữa màn hình.
* `setCancelable(false)` chặn việc người dùng nhấn nút Back để tắt dialog khi tác vụ quan trọng đang diễn ra.

---

### 3.4. Phương thức điều khiển `showLoading(boolean isLoading)`
```java
public void showLoading(boolean isLoading) {
    if (isFinishing() || isDestroyed()) return;

    if (isLoading) {
        if (loadingDialog != null && !loadingDialog.isShowing()) {
            loadingDialog.show();
        }
    } else {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }
}
```
* **Chốt chặn an toàn `if (isFinishing() || isDestroyed()) return;`:**
  * Ngăn ngừa lỗi `WindowManager$BadTokenException` nếu luồng bất đồng bộ yêu cầu hiển thị/tắt Dialog khi Activity đã bị đóng bởi người dùng hoặc hệ thống.
* **Logic bật/tắt:**
  * Nếu `isLoading == true`: Kiểm tra dialog chưa hiển thị thì gọi `loadingDialog.show()`.
  * Nếu `isLoading == false`: Kiểm tra dialog đang hiển thị thì gọi `loadingDialog.dismiss()`.

---

### 3.5. Các tiện ích: `showToast(String message)` & `hideKeyboard()`
* **`showToast(String message)`**:
  * Kiểm tra `message != null && !message.isEmpty()` trước khi hiển thị `Toast.makeText(this, message, Toast.LENGTH_SHORT).show();` để tránh crash hoặc hiển thị chuỗi rỗng.
* **`hideKeyboard()`**:
  * Lấy view đang giữ focus bằng `getCurrentFocus()`.
  * Truy xuất dịch vụ hệ thống `InputMethodManager`.
  * Gọi `imm.hideSoftInputFromWindow(view.getWindowToken(), 0)` để ẩn bàn phím ảo ngay lập tức.

---

### 3.6. Vòng đời hủy `onDestroy()`
```java
@Override
protected void onDestroy() {
    super.onDestroy();
    if (loadingDialog != null && loadingDialog.isShowing()) {
        loadingDialog.dismiss();
    }
    binding = null;
}
```
* Đảm bảo dismiss `loadingDialog` nếu Activity bị hủy đột ngột để tránh rò rỉ Window.
* Gán `binding = null` giúp giải phóng bộ nhớ ViewBinding.

---

## 🔗 4. Sơ Đồ Luồng Hoạt Động (Flowchart)

```mermaid
flowchart TD
    Start["Khởi chạy Activity"] --> OnCreate["onCreate()"]
    OnCreate --> Inflate["inflateViewBinding() -> Gán vào binding"]
    Inflate --> SetContentView["setContentView(binding.getRoot())"]
    SetContentView --> InitDialog["initLoadingDialog()"]
    InitDialog --> InitView["initView() -> Thiết lập giao diện"]
    InitView --> InitListener["initListener() -> Bắt sự kiện"]
    InitListener --> InitData["initData() -> Nạp dữ liệu"]
    
    InitData --> Running["Activity hoạt động bình thường"]
    
    Running -->|Gọi showLoading(true)| CheckShowing{"loadingDialog.isShowing()?"}
    CheckShowing -->|Chưa hiện| ShowDlg["loadingDialog.show()"]
    
    Running -->|Activity bị đóng| OnDestroy["onDestroy()"]
    OnDestroy --> DismissDlg["Dismiss loadingDialog nếu đang mở"]
    DismissDlg --> ClearBinding["binding = null (Chống Memory Leak)"]
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Lưu Ý (Edge Cases)
1. **Rò rỉ cửa sổ (WindowLeaked Exception):**
   * Trong Android, nếu một `Dialog` vẫn đang hiển thị mà Activity bị đóng, hệ thống sẽ ném ra lỗi `WindowManager$BadTokenException`. Hàm `onDestroy()` và chốt chặn `isFinishing() || isDestroyed()` trong `showLoading()` đã giải quyết hoàn toàn lỗi này.
2. **Generic ViewBinding Type Safety:**
   * Khi tạo Activity con, bắt buộc truyền đúng kiểu ViewBinding tương ứng trong khai báo class, ví dụ: `public class MainActivity extends BaseActivity<ActivityMainBinding>`. Nếu truyền sai lớp binding, trình biên dịch sẽ báo lỗi cú pháp ngay lập tức.
