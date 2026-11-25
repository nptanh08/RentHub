package com.project.homefinder.core.data.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.ServerTimestamp;

import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Model đại diện cho một lịch hẹn xem phòng trọ giữa Khách thuê và Chủ nhà.
 */
@IgnoreExtraProperties
public class Appointment implements Serializable {

    public static final String STATUS_PENDING = "pending";                   // Chờ chủ nhà xác nhận
    public static final String STATUS_CONFIRMED = "confirmed";               // Đã xác nhận / Đã đồng ý
    public static final String STATUS_CANCEL_REQUESTED = "cancel_requested"; // Chờ bên kia xác nhận hủy
    public static final String STATUS_COMPLETED = "completed";               // Đã hoàn thành xem phòng
    public static final String STATUS_CANCELLED = "cancelled";               // Đã hủy

    public static final String ROLE_TENANT = "TENANT";
    public static final String ROLE_LANDLORD = "LANDLORD";
    public static final String ROLE_SYSTEM = "SYSTEM";

    /** Thời hạn tối thiểu trước giờ hẹn để được phép yêu cầu hủy lịch đã xác nhận (2 giờ). */
    public static final long CANCEL_DEADLINE_MILLIS = 2L * 60L * 60L * 1000L;
    public static final int CANCEL_DEADLINE_HOURS = 2;
    public static final int MIN_CANCEL_REASON_LENGTH = 5;

    /** Thời hạn tối đa chờ chủ nhà duyệt lịch hẹn trước khi hệ thống tự động hủy (2 giờ). */
    public static final int PENDING_APPROVAL_TIMEOUT_HOURS = 2;
    public static final long PENDING_APPROVAL_TIMEOUT_MILLIS = PENDING_APPROVAL_TIMEOUT_HOURS * 60L * 60L * 1000L;

    private static final Pattern DATE_PATTERN = Pattern.compile("(\\d{1,2})/(\\d{1,2})/(\\d{4})");
    private static final Pattern TIME_PATTERN = Pattern.compile("(\\d{1,2}):(\\d{2})");

    private String id;
    private String bookingCode; // Ví dụ: #LH-8824
    private String roomId;
    private String roomTitle;
    private String roomAddress;
    private double roomPrice;
    private String roomPriceText; // Ví dụ: 3.200.000 đ/tháng
    private String roomImageUrl;

    private String tenantId;
    private String tenantName;
    private String tenantPhone;

    private String landlordId;
    private String landlordName;
    private String landlordPhone;
    private String landlordInitials; // Ví dụ: BB, AT, CL
    private String landlordSubtitle; // Ví dụ: Phản hồi 98%, Đón tại tầng 1, Bảo vệ 24/7

    private String appointmentDate; // Ví dụ: Thứ Tư, 28/10/2024
    private String appointmentTime; // Ví dụ: 15:30
    private String dateTimeFormatted; // Ví dụ: 15:30 - Thứ Tư, 28/10/2024
    private String countdownBadge; // Ví dụ: Còn 2 ngày, Đã chốt giờ, Cuối tuần

    private String note;
    private String status; // pending, confirmed, cancel_requested, completed, cancelled
    private long createdAt;
    @ServerTimestamp
    private Date serverCreatedAt;

    // Thời gian lịch hẹn dạng epoch millis & thông tin hoàn thành / hủy lịch có xác nhận 2 bên
    private long appointmentTimestamp;
    private String cancelReason;
    private String cancelRequestedBy; // TENANT, LANDLORD, SYSTEM
    private long cancelRequestedAt;
    private long cancelledAt;
    private long completedAt;

