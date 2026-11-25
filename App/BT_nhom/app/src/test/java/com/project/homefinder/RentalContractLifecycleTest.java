package com.project.homefinder;

import com.project.homefinder.core.data.model.RentalRecord;
import com.project.homefinder.core.data.repository.RentalRecordRepository;

import org.junit.Before;
import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class RentalContractLifecycleTest {

    @Before
    public void setUp() {
        RentalRecordRepository.getInstance().clearSessionCache();
    }

    @Test
    public void testStatusHelpers_coverAllSixLifecycleStates() {
        RentalRecord rec = new RentalRecord();

        rec.setStatus(RentalRecord.STATUS_PENDING_CONFIRM);
        assertTrue(rec.isPendingConfirm());
        assertFalse(rec.isOngoingLease());
        assertEquals("Chờ khách ký xác nhận", rec.getStatusDisplayLabel());

        rec.setStatus(RentalRecord.STATUS_ACTIVE);
        assertTrue(rec.isActive());
        assertTrue(rec.isOngoingLease());
        assertEquals("Đang hiệu lực", rec.getStatusDisplayLabel());

        rec.setStatus(RentalRecord.STATUS_RENEWAL_REQUESTED);
        rec.setRequestedExtendMonths(6);
        assertTrue(rec.isRenewalRequested());
        assertTrue(rec.isOngoingLease());
        assertEquals("Khách xin gia hạn (+6 tháng)", rec.getStatusDisplayLabel());

        rec.setStatus(RentalRecord.STATUS_CHECKOUT_REQUESTED);
        assertTrue(rec.isCheckoutRequested());
        assertTrue(rec.isOngoingLease());
        assertEquals("Khách báo trả phòng", rec.getStatusDisplayLabel());

        rec.setStatus(RentalRecord.STATUS_COMPLETED);
        assertTrue(rec.isCompleted());
        assertFalse(rec.isOngoingLease());
        assertEquals("Đã thanh lý", rec.getStatusDisplayLabel());

        rec.setStatus(RentalRecord.STATUS_REJECTED);
        assertTrue(rec.isRejected());
        assertFalse(rec.isOngoingLease());
        assertEquals("Đã từ chối / Hủy", rec.getStatusDisplayLabel());
    }

    @Test
    public void testAddMonthsToDate_handlesYearRolloverAndInvalidDate() {
        assertEquals("15/05/2027", RentalRecord.addMonthsToDate("15/11/2026", 6));
        assertEquals("15/11/2027", RentalRecord.addMonthsToDate("15/11/2026", 12));

        String fallback = RentalRecord.addMonthsToDate("invalid-date", 6);
        assertTrue(fallback != null && fallback.matches("\\d{2}/\\d{2}/\\d{4}"));
    }

    @Test
    public void testNormalizePhone_stripsFormattingCharacters() {
        assertEquals("0987123456", RentalRecord.normalizePhone("0987 123 456"));
        assertEquals("0987123456", RentalRecord.normalizePhone("0987-123.456"));
        assertEquals("+84987123456", RentalRecord.normalizePhone("+84 987 123 456"));
        assertEquals("", RentalRecord.normalizePhone(null));
    }

    @Test
    public void testGenerateContractId_isUniqueAcrossRapidCalls() {
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < 50; i++) {
            String id = RentalRecordRepository.generateContractId();
            assertTrue(id.startsWith("HD_"));
            assertTrue("Duplicate contract ID generated: " + id, ids.add(id));
        }
    }

    @Test
    public void testRepositorySharedCache_tracksPendingAndLandlordIsolation() {
        RentalRecordRepository repoA = new RentalRecordRepository();
        RentalRecordRepository repoB = RentalRecordRepository.getInstance();

        RentalRecord pending = new RentalRecord("HD_T1", "room_1", "P.101", "Cơ sở A",
                "Nguyễn Văn A", "0912345678", "24/11/2026", "24/05/2027", 3200000, 3200000);
        pending.setLandlordId("landlord_A");
        pending.setStatus(RentalRecord.STATUS_PENDING_CONFIRM);

        RentalRecord activeOtherLandlord = new RentalRecord("HD_T2", "room_2", "P.202", "Cơ sở B",
                "Trần Thị B", "0988777666", "24/11/2026", "24/05/2027", 3500000, 3500000);
        activeOtherLandlord.setLandlordId("landlord_B");
        activeOtherLandlord.setStatus(RentalRecord.STATUS_ACTIVE);

        repoA.addRentalRecord(pending);
        repoA.addRentalRecord(activeOtherLandlord);

        // Cả Hilt instance (repoA) và singleton (repoB) đều chia sẻ cùng một cache
        assertTrue(repoB.hasPendingOfferForRoom("room_1"));
        assertFalse(repoB.hasPendingOfferForRoom("room_2"));

        // Cô lập theo landlordId
        List<RentalRecord> landlordARecords = repoB.getRecordsForLandlord("landlord_A");
        assertEquals(1, landlordARecords.size());
        assertEquals("HD_T1", landlordARecords.get(0).getId());
        assertNull(repoB.getActiveRecordByRoomId("room_1"));
        assertNotNull(repoB.getActiveRecordByRoomId("room_2"));

        // Complete rental cập nhật đúng bản ghi ongoing
        repoB.completeRental("room_2", "24/11/2026", "Thanh lý test");
        assertNull(repoB.getActiveRecordByRoomId("room_2"));
    }

    @Test
    public void testBuildContractQrContent_containsKeyContractVerificationFields() {
        RentalRecord rec = new RentalRecord("HD_1795514049311_128EAA", "room_402", "P.402",
                "Số 15 Ngõ 156 Lạc Trung, Q. Hai Bà Trưng, Hà Nội",
                "Nguyễn Minh Anh", "0988111222", "24/11/2026", "24/05/2027", 4_500_000, 4_500_000);
        rec.setRoomTitle("Studio full đồ ngõ 156 Lạc Trung");
        rec.setLandlordName("Bác Nguyễn Văn Nam");
        rec.setLandlordPhone("0912345678");
        rec.setStatus(RentalRecord.STATUS_ACTIVE);

        String qrContent = com.project.homefinder.core.util.QrCodeGenerator.buildContractQrContent(rec);
        assertTrue(qrContent.contains("RENTHUB - HOP DONG DIEN TU"));
        assertTrue(qrContent.contains("#HD_1795514049311_128EAA"));
        assertTrue(qrContent.contains("P.402 - Studio full đồ ngõ 156 Lạc Trung"));
        assertTrue(qrContent.contains("Bác Nguyễn Văn Nam (0912345678)"));
        assertTrue(qrContent.contains("Nguyễn Minh Anh"));
        assertTrue(qrContent.contains("24/11/2026 -> 24/05/2027"));
        assertTrue(qrContent.contains("Đang hiệu lực"));

        // Không crash khi truyền null
        assertNotNull(com.project.homefinder.core.util.QrCodeGenerator.buildContractQrContent(null));
    }
}
