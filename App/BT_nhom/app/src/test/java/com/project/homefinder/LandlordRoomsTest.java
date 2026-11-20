package com.project.homefinder;

import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.data.repository.RoomRepository;
import com.project.homefinder.feature.landlord.rooms.LandlordRoomsViewModel;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test kiểm thử logic nghiệp vụ Màn hình Quản lý Danh sách Phòng của tôi (LandlordRoomsFragment).
 */
public class LandlordRoomsTest {

    private List<Room> mockRooms;

    @Before
    public void setUp() {
        mockRooms = new ArrayList<>();

        // Card 1: P.201 - Tầng 2 • 22m² (AVAILABLE)
        Room r1 = new Room("landlord_room_201", "Phòng khép kín ban công ngõ 124 Vĩnh Tuy", 3200000, 22.0,
                "Ngõ 124 Vĩnh Tuy, Hai Bà Trưng, Hà Nội", "Cơ sở Vĩnh Tuy",
                Room.CAT_PHONG_TRO, "", "Full nội thất", true, 4.9, 12, "walk",
                Arrays.asList("Full nội thất", "WC riêng"));
        r1.setRoomCode("P.201");
        r1.setFloor("Tầng 2 • 22m²");
        r1.setStatus("AVAILABLE");
        r1.setListingActive(true);
        r1.setAppointmentCount(1);
        mockRooms.add(r1);

        // Card 2: P.301 - Tầng 3 • 28m² (AVAILABLE)
        Room r2 = new Room("landlord_room_301", "Studio gác xép ban công thoáng ngõ 124 Vĩnh Tuy", 3800000, 28.0,
                "Ngõ 124 Vĩnh Tuy, Hai Bà Trưng, Hà Nội", "Cơ sở Vĩnh Tuy",
                Room.CAT_CHUNG_CU_MINI, "", "Ban công riêng", true, 5.0, 19, "walk",
                Arrays.asList("Ban công riêng", "Điều hòa Inverter"));
        r2.setRoomCode("P.301");
        r2.setFloor("Tầng 3 • 28m²");
        r2.setStatus("AVAILABLE");
        r2.setListingActive(true);
        r2.setAppointmentCount(1);
        mockRooms.add(r2);

        // Card 3: P.402 - Tầng 4 • 25m² (RENTED)
        Room r3 = new Room("landlord_room_402", "Studio full đồ ngõ 156 Lạc Trung (P.402)", 4500000, 25.0,
                "Ngõ 156 Lạc Trung, Hai Bà Trưng, Hà Nội", "Cơ sở Lạc Trung",
                Room.CAT_CHUNG_CU_MINI, "", "Đã thuê", true, 4.8, 14, "walk",
                Arrays.asList("Full đồ", "Thang máy"));
        r3.setRoomCode("P.402");
        r3.setFloor("Tầng 4 • 25m²");
        r3.setStatus("RENTED");
        r3.setListingActive(false);
        r3.setTenantName("H.V. Nam");
        r3.setLeaseEndDate("15/06/2025");
        mockRooms.add(r3);

        // Card 4: P.102 - Tầng 1 • 20m² (EXPIRING SOON)
        Room r4 = new Room("landlord_room_102", "Phòng trọ tầng 1 khép kín ngõ 124 Vĩnh Tuy", 2800000, 20.0,
                "Ngõ 124 Vĩnh Tuy, Hai Bà Trưng, Hà Nội", "Cơ sở Vĩnh Tuy",
                Room.CAT_PHONG_TRO, "", "Sắp trống", true, 4.7, 8, "walk",
                Arrays.asList("Tầng 1", "Khép kín"));
        r4.setRoomCode("P.102");
        r4.setFloor("Tầng 1 • 20m²");
        r4.setStatus("RENTED");
        r4.setListingActive(false);
        r4.setTenantName("Trần Anh Đức");
        r4.setLeaseEndDate("30/11/2024");
        r4.setExpiringNotice("Khách báo trả phòng vào 30/11/2024");
        r4.setExpiringDaysLeft(18);
        r4.setExpiringSoon(true);
        mockRooms.add(r4);
    }

