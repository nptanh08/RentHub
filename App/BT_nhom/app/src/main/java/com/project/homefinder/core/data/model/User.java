package com.project.homefinder.core.data.model;

import com.google.firebase.firestore.ServerTimestamp;
import java.io.Serializable;
import java.util.Date;

/**
 * Model đại diện cho thông tin tài khoản người dùng trong hệ thống RentHub.
 * Phân quyền 3 vai trò: Khách thuê (TENANT), Chủ trọ (LANDLORD), Quản trị viên (ADMIN).
 */
public class User implements Serializable {
    public static final String ROLE_TENANT = "TENANT";
    public static final String ROLE_LANDLORD = "LANDLORD";
    public static final String ROLE_ADMIN = "ADMIN";

    private String userId;
    private String email;
    private String fullName;
    private String phoneNumber;
    private String role; // TENANT | LANDLORD | ADMIN
    private String avatarUrl;
    private boolean isVerified;
    private boolean isGuaranteeSigned;
    private String guaranteeSignedDate;
    private String guaranteeStatus;
    private boolean kycVerified;
    private String cccd;
    private String gpkd;
    private String facilities;
    private String status; // ACTIVE | BANNED

    @ServerTimestamp
    private Date createdAt;

    public User() {
        // Constructor rỗng cần thiết cho Firebase Firestore
        this.status = "ACTIVE";
    }

    public User(String userId, String email, String fullName, String phoneNumber, String role, String avatarUrl) {
        this();
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.role = role;
        this.avatarUrl = avatarUrl;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isVerified() {
        return isVerified;
    }

    // Alias setter để Firestore CustomClassMapper ánh xạ trường boolean "isVerified" thành công
    public void setIsVerified(boolean isVerified) {
        this.isVerified = isVerified;
    }

    public void setVerified(boolean verified) {
        isVerified = verified;
    }

    public boolean isGuaranteeSigned() {
        return isGuaranteeSigned;
    }

    // Alias setter để Firestore CustomClassMapper ánh xạ trường boolean "isGuaranteeSigned" thành công
    public void setIsGuaranteeSigned(boolean isGuaranteeSigned) {
        this.isGuaranteeSigned = isGuaranteeSigned;
    }

    public void setGuaranteeSigned(boolean guaranteeSigned) {
        isGuaranteeSigned = guaranteeSigned;
    }

    public String getGuaranteeSignedDate() {
        return guaranteeSignedDate;
    }

    public void setGuaranteeSignedDate(String guaranteeSignedDate) {
        this.guaranteeSignedDate = guaranteeSignedDate;
    }

    public String getGuaranteeStatus() {
        return guaranteeStatus;
    }

    public void setGuaranteeStatus(String guaranteeStatus) {
        this.guaranteeStatus = guaranteeStatus;
    }

    public boolean isKycVerified() {
        return kycVerified;
    }

    public void setKycVerified(boolean kycVerified) {
        this.kycVerified = kycVerified;
    }

    public String getCccd() {
        return cccd;
    }

    public void setCccd(String cccd) {
        this.cccd = cccd;
    }

    public String getGpkd() {
        return gpkd;
    }

    public void setGpkd(String gpkd) {
        this.gpkd = gpkd;
    }

    public String getFacilities() {
        return facilities;
    }

    public void setFacilities(String facilities) {
        this.facilities = facilities;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
