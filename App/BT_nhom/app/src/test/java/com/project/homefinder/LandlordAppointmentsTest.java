package com.project.homefinder;

import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.data.repository.AppointmentRepository;
import com.project.homefinder.core.data.repository.AppointmentRepositoryImpl;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test kiểm thử logic nghiệp vụ Màn hình Quản lý Lịch hẹn của Chủ trọ (Zero-Mock / Firebase-Only).
 */
public class LandlordAppointmentsTest {

    private AppointmentRepository repository;

    @Before
    public void setUp() {
        repository = new AppointmentRepositoryImpl(null, null);
    }

    @Test
    public void testNoMockAppointmentsReturnedWhenFirestoreUnavailable() {
        List<Appointment> landlordAppointments = new ArrayList<>();
        AtomicBoolean completed = new AtomicBoolean(false);

        repository.getAppointmentsForLandlord("landlord_new_user", new AppointmentRepository.Callback<List<Appointment>>() {
            @Override
            public void onSuccess(List<Appointment> result) {
                if (result != null) landlordAppointments.addAll(result);
                completed.set(true);
            }

            @Override
            public void onError(String errorMessage) {
                completed.set(true);
            }
        });

        assertTrue("Callback phải được gọi", completed.get());
        assertEquals("Không được tự sinh lịch hẹn mẫu cho tài khoản mới", 0, landlordAppointments.size());
    }

    @Test
    public void testEmptyLandlordIdReturnsEmptyList() {
        List<Appointment> resultList = new ArrayList<>();
        repository.getAppointmentsForLandlord("", new AppointmentRepository.Callback<List<Appointment>>() {
            @Override
            public void onSuccess(List<Appointment> result) {
                if (result != null) resultList.addAll(result);
            }

            @Override
            public void onError(String errorMessage) {}
        });
        assertEquals("LandlordId rỗng phải trả về danh sách rỗng để chống rò rỉ", 0, resultList.size());
    }

    @Test
    public void testAppointmentModelNullSafetyWithoutHardcodedFakeValues() {
        Appointment apt = new Appointment();
        assertNotNull(apt.getTenantSchool());
        assertEquals("", apt.getTenantSchool());

        assertNotNull(apt.getTenantRating());
        assertEquals("", apt.getTenantRating());

        assertNotNull(apt.getTenantVerifiedBadge());
        assertEquals("", apt.getTenantVerifiedBadge());

        assertNotNull(apt.getRoomCode());
        assertEquals("", apt.getRoomCode());

        assertNotNull(apt.getRoomAvailability());
        assertEquals("", apt.getRoomAvailability());

        assertNotNull(apt.getTimeSlotTag());
        assertEquals("", apt.getTimeSlotTag());

        assertNotNull(apt.getTimeSlotSubtext());
        assertEquals("", apt.getTimeSlotSubtext());

        assertNotNull(apt.getRelativeTimeText());
        assertEquals("", apt.getRelativeTimeText());
    }

    @Test
    public void testStatusTransitionRequiresFirestore() {
        AtomicBoolean errorReceived = new AtomicBoolean(false);
        repository.confirmAppointment("apt_unknown", new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {}

            @Override
            public void onError(String errorMessage) {
                errorReceived.set(errorMessage != null && !errorMessage.isEmpty());
            }
        });
        assertTrue("Khi Firestore chưa sẵn sàng, confirmAppointment phải báo lỗi thay vì giả lập thành công", errorReceived.get());
    }
}
