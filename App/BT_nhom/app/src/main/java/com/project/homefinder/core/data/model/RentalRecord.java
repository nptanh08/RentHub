package com.project.homefinder.core.data.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.IgnoreExtraProperties;

import java.io.Serializable;
import java.text.DecimalFormat;

/**
 * Model lưu trữ thông tin hợp đồng và lịch sử người đã thuê phòng (Rental History)
 * Giúp chủ trọ quản lý danh sách khách thuê hiện tại và tra cứu lịch sử các đời khách cũ.
 */
@IgnoreExtraProperties
public class RentalRecord implements Serializable {

    public static final String STATUS_ACTIVE = "ACTIVE";       // Khách đang ở
    public static final String STATUS_COMPLETED = "COMPLETED"; // Đã thanh lý/trả phòng (lưu vào lịch sử)

    private String id;
    private String roomId;
    private String roomCode;
    private String buildingName;
    private String landlordId;
    private String tenantName;
    private String tenantPhone;
    private String startDate;
    private String leaseEndDate;
    private String actualEndDate;
    private double monthlyPrice;
    private double depositAmount;
    private String status;
    private String note;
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

    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }

    public String getLandlordId() { return landlordId; }
    public void setLandlordId(String landlordId) { this.landlordId = landlordId; }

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

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    @Exclude
    public boolean isActive() {
        return STATUS_ACTIVE.equalsIgnoreCase(status);
    }
}
