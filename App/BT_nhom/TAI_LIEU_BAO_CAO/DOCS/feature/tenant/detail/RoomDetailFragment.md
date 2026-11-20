# 📄 RoomDetailFragment.java

**Đường dẫn file code:** [`feature/tenant/detail/RoomDetailFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/detail/RoomDetailFragment.java)  
**Package:** `com.project.homefinder.feature.tenant.detail`  
**Phân loại:** Feature Tenant (SCR_09)  
**Layout XML tương ứng:** `res/layout/fragment_room_detail.xml`  
**Kế thừa & Annotation:** `BaseFragment<FragmentRoomDetailBinding>`, `@AndroidEntryPoint`  

---

🎯 **Mục đích tổng quát:**  
Màn hình Chi tiết phòng trọ (Room Listing Detail Fragment - SCR_09) thuộc kiến trúc Single Activity (chạy bên trong `MainActivity` được điều hướng qua Jetpack `nav_graph.xml`). Chịu trách nhiệm hiển thị toàn diện thông tin một căn phòng trọ cho khách thuê: ViewPager2 hero slider ảnh với dot indicator và bộ đếm `X/Y`, thông số nhanh (diện tích, số tầng, sức chứa), bảng chi phí minh bạch (giá thuê, tiền điện, tiền nước, phí dịch vụ, tiền cọc), danh sách tiện ích phòng, thẻ uy tín chủ trọ, bản đồ thu nhỏ xem vị trí và thanh Sticky Bottom Bar với 2 hành động chính: **Gọi chủ nhà** (`ACTION_DIAL`) và **Đặt lịch xem phòng**.

---

## 📌 1. Tổng quan & Vị trí trong Kiến trúc

* **Vị trí trong dự án:** Nằm trong package `com.project.homefinder.feature.tenant.detail`, thuộc tầng Presentation (Giao diện Khách thuê) theo mô hình MVVM và chuẩn Single Activity.
* **Màn hình:** `SCR_09: Room Listing Detail` - Được điều hướng từ `HomeFragment` (qua Action `action_home_to_room_detail`) hoặc từ `SearchFragment` (qua Action `action_search_to_room_detail`).
* **Kế thừa:** `BaseFragment<FragmentRoomDetailBinding>`, tự động kế thừa cơ chế ViewBinding chống rò rỉ bộ nhớ qua `onDestroyView()`, hỗ trợ phương thức điều hướng an toàn `navigate()` và `navigateUp()`.
* **Annotation:** `@AndroidEntryPoint` giúp Dagger Hilt tự động quản lý vòng đời và tiêm các dependency cần thiết.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* `public static final String ARG_ROOM = "ARG_ROOM";`:
  * **Kiểu dữ liệu:** Hằng số `String`.
  * **Ý nghĩa:** Key đối số (Navigation Argument) để nhận đối tượng `Room` (triển khai `Serializable`) truyền từ `HomeFragment` hoặc `SearchFragment` qua `Bundle`.
* `public static final String ARG_ROOM_ID = "ARG_ROOM_ID";`:
  * **Kiểu dữ liệu:** Hằng số `String`.
  * **Ý nghĩa:** Key dự phòng nhận ID phòng nếu điều hướng qua Deep Link hoặc thông báo Push Notification.
* `private Room room;`:
  * **Kiểu dữ liệu:** `Room` (Model Entity).
  * **Ý nghĩa:** Đối tượng thực thể phòng trọ hiện tại chứa đầy đủ dữ liệu (giá thuê, diện tích, chi phí dịch vụ, số điện thoại chủ trọ, danh sách ảnh).
* `private ImageSliderAdapter sliderAdapter;`:
  * **Kiểu dữ liệu:** `ImageSliderAdapter` (RecyclerView.Adapter dùng trong ViewPager2).
  * **Ý nghĩa:** Adapter phụ trách nạp và hiển thị trượt ngang các ảnh phòng chất lượng cao trên Hero Slider.
* `private List<String> imageGalleryList = new ArrayList<>();`:
  * **Kiểu dữ liệu:** `List<String>`.
  * **Ý nghĩa:** Danh sách URL ảnh phòng trọ (lấy từ CDN Cloudinary/Cloud Firestore hoặc fallback mockup) để cấp dữ liệu cho `sliderAdapter` và truyền sang `ImageGalleryFragment` (SCR_10).
* `private boolean isFavorite = false;`:
  * **Kiểu dữ liệu:** `boolean`.
  * **Ý nghĩa:** Trạng thái lưu tin yêu thích hiện tại của phòng.

---

## ⚙️ 3. Các Phương Thức & Logic Cốt Lõi (Methods & Logic)

### 3.1. Phương thức `inflateViewBinding`
```java
@Override
protected FragmentRoomDetailBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
    return FragmentRoomDetailBinding.inflate(inflater, container, false);
}
```
* **Nhiệm vụ:** Nạp layout XML `fragment_room_detail.xml` thành ViewBinding và gắn vào container của NavHostFragment.

---

### 3.2. Phương thức `initView()` - Khởi tạo giao diện & nạp dữ liệu
```java
@Override
protected void initView() {
    if (getArguments() != null && getArguments().containsKey(ARG_ROOM)) {
        room = (Room) getArguments().getSerializable(ARG_ROOM);
    }
    if (room == null) {
        room = createDefaultMockRoom();
    }
    isFavorite = room.isFavorite();
    imageGalleryList = room.getFullImageGallery();

    setupImageSlider();
    bindRoomDetails();
}
```
* **Logic:** Kiểm tra `getArguments()` an toàn. Nếu Fragment nhận đối tượng `ARG_ROOM`, ép kiểu đối tượng về `Room`. Nếu mở trực tiếp hoặc preview, kích hoạt `createDefaultMockRoom()` đảm bảo màn hình luôn có đầy đủ dữ liệu và phòng ngừa lỗi `NullPointerException`.
* **Cập nhật danh sách ảnh:** Gọi `room.getFullImageGallery()` đảm bảo luôn có ít nhất 5 ảnh phòng chất lượng cao.

---

### 3.3. Phương thức `setupImageSlider()` & Dot Indicator động
```java
private void setupImageSlider() {
    sliderAdapter = new ImageSliderAdapter();
    sliderAdapter.setImages(imageGalleryList);
    binding.vpImageSlider.setAdapter(sliderAdapter);

    // Chạm vào ảnh -> Mở SCR_10 phóng to toàn màn hình
    sliderAdapter.setOnImageClickListener(position -> openFullscreenGallery(position));

    setupDotsIndicator(imageGalleryList.size());
    updateSlideCounter(0, imageGalleryList.size());

    binding.vpImageSlider.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
        @Override
        public void onPageSelected(int position) {
            super.onPageSelected(position);
            updateSlideCounter(position, imageGalleryList.size());
            updateDotsIndicator(position);
        }
    });
}
```
* **Logic kỹ thuật:**
  * Gắn `sliderAdapter` vào `binding.vpImageSlider`.
  * Bắt sự kiện click vào ảnh trên slider để điều hướng sang `ImageGalleryFragment` (SCR_10) qua `openFullscreenGallery(position)`.
  * Đăng ký `registerOnPageChangeCallback` trên ViewPager2: Khi người dùng vuốt sang ảnh mới, cập nhật số đếm góc trên (vd: `1/5` ➔ `2/5`) qua `updateSlideCounter()` và đổi chiều rộng chấm active (từ 12dp tròn sang 32dp viên nhộng) qua `updateDotsIndicator()`.

---

### 3.4. Phương thức `bindRoomDetails()` - Đổ dữ liệu chi tiết
```java
private void bindRoomDetails() {
    binding.tvDetailPrice.setText(String.format("%,d", (long) room.getPrice()).replace(',', '.'));
    binding.tvDetailTitle.setText(room.getTitle());
    binding.tvDetailAddress.setText(room.getAddress());

    // 3 thông số phòng chính
    binding.tvDetailArea.setText(room.getFormattedArea());
    binding.tvDetailFloor.setText(room.getFloor());
    binding.tvDetailCapacity.setText(room.getCapacity());

    // Bảng chi phí minh bạch
    binding.tvCostRent.setText(room.getFormattedPrice());
    binding.tvCostElectricity.setText(room.getElectricityPrice());
    binding.tvCostWater.setText(room.getWaterPrice());
    binding.tvCostService.setText(room.getServiceFee());
    binding.tvCostDeposit.setText(room.getFormattedDeposit());
    ...
}
```
* **Ý nghĩa:** Đồng bộ hóa tất cả các View trong layout `fragment_room_detail.xml` với dữ liệu của phòng trọ. Hiển thị thông số 3 ô nổi bật, chi phí minh bạch không mập mờ, nạp ảnh đại diện chủ trọ và ảnh bản đồ tĩnh bằng thư viện Glide.

---

### 3.5. Phương thức `initListener()` & Các hành động tương tác

* **Nút quay lại (`btnBack`):** Sử dụng `Navigation.findNavController(v).navigateUp()` để quay về màn hình trước đó trong BackStack của Single Activity.
* **Gọi điện trực tiếp (`makePhoneCall`):**
  ```java
  private void makePhoneCall() {
      String phone = room.getLandlordPhone();
      Intent callIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
      startActivity(callIntent);
  }
  ```
  * **Tại sao dùng `ACTION_DIAL` thay vì `ACTION_CALL`:** `ACTION_DIAL` chuyển số điện thoại của chủ nhà vào bàn phím quay số hệ thống, **không yêu cầu cấp quyền nguy hiểm `android.permission.CALL_PHONE`** tại runtime, vừa an toàn bảo mật, vừa cho phép người dùng tự xác nhận cuộc gọi.
* **Nhắn tin cho chủ trọ (`chatWithLandlord`):** Sử dụng `Intent(Intent.ACTION_SENDTO)` với scheme `smsto:` và soạn sẵn nội dung tin nhắn mẫu.
* **Chia sẻ tin đăng (`shareListing`):** Sử dụng `Intent.ACTION_SEND` với `Intent.createChooser` giúp chia sẻ nhanh lên Zalo, Messenger, Facebook hoặc Telegram.
* **Mở bản đồ vị trí (`openMapLocation`):**
  * Thử mở ứng dụng Google Maps chính thức bằng URI `geo:0,0?q=...`.
  * Nếu thiết bị không cài Google Maps, tự động fallback an toàn mở Google Maps trên trình duyệt Web.
* **Đặt lịch xem phòng (`showBookTourDialog`):** Hiển thị hộp thoại `MaterialAlertDialogBuilder` xác nhận lịch hẹn trực tiếp với tên chủ trọ.
* **Mở Gallery ảnh toàn màn hình (`openFullscreenGallery`):**
  ```java
  private void openFullscreenGallery(int startPosition) {
      Bundle bundle = new Bundle();
      bundle.putStringArrayList(ImageGalleryFragment.ARG_IMAGES, new ArrayList<>(imageGalleryList));
      bundle.putInt(ImageGalleryFragment.ARG_CURRENT_INDEX, startPosition);
      Navigation.findNavController(requireView()).navigate(R.id.action_room_detail_to_gallery, bundle);
  }
  ```

---

## 🔗 4. Mối Liên Kết & Luồng Dữ Liệu (Execution Flow)

```mermaid
sequenceDiagram
    autonumber
    actor Tenant as Khách thuê
    participant SearchHome as Home / Search Fragment
    participant DetailFrag as RoomDetailFragment (SCR_09)
    participant GalleryFrag as ImageGalleryFragment (SCR_10)
    participant PhoneApp as Ứng dụng Gọi điện (Dialer)

    Tenant->>SearchHome: Bấm chọn một phòng trọ trong danh sách
    SearchHome->>DetailFrag: navigate(action_..._to_room_detail, bundle)
    DetailFrag->>DetailFrag: initView() -> Giải nén Room, setupImageSlider(), bindRoomDetails()
    DetailFrag-->>Tenant: Hiển thị đầy đủ thông tin phòng, giá cả & bảng chi phí
    
    opt Khách thuê muốn xem ảnh to
        Tenant->>DetailFrag: Chạm vào ảnh trong Hero Slider
        DetailFrag->>GalleryFrag: navigate(action_room_detail_to_gallery, bundle)
        GalleryFrag-->>Tenant: Trình chiếu ảnh phóng to toàn màn hình (SCR_10)
    end

    opt Khách thuê muốn liên hệ
        Tenant->>DetailFrag: Bấm nút Sticky "Gọi chủ nhà"
        DetailFrag->>PhoneApp: startActivity(Intent.ACTION_DIAL, tel:0987654321)
        PhoneApp-->>Tenant: Mở bàn phím gọi với số chủ trọ được điền sẵn
    end
```

---

## ⚠️ 5. Cảnh Báo Tiềm Ẩn & Điểm Tối Ưu (Edge Cases & Notes)

1. **Rủi ro NullPointerException khi nhận Arguments:**
   * *Giải pháp đã thực hiện:* Luôn kiểm tra `containsKey(ARG_ROOM)` và cung cấp hàm fallback `createDefaultMockRoom()`, đảm bảo app không bao giờ bị crash nếu thiếu dữ liệu truyền sang.
2. **Kiểm tra vòng đời Fragment (`isAdded()` & `getContext() != null`):**
   * Trong các callback bất đồng bộ (ViewPager2 scroll, Dialog, Toast), luôn kiểm tra `isAdded()` và `getContext() != null` trước khi thao tác với View hoặc Context để ngăn ngừa lỗi `IllegalStateException`.
3. **Quyền riêng tư an toàn trên Android:**
   * Sử dụng `Intent.ACTION_DIAL` mở bàn phím gọi thay vì tự động thực hiện cuộc gọi ngầm, tuân thủ chính sách bảo mật của Google Play Store.