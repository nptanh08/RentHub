package com.project.homefinder.core.data.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.IgnoreExtraProperties;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Model lưu trữ thông tin hợp đồng thuê phòng 2 chiều (Chủ trọ ↔ Khách thuê) và lịch sử lưu trú.
 * Vòng đời trạng thái:
 *   PENDING_CONFIRM (Chờ khách ký) -> ACTIVE (Đang hiệu lực)
 *     -> RENEWAL_REQUESTED (Khách xin gia hạn) -> ACTIVE
 *     -> CHECKOUT_REQUESTED (Khách báo trả phòng) -> COMPLETED (Đã thanh lý)
 *   hoặc PENDING_CONFIRM -> REJECTED (Khách từ chối / Chủ trọ hủy đề nghị).
 */
@IgnoreExtraProperties
public class RentalRecord implements Serializable {

    public static final String STATUS_PENDING_CONFIRM = "PENDING_CONFIRM";       // Chờ khách thuê xác nhận ký
    public static final String STATUS_ACTIVE = "ACTIVE";                         // Hợp đồng đang hiệu lực
    public static final String STATUS_RENEWAL_REQUESTED = "RENEWAL_REQUESTED";   // Khách gửi yêu cầu gia hạn
    public static final String STATUS_CHECKOUT_REQUESTED = "CHECKOUT_REQUESTED"; // Khách gửi yêu cầu trả phòng
    public static final String STATUS_COMPLETED = "COMPLETED";                   // Đã thanh lý / trả phòng
    public static final String STATUS_REJECTED = "REJECTED";                     // Khách từ chối / Chủ trọ hủy đề nghị

    private String id;
    private String roomId;
    private String roomCode;
    private String roomTitle;
    private String buildingName;
    private String landlordId;
    private String landlordName;
    private String landlordPhone;
    private String tenantId;
    private String tenantName;
    private String tenantPhone;
    private String startDate;
    private String leaseEndDate;
    private String actualEndDate;
    private double monthlyPrice;
    private double depositAmount;
    private String utilitiesInfo;
    private String status;
    private String note;
    private int requestedExtendMonths;
    private String tenantRequestNote;
    private long confirmedAt;
    private long createdAt;

    public RentalRecord() {
        this.status = STATUS_ACTIVE;
        this.createdAt = System.currentTimeMillis();
    }

    public RentalRecord(String id, String roomId, String roomCode, String buildingName,
                        String tenantName, String tenantPhone, String startDate,
                        String leaseEndDate, double monthlyPrice, double depositAmount) {
        this();
        this.id = id;
        this.roomId = roomId;
        this.roomCode = roomCode;
        this.buildingName = buildingName;
        this.tenantName = tenantName;
        this.tenantPhone = tenantPhone;
        this.startDate = startDate;
        this.leaseEndDate = leaseEndDate;
        this.monthlyPrice = monthlyPrice;
        this.depositAmount = depositAmount;
    }

    public RentalRecord(String id, String roomId, String roomCode, String buildingName,
                        String tenantName, String tenantPhone, String startDate,
                        String leaseEndDate, double monthlyPrice, double depositAmount,
                        String note) {
        this(id, roomId, roomCode, buildingName, tenantName, tenantPhone, startDate, leaseEndDate, monthlyPrice, depositAmount);
        this.note = note;
    }

    @Exclude
    public String getFormattedPrice() {
        double inMillions = monthlyPrice / 1_000_000.0;
        DecimalFormat df = new DecimalFormat("#.#");
        return df.format(inMillions) + " tr/tháng";
    }

    @Exclude
    public String getFormattedDeposit() {
        double inMillions = depositAmount / 1_000_000.0;
        DecimalFormat df = new DecimalFormat("#.#");
        return df.format(inMillions) + " tr";
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getRoomCode() { return roomCode; }
    public void setRoomCode(String roomCode) { this.roomCode = roomCode; }

    public String getRoomTitle() { return roomTitle; }
    public void setRoomTitle(String roomTitle) { this.roomTitle = roomTitle; }

    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }

    public String getLandlordId() { return landlordId; }
    public void setLandlordId(String landlordId) { this.landlordId = landlordId; }

    public String getLandlordName() { return landlordName; }
    public void setLandlordName(String landlordName) { this.landlordName = landlordName; }

