package com.project.homefinder.core.data.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Model đại diện cho bộ tiêu chí lọc phòng trọ tìm kiếm.
 */
public class FilterCriteria implements Serializable {

    public static final double DEFAULT_MIN_PRICE = 500_000;
    public static final double DEFAULT_MAX_PRICE = 15_000_000;

    private String keyword;
    private double minPrice;
    private double maxPrice;
    private String district; // "Hai Bà Trưng", "Hoàng Mai",... hoặc null/rỗng
    private String category; // "all", "PHONG_TRO", "CHUNG_CU_MINI", "CAN_HO", "O_GHEP"
    private List<String> selectedAmenities;

    public FilterCriteria() {
        this.keyword = "";
        this.minPrice = DEFAULT_MIN_PRICE;
        this.maxPrice = DEFAULT_MAX_PRICE;
        this.district = "";
        this.category = Room.CAT_ALL;
        this.selectedAmenities = new ArrayList<>();
    }

    public void reset() {
        this.keyword = "";
        this.minPrice = DEFAULT_MIN_PRICE;
        this.maxPrice = DEFAULT_MAX_PRICE;
        this.district = "";
        this.category = Room.CAT_ALL;
        this.selectedAmenities.clear();
    }

    public boolean isFiltered() {
        return (keyword != null && !keyword.trim().isEmpty()) ||
                minPrice > DEFAULT_MIN_PRICE ||
                maxPrice < DEFAULT_MAX_PRICE ||
                (district != null && !district.trim().isEmpty() && !"all".equalsIgnoreCase(district)) ||
                (category != null && !category.trim().isEmpty() && !Room.CAT_ALL.equalsIgnoreCase(category)) ||
                (!selectedAmenities.isEmpty());
    }

    // Getters and Setters
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public double getMinPrice() { return minPrice; }
    public void setMinPrice(double minPrice) { this.minPrice = minPrice; }

    public double getMaxPrice() { return maxPrice; }
    public void setMaxPrice(double maxPrice) { this.maxPrice = maxPrice; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public List<String> getSelectedAmenities() { return selectedAmenities; }
    public void setSelectedAmenities(List<String> selectedAmenities) { this.selectedAmenities = selectedAmenities; }
}
