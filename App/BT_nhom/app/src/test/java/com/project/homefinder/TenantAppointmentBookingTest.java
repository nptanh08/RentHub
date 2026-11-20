package com.project.homefinder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.data.repository.AppointmentRepository;
import com.project.homefinder.core.data.repository.AppointmentRepositoryImpl;

import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Unit Test kiểm thử logic đặt lịch hẹn của Khách thuê (Zero-Mock / Firebase-Only).
 */
public class TenantAppointmentBookingTest {

    private AppointmentRepository repository;

    @Before
    public void setUp() {
        repository = new AppointmentRepositoryImpl(null, null);
    }

    @Test
    public void testCreateAppointmentRequiresFirestoreAndGeneratesBookingCode() {
        Appointment newAppointment = new Appointment();
        newAppointment.setTenantId("tenant_test_123");
        newAppointment.setLandlordId("landlord_real_01");
        newAppointment.setRoomId("room_001");
        newAppointment.setRoomTitle("Phòng trọ test");
        newAppointment.setTenantName("Nguyễn Văn Test");
        newAppointment.setTenantPhone("0988776655");
        newAppointment.setAppointmentDate("Thứ Tư, 13/11/2026");
        newAppointment.setAppointmentTime("14:00");

        AtomicBoolean errorRef = new AtomicBoolean(false);
        repository.createAppointment(newAppointment, new AppointmentRepository.Callback<String>() {
            @Override
            public void onSuccess(String bookingCode) {
                errorRef.set(false);
            }

            @Override
            public void onError(String errorMessage) {
                errorRef.set(errorMessage != null && !errorMessage.isEmpty());
            }
        });

        assertTrue("Không có Firestore phải báo lỗi thay vì lưu giả cục bộ", errorRef.get());
        assertNotNull("Mã lịch hẹn tự sinh không được null", newAppointment.getBookingCode());
        assertTrue("Mã lịch hẹn phải có tiền tố #LH-", newAppointment.getBookingCode().startsWith("#LH-"));
        assertEquals("Trạng thái mặc định phải là PENDING", Appointment.STATUS_PENDING, newAppointment.getStatus());
    }

    @Test
    public void testGetAppointments_NoMockDataLeakForNewTenant() {
        AtomicReference<List<Appointment>> resultListRef = new AtomicReference<>();

        repository.getAppointments("tenant_new_999", new AppointmentRepository.Callback<List<Appointment>>() {
            @Override
            public void onSuccess(List<Appointment> result) {
                resultListRef.set(result);
            }

            @Override
            public void onError(String errorMessage) {}
        });

        List<Appointment> list = resultListRef.get();
        assertNotNull("Danh sách lịch hẹn không được null", list);
        assertTrue("Tài khoản mới không được thấy dữ liệu lịch hẹn mẫu", list.isEmpty());
    }

    @Test
    public void testGetAppointmentsByStatus_EmptyWhenNoFirestoreData() {
        AtomicReference<List<Appointment>> pendingListRef = new AtomicReference<>();

        repository.getAppointmentsByStatus("tenant_test_789", Appointment.STATUS_PENDING, new AppointmentRepository.Callback<List<Appointment>>() {
            @Override
            public void onSuccess(List<Appointment> result) {
                pendingListRef.set(result);
            }

            @Override
            public void onError(String errorMessage) {}
        });

        List<Appointment> pendingList = pendingListRef.get();
        assertNotNull("Danh sách Chờ duyệt không được null", pendingList);
        assertTrue("Không có dữ liệu Firestore thì danh sách phải rỗng", pendingList.isEmpty());
    }

    @Test
    public void testCancelAppointment_RequiresFirestore() {
        AtomicBoolean errorReceived = new AtomicBoolean(false);
        repository.cancelAppointment("apt_test_id", new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {}

            @Override
            public void onError(String errorMessage) {
                errorReceived.set(errorMessage != null && !errorMessage.isEmpty());
            }
        });

        assertTrue("Hủy lịch hẹn không có Firestore phải trả về lỗi", errorReceived.get());
    }

    @Test
    public void testClearSessionCacheSafe() {
        repository.clearSessionCache();
        AtomicReference<List<Appointment>> ref = new AtomicReference<>();
        repository.getAppointments("any", new AppointmentRepository.Callback<List<Appointment>>() {
            @Override
            public void onSuccess(List<Appointment> result) { ref.set(result); }
            @Override
            public void onError(String errorMessage) {}
        });
        assertNotNull(ref.get());
        assertFalse(ref.get().size() > 0);
    }
}
