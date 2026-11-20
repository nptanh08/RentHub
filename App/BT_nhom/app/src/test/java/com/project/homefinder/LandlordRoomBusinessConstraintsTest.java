package com.project.homefinder;

import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.feature.landlord.rooms.LandlordRoomListItem;

import org.junit.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

/**
 * Kiểm thử các ràng buộc nghiệp vụ xóa phòng trọ, validation số tầng, gom nhóm tòa nhà và danh sách ảnh (GEMINI.md Rule)
 */
public class LandlordRoomBusinessConstraintsTest {

    // Helper logic kiểm tra điều kiện xóa phòng
    public enum DeleteRoomValidationResult {
        ALLOWED,
        BLOCKED_RENTED_ACTIVE,
        BLOCKED_PENDING_APPOINTMENTS
    }

    public static DeleteRoomValidationResult validateCanDeleteRoom(Room room) {
        if (room == null) return DeleteRoomValidationResult.ALLOWED;
        boolean isOccupied = "RENTED".equalsIgnoreCase(room.getStatus())
                || (room.getTenantName() != null && !room.getTenantName().trim().isEmpty())
                || (room.getLeaseEndDate() != null && !room.getLeaseEndDate().trim().isEmpty())
                || room.isExpiringSoon();
        if (isOccupied) {
            return DeleteRoomValidationResult.BLOCKED_RENTED_ACTIVE;
        }
        if (room.getAppointmentCount() > 0) {
            return DeleteRoomValidationResult.BLOCKED_PENDING_APPOINTMENTS;
        }
        return DeleteRoomValidationResult.ALLOWED;
    }

