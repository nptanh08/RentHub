package com.project.homefinder.core.data.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Model đại diện cho một tin phòng trọ trong màn hình Khảo sát thị trường & Phân tích giá đối thủ.
 */
public class MarketRoomItem implements Serializable {

    public static final int TYPE_OWN = 0;        // Phòng của chủ trọ (P.201)
    public static final int TYPE_HIGHER = 1;     // Cao hơn phòng của bạn (đỏ nhạt)
    public static final int TYPE_CHEAPER = 2;    // Rẻ hơn phòng của bạn (xanh tím)
    public static final int TYPE_RIVAL = 3;      // Đối thủ trực tiếp cùng ngõ (đỏ đậm cảnh báo)

    private String id;
    private String title;
    private double price;
    private String formattedPrice;
    private String subLocation;
    private String distanceText;
    private String areaText;
    private String category; // all, phong_tro, studio, o_ghep
    private String imageUrl;

    private boolean isLandlordOwnRoom;
    private String ownRoomCode;

    private String comparisonBadgeText;
    private int comparisonBadgeType;

    private List<String> amenities = new ArrayList<>();
    private String postTimeText;
    private String socialProofText;

    public MarketRoomItem() {
    }

    public MarketRoomItem(String id, String title, double price, String formattedPrice,
                          String subLocation, String distanceText, String areaText,
                          String category, String imageUrl, boolean isLandlordOwnRoom,
                          String ownRoomCode, String comparisonBadgeText, int comparisonBadgeType,
                          List<String> amenities, String postTimeText, String socialProofText) {
        this.id = id;
        this.title = title;
        this.price = price;
        this.formattedPrice = formattedPrice;
        this.subLocation = subLocation;
        this.distanceText = distanceText;
        this.areaText = areaText;
        this.category = category;
        this.imageUrl = imageUrl;
        this.isLandlordOwnRoom = isLandlordOwnRoom;
        this.ownRoomCode = ownRoomCode;
        this.comparisonBadgeText = comparisonBadgeText;
        this.comparisonBadgeType = comparisonBadgeType;
        if (amenities != null) {
            this.amenities = amenities;
        }
        this.postTimeText = postTimeText;
        this.socialProofText = socialProofText;
    }

    public String getId() {
        return id != null ? id : "";
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title != null ? title : "";
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getFormattedPrice() {
        return formattedPrice != null ? formattedPrice : "";
    }

    public void setFormattedPrice(String formattedPrice) {
        this.formattedPrice = formattedPrice;
    }

    public String getSubLocation() {
        return subLocation != null ? subLocation : "";
    }

    public void setSubLocation(String subLocation) {
        this.subLocation = subLocation;
    }

    public String getDistanceText() {
        return distanceText != null ? distanceText : "";
    }

    public void setDistanceText(String distanceText) {
        this.distanceText = distanceText;
    }

    public String getAreaText() {
        return areaText != null ? areaText : "";
    }

    public void setAreaText(String areaText) {
        this.areaText = areaText;
    }

    public String getCategory() {
        return category != null ? category : "phong_tro";
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImageUrl() {
        return imageUrl != null ? imageUrl : "";
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isLandlordOwnRoom() {
        return isLandlordOwnRoom;
    }

    public void setLandlordOwnRoom(boolean landlordOwnRoom) {
        isLandlordOwnRoom = landlordOwnRoom;
    }

    public String getOwnRoomCode() {
        return ownRoomCode != null ? ownRoomCode : "";
    }

    public void setOwnRoomCode(String ownRoomCode) {
        this.ownRoomCode = ownRoomCode;
    }

    public String getComparisonBadgeText() {
        return comparisonBadgeText != null ? comparisonBadgeText : "";
    }

    public void setComparisonBadgeText(String comparisonBadgeText) {
        this.comparisonBadgeText = comparisonBadgeText;
    }

    public int getComparisonBadgeType() {
        return comparisonBadgeType;
    }

    public void setComparisonBadgeType(int comparisonBadgeType) {
        this.comparisonBadgeType = comparisonBadgeType;
    }

    public List<String> getAmenities() {
        return amenities;
    }

    public void setAmenities(List<String> amenities) {
        this.amenities = amenities;
    }

    public String getPostTimeText() {
        return postTimeText != null ? postTimeText : "";
    }

    public void setPostTimeText(String postTimeText) {
        this.postTimeText = postTimeText;
    }

    public String getSocialProofText() {
        return socialProofText != null ? socialProofText : "";
    }

    public void setSocialProofText(String socialProofText) {
        this.socialProofText = socialProofText;
    }

    // Convenience Getters & Aliases for UI & Tests
    public String getStreetLocation() {
        return getSubLocation();
    }

    public String getAddress() {
        return getSubLocation();
    }

    public String getDistanceToCampus() {
        return getDistanceText();
    }

    public String getArea() {
        return getAreaText();
    }

    public String getComparisonBadge() {
        return getComparisonBadgeText();
    }

    public int getComparisonType() {
        return getComparisonBadgeType();
    }

    public String getActionOrMetric() {
        return getSocialProofText();
    }

    public String getSocialProof() {
        return getPostTimeText();
    }

    public String getRoomCode() {
        return getOwnRoomCode();
    }
}