    @Test
    public void testRoomModelLandlordFields() {
        Room r = mockRooms.get(3); // P.102
        assertEquals("P.102", r.getRoomCode());
        assertEquals("Trần Anh Đức", r.getTenantName());
        assertEquals("30/11/2024", r.getLeaseEndDate());
        assertEquals(18, r.getExpiringDaysLeft());
        assertTrue(r.isExpiringSoon());
        assertFalse(r.isListingActive());
        assertEquals("2.8 tr/tháng", r.getFormattedPrice());
        assertEquals("20m²", r.getFormattedArea());
    }

    @Test
    public void testFilterAllRooms() {
        List<Room> all = new ArrayList<>(mockRooms);
        assertEquals(4, all.size());
    }

    @Test
    public void testFilterAvailableRooms() {
        List<Room> available = new ArrayList<>();
        for (Room r : mockRooms) {
            if ("AVAILABLE".equalsIgnoreCase(r.getStatus()) || r.isListingActive()) {
                available.add(r);
            }
        }
        assertEquals(2, available.size());
        assertEquals("P.201", available.get(0).getRoomCode());
        assertEquals("P.301", available.get(1).getRoomCode());
    }

    @Test
    public void testFilterRentedRooms() {
        List<Room> rented = new ArrayList<>();
        for (Room r : mockRooms) {
            if ("RENTED".equalsIgnoreCase(r.getStatus()) && !r.isListingActive()) {
                rented.add(r);
            }
        }
        assertEquals(2, rented.size());
        assertEquals("P.402", rented.get(0).getRoomCode());
        assertEquals("P.102", rented.get(1).getRoomCode());
    }

    @Test
    public void testFilterExpiringRooms() {
        List<Room> expiring = new ArrayList<>();
        for (Room r : mockRooms) {
            if (r.isExpiringSoon()) {
                expiring.add(r);
            }
        }
        assertEquals(1, expiring.size());
        assertEquals("P.102", expiring.get(0).getRoomCode());
        assertEquals(18, expiring.get(0).getExpiringDaysLeft());
    }

    @Test
    public void testSearchByRoomCode() {
        String query = "402";
        List<Room> result = new ArrayList<>();
        for (Room r : mockRooms) {
            if (r.getRoomCode().toLowerCase().contains(query.toLowerCase())) {
                result.add(r);
            }
        }
        assertEquals(1, result.size());
        assertEquals("P.402", result.get(0).getRoomCode());
        assertEquals("Studio full đồ ngõ 156 Lạc Trung (P.402)", result.get(0).getTitle());
    }

    @Test
    public void testSearchByAddress() {
        String query = "Lạc Trung";
        List<Room> result = new ArrayList<>();
        for (Room r : mockRooms) {
            if (r.getAddress().toLowerCase().contains(query.toLowerCase())) {
                result.add(r);
            }
        }
        assertEquals(1, result.size());
        assertEquals("P.402", result.get(0).getRoomCode());

        query = "Vĩnh Tuy";
        result.clear();
        for (Room r : mockRooms) {
            if (r.getAddress().toLowerCase().contains(query.toLowerCase())) {
                result.add(r);
            }
        }
        assertEquals(3, result.size());
    }

    @Test
    public void testToggleListingStatus() {
        Room r1 = mockRooms.get(0);
        assertTrue(r1.isListingActive());

        // Tắt tin
        r1.setListingActive(false);
        assertFalse(r1.isListingActive());

        // Bật lại tin
        r1.setListingActive(true);
        assertTrue(r1.isListingActive());
    }

    @Test
    public void testPublishExpiringRoom() {
        Room r4 = mockRooms.get(3); // P.102 Sắp trống
        assertFalse(r4.isListingActive());
        assertTrue(r4.isExpiringSoon());

        // Chủ trọ bấm "Bật đăng tin tìm khách mới"
        r4.setListingActive(true);
        assertTrue(r4.isListingActive());
    }
}
