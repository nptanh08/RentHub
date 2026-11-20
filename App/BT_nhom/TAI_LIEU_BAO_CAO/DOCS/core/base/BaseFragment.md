# 📄 Chi Tiết File Code: BaseFragment.java

**Đường dẫn file code:** [\`core/base/BaseFragment.java\`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseFragment.java)  
**Package:** \`com.project.homefinder.core.base\`  
**Phân loại:** \`Core Base Architecture\`  
**Lớp kế thừa:** \`androidx.fragment.app.Fragment\`  

---

### PHẦN 1: TỔNG QUAN & PHÂN TÍCH 5W1H (OVERVIEW)

* **What (Chức năng là gì):**  
  Là lớp cha trừu tượng (abstract base class) định hình bộ khung chuẩn cho toàn bộ các màn hình Fragment trong ứng dụng RentHub; chịu trách nhiệm tự động hóa ViewBinding, chuẩn hóa thứ tự khởi tạo giao diện theo 3 bước, ngăn chặn triệt để rò rỉ bộ nhớ (Memory Leak), và tích hợp sẵn các tiện ích điều hướng Jetpack Navigation, Loading Dialog, Toast và ẩn bàn phím ảo.
* **Where & Who (Ngữ cảnh):**  
  * **Who:** Dành cho tất cả các lập trình viên phát triển màn hình trong dự án RentHub. Bắt buộc mọi Fragment (Splash, Login, Register, Home, Search...) đều phải kế thừa từ lớp này.
  * **Where:** Nằm tại tầng `core.base`; trực tiếp kế thừa từ AndroidX `Fragment` và giao tiếp với `NavController`, `ViewBinding`, `Dialog` và `InputMethodManager`.
  * **Gọi đến:** Gọi các API hệ thống Android: `LayoutInflater`, `ViewGroup`, `InputMethodManager`, `Toast`, `Dialog`.
* **Why (Mục đích):**  
  * **Chống Memory Leak:** Giải quyết triệt để lỗi rò rỉ bộ nhớ phổ biến nhất trong Android khi kết hợp Fragment với ViewBinding bằng cách tự động giải phóng `binding = null` trong `onDestroyView()`.
  * **Nguyên tắc DRY (Don't Repeat Yourself):** Loại bỏ hàng trăm dòng code trùng lặp về quản lý dialog loading, hiển thị thông báo, đóng bàn phím và gọi hàm điều hướng màn hình.

---

### PHẦN 2: BẢNG GIẢI THÍCH CHI TIẾT DÒNG CODE (LINE-BY-LINE)

| Dòng / Đoạn Code | Cú pháp & Logic kỹ thuật | Ý nghĩa nghiệp vụ (Tại sao viết như vậy?) |
| :--- | :--- | :--- |
| `Dòng 31 - 35` | Khai báo abstract class với Generic `<VB extends ViewBinding>`, biến `binding` kiểu `VB` và biến `loadingDialog` kiểu `Dialog`. | Generic cho phép Fragment con tự động có đối tượng binding đúng kiểu XML của nó mà không cần ép kiểu thủ công; biến `protected VB binding` cho phép lớp con truy cập trực tiếp các view. |
| `Dòng 39` | Phương thức trừu tượng: `protected abstract VB inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container);` | Buộc mọi Fragment con bắt buộc phải cài đặt hàm này để nạp file XML tương ứng của mình. |
| `Dòng 44 - 54` | Bộ 3 phương thức trừu tượng: `initView()`, `initListener()`, `initData()`. | Chuẩn hóa quy trình: `initView` chỉ chuyên setup view/adapter; `initListener` chỉ đăng ký sự kiện click/gõ; `initData` chỉ gọi ViewModel nạp dữ liệu. Tách bạch rõ ràng trách nhiệm. |
| `Dòng 57 - 61` | `onCreateView`: Gán `binding = inflateViewBinding(inflater, container)` và trả về `binding.getRoot()`. | Khởi tạo cây giao diện người dùng và gắn kết với Fragment. |
| `Dòng 63 - 69` | `onViewCreated`: Gọi tuần tự `super.onViewCreated()`, sau đó lần lượt gọi `initView()`, `initListener()`, `initData()`. | Đảm bảo View đã được tạo thành công trong bộ nhớ trước khi thực hiện bất kỳ thao tác ánh xạ hay gán dữ liệu nào, tránh lỗi văng app. |
| `Dòng 71 - 80` | `onDestroyView`: Đóng `loadingDialog` nếu đang mở, gán `loadingDialog = null` và gán `binding = null`. | **Tối quan trọng:** Khi Fragment vào BackStack, View bị hủy nhưng Fragment vẫn sống. Nếu không gán `binding = null`, toàn bộ cây View sẽ bị giữ trong RAM gây rò rỉ bộ nhớ (Memory Leak). |
| `Dòng 82 - 86` | Phương thức `navigate(@IdRes int actionId)`: Kiểm tra `isAdded()` và gọi `NavHostFragment.findNavController(this).navigate(actionId)`. | Bọc lệnh chuyển màn hình trong điều kiện an toàn, tránh crash khi Fragment đã bị ngắt kết nối (detached) khỏi Activity. |
| `Dòng 88 - 93` | Phương thức `navigate(@IdRes int actionId, Bundle bundle)`: Truyền dữ liệu dạng gói `Bundle` sang màn hình đích. | Phục vụ các tác vụ truyền tham số như truyền `roomId` sang màn hình chi tiết, hoặc truyền `email` sang màn hình xác thực. |
| `Dòng 100 - 108` | Phương thức `popBackStack()`: Kiểm tra an toàn `isAdded()` và gọi `navController.popBackStack()`. | Cho phép quay lại màn hình trước đó an toàn mà không làm sập ứng dụng nếu ngăn xếp điều hướng đang rỗng. |
| `Dòng 111 - 130` | Phương thức `showLoading(boolean show)`: Tạo `Dialog` xoay tròn vô hạn với nền mờ trong suốt `ColorDrawable(Color.TRANSPARENT)` và `setCancelable(false)`. | Hiển thị chỉ báo đang tải khi gọi mạng/Firebase, đồng thời khóa tương tác màn hình để ngăn người dùng thao tác loạn trong lúc đang xử lý dữ liệu. |
| `Dòng 133 - 137` | Phương thức `showToast(String message)`: Kiểm tra `getContext() != null` trước khi gọi `Toast.makeText().show()`. | Đảm bảo an toàn null-safety: Không bao giờ bị crash app nếu tác vụ mạng trả về kết quả sau khi người dùng đã tắt màn hình. |
| `Dòng 140 - 150` | Phương thức `hideKeyboard()`: Lấy `InputMethodManager` từ hệ thống và gọi `hideSoftInputFromWindow()`. | Tiện ích tự động đóng bàn phím ảo một cách an toàn từ bất kỳ view nào đang giữ focus. |

---

### PHẦN 3: LUỒNG THỰC THI CHI TIẾT (STEP-BY-STEP EXECUTION FLOW)

#### 1. Sơ đồ luồng vòng đời và điều phối (Mermaid Flowchart)
```mermaid
flowchart TD
    Attach["Fragment gắn kết vào Activity (onAttach)"] --> Create["Khởi tạo Fragment (onCreate)"]
    Create --> CreateView["onCreateView(): binding = inflateViewBinding()"]
    CreateView --> ViewCreated["onViewCreated(): View đã sẵn sàng"]
    
    ViewCreated --> Step1["Bước 1: initView() -> Cài đặt Toolbar, Adapter, RecyclerView"]
    Step1 --> Step2["Bước 2: initListener() -> Đăng ký Click, TextWatcher, Swipe"]
    Step2 --> Step3["Bước 3: initData() -> Gọi ViewModel quan sát LiveData"]
    
    Step3 --> Running["Fragment hoạt động bình thường (Tương tác / Gọi API)"]
    Running -->|Gọi mạng| ShowLoad["showLoading(true) -> Bật Dialog xoay tròn"]
    ShowLoad -->|Có kết quả| HideLoad["showLoading(false) -> Tắt Dialog"]
    
    Running -->|Chuyển màn| NavAction["navigate(actionId, bundle) -> Chuyển màn qua NavController"]
    Running -->|Người dùng bấm Back / Rời màn hình| DestroyView["onDestroyView(): loadingDialog = null, binding = null (Chống Leak RAM)"]
