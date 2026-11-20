# 🏛️ TẦNG CORE: KIẾN TRÚC BASE (BASE ARCHITECTURE)

Tài liệu này giải thích chi tiết mục đích, vai trò, nguyên lý hoạt động và từng phương thức quan trọng trong gói `com.project.homefinder.core.base`.

---

## 📌 Tổng quan mục đích của Tầng Base
Trong kiến trúc phần mềm chuyên nghiệp (Clean Architecture & MVVM), các lớp Base đóng vai trò là "bộ khung xương" (scaffolding). Tất cả màn hình (`Activity`, `Fragment`), logic (`ViewModel`) và danh sách hiển thị (`Adapter`) đều phải kế thừa từ các lớp này để:
1. **Tránh trùng lặp code (DRY - Don't Repeat Yourself):** Không phải viết lại các đoạn mã xử lý vòng đời, ẩn/hiện bàn phím, hiển thị loading dialog, toast hay xử lý ViewBinding.
2. **Chống rò rỉ bộ nhớ (Memory Leak Prevention):** Tự động giải phóng `binding = null` trong `onDestroyView()` của Fragment.
3. **Thống nhất luồng khởi tạo dữ liệu:** Quy định rõ thứ tự gọi hàm: `initView()` ➔ `initListener()` ➔ `initData()`.

---

## 📑 Danh mục các File trong `core.base`

| STT | Tên File | Vai trò | Lớp cha kế thừa |
|:---:|---|---|---|
| 1 | [`BaseActivity.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseActivity.java) | Lớp cha cho Activity duy nhất (`MainActivity`) | `AppCompatActivity` |
| 2 | [`BaseFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseFragment.java) | Lớp cha cho tất cả màn hình giao diện (Fragment) | `Fragment` |
| 3 | [`BaseViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseViewModel.java) | Lớp cha quản lý trạng thái tải, báo lỗi, thành công | `ViewModel` |
| 4 | [`BaseAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseAdapter.java) | Lớp cha cho tất cả RecyclerView Adapter | `RecyclerView.Adapter` |

---

## 🔍 Chi tiết từng File Code

### 1. [`BaseActivity.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseActivity.java)
```java
public abstract class BaseActivity<VB extends ViewBinding> extends AppCompatActivity
```
* **Ý nghĩa Generic `<VB extends ViewBinding>`:**
  * Giúp lớp con tự động ép kiểu ViewBinding tương ứng mà không cần ép kiểu thủ công (`(ActivityMainBinding)`).
* **Quy trình vòng đời trong `onCreate`:**
  1. Gọi `inflateViewBinding(getLayoutInflater())` để khởi tạo ViewBinding.
  2. Gọi `setContentView(binding.getRoot())` gắn giao diện lên màn hình.
  3. Tuần tự thực thi 3 hàm trừu tượng:
     * `initView()`: Ánh xạ View, cài đặt thanh trạng thái (StatusBar), NavController.
     * `initListener()`: Đăng ký các sự kiện Click, tương tác người dùng.
     * `initData()`: Nạp dữ liệu ban đầu.
* **Các tiện ích tích hợp sẵn:**
  * `showLoading(boolean show)`: Hiển thị hoặc đóng hộp thoại xoay tròn `Dialog` với nền trong suốt khi thực hiện tác vụ mạng.
  * `showToast(String message)`: Bật thông báo nhanh trên màn hình.
  * `hideKeyboard()`: Tự động đóng bàn phím ảo thông qua `InputMethodManager`.

---

### 2. [`BaseFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseFragment.java)
```java
public abstract class BaseFragment<VB extends ViewBinding> extends Fragment
```
* **Mục đích:** Là xương sống của toàn bộ ứng dụng vì RentHub áp dụng mô hình **Single Activity** (chỉ có 1 `MainActivity`, tất cả màn hình còn lại là `Fragment`).
* **Cơ chế chống Memory Leak đặc biệt:**
  ```java
  @Override
  public void onDestroyView() {
      super.onDestroyView();
      if (loadingDialog != null && loadingDialog.isShowing()) {
          loadingDialog.dismiss();
      }
      loadingDialog = null;
      binding = null; // BẮT BUỘC: Giải phóng tham chiếu View khi Fragment bị huỷ giao diện
  }
  ```
* **Tích hợp Jetpack Navigation Component:**
  * `navigate(@IdRes int actionId)`: Chuyển màn hình theo `action` định nghĩa trong `nav_graph.xml`.
  * `navigate(@IdRes int actionId, Bundle bundle)`: Chuyển màn kèm gói dữ liệu `Bundle`.
  * `navigate(NavDirections directions)`: Chuyển màn bằng SafeArgs.
  * `popBackStack()`: Quay lại màn hình trước đó, kiểm tra an toàn tránh crash app.
* **Cơ chế bảo vệ tác vụ UI an toàn:**
  * Mọi thao tác hiển thị Toast, Dialog đều kiểm tra `isAdded() && getContext() != null` để tránh lỗi văng app khi Fragment đã bị ngắt kết nối khỏi Activity.

---

### 3. [`BaseViewModel.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseViewModel.java)
```java
public abstract class BaseViewModel extends ViewModel
```
* **Mục đích:** Cung cấp các biến `LiveData` chuẩn hóa trạng thái của mọi tác vụ bất đồng bộ (Network / Firestore).
* **3 Luồng dữ liệu cốt lõi:**
  1. `isLoading` (`LiveData<Boolean>`): Phát tín hiệu `true` khi bắt đầu gọi API và `false` khi hoàn tất để UI tự động bật/tắt xoay vòng Loading.
  2. `errorMessage` (`LiveData<String>`): Chứa nội dung lỗi tiếng Việt để UI hiển thị thông báo lỗi hoặc gán vào `setError()` của EditText.
  3. `successMessage` (`LiveData<String>`): Chứa thông điệp hoàn thành tác vụ (ví dụ: "Đăng nhập thành công", "Đã lưu phòng").
* **Nguyên lý Đóng gói (Encapsulation):**
  * Biến nội bộ là `MutableLiveData` (chỉ ViewModel mới có quyền thay đổi dữ liệu thông qua `setLoading()`, `setErrorMessage()`).
  * Biến công khai là `LiveData` (UI chỉ có quyền quan sát `.observe()`, không được can thiệp sửa đổi trái phép).

---

### 4. [`BaseAdapter.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/core/base/BaseAdapter.java)
```java
public abstract class BaseAdapter<T, VB extends ViewBinding> extends RecyclerView.Adapter<BaseAdapter.BaseViewHolder<VB>>
```
* **Mục đích:** Đơn giản hóa việc tạo `RecyclerView.Adapter` bằng cách gom toàn bộ mã lặp (ViewHolder, ViewBinding, ItemClick, Update List) vào một lớp tổng quát.
* **2 Tham số Generic:**
  * `T`: Kiểu thực thể dữ liệu của phần tử (ví dụ: `Room`, `Category`, `User`).
  * `VB`: Kiểu ViewBinding của từng dòng/thẻ giao diện (ví dụ: `ItemCategoryBinding`, `ItemFeaturedRoomBinding`).
* **Các hàm tiện ích quản lý danh sách:**
  * `setData(List<T> newList)`: Làm mới toàn bộ danh sách hiển thị và gọi `notifyDataSetChanged()`.
  * `addData(List<T> moreItems)`: Phục vụ tính năng phân trang (Pagination / Load more).
  * `removeItem(int position)`: Xóa mượt mà 1 phần tử có kèm hiệu ứng animation `notifyItemRemoved()`.
* **Sự kiện Click:**
  * Cung cấp interface `OnItemClickListener<T>`. Khi người dùng chạm vào bất kỳ thẻ phòng hay danh mục nào, Adapter tự động xác định chính xác vị trí an toàn `getBindingAdapterPosition()` và trả về đối tượng `item` tương ứng.
