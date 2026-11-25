package com.project.homefinder;

import com.project.homefinder.core.data.model.MonthlyBill;
import com.project.homefinder.core.data.repository.MonthlyBillRepository;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MonthlyBillCalculationAndReminderTest {

    private static final long HOUR_MS = 60L * 60L * 1000L;

    @Before
    public void setUp() {
        MonthlyBillRepository.getInstance().clearSessionCache();
    }

    @Test
    public void testMonthlyBillFormula_calculatesElectricWaterAndTotalAccurately() {
        MonthlyBill bill = new MonthlyBill();
        bill.setRoomPrice(3_200_000);
        bill.setElectricOld(120);
        bill.setElectricNew(170); // 50 kWh
        bill.setElectricUnitPrice(3_800); // 190,000
        bill.setWaterUnits(2);
        bill.setWaterUnitPrice(100_000); // 200,000
        bill.setServiceFee(100_000);
        bill.recalculateTotals();

        assertEquals(50, bill.getElectricUsed());
        assertEquals(190_000.0, bill.getElectricCost(), 0.01);
        assertEquals(200_000.0, bill.getWaterCost(), 0.01);
        assertEquals(3_690_000.0, bill.getTotalAmount(), 0.01);
    }

    @Test
    public void testCalculateElectricCost_clampsNegativeUsageToZero() {
        assertEquals(0.0, MonthlyBill.calculateElectricCost(200, 150, 3800), 0.01);
    }

    @Test
    public void testParsePriceDigits_handlesFormattedVietnameseStrings() {
        assertEquals(3800.0, MonthlyBill.parsePriceDigits("3.800 đ/kWh", 3500), 0.01);
        assertEquals(100000.0, MonthlyBill.parsePriceDigits("100.000đ/người", 80000), 0.01);
        assertEquals(3500.0, MonthlyBill.parsePriceDigits("", 3500), 0.01);
        assertEquals(3500.0, MonthlyBill.parsePriceDigits("Miễn phí", 3500), 0.01);
    }

    @Test
    public void testDueDateReminder_triggersWithin24HoursAndRespectsCooldown() {
        long dueMillis = MonthlyBill.parseDateStartMillis("05/12/2026");
        assertTrue(dueMillis > 0L);

        MonthlyBill bill = new MonthlyBill();
        bill.setStatus(MonthlyBill.STATUS_UNPAID);
        bill.setDueTimestampMillis(dueMillis);

        // 48h trước hạn -> chưa nhắc
        assertFalse(bill.isDueForReminder(dueMillis - 48 * HOUR_MS));
        assertFalse(bill.isOverdue(dueMillis - 48 * HOUR_MS));

        // 12h trước hạn -> đến khung nhắc tự động
        long twelveHoursBefore = dueMillis - 12 * HOUR_MS;
        assertTrue(bill.isDueForReminder(twelveHoursBefore));

        // Sau khi vừa gửi nhắc 2 giờ trước -> cooldown 20h chặn spam
        bill.setLastReminderAt(twelveHoursBefore);
        assertFalse(bill.isDueForReminder(twelveHoursBefore + 2 * HOUR_MS));

        // Sau 21 giờ -> cho phép nhắc lại ngày hôm sau nếu vẫn chưa đóng
        assertTrue(bill.isDueForReminder(twelveHoursBefore + 21 * HOUR_MS));

        // Đã quá hết ngày đến hạn -> overdue
        assertTrue(bill.isOverdue(dueMillis + 25 * HOUR_MS));

        // Đã báo thanh toán hoặc đã thu -> không bao giờ nhắc nữa
        bill.setStatus(MonthlyBill.STATUS_PAID_PENDING_CONFIRM);
        assertFalse(bill.isDueForReminder(dueMillis + 25 * HOUR_MS));
        bill.setStatus(MonthlyBill.STATUS_PAID);
        assertFalse(bill.isDueForReminder(dueMillis + 25 * HOUR_MS));
    }

    @Test
    public void testBuildDocId_isDeterministicForRoomAndMonth() {
        String id1 = MonthlyBill.buildDocId("room_101", "11/2026");
        String id2 = MonthlyBill.buildDocId("room_101", "11/2026");
        assertEquals("BILL_room_101_11_2026", id1);
        assertEquals(id1, id2);

        // Chuẩn hóa tháng 1 chữ số và 2 chữ số phải ra cùng một Doc ID
        assertEquals("BILL_room_101_01_2026", MonthlyBill.buildDocId("room_101", "1/2026"));
        assertEquals(
                MonthlyBill.buildDocId("room_101", "1/2026"),
                MonthlyBill.buildDocId("room_101", "01/2026")
        );
    }

    @Test
    public void testNormalizeBillingMonth_validatesStrictMonthAndYearRange() {
        assertEquals("01/2026", MonthlyBill.normalizeBillingMonth("1/2026"));
        assertEquals("09/2026", MonthlyBill.normalizeBillingMonth("09/2026"));
        assertEquals("12/2026", MonthlyBill.normalizeBillingMonth(" 12/2026 "));

        assertEquals("", MonthlyBill.normalizeBillingMonth("00/2026"));
        assertEquals("", MonthlyBill.normalizeBillingMonth("13/2026"));
        assertEquals("", MonthlyBill.normalizeBillingMonth("2026"));
        assertEquals("", MonthlyBill.normalizeBillingMonth("05/1999"));
        assertEquals("", MonthlyBill.normalizeBillingMonth(""));
        assertEquals("", MonthlyBill.normalizeBillingMonth(null));
    }

    @Test
    public void testCalculations_handleNaNInfinityNegativeAndIntOverflowSafely() {
        assertEquals(0.0, MonthlyBill.calculateElectricCost(10, 50, Double.NaN), 0.001);
        assertEquals(0.0, MonthlyBill.calculateElectricCost(10, 50, Double.POSITIVE_INFINITY), 0.001);
        assertEquals(0.0, MonthlyBill.calculateElectricCost(10, 50, -3800), 0.001);
        assertEquals(0.0, MonthlyBill.calculateWaterCost(-2, 100_000), 0.001);
        assertEquals(0.0, MonthlyBill.calculateWaterCost(2, Double.NaN), 0.001);

        // Chống tràn số 32-bit khi trừ chỉ số điện cực trị
        double hugeDiffCost = MonthlyBill.calculateElectricCost(Integer.MIN_VALUE, Integer.MAX_VALUE, 1.0);
        assertTrue(Double.isFinite(hugeDiffCost) && hugeDiffCost > 0.0);

        MonthlyBill bill = new MonthlyBill();
        bill.setRoomPrice(Double.NaN);
        bill.setElectricOld(-10);
        bill.setElectricNew(20);
        bill.setElectricUnitPrice(-500);
        bill.setWaterUnits(-1);
        bill.setWaterUnitPrice(Double.POSITIVE_INFINITY);
        bill.setServiceFee(-100_000);
        bill.recalculateTotals();
        assertEquals(0.0, bill.getTotalAmount(), 0.001);
    }

    @Test
    public void testComputeDueDateString_andMillisUntilNextReminder() {
        long baseNow = MonthlyBill.parseDateStartMillis("24/11/2026") + 10 * HOUR_MS;
        String todayStr = MonthlyBill.computeDueDateString(0, baseNow);
        assertEquals("24/11/2026", todayStr);

        String day5NextMonth = MonthlyBill.computeDueDateString(5, baseNow);
        assertEquals("05/12/2026", day5NextMonth);
        long dueMillis = MonthlyBill.parseDateStartMillis(day5NextMonth);
        assertTrue(dueMillis > baseNow);

        MonthlyBill bill = new MonthlyBill();
        bill.setStatus(MonthlyBill.STATUS_UNPAID);
        bill.setDueTimestampMillis(dueMillis);

        // Trước khung 24h -> trả về số mili-giây chờ tới mốc (dueMillis - 24h)
        long waitBeforeWindow = bill.getMillisUntilNextReminder(dueMillis - 48 * HOUR_MS);
        assertEquals(24 * HOUR_MS, waitBeforeWindow);

        // Trong khung 24h, chưa từng nhắc -> 0ms (nhắc ngay)
        assertEquals(0L, bill.getMillisUntilNextReminder(dueMillis - 12 * HOUR_MS));

        // Vừa nhắc cách đây 5h -> chờ thêm 15h nữa (cooldown 20h)
        long sentAt = dueMillis - 12 * HOUR_MS;
        bill.setLastReminderAt(sentAt);
        assertEquals(15 * HOUR_MS, bill.getMillisUntilNextReminder(sentAt + 5 * HOUR_MS));

        // Đã báo đóng / đã thu -> -1L (không hẹn lịch nữa)
        bill.setStatus(MonthlyBill.STATUS_PAID_PENDING_CONFIRM);
        assertEquals(-1L, bill.getMillisUntilNextReminder(sentAt + 25 * HOUR_MS));
        bill.setStatus(MonthlyBill.STATUS_PAID);
        assertEquals(-1L, bill.getMillisUntilNextReminder(sentAt + 25 * HOUR_MS));
    }
}