```

#### 2. Các bước thực thi theo thứ tự thời gian:
* **Bước 1 (Nhận dữ liệu & Khởi tạo):**
  * Hệ điều hành gọi `onCreateView()`. Hàm `inflateViewBinding()` của lớp con được gọi để nạp ViewBinding.
  * `onViewCreated()` được kích hoạt, tuần tự chạy `initView()` (dựng khung giao diện) ➔ `initListener()` (gán sự kiện) ➔ `initData()` (đăng ký lắng nghe LiveData từ ViewModel).
* **Bước 2 (Xử lý & Biến đổi dữ liệu):**
  * Khi Fragment con kích hoạt tác vụ bất đồng bộ, hàm `showLoading(true)` được gọi để khóa màn hình và hiện biểu tượng xoay tròn.
  * Khi muốn chuyển màn hình, Fragment con chỉ cần gọi hàm ngắn gọn `navigate(R.id.action_..._to_...)`. Lớp cha sẽ tự động tìm `NavController` an toàn và điều hướng.
* **Bước 3 (Kết thúc & Trả về):**
  * Khi người dùng rời khỏi màn hình hoặc điều hướng sang màn hình mới, `onDestroyView()` được kích hoạt.
  * Hộp thoại loading (nếu còn sót lại) được đóng ngay lập tức, `binding` được gán về `null` để Garbage Collector dọn dẹp RAM của View.

---

### ⚠️ CẢNH BÁO TIỀM ẨN (EDGE CASES & NOTES)

1. **Rủi ro gọi `binding` sau `onDestroyView`:**
   * *Nguy cơ:* Nếu trong Fragment con có một tác vụ bất đồng bộ (Thread, Handler hoặc Callback) trả về kết quả SAU KHI màn hình đã bị hủy giao diện mà vẫn cố truy cập `binding.tvTitle.setText(...)`, ứng dụng sẽ văng ngay lập tức do `binding == null`.
   * *Khắc phục:* Luôn luôn quan sát dữ liệu thông qua `LiveData` kèm `getViewLifecycleOwner()` (như đã chuẩn hóa trong `BaseViewModel`), LiveData sẽ tự động hủy phát tín hiệu khi View đã bị destroy.
2. **Crash do Toast/Dialog khi Fragment bị Detached:**
   * *Nguy cơ:* Gọi `Toast.makeText(requireContext(), ...)` khi Fragment đã tách khỏi Activity sẽ ném ra `IllegalStateException: Fragment not attached to a context`.
   * *Giải pháp đã cài đặt:* Hàm `showToast()` trong `BaseFragment` luôn bọc điều kiện kiểm tra `if (isAdded() && getContext() != null)` trước khi thực thi.
