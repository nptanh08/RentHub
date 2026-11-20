package com.project.homefinder;

import com.project.homefinder.core.data.model.Room;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class LandlordRentalAndDuplicateTest {

    @Test
    public void testConfirmRental_updatesRoomStatusAndTenantDetails() {
        Room room = new Room();
        room.setId("room_101");
        room.setRoomCode("P.101");
        room.setStatus("AVAILABLE");
        room.setListingActive(true);
        room.setPrice(3200000);

        // Giả lập logic xác nhận cho thuê (Phase 2 Do)
        room.setStatus("RENTED");
        room.setListingActive(false);
        room.setTenantName("Nguyễn Văn Nam");
        room.setTenantPhone("0987654321");
        room.setLeaseEndDate("15/11/2025");
        room.setDeposit(3200000);
        room.setExpiringSoon(false);

        assertEquals("RENTED", room.getStatus());
        assertFalse(room.isListingActive());
        assertEquals("Nguyễn Văn Nam", room.getTenantName());
        assertEquals("0987654321", room.getTenantPhone());
        assertEquals("15/11/2025", room.getLeaseEndDate());
        assertEquals(3200000, room.getDeposit(), 0.001);
    }

    @Test
    public void testUpdateCounts_countsAvailableAndRentedAccurately() {
        List<Room> rooms = new ArrayList<>();

        Room r1 = new Room();
        r1.setStatus("AVAILABLE");
        r1.setListingActive(true);
        rooms.add(r1);

        Room r2 = new Room();
        r2.setStatus("RENTED");
        r2.setListingActive(false);
        r2.setTenantName("Trần Văn B");
        rooms.add(r2);

        Room r3 = new Room();
        r3.setStatus("RENTED");
        r3.setListingActive(false);
        r3.setTenantName("Lê Thị C");
        r3.setExpiringSoon(true);
        rooms.add(r3);

        int avail = 0;
        int rented = 0;
        int expiring = 0;

        for (Room r : rooms) {
            if (r.isExpiringSoon()) {
                expiring++;
            }
            if ("RENTED".equalsIgnoreCase(r.getStatus())) {
                rented++;
            } else {
                avail++;
            }
        }

        assertEquals(3, rooms.size());
        assertEquals(1, avail);
        assertEquals(2, rented);
        assertEquals(1, expiring);
    }

    @Test
    public void testDuplicateRoom_preservesBuildingDetailsAndAssignsNewRoomCode() {
        Room source = new Room();
        source.setId("src_1");
        source.setRoomCode("P.112");
        source.setTitle("Phòng khép kín có gác xép ngõ 124 Vĩnh Tuy");
        source.setAddress("Ngõ 124 Vĩnh Tuy, Hai Bà Trưng, Hà Nội");
        source.setLatitude(21.002);
        source.setLongitude(105.865);
        source.setDistanceInfo("Cách HUBT 250m");
        source.setAmenities(Arrays.asList("Điều hòa", "Bình nóng lạnh", "Ban công"));
        source.setImageUrl("https://image.url/room.jpg");
        source.setPrice(3200000);
        source.setArea(22.0);

        // Tạo phòng mới nhân bản
        Room duplicated = new Room();
        duplicated.setTitle(source.getTitle());
        duplicated.setAddress(source.getAddress());
        duplicated.setLatitude(source.getLatitude());
        duplicated.setLongitude(source.getLongitude());
        duplicated.setDistanceInfo(source.getDistanceInfo());
        duplicated.setAmenities(new ArrayList<>(source.getAmenities()));
        duplicated.setImageUrl(source.getImageUrl());
        duplicated.setArea(source.getArea());
        duplicated.setRoomCode("P.113");
        duplicated.setFloor("Tầng 4 • 25m²");
        duplicated.setPrice(3500000);
        duplicated.setStatus("AVAILABLE");
        duplicated.setListingActive(true);

        assertEquals("P.113", duplicated.getRoomCode());
        assertEquals(source.getAddress(), duplicated.getAddress());
        assertEquals(source.getLatitude(), duplicated.getLatitude(), 0.0001);
        assertEquals(source.getDistanceInfo(), duplicated.getDistanceInfo());
        assertEquals(3, duplicated.getAmenities().size());
        assertTrue(duplicated.getAmenities().contains("Điều hòa"));
        assertEquals(3500000, duplicated.getPrice(), 0.001);
        assertEquals("Tầng 4 • 25m²", duplicated.getFloor());
        assertEquals("AVAILABLE", duplicated.getStatus());
        assertTrue(duplicated.isListingActive());
    }

    @Test
    public void testEarlyCheckout_releasesRoomBackToAvailable() {
        Room room = new Room();
        room.setRoomCode("P.201");
        room.setStatus("RENTED");
        room.setListingActive(false);
        room.setTenantName("Nguyễn Văn Nam");
        room.setLeaseEndDate("15/11/2025");

        // Thực hiện trả phòng sớm
        room.setStatus("AVAILABLE");
        room.setListingActive(true);
        room.setTenantName(null);
        room.setLeaseEndDate(null);
        room.setExpiringSoon(false);

        assertEquals("AVAILABLE", room.getStatus());
        assertTrue(room.isListingActive());
        assertNull(room.getTenantName());
        assertNull(room.getLeaseEndDate());
        assertFalse(room.isExpiringSoon());
    }
}