    // Helper trích xuất số tầng tối đa
    public static int extractMaxFloors(String floorStr) {
        if (floorStr == null || floorStr.isEmpty()) return 5;
        Matcher matcher = Pattern.compile("/\\s*(\\d+)").matcher(floorStr);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (Exception ignored) {}
        }
        return 5;
    }

    // Helper validate số tầng
    public static boolean validateFloor(int floorNum, int maxFloors) {
        return floorNum >= 1 && floorNum <= maxFloors;
    }

    // Helper validate diện tích
    public static boolean validateArea(double area) {
        return area > 0;
    }

    @Test
    public void testDeleteRoom_blockedWhenRoomIsRented() {
        Room rentedRoom = new Room();
        rentedRoom.setId("room_101");
        rentedRoom.setRoomCode("P.101");
        rentedRoom.setStatus("RENTED");
        rentedRoom.setTenantName("Nguyễn Văn A");
        rentedRoom.setLeaseEndDate("30/12/2025");
        rentedRoom.setAppointmentCount(0);

        DeleteRoomValidationResult result = validateCanDeleteRoom(rentedRoom);
        assertEquals(DeleteRoomValidationResult.BLOCKED_RENTED_ACTIVE, result);
    }

    @Test
    public void testDeleteRoom_blockedWhenTenantNameExistsEvenIfStatusAvailable() {
        // Phòng có khách thuê nhưng status sơ suất để AVAILABLE
        Room roomWithTenant = new Room();
        roomWithTenant.setId("room_101_tenant");
        roomWithTenant.setRoomCode("P.101");
        roomWithTenant.setStatus("AVAILABLE");
        roomWithTenant.setTenantName("Trần Văn B");
        roomWithTenant.setLeaseEndDate("15/11/2026");

        DeleteRoomValidationResult result = validateCanDeleteRoom(roomWithTenant);
        assertEquals(DeleteRoomValidationResult.BLOCKED_RENTED_ACTIVE, result);
    }

    @Test
    public void testDeleteRoom_blockedWhenExpiringSoon() {
        Room expiringRoom = new Room();
        expiringRoom.setId("room_expiring");
        expiringRoom.setRoomCode("P.201");
        expiringRoom.setExpiringSoon(true);
        expiringRoom.setTenantName("Lê Thị C");

        DeleteRoomValidationResult result = validateCanDeleteRoom(expiringRoom);
        assertEquals(DeleteRoomValidationResult.BLOCKED_RENTED_ACTIVE, result);
    }

    @Test
    public void testDeleteRoom_blockedWhenRoomHasAppointments() {
        Room roomWithAppointments = new Room();
        roomWithAppointments.setId("room_102");
        roomWithAppointments.setRoomCode("P.102");
        roomWithAppointments.setStatus("AVAILABLE");
        roomWithAppointments.setAppointmentCount(2);

        DeleteRoomValidationResult result = validateCanDeleteRoom(roomWithAppointments);
        assertEquals(DeleteRoomValidationResult.BLOCKED_PENDING_APPOINTMENTS, result);
    }

    @Test
    public void testDeleteRoom_allowedWhenRoomIsAvailableAndNoAppointments() {
        Room emptyRoom = new Room();
        emptyRoom.setId("room_103");
        emptyRoom.setRoomCode("P.103");
        emptyRoom.setStatus("AVAILABLE");
        emptyRoom.setAppointmentCount(0);

        DeleteRoomValidationResult result = validateCanDeleteRoom(emptyRoom);
        assertEquals(DeleteRoomValidationResult.ALLOWED, result);
    }

    @Test
    public void testExtractMaxFloors_correctlyParsesBuildingFloors() {
        assertEquals(5, extractMaxFloors("Tầng 3 / 5"));
        assertEquals(8, extractMaxFloors("Tầng 2 / 8"));
        assertEquals(12, extractMaxFloors("Tầng 10/12"));
        assertEquals(5, extractMaxFloors("Tầng 3")); // Mặc định 5
        assertEquals(5, extractMaxFloors(null));     // Mặc định 5
    }

    @Test
    public void testFloorValidation_preventsExceedingMaxFloors() {
        int maxFloors = 5;

        // Tầng hợp lệ
        assertTrue(validateFloor(1, maxFloors));
        assertTrue(validateFloor(3, maxFloors));
        assertTrue(validateFloor(5, maxFloors));

        // Tầng không hợp lệ
        assertFalse(validateFloor(0, maxFloors));   // Tầng 0 không hợp lệ
        assertFalse(validateFloor(-1, maxFloors));  // Tầng âm không hợp lệ
        assertFalse(validateFloor(6, maxFloors));   // Vượt quá 5 tầng tòa nhà
        assertFalse(validateFloor(10, maxFloors));  // Vượt quá 5 tầng tòa nhà
    }

    @Test
    public void testAreaValidation_requiresPositiveNumber() {
        assertTrue(validateArea(25.0));
        assertTrue(validateArea(15.5));
        assertFalse(validateArea(0.0));
        assertFalse(validateArea(-5.0));
    }

    @Test
    public void testDeleteRoomFromList_updatesListAndCountProperly() {
        List<Room> roomList = new ArrayList<>();

        Room r1 = new Room();
        r1.setId("r1");
        r1.setRoomCode("P.101");
        r1.setStatus("AVAILABLE");
        roomList.add(r1);

        Room r2 = new Room();
        r2.setId("r2");
        r2.setRoomCode("P.102");
        r2.setStatus("RENTED");
        roomList.add(r2);

        Room r3 = new Room();
        r3.setId("r3");
        r3.setRoomCode("P.103");
        r3.setStatus("AVAILABLE");
        roomList.add(r3);

        assertEquals(3, roomList.size());

        // Xóa phòng r3 (AVAILABLE)
        assertEquals(DeleteRoomValidationResult.ALLOWED, validateCanDeleteRoom(r3));
        roomList.remove(r3);

        assertEquals(2, roomList.size());
        assertFalse(roomList.contains(r3));
        assertTrue(roomList.contains(r1));
        assertTrue(roomList.contains(r2));
    }

    @Test
    public void testRoomBuildingNameResolution_groupsCorrectlyByAddress() {
        Room rVinhTuy = new Room();
        rVinhTuy.setAddress("Số 18 Ngõ 124 Vĩnh Tuy, Q. Hai Bà Trưng");
        assertEquals("Số 18 Ngõ 124 Vĩnh Tuy, Q. Hai Bà Trưng", rVinhTuy.getBuildingName());

        Room rLacTrung = new Room();
        rLacTrung.setAddress("Ngõ 156 Lạc Trung, Hai Bà Trưng, Hà Nội");
        assertEquals("Ngõ 156 Lạc Trung, Hai Bà Trưng, Hà Nội", rLacTrung.getBuildingName());

        Room rCustom = new Room();
        rCustom.setAddress("123 Phố Huế, Hai Bà Trưng");
        rCustom.setBuildingName("Tòa Nhà Phố Huế");
        assertEquals("Tòa Nhà Phố Huế", rCustom.getBuildingName());

        Room rEmpty = new Room();
        assertEquals("", rEmpty.getBuildingName());
    }

    @Test
    public void testRoomGroupingLogic_createsBuildingHeadersAndItems() {
        List<Room> rooms = new ArrayList<>();

        Room r1 = new Room();
        r1.setId("p1");
        r1.setBuildingName("Minh Khai");
        r1.setAddress("Đường Minh Khai");
        r1.setStatus("AVAILABLE");

        Room r2 = new Room();
        r2.setId("p2");
        r2.setBuildingName("Minh Khai");
        r2.setAddress("Đường Minh Khai");
        r2.setStatus("RENTED");

        Room r3 = new Room();
        r3.setId("p3");
        r3.setBuildingName("Cơ sở Chùa Láng");
        r3.setAddress("Phố Chùa Láng");
        r3.setStatus("AVAILABLE");

        rooms.add(r1);
        rooms.add(r2);
        rooms.add(r3);

        Map<String, List<Room>> grouped = new LinkedHashMap<>();
        for (Room r : rooms) {
            String bName = r.getBuildingName();
            if (!grouped.containsKey(bName)) {
                grouped.put(bName, new ArrayList<>());
            }
            grouped.get(bName).add(r);
        }

        assertEquals(2, grouped.size());
        assertTrue(grouped.containsKey("Minh Khai"));
        assertTrue(grouped.containsKey("Cơ sở Chùa Láng"));
        assertEquals(2, grouped.get("Minh Khai").size());
        assertEquals(1, grouped.get("Cơ sở Chùa Láng").size());
    }

    @Test
    public void testRoomImages_noMockImagesInjected() {
        Room room = new Room();
        room.setId("room_real");
        room.setTitle("Phòng trọ thực tế");
        room.setImageUrl("https://images.unsplash.com/photo-myroom.jpg");

        List<String> images = room.getResolvedImages();
        // Không tự chèn 5 ảnh mock duplex
        assertEquals(1, images.size());
        assertEquals("https://images.unsplash.com/photo-myroom.jpg", images.get(0));
    }

    @Test
    public void testRentalRecord_creationAndStatus() {
        com.project.homefinder.core.data.model.RentalRecord record = new com.project.homefinder.core.data.model.RentalRecord(
                "RR_TEST_01",
                "room_101",
                "P.101",
                "Ngõ 124 Vĩnh Tuy",
                "Nguyễn Văn An",
                "0988111222",
                "01/10/2024",
                "01/10/2025",
                3500000.0,
                3500000.0,
                "Thuê phòng có ban công"
        );

        assertEquals("RR_TEST_01", record.getId());
        assertEquals("room_101", record.getRoomId());
        assertEquals("P.101", record.getRoomCode());
        assertEquals("Nguyễn Văn An", record.getTenantName());
        assertEquals("0988111222", record.getTenantPhone());
        assertEquals(com.project.homefinder.core.data.model.RentalRecord.STATUS_ACTIVE, record.getStatus());
        assertEquals(3500000.0, record.getMonthlyPrice(), 0.001);
    }

    @Test
    public void testRentalRecordRepository_lifecycle() {
        com.project.homefinder.core.data.repository.RentalRecordRepository repo =
                com.project.homefinder.core.data.repository.RentalRecordRepository.getInstance();

        String roomId = "ROOM_TEST_LIFECYCLE_" + System.currentTimeMillis();
        com.project.homefinder.core.data.model.RentalRecord r1 = new com.project.homefinder.core.data.model.RentalRecord(
                "RR_LIFE_1",
                roomId,
                "P.909",
                "Cơ sở Test",
                "Lê Hoàng Khách 1",
                "0911222333",
                "01/01/2024",
                "30/06/2024",
                3000000.0,
                3000000.0,
                "Khách đợt 1"
        );
        repo.addRentalRecord(r1);

        // Kiểm tra hợp đồng đang active
        List<com.project.homefinder.core.data.model.RentalRecord> activeRentals = repo.getActiveRentals();
        boolean foundActive = false;
        for (com.project.homefinder.core.data.model.RentalRecord r : activeRentals) {
            if ("RR_LIFE_1".equals(r.getId())) {
                foundActive = true;
                break;
            }
        }
        assertTrue("Hợp đồng mới phải xuất hiện trong danh sách active", foundActive);

        // Khách 1 trả phòng
        repo.completeRental(roomId, "30/06/2024", "Trả phòng đúng hạn, hoàn 100% cọc");

        // Kiểm tra r1 đã chuyển sang COMPLETED
        assertEquals(com.project.homefinder.core.data.model.RentalRecord.STATUS_COMPLETED, r1.getStatus());
        assertEquals("30/06/2024", r1.getActualEndDate());

        // Khách 2 vào thuê tiếp phòng đó
        com.project.homefinder.core.data.model.RentalRecord r2 = new com.project.homefinder.core.data.model.RentalRecord(
                "RR_LIFE_2",
                roomId,
                "P.909",
                "Cơ sở Test",
                "Trần Thị Khách 2",
                "0944555666",
                "01/07/2024",
                "31/12/2024",
                3200000.0,
                3200000.0,
                "Khách đợt 2"
        );
        repo.addRentalRecord(r2);

        // Lấy toàn bộ lịch sử các đời khách của phòng đó
        List<com.project.homefinder.core.data.model.RentalRecord> roomHistory = repo.getHistoryByRoomId(roomId);
        assertEquals(2, roomHistory.size());
        assertEquals("Trần Thị Khách 2", roomHistory.get(0).getTenantName()); // Khách mới nhất lên đầu
        assertEquals("Lê Hoàng Khách 1", roomHistory.get(1).getTenantName()); // Khách cũ được lưu lại
    }

    @Test
    public void testLandlordCheckoutRoom_logicFlow() {
        Room room = new Room();
        room.setId("room_checkout_01");
        room.setRoomCode("P.303");
        room.setStatus("RENTED");
        room.setListingActive(false);
        room.setTenantName("Nguyễn Văn Khách");
        room.setTenantPhone("0988777666");
        room.setLeaseEndDate("30/12/2025");
        room.setPrice(3500000.0);
        room.setDeposit(3500000.0);

        com.project.homefinder.core.data.repository.RentalRecordRepository repo =
                com.project.homefinder.core.data.repository.RentalRecordRepository.getInstance();

        com.project.homefinder.core.data.model.RentalRecord activeRecord = new com.project.homefinder.core.data.model.RentalRecord(
                "RR_CHECKOUT_01",
                room.getId(),
                room.getRoomCode(),
                "Ngõ 124 Vĩnh Tuy",
                room.getTenantName(),
                room.getTenantPhone(),
                "01/01/2025",
                room.getLeaseEndDate(),
                room.getPrice(),
                room.getDeposit(),
                "Hợp đồng thuê"
        );
        repo.addRentalRecord(activeRecord);

        // Mô phỏng logic khi checkout
        repo.completeRental(room.getId(), "15/05/2025", "Khách chuyển công tác trả phòng sớm");
        room.setStatus("AVAILABLE");
        room.setListingActive(true);
        room.setTenantName(null);
        room.setTenantPhone(null);
        room.setLeaseEndDate(null);

        // Kiểm chứng kết quả
        assertEquals("AVAILABLE", room.getStatus());
        assertTrue(room.isListingActive());
        assertNull(room.getTenantName());
        assertNull(room.getTenantPhone());

        // Kiểm chứng lịch sử vẫn bảo toàn không bị mất
        List<com.project.homefinder.core.data.model.RentalRecord> history = repo.getHistoryByRoomId(room.getId());
        assertFalse(history.isEmpty());
        assertEquals("Nguyễn Văn Khách", history.get(0).getTenantName());
        assertEquals(com.project.homefinder.core.data.model.RentalRecord.STATUS_COMPLETED, history.get(0).getStatus());
    }
}
