package com.project.homefinder;

import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.data.repository.AppointmentRepository;
import com.project.homefinder.core.data.repository.AppointmentRepositoryImpl;

import org.junit.Before;
import org.junit.Test;

import java.util.Calendar;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test kiểm thử 2 luồng nghiệp vụ lịch hẹn:
 * 1. Giới hạn thời gian cho phép hủy lịch đã xác nhận (>= 2 giờ trước giờ hẹn) & xác nhận 2 bên.
 * 2. Tự động hủy lịch hẹn tồn đọng khi phòng đã được xác nhận cho thuê.
 */
public class AppointmentCancellationAndRentedRoomTest {

    private AppointmentRepository repository;

    @Before
    public void setUp() {
        repository = new AppointmentRepositoryImpl(null, null);
    }

    @Test
    public void testCancellationWindow_moreThanTwoHoursBefore_isAllowed() {
        long aptTime = buildTimestamp(2026, 12, 15, 14, 0);
        Appointment apt = new Appointment();
        apt.setAppointmentTimestamp(aptTime);
        apt.setStatus(Appointment.STATUS_CONFIRMED);

        long threeHoursBefore = aptTime - (3L * 60L * 60L * 1000L);
        long exactTwoHoursBefore = aptTime - Appointment.CANCEL_DEADLINE_MILLIS;

        assertTrue("Trước giờ hẹn 3 tiếng phải được phép yêu cầu hủy", apt.isWithinCancellationWindow(threeHoursBefore));
        assertTrue("Đúng mốc trước 2 tiếng phải được phép yêu cầu hủy", apt.isWithinCancellationWindow(exactTwoHoursBefore));
    }

    @Test
    public void testCancellationWindow_lessThanTwoHoursOrPast_isBlocked() {
        long aptTime = buildTimestamp(2026, 12, 15, 14, 0);
        Appointment apt = new Appointment();
        apt.setAppointmentTimestamp(aptTime);
        apt.setStatus(Appointment.STATUS_CONFIRMED);

        long oneHour59MinBefore = aptTime - (119L * 60L * 1000L);
        long tenMinutesAfter = aptTime + (10L * 60L * 1000L);

        assertFalse("Còn dưới 2 tiếng trước giờ hẹn không được phép hủy", apt.isWithinCancellationWindow(oneHour59MinBefore));
        assertFalse("Đúng giờ hẹn không được phép hủy", apt.isWithinCancellationWindow(aptTime));
        assertFalse("Đã qua giờ hẹn không được phép hủy", apt.isWithinCancellationWindow(tenMinutesAfter));

        assertTrue(apt.getCancellationWindowViolationMessage(oneHour59MinBefore).contains("2 giờ"));
        assertTrue(apt.isPastAppointment(tenMinutesAfter));
        assertTrue(apt.getCancellationWindowViolationMessage(tenMinutesAfter).contains("đã qua giờ"));
    }

    @Test
    public void testResolveTimestampFallback_parsesVietnameseDateAndTime() {
        Appointment apt = new Appointment();
        apt.setAppointmentTimestamp(0L); // Mô phỏng dữ liệu cũ trên Firestore chưa có field timestamp
        apt.setAppointmentDate("Thứ Tư, 28/10/2026");
        apt.setAppointmentTime("15:30");

        long expected = buildTimestamp(2026, 10, 28, 15, 30);
        assertEquals(expected, apt.resolveAppointmentTimestampMillis());
        assertTrue(apt.isWithinCancellationWindow(expected - (2L * 60L * 60L * 1000L + 60_000L)));
        assertFalse(apt.isWithinCancellationWindow(expected - (30L * 60L * 1000L)));
    }

    @Test
    public void testResolveTimestamp_invalidDateReturnsZeroAndBlocksCancellation() {
        Appointment apt = new Appointment();
        apt.setAppointmentDate("Ngày không hợp lệ");
        apt.setAppointmentTime("abc");

        assertEquals(0L, apt.resolveAppointmentTimestampMillis());
        assertFalse(apt.isWithinCancellationWindow(System.currentTimeMillis()));
    }

    @Test
    public void testTwoPartyCancelRequestRoleHelpers() {
        Appointment apt = new Appointment();
        apt.setStatus(Appointment.STATUS_CANCEL_REQUESTED);
        apt.setCancelRequestedBy(Appointment.ROLE_TENANT);
        apt.setCancelReason("Em có lịch thi đột xuất ở trường");

        assertTrue(apt.isCancelRequestedBy(Appointment.ROLE_TENANT));
        assertFalse(apt.isCancelRequestedBy(Appointment.ROLE_LANDLORD));
        assertTrue(apt.isAwaitingCancelConfirmationFrom(Appointment.ROLE_LANDLORD));
        assertFalse(apt.isAwaitingCancelConfirmationFrom(Appointment.ROLE_TENANT));

        // Đổi sang chủ nhà yêu cầu hủy
        apt.setCancelRequestedBy(Appointment.ROLE_LANDLORD);
        assertTrue(apt.isCancelRequestedBy(Appointment.ROLE_LANDLORD));
        assertTrue(apt.isAwaitingCancelConfirmationFrom(Appointment.ROLE_TENANT));
        assertFalse(apt.isAwaitingCancelConfirmationFrom(Appointment.ROLE_LANDLORD));

        // Khi lịch đã về confirmed thì không còn chờ xác nhận hủy
        apt.setStatus(Appointment.STATUS_CONFIRMED);
        assertFalse(apt.isCancelRequestedBy(Appointment.ROLE_LANDLORD));
        assertFalse(apt.isAwaitingCancelConfirmationFrom(Appointment.ROLE_TENANT));
    }

