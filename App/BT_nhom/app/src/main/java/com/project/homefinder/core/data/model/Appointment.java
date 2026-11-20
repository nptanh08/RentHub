package com.project.homefinder.core.data.model;

import java.io.Serializable;

/**
 * Model đại diện cho một lịch hẹn xem phòng trọ giữa Khách thuê và Chủ nhà.
 */
public class Appointment implements Serializable {

    public static final String STATUS_PENDING = "pending";     // Chờ chủ nhà xác nhận
    public static final String STATUS_CONFIRMED = "confirmed"; // Đã xác nhận / Đã đồng ý
    public static final String STATUS_CANCELLED = "cancelled"; // Đã hủy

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
    private String status; // pending, confirmed, cancelled
    private long createdAt;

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
}