    // Các trường mở rộng cho giao diện Chủ trọ xem lịch hẹn
    private String tenantSchool; // Ví dụ: SV ĐH Kinh doanh & Công nghệ (HUBT - K28)
    private String tenantRating; // Ví dụ: 5.0
    private String tenantVerifiedBadge; // Ví dụ: CCCD ✓, Đã định danh
    private String tenantGroupSize; // Ví dụ: Thuê 2 người (ở ghép)
    private String roomCode; // Ví dụ: Phòng 201, Phòng 402, P.303
    private String roomAvailability; // Ví dụ: Còn trống, Trống 15/11
    private String timeSlotTag; // Ví dụ: Chiều mai, Cuối tuần, Hôm nay
    private String timeSlotSubtext; // Ví dụ: Khách chọn xem sau giờ tan học ca 2.
    private String relativeTimeText; // Ví dụ: 15 phút trước, 1 giờ trước

    public Appointment() {
        // No-arg constructor cho Firestore
    }

    public Appointment(String id, String bookingCode, String roomId, String roomTitle,
                       String roomAddress, double roomPrice, String roomPriceText,
                       String roomImageUrl, String tenantId, String tenantName,
                       String tenantPhone, String landlordId, String landlordName,
                       String landlordPhone, String landlordInitials, String landlordSubtitle,
                       String appointmentDate, String appointmentTime, String dateTimeFormatted,
                       String countdownBadge, String note, String status, long createdAt) {
        this.id = id;
        this.bookingCode = bookingCode;
        this.roomId = roomId;
        this.roomTitle = roomTitle;
        this.roomAddress = roomAddress;
        this.roomPrice = roomPrice;
        this.roomPriceText = roomPriceText;
        this.roomImageUrl = roomImageUrl;
        this.tenantId = tenantId;
        this.tenantName = tenantName;
        this.tenantPhone = tenantPhone;
        this.landlordId = landlordId;
        this.landlordName = landlordName;
        this.landlordPhone = landlordPhone;
        this.landlordInitials = landlordInitials;
        this.landlordSubtitle = landlordSubtitle;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.dateTimeFormatted = dateTimeFormatted;
        this.countdownBadge = countdownBadge;
        this.note = note;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBookingCode() {
        return bookingCode;
    }

    public void setBookingCode(String bookingCode) {
        this.bookingCode = bookingCode;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getRoomTitle() {
        return roomTitle;
    }

    public void setRoomTitle(String roomTitle) {
        this.roomTitle = roomTitle;
    }

    public String getRoomAddress() {
        return roomAddress;
    }

    public void setRoomAddress(String roomAddress) {
        this.roomAddress = roomAddress;
    }

    public double getRoomPrice() {
        return roomPrice;
    }

    public void setRoomPrice(double roomPrice) {
        this.roomPrice = roomPrice;
    }

    public String getRoomPriceText() {
        return roomPriceText;
    }

    public void setRoomPriceText(String roomPriceText) {
        this.roomPriceText = roomPriceText;
    }

    public String getRoomImageUrl() {
        return roomImageUrl;
    }

    public void setRoomImageUrl(String roomImageUrl) {
        this.roomImageUrl = roomImageUrl;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getTenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }

    public String getTenantPhone() {
        return tenantPhone;
    }

    public void setTenantPhone(String tenantPhone) {
        this.tenantPhone = tenantPhone;
    }

    public String getLandlordId() {
        return landlordId;
    }

    public void setLandlordId(String landlordId) {
        this.landlordId = landlordId;
    }

    public String getLandlordName() {
        return landlordName;
    }

    public void setLandlordName(String landlordName) {
        this.landlordName = landlordName;
    }

    public String getLandlordPhone() {
        return landlordPhone;
    }

    public void setLandlordPhone(String landlordPhone) {
        this.landlordPhone = landlordPhone;
    }

    public String getLandlordInitials() {
        return landlordInitials;
    }

    public void setLandlordInitials(String landlordInitials) {
        this.landlordInitials = landlordInitials;
    }

    public String getLandlordSubtitle() {
        return landlordSubtitle;
    }

    public void setLandlordSubtitle(String landlordSubtitle) {
        this.landlordSubtitle = landlordSubtitle;
    }

    public String getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(String appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(String appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public String getDateTimeFormatted() {
        return dateTimeFormatted;
    }

    public void setDateTimeFormatted(String dateTimeFormatted) {
        this.dateTimeFormatted = dateTimeFormatted;
    }

    public String getCountdownBadge() {
        return countdownBadge;
    }

    public void setCountdownBadge(String countdownBadge) {
        this.countdownBadge = countdownBadge;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public Date getServerCreatedAt() {
        return serverCreatedAt;
    }

    public void setServerCreatedAt(Date serverCreatedAt) {
        this.serverCreatedAt = serverCreatedAt;
    }

    public String getTenantSchool() {
        return tenantSchool != null ? tenantSchool : "";
    }

    public void setTenantSchool(String tenantSchool) {
        this.tenantSchool = tenantSchool;
    }

    public String getTenantRating() {
        return tenantRating != null ? tenantRating : "";
    }

    public void setTenantRating(String tenantRating) {
        this.tenantRating = tenantRating;
    }

    public String getTenantVerifiedBadge() {
        return tenantVerifiedBadge != null ? tenantVerifiedBadge : "";
    }

    public void setTenantVerifiedBadge(String tenantVerifiedBadge) {
        this.tenantVerifiedBadge = tenantVerifiedBadge;
    }

    public String getTenantGroupSize() {
        return tenantGroupSize;
    }

    public void setTenantGroupSize(String tenantGroupSize) {
        this.tenantGroupSize = tenantGroupSize;
    }

    public String getRoomCode() {
        return roomCode != null ? roomCode : "";
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public String getRoomAvailability() {
        return roomAvailability != null ? roomAvailability : "";
    }

    public void setRoomAvailability(String roomAvailability) {
        this.roomAvailability = roomAvailability;
    }

    public String getTimeSlotTag() {
        return timeSlotTag != null ? timeSlotTag : "";
    }

    public void setTimeSlotTag(String timeSlotTag) {
        this.timeSlotTag = timeSlotTag;
    }

    public String getTimeSlotSubtext() {
        return timeSlotSubtext != null ? timeSlotSubtext : "";
    }

    public void setTimeSlotSubtext(String timeSlotSubtext) {
        this.timeSlotSubtext = timeSlotSubtext;
    }

    public String getRelativeTimeText() {
        return relativeTimeText != null ? relativeTimeText : "";
    }

    public void setRelativeTimeText(String relativeTimeText) {
        this.relativeTimeText = relativeTimeText;
    }

    public long getAppointmentTimestamp() {
        return appointmentTimestamp;
    }

    public void setAppointmentTimestamp(long appointmentTimestamp) {
        this.appointmentTimestamp = appointmentTimestamp;
    }

    public String getCancelReason() {
        return cancelReason != null ? cancelReason : "";
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    public String getCancelRequestedBy() {
        return cancelRequestedBy != null ? cancelRequestedBy : "";
    }

    public void setCancelRequestedBy(String cancelRequestedBy) {
        this.cancelRequestedBy = cancelRequestedBy;
    }

    public long getCancelRequestedAt() {
        return cancelRequestedAt;
    }

    public void setCancelRequestedAt(long cancelRequestedAt) {
        this.cancelRequestedAt = cancelRequestedAt;
    }

    public long getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(long cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public long getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(long completedAt) {
        this.completedAt = completedAt;
    }

    /**
     * Tính epoch millis chính xác của thời điểm xem phòng.
     * Ưu tiên trường {@code appointmentTimestamp}; nếu dữ liệu cũ chưa có thì parse từ
     * {@code appointmentDate}/{@code appointmentTime} hoặc {@code dateTimeFormatted}.
     */
    @Exclude
    public long resolveAppointmentTimestampMillis() {
        if (appointmentTimestamp > 0) {
            return appointmentTimestamp;
        }
        String dateSource = (appointmentDate != null && !appointmentDate.trim().isEmpty())
                ? appointmentDate : dateTimeFormatted;
        String timeSource = (appointmentTime != null && !appointmentTime.trim().isEmpty())
                ? appointmentTime : dateTimeFormatted;
        if (dateSource == null || timeSource == null) return 0L;

        Matcher dateMatcher = DATE_PATTERN.matcher(dateSource);
        Matcher timeMatcher = TIME_PATTERN.matcher(timeSource);
        if (!dateMatcher.find() || !timeMatcher.find()) return 0L;

        try {
            int day = Integer.parseInt(dateMatcher.group(1));
            int month = Integer.parseInt(dateMatcher.group(2));
            int year = Integer.parseInt(dateMatcher.group(3));
            int hour = Integer.parseInt(timeMatcher.group(1));
            int minute = Integer.parseInt(timeMatcher.group(2));

            if (month < 1 || month > 12 || day < 1 || day > 31 || hour < 0 || hour > 23 || minute < 0 || minute > 59) {
                return 0L;
            }
            Calendar cal = Calendar.getInstance();
            cal.setLenient(false);
            cal.set(year, month - 1, day, hour, minute, 0);
            cal.set(Calendar.MILLISECOND, 0);
            return cal.getTimeInMillis();
        } catch (Exception e) {
            return 0L;
        }
    }

    /**
     * Kiểm tra lịch hẹn có còn nằm trong thời gian cho phép yêu cầu hủy hay không
     * (phải còn tối thiểu {@link #CANCEL_DEADLINE_HOURS} giờ trước giờ hẹn).
     */
    @Exclude
    public boolean isWithinCancellationWindow(long nowMillis) {
        long aptMillis = resolveAppointmentTimestampMillis();
        if (aptMillis <= 0L) return false;
        return (aptMillis - nowMillis) >= CANCEL_DEADLINE_MILLIS;
    }

    @Exclude
    public boolean isPastAppointment(long nowMillis) {
        long aptMillis = resolveAppointmentTimestampMillis();
        return aptMillis > 0L && nowMillis >= aptMillis;
    }

    @Exclude
    public String getCancellationWindowViolationMessage(long nowMillis) {
        long aptMillis = resolveAppointmentTimestampMillis();
        if (aptMillis <= 0L) {
            return "Không xác định được thời gian lịch hẹn để hủy. Vui lòng liên hệ trực tiếp qua điện thoại.";
        }
        if (nowMillis >= aptMillis) {
            return "Lịch hẹn đã qua giờ xem phòng nên không thể hủy.";
        }
        long remainingMinutes = Math.max(0L, (aptMillis - nowMillis) / 60000L);
        return "Chỉ được yêu cầu hủy lịch trước giờ hẹn tối thiểu " + CANCEL_DEADLINE_HOURS
                + " giờ (hiện chỉ còn khoảng " + remainingMinutes
                + " phút). Vui lòng gọi điện trực tiếp để trao đổi với bên còn lại.";
    }

    @Exclude
    public boolean isCancelRequestedBy(String role) {
        return STATUS_CANCEL_REQUESTED.equalsIgnoreCase(status)
                && role != null
                && role.equalsIgnoreCase(cancelRequestedBy);
    }

    @Exclude
    public boolean isAwaitingCancelConfirmationFrom(String viewerRole) {
        if (!STATUS_CANCEL_REQUESTED.equalsIgnoreCase(status) || viewerRole == null) return false;
        if (ROLE_TENANT.equalsIgnoreCase(viewerRole)) {
            return ROLE_LANDLORD.equalsIgnoreCase(cancelRequestedBy);
        }
        if (ROLE_LANDLORD.equalsIgnoreCase(viewerRole)) {
            return ROLE_TENANT.equalsIgnoreCase(cancelRequestedBy);
        }
        return false;
    }

    @Exclude
    public boolean isPendingStatus() {
        return status == null || status.trim().isEmpty() || STATUS_PENDING.equalsIgnoreCase(status);
    }

    @Exclude
    private long resolveCreatedAtMillis() {
        if (serverCreatedAt != null && serverCreatedAt.getTime() > 0L) {
            return serverCreatedAt.getTime();
        }
        return createdAt > 0L ? createdAt : 0L;
    }

    /**
     * Thời điểm hết hạn chờ duyệt của lịch hẹn PENDING:
     * Lấy mốc sớm hơn giữa (serverCreatedAt/createdAt + 2 giờ) và thời điểm xem phòng dự kiến.
     */
    @Exclude
    public long getPendingExpiryTimestampMillis() {
        long baseCreated = resolveCreatedAtMillis();
        long approvalDeadline = baseCreated > 0L ? (baseCreated + PENDING_APPROVAL_TIMEOUT_MILLIS) : 0L;
        long aptMillis = resolveAppointmentTimestampMillis();
        if (approvalDeadline > 0L && aptMillis > 0L) {
            return Math.min(approvalDeadline, aptMillis);
        }
        return approvalDeadline > 0L ? approvalDeadline : aptMillis;
    }

    /**
     * Kiểm tra lịch hẹn đang PENDING đã quá hạn chờ duyệt (quá 2 giờ từ lúc đặt hoặc đã quá giờ xem phòng) hay chưa.
     */
    @Exclude
    public boolean isPendingApprovalExpired(long nowMillis) {
        if (!isPendingStatus()) return false;
        long expiryMillis = getPendingExpiryTimestampMillis();
        return expiryMillis > 0L && nowMillis >= expiryMillis;
    }

    @Exclude
    public long getPendingRemainingMillis(long nowMillis) {
        if (!isPendingStatus()) return -1L;
        long expiryMillis = getPendingExpiryTimestampMillis();
        if (expiryMillis <= 0L) return -1L;
        long rawRemaining = Math.max(0L, expiryMillis - nowMillis);
        long baseCreated = resolveCreatedAtMillis();
        if (baseCreated > 0L) {
            // Chặn sai lệch đồng hồ client để không hiển thị vượt quá giới hạn 2 giờ
            return Math.min(rawRemaining, PENDING_APPROVAL_TIMEOUT_MILLIS);
        }
        // Dữ liệu cũ không có createdAt: chỉ hiện đếm ngược khi giờ xem phòng còn trong vòng 2 giờ
        return rawRemaining <= PENDING_APPROVAL_TIMEOUT_MILLIS ? rawRemaining : -1L;
    }

    @Exclude
    public String getAutoExpireCancelReason(long nowMillis) {
        if (isPastAppointment(nowMillis)) {
            return "Tự động hủy: Đã quá thời gian xem phòng dự kiến nhưng chủ nhà chưa xác nhận.";
        }
        return "Tự động hủy: Chủ nhà không phản hồi duyệt lịch trong vòng "
                + PENDING_APPROVAL_TIMEOUT_HOURS + " giờ.";
    }

    @Exclude
    public String formatPendingAutoCancelHint(long nowMillis) {
        long remaining = getPendingRemainingMillis(nowMillis);
        if (remaining < 0L) {
            return "⏳ Tự động hủy nếu chủ nhà không duyệt trong vòng " + PENDING_APPROVAL_TIMEOUT_HOURS + " giờ";
        }
        if (remaining == 0L) {
            return "⏳ Đã quá hạn duyệt — hệ thống đang tự động hủy lịch hẹn...";
        }
        long totalMinutes = (remaining + 59_999L) / 60_000L;
        long hours = totalMinutes / 60L;
        long mins = totalMinutes % 60L;
        if (hours > 0L && mins > 0L) {
            return "⏳ Tự động hủy sau " + hours + "g " + mins + "p nếu chưa được duyệt";
        }
        if (hours > 0L) {
            return "⏳ Tự động hủy sau " + hours + " giờ nếu chưa được duyệt";
        }
        return "⏳ Tự động hủy sau " + Math.max(1L, mins) + " phút nếu chưa được duyệt";
    }
}
