package com.project.homefinder;

import static org.junit.Assert.assertEquals;

import com.project.homefinder.feature.landlord.dashboard.LandlordDashboardFragment;

import org.junit.Test;

public class LandlordDashboardGreetingTest {

    @Test
    public void testGreeting_WhenZeroPending_ShowsAllHandled() {
        String result = LandlordDashboardFragment.formatGreetingSubtitle(0);
        assertEquals("Khi không có lịch hẹn mới phải thông báo đã xử lý xong",
                "Tất cả lịch hẹn xem phòng đã được xử lý xong", result);
    }

    @Test
    public void testGreeting_WhenNullPending_ShowsAllHandled() {
        String result = LandlordDashboardFragment.formatGreetingSubtitle(null);
        assertEquals("Khi null phải fallback an toàn đã xử lý xong",
                "Tất cả lịch hẹn xem phòng đã được xử lý xong", result);
    }

    @Test
    public void testGreeting_WhenOnePending_ShowsSingleGuest() {
        String result = LandlordDashboardFragment.formatGreetingSubtitle(1);
        assertEquals("Khi có 1 khách mới phải hiển thị chính xác",
                "Hôm nay có 1 khách mới muốn xem phòng trọ", result);
    }

    @Test
    public void testGreeting_WhenMultiplePending_ShowsExactCount() {
        String result = LandlordDashboardFragment.formatGreetingSubtitle(5);
        assertEquals("Khi có 5 khách mới phải hiển thị chính xác số 5",
                "Hôm nay có 5 khách mới muốn xem phòng trọ", result);
    }
}
