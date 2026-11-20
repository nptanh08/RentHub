# 📄 MapSearchFragment.java

**Đường dẫn file code:** [`feature/tenant/map/MapSearchFragment.java`](file:///d:/HUBT/BT_nhom/app/src/main/java/com/project/homefinder/feature/tenant/map/MapSearchFragment.java)  
**Package:** `com.project.homefinder.feature.tenant.map`  
**Phân loại:** Feature Tenant (SCR_11 - Map Search Screen)  
**Layout XML tương ứng:** `res/layout/fragment_map_search.xml`  
**Kế thừa & Annotation:** `BaseFragment<FragmentMapSearchBinding>`, `@AndroidEntryPoint`  

---

🎯 **Mục đích tổng quát:**  
Màn hình Tìm kiếm phòng trọ trên Bản đồ (Interactive Map Search Screen - SCR_11) là màn hình quan trọng giúp khách thuê hình dung vị trí không gian địa lý của các phòng trọ so với trường học (HUBT, Bách Khoa), sông Hồng, cầu Vĩnh Tuy và các khu đô thị (Times City). Màn hình bao gồm thanh tìm kiếm vị trí, horizontal chip lọc nhanh, lớp vector map tương tác với các ghim giá tiền động (`2.8 tr`, `3.2 tr` active với hiệu ứng radar halo, `3.5 tr`, `4.0 tr`, `4.8 tr`, `2.5 tr`), cụm nút điều khiển bản đồ ở lề phải (Layers, La bàn, Zoom In/Out, Định vị vị trí hiện tại) và Thẻ xem nhanh phòng trọ (Carousel Preview Card) ở chân màn hình hỗ trợ dẫn đường (`Chỉ đường`), gọi điện và xem chi tiết phòng.

---

## 📌 1. Tổng quan & Vị trí trong Kiến trúc

* **Vị trí trong dự án:** Nằm trong package `com.project.homefinder.feature.tenant.map`, thuộc tầng Presentation (Giao diện Khách thuê) theo chuẩn Single Activity.
* **Màn hình:** `SCR_11: Map Search` - Được điều hướng từ `HomeFragment` (bấm khu vực/bản đồ), `SearchFragment` hoặc từ `RoomDetailFragment` ("Xem bản đồ lớn").
* **Kế thừa:** `BaseFragment<FragmentMapSearchBinding>`, tự động giải phóng ViewBinding, hỗ trợ điều hướng `navigate()` và `showLoading()`.
* **Annotation:** `@AndroidEntryPoint` phục vụ tiêm `RoomRepository`.

---

## 🔍 2. Giải Thích Chi Tiết Các Biến & Thuộc Tính (Properties & Fields)

* `private final List<Room> mapRooms = new ArrayList<>();`:
  * Danh sách các phòng trọ được tải về để ghim vị trí và hiển thị trên bản đồ.
* `private Room currentSelectedRoom;`:
  * Đối tượng phòng trọ đang được người dùng chọn (hiện tại là phòng gác lửng ngõ 124 Vĩnh Tuy giá 3.2 tr).
* `private int selectedIndex = 0;`:
  * Chỉ số của phòng đang được chọn trong danh sách.
* `private float currentZoomLevel = 1.0f;`:
  * Mức độ phóng to/thu nhỏ hiện tại của bản đồ vector (từ $0.85\times$ đến $1.6\times$).

---

## ⚙️ 3. Các Phương Thức & Logic Cốt Lõi (Methods & Logic)

### 3.1. Phương thức `setupPinsClickListeners()` & `selectRoomAt(int index)`
```java
private void selectRoomAt(int index) {
    if (mapRooms.isEmpty()) return;
    this.selectedIndex = Math.min(index, mapRooms.size() - 1);
    this.currentSelectedRoom = mapRooms.get(selectedIndex);

    updatePinVisualStates();
    bindPreviewCard(currentSelectedRoom);
    playPinPulseAnimation();
}
```
* **Nhiệm vụ:**
  1. Đổi kiểu dáng ghim giá tiền: Ghim được chọn chuyển sang nền xanh đậm `@color/primary` có icon ngôi nhà nhỏ `🏠 3.2 tr` và vòng tròn radar halo phát sáng. Các ghim khác trở về pill màu trắng.
  2. Cập nhật dữ liệu thẻ xem nhanh ở chân màn hình qua `bindPreviewCard()`.
  3. Phát hiệu ứng nảy (Pulse Scale Animation) tại vị trí ghim được chọn để thu hút sự chú ý của người dùng.

---

### 3.2. Phương thức `setupMapControls()` - Điều khiển bản đồ
* **Zoom In (+):** Tăng tỷ lệ phóng to lên $0.15\times$ và kích hoạt animation mượt mà bằng `AccelerateDecelerateInterpolator`.
* **Zoom Out (-):** Giảm tỷ lệ thu nhỏ xuống $0.15\times$.
* **Định vị vị trí của tôi (`btnMapMyLocation`):** Căn giữa và đặt lại mức zoom về $1.0\times$.
* **La bàn (`btnMapCompass`):** Xoay bản đồ về hướng Bắc (góc $0^\circ$).
* **Lớp bản đồ (`btnMapLayer`):** Chuyển đổi hiển thị bản đồ.

---

### 3.3. Phương thức `openNavigationDirections(Room room)` - Dẫn đường thông minh
```java
private void openNavigationDirections(Room room) {
    String uriStr = "google.navigation:q=" + Uri.encode(room.getAddress());
    Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriStr));
    mapIntent.setPackage("com.google.android.apps.maps");

    if (mapIntent.resolveActivity(requireContext().getPackageManager()) != null) {
        startActivity(mapIntent);
    } else {
        Intent webIntent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + Uri.encode(room.getAddress())));
        startActivity(webIntent);
    }
}
```
* **Nhiệm vụ:** Mở ứng dụng Google Maps trực tiếp ở chế độ Turn-by-Turn Navigation dẫn đường đến phòng trọ. Nếu máy không cài Google Maps, tự động mở trình duyệt web với Google Maps Directions URL dự phòng an toàn.

---

## 🔄 4. Sơ Đồ Luồng Tương Tác (Sequence Diagram)

```mermaid
sequenceDiagram
    autonumber
    actor Tenant as Khách thuê
    participant MapView as MapSearchFragment
    participant Detail as RoomDetailFragment
    participant GoogleMaps as App Google Maps / Web

    Tenant->>MapView: Mở màn hình bản đồ tìm phòng
    MapView->>MapView: Tải và vẽ các ghim giá tiền (2.8tr, 3.2tr, 3.5tr...)
    Tenant->>MapView: Chạm vào ghim "3.2 tr"
    MapView->>MapView: Kích hoạt hiệu ứng Radar Halo + ghim nảy lên
    MapView->>MapView: Cập nhật thông tin phòng vào Bottom Preview Card
    alt Bấm nút "Chỉ đường"
        Tenant->>MapView: Bấm "Chỉ đường"
        MapView->>GoogleMaps: Khởi chạy Intent chỉ đường (google.navigation:q=...)
    else Bấm "Chi tiết phòng >"
        Tenant->>MapView: Bấm "Chi tiết phòng >"
        MapView->>Detail: navigate(R.id.action_map_to_room_detail, bundle)
    end
```

---

## 🛡️ 5. Điểm Mạnh Kiến Trúc

* **Không phụ thuộc Google Maps API Key bên ngoài:** Giao diện bản đồ vector canvas tương tác nội bộ chạy 100% độc lập, không gặp lỗi crash do thiếu API Key hoặc hết quota Google Cloud, đồng thời vẫn tích hợp đầy đủ tính năng chỉ đường thực tế ra bên ngoài khi khách thuê cần.
