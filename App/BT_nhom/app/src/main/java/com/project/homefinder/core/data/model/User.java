package com.project.homefinder.core.data.model;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;
import com.google.firebase.firestore.ServerTimestamp;
import java.io.Serializable;
import java.util.Date;

/**
 * Model đại diện cho thông tin tài khoản người dùng trong hệ thống RentHub.
 * Phân quyền 3 vai trò: Khách thuê (TENANT), Chủ trọ (LANDLORD), Quản trị viên (ADMIN).
 */
@IgnoreExtraProperties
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
    private String bankBin;
    private String bankName;
    private String bankAccountNumber;
    private String bankAccountName;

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

    @PropertyName("isVerified")
    public boolean isVerified() {
        return isVerified;
    }

    @PropertyName("isVerified")
    public void setVerified(boolean verified) {
        isVerified = verified;
    }

    @PropertyName("isGuaranteeSigned")
    public boolean isGuaranteeSigned() {
        return isGuaranteeSigned;
    }

    @PropertyName("isGuaranteeSigned")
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

    public String getBankBin() {
        return bankBin != null ? bankBin : "";
    }

    public void setBankBin(String bankBin) {
        this.bankBin = bankBin;
    }

    public String getBankName() {
        return bankName != null ? bankName : "";
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getBankAccountNumber() {
        return bankAccountNumber != null ? bankAccountNumber : "";
    }

    public void setBankAccountNumber(String bankAccountNumber) {
        this.bankAccountNumber = bankAccountNumber;
    }

    public String getBankAccountName() {
        return bankAccountName != null ? bankAccountName : "";
    }

    public void setBankAccountName(String bankAccountName) {
        this.bankAccountName = bankAccountName;
    }

    /**
     * Parse an toàn DocumentSnapshot của collection "users" sang User:
     * - Bắt mọi lỗi kiểu dữ liệu Firestore để không crash async listener.
     * - Ưu tiên khóa chuẩn "isVerified"/"isGuaranteeSigned" (hỗ trợ cả bật và thu hồi false),
     *   chỉ fallback sang khóa cũ "verified"/"guaranteeSigned" khi khóa chuẩn vắng mặt.
     * - Fallback an toàn cho khóa cũ "phone" và "avatar" nếu trường chuẩn rỗng.
     */
    public static User fromDocumentSnapshot(DocumentSnapshot doc) {
        if (doc == null || !doc.exists()) {
            return null;
        }
        User user;
        try {
            user = doc.toObject(User.class);
        } catch (Exception e) {
            return null;
        }
        if (user == null) {
            return null;
        }
        if (user.getUserId() == null || user.getUserId().trim().isEmpty()) {
            user.setUserId(doc.getId());
        }
        Object rawIsVerified = doc.get("isVerified");
        if (rawIsVerified instanceof Boolean) {
            user.setVerified((Boolean) rawIsVerified);
        } else {
            Object rawVerified = doc.get("verified");
            if (rawVerified instanceof Boolean) {
                user.setVerified((Boolean) rawVerified);
            }
        }
        Object rawIsGuarantee = doc.get("isGuaranteeSigned");
        if (rawIsGuarantee instanceof Boolean) {
            user.setGuaranteeSigned((Boolean) rawIsGuarantee);
        } else {
            Object rawGuarantee = doc.get("guaranteeSigned");
            if (rawGuarantee instanceof Boolean) {
                user.setGuaranteeSigned((Boolean) rawGuarantee);
            }
        }
        if (user.getPhoneNumber() == null || user.getPhoneNumber().trim().isEmpty()) {
            Object rawPhone = doc.get("phone");
            if (rawPhone instanceof String && !((String) rawPhone).trim().isEmpty()) {
                user.setPhoneNumber(((String) rawPhone).trim());
            }
        }
        if (user.getAvatarUrl() == null || user.getAvatarUrl().trim().isEmpty()) {
            Object rawAvatar = doc.get("avatar");
            if (rawAvatar instanceof String && !((String) rawAvatar).trim().isEmpty()) {
                user.setAvatarUrl(((String) rawAvatar).trim());
            }
        }
        return user;
    }
}
