package com.project.homefinder.core.data.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.IgnoreExtraProperties;

import java.io.Serializable;

/**
 * Model đại diện cho Báo cáo vi phạm tin đăng phòng trọ từ Khách thuê (collection "reports").
 * Tên trường đồng bộ 100% với RentHub Web Admin Portal (firebaseService.js & App.jsx).
 */
@IgnoreExtraProperties
public class ViolationReport implements Serializable {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_RESOLVED_WARNED = "RESOLVED_WARNED";
    public static final String STATUS_HIDDEN_ROOM = "HIDDEN_ROOM";
    public static final String STATUS_LANDLORD_FIXED = "LANDLORD_FIXED";
    public static final String STATUS_RESOLVED_CLOSED = "RESOLVED_CLOSED";
    public static final String STATUS_DISMISSED = "DISMISSED";

    public static final int MIN_REASON_LENGTH = 10;

    public static final String[] CATEGORIES = new String[]{
            "Sai lệch hình ảnh / thông tin phòng",
            "Báo sai giá phòng / giá điện nước",
            "Phòng đã cho thuê nhưng chưa gỡ tin",
            "Có dấu hiệu lừa đảo / môi giới ảo",
            "Nội dung vi phạm / lý do khác"
    };

    private String id;
    private String targetRoomId;
    private String roomId;
    private String roomTitle;
    private String roomCode;
    private String landlordId;
    private String landlordName;
    private String reporterId;
    private String reporterName;
    private String reporterPhone;
    private String reportCategory;
    private String reportReason;
    private String status;
    private String adminNotes;
    private long createdAt;
    private long resolvedAt;

    public ViolationReport() {
        // No-arg constructor cho Firestore
    }

    public String getId() {
        return id != null ? id : "";
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTargetRoomId() {
        if (targetRoomId != null && !targetRoomId.trim().isEmpty()) {
            return targetRoomId.trim();
        }
        return roomId != null ? roomId.trim() : "";
    }

    public void setTargetRoomId(String targetRoomId) {
        this.targetRoomId = targetRoomId;
    }

    public String getRoomId() {
        if (roomId != null && !roomId.trim().isEmpty()) {
            return roomId.trim();
        }
        return targetRoomId != null ? targetRoomId.trim() : "";
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getRoomTitle() {
        return roomTitle != null ? roomTitle : "";
    }

    public void setRoomTitle(String roomTitle) {
        this.roomTitle = roomTitle;
    }

    public String getRoomCode() {
        return roomCode != null ? roomCode : "";
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public String getLandlordId() {
        return landlordId != null ? landlordId : "";
    }

    public void setLandlordId(String landlordId) {
        this.landlordId = landlordId;
    }

    public String getLandlordName() {
        return landlordName != null ? landlordName : "";
    }

    public void setLandlordName(String landlordName) {
        this.landlordName = landlordName;
    }

    public String getReporterId() {
        return reporterId != null ? reporterId : "";
    }

    public void setReporterId(String reporterId) {
        this.reporterId = reporterId;
    }

    public String getReporterName() {
        return reporterName != null ? reporterName : "";
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public String getReporterPhone() {
        return reporterPhone != null ? reporterPhone : "";
    }

    public void setReporterPhone(String reporterPhone) {
        this.reporterPhone = reporterPhone;
    }

    public String getReportCategory() {
        return reportCategory != null ? reportCategory : "";
    }

    public void setReportCategory(String reportCategory) {
        this.reportCategory = reportCategory;
    }

    public String getReportReason() {
        return reportReason != null ? reportReason : "";
    }

    public void setReportReason(String reportReason) {
        this.reportReason = reportReason;
    }

    public String getStatus() {
        return status != null && !status.trim().isEmpty() ? status : STATUS_PENDING;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAdminNotes() {
        return adminNotes != null ? adminNotes : "";
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(long resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    @Exclude
    public boolean isPending() {
        return STATUS_PENDING.equalsIgnoreCase(getStatus());
    }

    @Exclude
    public boolean isHiddenRoomStatus() {
        String st = getStatus();
        return STATUS_HIDDEN_ROOM.equalsIgnoreCase(st) || "RESOLVED_HIDDEN".equalsIgnoreCase(st);
    }

    @Exclude
    public boolean isActionRequiredForLandlord() {
        String st = getStatus();
        return STATUS_PENDING.equalsIgnoreCase(st)
                || STATUS_RESOLVED_WARNED.equalsIgnoreCase(st)
                || isHiddenRoomStatus();
    }

    @Exclude
    public boolean isClosedOrDismissed() {
        String st = getStatus();
        return STATUS_RESOLVED_CLOSED.equalsIgnoreCase(st)
                || STATUS_DISMISSED.equalsIgnoreCase(st);
    }

    @Exclude
    public String getStatusDisplayLabel() {
        String st = getStatus();
        if (STATUS_RESOLVED_WARNED.equalsIgnoreCase(st)) {
            return "⚠️ Admin cảnh cáo - Cần sửa tin";
        }
        if (isHiddenRoomStatus()) {
            return "🚫 Admin đã tạm ẩn bài đăng";
        }
        if (STATUS_LANDLORD_FIXED.equalsIgnoreCase(st)) {
            return "🔄 Đã sửa tin - Chờ Admin duyệt lại";
        }
        if (STATUS_RESOLVED_CLOSED.equalsIgnoreCase(st)) {
            return "✅ Đã khắc phục xong";
        }
        if (STATUS_DISMISSED.equalsIgnoreCase(st)) {
            return "✅ Đã xác minh - Bác bỏ báo cáo";
        }
        return "⏳ Đang chờ Admin xác minh";
    }
}