    public String getLandlordPhone() { return landlordPhone; }
    public void setLandlordPhone(String landlordPhone) { this.landlordPhone = landlordPhone; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getTenantName() { return tenantName; }
    public void setTenantName(String tenantName) { this.tenantName = tenantName; }

    public String getTenantPhone() { return tenantPhone; }
    public void setTenantPhone(String tenantPhone) { this.tenantPhone = tenantPhone; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getLeaseEndDate() { return leaseEndDate; }
    public void setLeaseEndDate(String leaseEndDate) { this.leaseEndDate = leaseEndDate; }

    public String getActualEndDate() { return actualEndDate; }
    public void setActualEndDate(String actualEndDate) { this.actualEndDate = actualEndDate; }

    public double getMonthlyPrice() { return monthlyPrice; }
    public void setMonthlyPrice(double monthlyPrice) { this.monthlyPrice = monthlyPrice; }

    public double getDepositAmount() { return depositAmount; }
    public void setDepositAmount(double depositAmount) { this.depositAmount = depositAmount; }

    public String getUtilitiesInfo() { return utilitiesInfo; }
    public void setUtilitiesInfo(String utilitiesInfo) { this.utilitiesInfo = utilitiesInfo; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public int getRequestedExtendMonths() { return requestedExtendMonths; }
    public void setRequestedExtendMonths(int requestedExtendMonths) { this.requestedExtendMonths = requestedExtendMonths; }

    public String getTenantRequestNote() { return tenantRequestNote; }
    public void setTenantRequestNote(String tenantRequestNote) { this.tenantRequestNote = tenantRequestNote; }

    public long getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(long confirmedAt) { this.confirmedAt = confirmedAt; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    @Exclude
    public boolean isPendingConfirm() {
        return STATUS_PENDING_CONFIRM.equalsIgnoreCase(status);
    }

    @Exclude
    public boolean isActive() {
        return STATUS_ACTIVE.equalsIgnoreCase(status);
    }

    @Exclude
    public boolean isRenewalRequested() {
        return STATUS_RENEWAL_REQUESTED.equalsIgnoreCase(status);
    }

    @Exclude
    public boolean isCheckoutRequested() {
        return STATUS_CHECKOUT_REQUESTED.equalsIgnoreCase(status);
    }

    @Exclude
    public boolean isCompleted() {
        return STATUS_COMPLETED.equalsIgnoreCase(status);
    }

    @Exclude
    public boolean isRejected() {
        return STATUS_REJECTED.equalsIgnoreCase(status);
    }

    /** Hợp đồng đang trong thời gian thuê thực tế (bao gồm đang chờ duyệt gia hạn / trả phòng). */
    @Exclude
    public boolean isOngoingLease() {
        return isActive() || isRenewalRequested() || isCheckoutRequested();
    }

    @Exclude
    public String getStatusDisplayLabel() {
        if (isPendingConfirm()) return "Chờ khách ký xác nhận";
        if (isRenewalRequested()) return "Khách xin gia hạn (+" + Math.max(1, requestedExtendMonths) + " tháng)";
        if (isCheckoutRequested()) return "Khách báo trả phòng";
        if (isActive()) return "Đang hiệu lực";
        if (isRejected()) return "Đã từ chối / Hủy";
        return "Đã thanh lý";
    }

    /**
     * Cộng thêm số tháng vào chuỗi ngày định dạng dd/MM/yyyy (dùng khi duyệt gia hạn hợp đồng).
     */
    @Exclude
    public static String addMonthsToDate(String baseDateStr, int monthsToAdd) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
        sdf.setLenient(false);
        Calendar cal = Calendar.getInstance();
        if (baseDateStr != null && !baseDateStr.trim().isEmpty()) {
            try {
                Date parsed = sdf.parse(baseDateStr.trim());
                if (parsed != null) {
                    cal.setTime(parsed);
                }
            } catch (Exception ignored) {
                // Nếu ngày cũ sai định dạng -> tính từ ngày hiện tại
            }
        }
        cal.add(Calendar.MONTH, Math.max(1, monthsToAdd));
        return sdf.format(cal.getTime());
    }

    /**
     * Chuẩn hóa số điện thoại (loại bỏ khoảng trắng, dấu gạch ngang, dấu chấm) để so khớp chính xác.
     */
    @Exclude
    public static String normalizePhone(String phone) {
        if (phone == null) return "";
        return phone.replaceAll("[^0-9+]", "").trim();
    }
}
