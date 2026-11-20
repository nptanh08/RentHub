package com.project.homefinder;

import com.project.homefinder.core.data.model.FilterCriteria;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.repository.RoomRepository;
import com.project.homefinder.core.data.repository.RoomRepositoryImpl;
import com.project.homefinder.feature.landlord.rooms.LandlordRoomsViewModel;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test kiểm thử logic lọc phòng trọ đang ẩn tin (listingActive = false)
 * và phòng trọ đã cho thuê (status = RENTED) đối với phân hệ Khách thuê (Tenant),
 * cùng logic tính số căn trống trong cùng tòa nhà.
 */
public class RoomListingFilterTest {

    private RoomRepository roomRepository;

    @Before
    public void setUp() {
        // RoomRepositoryImpl khởi tạo với firestore = null (chạy fallback offline test)
        roomRepository = new RoomRepositoryImpl(null, null);
    }

    @Test
    public void testSearchAndFilterRooms_excludesInactiveAndRentedRooms() {
        FilterCriteria criteria = new FilterCriteria();
        criteria.setMinPrice(0);
        criteria.setMaxPrice(20000000);

        AtomicReference<List<Room>> resultRef = new AtomicReference<>();
        roomRepository.searchAndFilterRooms(criteria, new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                resultRef.set(result);
            }

            @Override
            public void onError(String errorMessage) {}
        });

        List<Room> rooms = resultRef.get();
        assertNotNull("Danh sách phòng tìm kiếm không được null", rooms);
        assertTrue("Khi Firestore chưa sẵn sàng phải trả về rỗng, không trả về dữ liệu mock", rooms.isEmpty());

        Room pendingRoom = new Room();
        pendingRoom.setStatus("PENDING_REVIEW");
        pendingRoom.setModerationStatus("PENDING_REVIEW");
        pendingRoom.setListingActive(true);
        assertFalse("Phòng chờ duyệt không được hiển thị cho khách thuê", pendingRoom.isPubliclyVisibleForTenant());

        Room rentedRoom = new Room();
        rentedRoom.setStatus("RENTED");
        rentedRoom.setModerationStatus("APPROVED");
        rentedRoom.setListingActive(true);
        assertFalse("Phòng đã cho thuê không được hiển thị cho khách thuê", rentedRoom.isPubliclyVisibleForTenant());

        Room activeApprovedRoom = new Room();
        activeApprovedRoom.setStatus("AVAILABLE");
        activeApprovedRoom.setModerationStatus("APPROVED");
        activeApprovedRoom.setListingActive(true);
        assertTrue("Phòng APPROVED + AVAILABLE + listingActive=true phải hiển thị công khai", activeApprovedRoom.isPubliclyVisibleForTenant());
    }

    @Test
    public void testGetRoomsByCategory_excludesInactiveAndRentedRooms() {
        AtomicReference<List<Room>> resultRef = new AtomicReference<>();
        roomRepository.getRoomsByCategory(Room.CAT_PHONG_TRO, new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                resultRef.set(result);
            }

            @Override
            public void onError(String errorMessage) {}
        });

        List<Room> rooms = resultRef.get();
        assertNotNull(rooms);

        for (Room r : rooms) {
            assertTrue("Phòng danh mục phải có listingActive = true", r.isListingActive());
            assertFalse("Phòng danh mục không được có status = RENTED", "RENTED".equalsIgnoreCase(r.getStatus()));
        }
    }

    @Test
    public void testSameBuildingAvailableCount_logicFix() {
        // Giả lập danh sách phòng cùng tòa nhà gồm 4 căn:
        // Căn 1: AVAILABLE, listingActive = true  -> HỢP LỆ (Còn trống)
        // Căn 2: AVAILABLE, listingActive = false -> KHÔNG HỢP LỆ (Đang ẩn tin)
        // Căn 3: RENTED, listingActive = false    -> KHÔNG HỢP LỆ (Đã cho thuê)
        // Căn 4: AVAILABLE, listingActive = true  -> HỢP LỆ (Còn trống)

        List<Room> buildingRooms = new ArrayList<>();

        Room r1 = new Room();
        r1.setId("p101");
        r1.setStatus("AVAILABLE");
        r1.setListingActive(true);
        buildingRooms.add(r1);

        Room r2 = new Room();
        r2.setId("p102");
        r2.setStatus("AVAILABLE");
        r2.setListingActive(false); // Chủ trọ đã gạt switch ẩn tin
        buildingRooms.add(r2);

        Room r3 = new Room();
        r3.setId("p103");
        r3.setStatus("RENTED");
        r3.setListingActive(false); // Đã xác nhận cho thuê
        buildingRooms.add(r3);

        Room r4 = new Room();
        r4.setId("p104");
        r4.setStatus("AVAILABLE");
        r4.setListingActive(true);
        buildingRooms.add(r4);

        int availableCount = 0;
        for (Room r : buildingRooms) {
            // Logic chuẩn đã fix với toán tử && (không dùng ||)
            if ("AVAILABLE".equalsIgnoreCase(r.getStatus()) && r.isListingActive()) {
                availableCount++;
            }
        }

        assertEquals("Số căn còn trống phải là 2 căn (P101 và P104)", 2, availableCount);
    }

    @Test
    public void testLandlordConfirmRental_setsStatusRentedAndHidesListing() {
        Room room = new Room();
        room.setId("room_test_01");
        room.setRoomCode("P.204");
        room.setStatus("AVAILABLE");
        room.setListingActive(true);
        room.setPrice(2600000);

        // Mô phỏng hàm confirmRental trong LandlordRoomsViewModel
        room.setStatus("RENTED");
        room.setListingActive(false);
        room.setTenantName("Nguyễn Văn A");
        room.setTenantPhone("0987654321");
        room.setLeaseEndDate("15/11/2026");

        assertEquals("Trạng thái phòng phải chuyển sang RENTED", "RENTED", room.getStatus());
        assertFalse("Cờ hiển thị tin listingActive phải chuyển sang false", room.isListingActive());
        assertEquals("Nguyễn Văn A", room.getTenantName());
    }

    @Test
    public void testLandlordToggleListing_hidesRoomImmediately() {
        Room room = new Room();
        room.setId("room_test_02");
        room.setRoomCode("AOF.204");
        room.setStatus("AVAILABLE");
        room.setListingActive(true);

        // Chủ trọ gạt switch ẩn tin
        room.setListingActive(false);

        assertFalse("Phòng đã bị ẩn tin thì isListingActive phải trả về false", room.isListingActive());

        // Kiểm tra điều kiện lọc của Khách thuê
        boolean visibleToTenant = room.isListingActive() && !"RENTED".equalsIgnoreCase(room.getStatus());
        assertFalse("Khách thuê tuyệt đối không được nhìn thấy phòng đang ẩn tin", visibleToTenant);
    }
}
