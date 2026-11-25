package com.project.homefinder;

import com.project.homefinder.core.data.model.Appointment;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AppointmentAutoExpireTest {

    private static final long HOUR_MS = 60L * 60L * 1000L;
    private static final long MINUTE_MS = 60L * 1000L;

    @Test
    public void testPendingAppointment_withinTwoHours_isNotExpiredAndShowsCountdown() {
        long now = 1_700_000_000_000L;
        Appointment apt = new Appointment();
        apt.setStatus(Appointment.STATUS_PENDING);
        apt.setCreatedAt(now - 30 * MINUTE_MS);
        apt.setAppointmentTimestamp(now + 24 * HOUR_MS);

        assertFalse(apt.isPendingApprovalExpired(now));
        assertEquals(90 * MINUTE_MS, apt.getPendingRemainingMillis(now));
        assertTrue(apt.formatPendingAutoCancelHint(now).contains("1g 30p"));
    }

    @Test
    public void testPendingAppointment_exactTwoHourBoundary_isExpired() {
        long now = 1_700_000_000_000L;
        Appointment apt = new Appointment();
        apt.setStatus(Appointment.STATUS_PENDING);
        apt.setCreatedAt(now - 2 * HOUR_MS);
        apt.setAppointmentTimestamp(now + 24 * HOUR_MS);

        assertTrue(apt.isPendingApprovalExpired(now));
        assertEquals(0L, apt.getPendingRemainingMillis(now));
        assertTrue(apt.formatPendingAutoCancelHint(now).contains("đang tự động hủy"));
        assertTrue(apt.getAutoExpireCancelReason(now).contains("2 giờ"));
    }

    @Test
    public void testPendingAppointment_pastViewingTimeBeforeTwoHours_isExpiredWithPastTimeReason() {
        long now = 1_700_000_000_000L;
        Appointment apt = new Appointment();
        apt.setStatus(Appointment.STATUS_PENDING);
        apt.setCreatedAt(now - 20 * MINUTE_MS);
        apt.setAppointmentTimestamp(now - 5 * MINUTE_MS);

        assertTrue(apt.isPendingApprovalExpired(now));
        assertTrue(apt.getAutoExpireCancelReason(now).contains("quá thời gian xem phòng"));
    }

    @Test
    public void testPendingAppointment_prefersServerCreatedAtAndClampsClockSkew() {
        long now = 1_700_000_000_000L;
        Appointment apt = new Appointment();
        apt.setStatus(Appointment.STATUS_PENDING);
        apt.setCreatedAt(now - 5 * HOUR_MS); // Client clock was behind
        apt.setServerCreatedAt(new Date(now + 3 * HOUR_MS)); // Clock skew ahead
        apt.setAppointmentTimestamp(now + 48 * HOUR_MS);

        assertFalse(apt.isPendingApprovalExpired(now));
        assertEquals(Appointment.PENDING_APPROVAL_TIMEOUT_MILLIS, apt.getPendingRemainingMillis(now));
        assertTrue(apt.formatPendingAutoCancelHint(now).contains("2 giờ"));
    }

    @Test
    public void testPendingAppointment_missingCreatedAt_edgeCases() {
        long now = 1_700_000_000_000L;
        Appointment futureFar = new Appointment();
        futureFar.setStatus(null); // null status treated as pending
        futureFar.setCreatedAt(0L);
        futureFar.setAppointmentTimestamp(now + 48 * HOUR_MS);

        assertFalse(futureFar.isPendingApprovalExpired(now));
        assertEquals(-1L, futureFar.getPendingRemainingMillis(now));
        assertTrue(futureFar.formatPendingAutoCancelHint(now).contains("trong vòng 2 giờ"));

        Appointment pastStringDate = new Appointment();
        pastStringDate.setStatus(Appointment.STATUS_PENDING);
        pastStringDate.setCreatedAt(0L);
        pastStringDate.setAppointmentTimestamp(0L);
        pastStringDate.setAppointmentDate("Thứ Sáu, 20/11/2020");
        pastStringDate.setAppointmentTime("14:00");
        assertTrue(pastStringDate.isPendingApprovalExpired(now));

        Appointment noDates = new Appointment();
        noDates.setStatus(Appointment.STATUS_PENDING);
        noDates.setCreatedAt(0L);
        noDates.setAppointmentTimestamp(0L);
        assertFalse(noDates.isPendingApprovalExpired(now));
    }

    @Test
    public void testNonPendingStatuses_neverAutoExpire() {
        long now = 1_700_000_000_000L;
        Appointment apt = new Appointment();
        apt.setCreatedAt(now - 10 * HOUR_MS);
        apt.setAppointmentTimestamp(now - 5 * HOUR_MS);

        apt.setStatus(Appointment.STATUS_CONFIRMED);
        assertFalse(apt.isPendingApprovalExpired(now));

        apt.setStatus(Appointment.STATUS_CANCEL_REQUESTED);
        assertFalse(apt.isPendingApprovalExpired(now));

        apt.setStatus(Appointment.STATUS_COMPLETED);
        assertFalse(apt.isPendingApprovalExpired(now));

        apt.setStatus(Appointment.STATUS_CANCELLED);
        assertFalse(apt.isPendingApprovalExpired(now));
    }

    @Test
    public void testPendingExpiryDeadline_lessThanOneMinuteRoundsUpToOneMinute() {
        long now = 1_700_000_000_000L;
        Appointment apt = new Appointment();
        apt.setStatus(Appointment.STATUS_PENDING);
        apt.setCreatedAt(now);
        apt.setAppointmentTimestamp(now + 20_000L);

        assertEquals(now + 20_000L, apt.getPendingExpiryTimestampMillis());
        assertTrue(apt.formatPendingAutoCancelHint(now).contains("1 phút"));
    }
}
