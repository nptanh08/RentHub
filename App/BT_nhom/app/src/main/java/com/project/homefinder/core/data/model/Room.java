package com.project.homefinder.core.data.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

@IgnoreExtraProperties
public class Room implements Serializable {

    public static final String CAT_ALL = "all";
    public static final String CAT_PHONG_TRO = "PHONG_TRO";
    public static final String CAT_CHUNG_CU_MINI = "CHUNG_CU_MINI";
    public static final String CAT_CAN_HO = "CAN_HO";
    public static final String CAT_O_GHEP = "O_GHEP";

    private String id;
    private String landlordId;
    private String title;
    private String description;
    private double price;
    private double deposit;
    private double area;
    private String address;
    private String distanceInfo;
    private String category;
    private List<String> images;
    private String imageUrl;
    private String highlightTag;
    private List<String> amenities;
    private boolean isVerified;
    private boolean isFavorite;
    private double rating;
    private int reviewCount;
    private String commuteType; // "walk", "bike", "near"
    private double latitude;    // Vĩ độ GPS
    private double longitude;   // Kinh độ GPS
    private double distanceMeters; // Khoảng cách tính toán động theo mốc GPS (mét)
    private String status;
    private long createdAt;

    // Chi tiết mở rộng cho SCR_09 (Room Detail)
    private String floor;
    private String capacity;
    private String electricityPrice;
    private String waterPrice;
    private String serviceFee;
    private String landlordName;
    private String landlordPhone;
    private String landlordAvatar;
    private String landlordResponseRate;
    private boolean landlordVerified;

    // Chi tiết mở rộng cho Phân hệ Chủ trọ (Landlord Room Management)
    private String roomCode;            // Ví dụ: P.201, P.301, P.402, P.102
    private String tenantName;          // Tên khách thuê hiện tại (nếu có)
    private String tenantPhone;         // SĐT khách thuê hiện tại
    private String leaseEndDate;        // Ngày hết hạn hợp đồng
    private int expiringDaysLeft;       // Số ngày còn lại (nếu sắp trống)
    private String expiringNotice;      // Ví dụ: "Khách báo trả phòng vào 30/11/2024"
    private boolean isExpiringSoon;     // Cờ đánh dấu phòng sắp hết hạn/sắp trả
    private boolean listingActive;      // Cờ hiển thị tin tìm khách (true = Đang hiển thị tin, false = Đang ẩn tin)
    private int appointmentCount;       // Số lượng lịch hẹn xem phòng đang chờ
    private String buildingName;        // Tên cơ sở / tòa nhà gom nhóm (Ví dụ: "Cơ sở Vĩnh Tuy")
    private String moderationStatus;    // "PENDING_REVIEW", "APPROVED", "REJECTED"
    private String rejectReason;

    public Room() {
        this.images = new ArrayList<>();
        this.amenities = new ArrayList<>();
        this.status = "AVAILABLE";
        this.listingActive = true;
        this.createdAt = System.currentTimeMillis();
    }

    public Room(String id, String title, double price, double area, String address, 
                String distanceInfo, String category, String imageUrl, 
                String highlightTag, boolean isVerified, double rating, int reviewCount, 
                String commuteType, List<String> amenities) {
        this();
        this.id = id;
        this.title = title;
        this.price = price;
        this.area = area;
        this.address = address;
        this.distanceInfo = distanceInfo;
        this.category = category;
        this.imageUrl = imageUrl;
        this.highlightTag = highlightTag;
        this.isVerified = isVerified;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.commuteType = commuteType;
        if (amenities != null) {
            this.amenities = amenities;
        }
    }

    @com.google.firebase.firestore.Exclude
    public String getFormattedPrice() {
        double inMillions = price / 1_000_000.0;
        DecimalFormat df = new DecimalFormat("#.#");
        return df.format(inMillions) + " tr/tháng";
    }

    @com.google.firebase.firestore.Exclude
    public String getFormattedArea() {
        DecimalFormat df = new DecimalFormat("#.#");
        return df.format(area) + "m²";
    }