    @Test
    public void testRequestCancelAppointment_validatesReasonAndRole() {
        AtomicReference<String> errorRef = new AtomicReference<>();

        repository.requestCancelAppointment("apt_01", Appointment.ROLE_TENANT, "abc", new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {}

            @Override
            public void onError(String errorMessage) {
                errorRef.set(errorMessage);
            }
        });
        assertNotNull("Lý do ngắn dưới 5 ký tự phải bị từ chối", errorRef.get());
        assertTrue(errorRef.get().contains("5 ký tự"));

        errorRef.set(null);
        repository.requestCancelAppointment("apt_01", "", "Bận việc đột xuất gia đình", new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {}

            @Override
            public void onError(String errorMessage) {
                errorRef.set(errorMessage);
            }
        });
        assertNotNull("Thiếu vai trò người yêu cầu phải bị từ chối", errorRef.get());
    }

    @Test
    public void testCancelRemainingAppointmentsForRoom_handlesNullFirestoreSafely() {
        AtomicReference<List<Appointment>> resultRef = new AtomicReference<>();
        repository.cancelRemainingAppointmentsForRoom("room_01", "0912345678", new AppointmentRepository.Callback<List<Appointment>>() {
            @Override
            public void onSuccess(List<Appointment> result) {
                resultRef.set(result);
            }

            @Override
            public void onError(String errorMessage) {}
        });
        assertNotNull(resultRef.get());
        assertEquals(0, resultRef.get().size());
    }

    @Test
    public void testNormalizeVietnamesePhone_matchesPlus84AndLeadingZero() {
        assertEquals("0912345678", AppointmentRepositoryImpl.normalizePhone("+84 912 345 678"));
        assertEquals("0912345678", AppointmentRepositoryImpl.normalizePhone("84912345678"));
        assertEquals("0912345678", AppointmentRepositoryImpl.normalizePhone("0912-345-678"));
        assertEquals("", AppointmentRepositoryImpl.normalizePhone(null));
    }

    @Test
    public void testRespondToCancelRequest_validatesIdAndActorRole() {
        AtomicReference<String> errorRef = new AtomicReference<>();
        repository.respondToCancelRequest("apt_01", "", true, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {}

            @Override
            public void onError(String errorMessage) {
                errorRef.set(errorMessage);
            }
        });
        assertNotNull("Thiếu vai trò người phản hồi phải bị từ chối", errorRef.get());

        errorRef.set(null);
        repository.respondToCancelRequest("", Appointment.ROLE_LANDLORD, true, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {}

            @Override
            public void onError(String errorMessage) {
                errorRef.set(errorMessage);
            }
        });
        assertNotNull("Thiếu mã lịch hẹn phải bị từ chối", errorRef.get());
    }

    @Test
    public void testRealtimeObservers_returnEmptyAndNullRegistrationWhenFirestoreUnavailable() {
        AtomicReference<List<Appointment>> tenantResult = new AtomicReference<>();
        com.google.firebase.firestore.ListenerRegistration tenantReg = repository.observeAppointments(
                "tenant_01",
                new AppointmentRepository.Callback<List<Appointment>>() {
                    @Override
                    public void onSuccess(List<Appointment> result) {
                        tenantResult.set(result);
                    }

                    @Override
                    public void onError(String errorMessage) {}
                });
        assertEquals(null, tenantReg);
        assertNotNull(tenantResult.get());
        assertEquals(0, tenantResult.get().size());

        AtomicReference<List<Appointment>> landlordResult = new AtomicReference<>();
        com.google.firebase.firestore.ListenerRegistration landlordReg = repository.observeAppointmentsForLandlord(
                "landlord_01",
                new AppointmentRepository.Callback<List<Appointment>>() {
                    @Override
                    public void onSuccess(List<Appointment> result) {
                        landlordResult.set(result);
                    }

                    @Override
                    public void onError(String errorMessage) {}
                });
        assertEquals(null, landlordReg);
        assertNotNull(landlordResult.get());
        assertEquals(0, landlordResult.get().size());
    }

    @Test
    public void testCompleteAppointment_validatesIdAndFirestore() {
        AtomicReference<String> errorRef = new AtomicReference<>();
        repository.completeAppointment("", new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {}

            @Override
            public void onError(String errorMessage) {
                errorRef.set(errorMessage);
            }
        });
        assertNotNull("Mã lịch hẹn rỗng phải bị từ chối khi hoàn thành lịch", errorRef.get());

        errorRef.set(null);
        repository.completeAppointment("apt_01", new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {}

            @Override
            public void onError(String errorMessage) {
                errorRef.set(errorMessage);
            }
        });
        assertNotNull("Khi chưa có Firestore phải trả về lỗi rõ ràng", errorRef.get());

        Appointment apt = new Appointment();
        apt.setStatus(Appointment.STATUS_COMPLETED);
        apt.setCompletedAt(1760000000000L);
        assertEquals("completed", apt.getStatus());
        assertEquals(1760000000000L, apt.getCompletedAt());
        assertFalse(apt.isCancelRequestedBy(Appointment.ROLE_TENANT));
        assertFalse(apt.isAwaitingCancelConfirmationFrom(Appointment.ROLE_LANDLORD));
    }

    private long buildTimestamp(int year, int month, int day, int hour, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month - 1, day, hour, minute, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }
}
