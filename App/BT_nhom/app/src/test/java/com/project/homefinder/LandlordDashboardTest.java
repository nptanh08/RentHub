package com.project.homefinder;

import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.data.model.User;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test kiểm thử các logic nghiệp vụ và tính toán trên Bảng điều khiển Chủ trọ (Landlord Dashboard).
 */
public class LandlordDashboardTest {

    private User testLandlord;
    private List<Appointment> testAppointments;

    @Before
    public void setUp() {
        testLandlord = new User(
                "landlord_bac",
                "bac.landlord@gmail.com",
                "Bác Bắc",
                "0912345678",
                User.ROLE_LANDLORD,
                ""
        );

        testAppointments = new ArrayList<>();
        testAppointments.add(new Appointment(
                "apt_001",
                "#LH-8824",
                "room_001",
                "Phòng trọ ngõ 124 Vĩnh Tuy",
                "Ngõ 124 Vĩnh Tuy, Q. Hai Bà Trưng, Hà Nội",
                3200000,
                "3.200.000 đ/tháng",
                "",
                "tenant_001",
                "Trần Thùy An",
                "0987654321",
                "landlord_bac",
                "Bác Bắc",
                "0912345678",
                "BB",
                "Phản hồi 98%",
                "Thứ Tư, 28/10/2024",
                "15:30",
                "15:30 - Thứ Tư, 28/10/2024",
                "Chiều nay",
                "Dạ cháu muốn qua xem phòng",
                Appointment.STATUS_PENDING,
                System.currentTimeMillis()
        ));

        testAppointments.add(new Appointment(
                "apt_004",
                "#LH-9022",
                "room_004",
                "Studio ban công tầng 3 (P.301)",
                "Ngõ 156 Lạc Trung, Q. Hai Bà Trưng, Hà Nội",
                3800000,
                "3.800.000 đ/tháng",
                "",
                "tenant_duc",
                "Nguyễn Minh Đức",
                "0977222333",
                "landlord_bac",
                "Bác Bắc",
                "0912345678",
                "BB",
                "SV ĐH Bách Khoa",
                "Sáng mai",
                "09:00",
                "09:00 - Sáng mai",
                "Sáng mai",
                "Em muốn qua xem phòng",
                Appointment.STATUS_PENDING,
                System.currentTimeMillis()
        ));
    }

    @Test
    public void testLandlordRole_isCorrectlyIdentified() {
        assertNotNull(testLandlord);
        assertEquals(User.ROLE_LANDLORD, testLandlord.getRole());
        assertEquals("Bác Bắc", testLandlord.getFullName());
    }

    @Test
    public void testOccupancyRate_calculation() {
        int totalRooms = 12;
        int rentedRooms = 9;
        int availableRooms = 3;

        assertEquals(12, totalRooms);
        assertEquals(3, availableRooms);
        assertEquals(9, rentedRooms);

        int calculatedOccupancy = (int) Math.round(((double) rentedRooms / totalRooms) * 100);
        assertEquals(75, calculatedOccupancy);
    }

    @Test
    public void testRevenueProgress_calculation() {
        double projectedRevenue = 32400000;
        double collectedRevenue = 27540000;

        int percent = (int) Math.round((collectedRevenue / projectedRevenue) * 100);
        assertEquals(85, percent);
    }

    @Test
    public void testConfirmAppointment_updatesStatusCorrectly() {
        Appointment apt = testAppointments.get(0);
        assertEquals(Appointment.STATUS_PENDING, apt.getStatus());

        // Mô phỏng duyệt lịch hẹn
        apt.setStatus(Appointment.STATUS_CONFIRMED);
        assertEquals(Appointment.STATUS_CONFIRMED, apt.getStatus());
    }

    @Test
    public void testPendingAppointmentsCount_filtersCorrectly() {
        int pendingCount = 0;
        for (Appointment apt : testAppointments) {
            if (Appointment.STATUS_PENDING.equalsIgnoreCase(apt.getStatus())) {
                pendingCount++;
            }
        }
        assertEquals(2, pendingCount);

        // Duyệt 1 lịch
        testAppointments.get(0).setStatus(Appointment.STATUS_CONFIRMED);

        pendingCount = 0;
        for (Appointment apt : testAppointments) {
            if (Appointment.STATUS_PENDING.equalsIgnoreCase(apt.getStatus())) {
                pendingCount++;
            }
        }
        assertEquals(1, pendingCount);
    }
}