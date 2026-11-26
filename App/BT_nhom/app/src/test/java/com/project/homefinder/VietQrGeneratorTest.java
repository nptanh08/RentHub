package com.project.homefinder;

import com.project.homefinder.core.data.model.MonthlyBill;
import com.project.homefinder.core.util.VietQrGenerator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VietQrGeneratorTest {

    @Test
    public void testCrc16CcittFalse_matchesStandardTestVector() {
        // Chuẩn EMVCo CRC-16/CCITT-FALSE (poly=0x1021, init=0xFFFF) cho "123456789" phải ra đúng 29B1
        assertEquals("29B1", VietQrGenerator.crc16CcittFalse("123456789"));
    }

    @Test
    public void testBuildVietQrPayload_followsNapasEmvCoSpecificationWithValidCrc() {
        String payload = VietQrGenerator.buildVietQrPayload(
                "970422",
                "0987 654 321",
                3_300_000.0,
                "RENTHUB P.202 T11/2026"
        );

        assertFalse("Payload VietQR không được rỗng", payload.isEmpty());
        assertTrue(payload.startsWith("000201010212")); // Format 01 + Dynamic QR 12
        assertTrue(payload.contains("A000000727"));       // NAPAS GUID
        assertTrue(payload.contains("970422"));           // MB Bank BIN
        assertTrue(payload.contains("0987654321"));       // Sanitized STK
        assertTrue(payload.contains("QRIBFTTA"));         // NAPAS 247 to Account
        assertTrue(payload.contains("5303704"));          // VND Currency 704
        assertTrue(payload.contains("54073300000"));      // Exact Amount 3300000
        assertTrue(payload.contains("5802VN"));           // Country VN
        assertTrue(payload.contains("RENTHUB P 202 T11 2026"));

        // Kiểm tra lại CRC-16 ở 4 ký tự cuối khớp chính xác với toàn bộ phần trước đó
        String bodyWithCrcTag = payload.substring(0, payload.length() - 4);
        String embeddedCrc = payload.substring(payload.length() - 4);
        assertTrue(bodyWithCrcTag.endsWith("6304"));
        assertEquals(VietQrGenerator.crc16CcittFalse(bodyWithCrcTag), embeddedCrc);
    }

    @Test
    public void testBuildVietQrPayload_rejectsInvalidBinOrShortAccount() {
        assertEquals("", VietQrGenerator.buildVietQrPayload("", "0987654321", 100000, "TEST"));
        assertEquals("", VietQrGenerator.buildVietQrPayload("9704", "0987654321", 100000, "TEST"));
        assertEquals("", VietQrGenerator.buildVietQrPayload("970422", "12345", 100000, "TEST"));
    }

    @Test
    public void testStripVietnameseAccents_andDefaultTransferNote() {
        assertEquals("NGUYEN VAN NAM", VietQrGenerator.stripVietnameseAccents("Nguyễn Văn Nam").toUpperCase());
        assertEquals("DONG DA HA NOI", VietQrGenerator.stripVietnameseAccents("Đống Đa, Hà Nội").toUpperCase());

        MonthlyBill bill = new MonthlyBill();
        bill.setRoomCode("P.202");
        bill.setBillingMonth("11/2026");
        bill.setBankBin("970436");
        bill.setBankAccountNumber("1023456789");
        assertTrue(bill.hasBankTransferInfo());
        assertEquals("RENTHUB P202 T112026", VietQrGenerator.buildDefaultTransferNote(bill));
    }
}