    @com.google.firebase.firestore.Exclude
    public String getFormattedDeposit() {
        if (deposit <= 0) {
            return "Thỏa thuận";
        }
        double inMillions = deposit / 1_000_000.0;
        DecimalFormat df = new DecimalFormat("#.#");
        return df.format(inMillions) + " tr";
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLandlordId() { return landlordId; }
    public void setLandlordId(String landlordId) { this.landlordId = landlordId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getDeposit() { return deposit; }
    public void setDeposit(double deposit) { this.deposit = deposit; }

    public double getArea() { return area; }
    public void setArea(double area) { this.area = area; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getDistanceInfo() { return distanceInfo; }
    public void setDistanceInfo(String distanceInfo) { this.distanceInfo = distanceInfo; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getHighlightTag() { return highlightTag; }
    public void setHighlightTag(String highlightTag) { this.highlightTag = highlightTag; }

    public List<String> getAmenities() { return amenities; }
    public void setAmenities(List<String> amenities) { this.amenities = amenities; }

    @PropertyName("isVerified")
    public boolean isVerified() { return isVerified; }
    @PropertyName("isVerified")
    public void setVerified(boolean verified) { isVerified = verified; }

    @com.google.firebase.firestore.Exclude
    public boolean isFavorite() { return isFavorite; }
    @com.google.firebase.firestore.Exclude
    public void setFavorite(boolean favorite) { isFavorite = favorite; }

    @PropertyName("distanceFromHubt")
    public String getDistanceFromHubt() { return distanceInfo; }
    @PropertyName("distanceFromHubt")
    public void setDistanceFromHubt(String dist) {
        if (distanceInfo == null || distanceInfo.isEmpty()) {
            this.distanceInfo = dist;
        }
    }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public String getCommuteType() { return commuteType; }
    public void setCommuteType(String commuteType) { this.commuteType = commuteType; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public double getDistanceMeters() { return distanceMeters; }
    public void setDistanceMeters(double distanceMeters) { this.distanceMeters = distanceMeters; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getFloor() { return floor; }
    public void setFloor(String floor) { this.floor = floor; }

    public String getCapacity() { return capacity; }
    public void setCapacity(String capacity) { this.capacity = capacity; }

    public String getElectricityPrice() { return electricityPrice; }
    public void setElectricityPrice(String electricityPrice) { this.electricityPrice = electricityPrice; }

    public String getWaterPrice() { return waterPrice; }
    public void setWaterPrice(String waterPrice) { this.waterPrice = waterPrice; }

    public String getServiceFee() { return serviceFee; }
    public void setServiceFee(String serviceFee) { this.serviceFee = serviceFee; }

    public String getLandlordName() { return landlordName; }
    public void setLandlordName(String landlordName) { this.landlordName = landlordName; }

    public String getLandlordPhone() { return landlordPhone; }
    public void setLandlordPhone(String landlordPhone) { this.landlordPhone = landlordPhone; }

    public String getLandlordAvatar() { return landlordAvatar; }
    public void setLandlordAvatar(String landlordAvatar) { this.landlordAvatar = landlordAvatar; }

    public String getLandlordResponseRate() { return landlordResponseRate; }
    public void setLandlordResponseRate(String landlordResponseRate) { this.landlordResponseRate = landlordResponseRate; }

    public boolean isLandlordVerified() { return landlordVerified; }
    public void setLandlordVerified(boolean landlordVerified) { this.landlordVerified = landlordVerified; }

    public String getRoomCode() { return roomCode != null ? roomCode : ""; }
    public void setRoomCode(String roomCode) { this.roomCode = roomCode; }

    public String getTenantName() { return tenantName; }
    public void setTenantName(String tenantName) { this.tenantName = tenantName; }

    public String getTenantPhone() { return tenantPhone; }
    public void setTenantPhone(String tenantPhone) { this.tenantPhone = tenantPhone; }

    public String getLeaseEndDate() { return leaseEndDate; }
    public void setLeaseEndDate(String leaseEndDate) { this.leaseEndDate = leaseEndDate; }

    public int getExpiringDaysLeft() { return expiringDaysLeft; }
    public void setExpiringDaysLeft(int expiringDaysLeft) { this.expiringDaysLeft = expiringDaysLeft; }

    public String getExpiringNotice() { return expiringNotice; }
    public void setExpiringNotice(String expiringNotice) { this.expiringNotice = expiringNotice; }

    @PropertyName("isExpiringSoon")
    public boolean isExpiringSoon() { return isExpiringSoon; }
    @PropertyName("isExpiringSoon")
    public void setExpiringSoon(boolean expiringSoon) { isExpiringSoon = expiringSoon; }

    @PropertyName("listingActive")
    public boolean isListingActive() { return listingActive; }
    @PropertyName("listingActive")
    public void setListingActive(boolean listingActive) { this.listingActive = listingActive; }

    public int getAppointmentCount() { return appointmentCount; }
    public void setAppointmentCount(int appointmentCount) { this.appointmentCount = appointmentCount; }

    public String getBuildingName() {
        if (buildingName != null && !buildingName.trim().isEmpty()) {
            return buildingName.trim();
        }
        if (address != null && !address.trim().isEmpty()) {
            return address.trim();
        }
        return "";
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    @com.google.firebase.firestore.Exclude
    public List<String> getFullImageGallery() {
        return getResolvedImages();
    }

    @com.google.firebase.firestore.Exclude
    public List<String> getResolvedImages() {
        List<String> gallery = new ArrayList<>();
        if (images != null && !images.isEmpty()) {
            gallery.addAll(images);
        } else if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            gallery.add(imageUrl.trim());
        }
        return gallery;
    }

    public String getModerationStatus() {
        if (moderationStatus != null && !moderationStatus.isEmpty()) {
            return moderationStatus;
        }
        if ("PENDING_REVIEW".equalsIgnoreCase(status)) return "PENDING_REVIEW";
        if ("REJECTED".equalsIgnoreCase(status)) return "REJECTED";
        if ("HIDDEN".equalsIgnoreCase(status)) return "HIDDEN";
        if ("APPROVED".equalsIgnoreCase(status) || isVerified) return "APPROVED";
        return "PENDING_REVIEW";
    }

    @com.google.firebase.firestore.Exclude
    public boolean isPubliclyVisibleForTenant() {
        if (!listingActive) return false;
        if ("RENTED".equalsIgnoreCase(status) || "HIDDEN".equalsIgnoreCase(status)) return false;
        return "APPROVED".equalsIgnoreCase(getModerationStatus());
    }

    public void setModerationStatus(String moderationStatus) {
        this.moderationStatus = moderationStatus;
    }

    public String getRejectReason() {
        return rejectReason != null ? rejectReason : "";
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }
}
