package com.project.homefinder.core.data.model;

import java.io.Serializable;

/**
 * Model chứa dữ liệu phân tích chỉ số thị trường quanh trường Đại học.
 */
public class MarketInsights implements Serializable {

    private String surveyLocation = "";
    private String radiusText = "";
    private String averagePriceRange = "--";
    private String averagePriceUnit = "triệu/tháng";

    private String lowestPrice = "--";
    private String lowestPriceNote = "";

    private String popularPrice = "--";
    private String popularPriceNote = "";

    private String highestPrice = "--";
    private String highestPriceNote = "";

    private String verdictRoomInfo = "";
    private String verdictHighlight = "";
    private String verdictDescription = "";

    private String aiAdvisoryTitle = "Phân tích thị trường";
    private String aiAdvisoryNote = "";
    private double suggestedPrice = 0;

    private int totalListingsCount = 0;
    private int phongTroCount = 0;
    private int studioCount = 0;
    private int oGhepCount = 0;

    public MarketInsights() {
    }

    public String getSurveyLocation() {
        return surveyLocation;
    }

    public void setSurveyLocation(String surveyLocation) {
        this.surveyLocation = surveyLocation;
    }

    public String getRadiusText() {
        return radiusText;
    }

    public void setRadiusText(String radiusText) {
        this.radiusText = radiusText;
    }

    public String getAveragePriceRange() {
        return averagePriceRange;
    }

    public String getFormattedAveragePrice() {
        return averagePriceRange + " " + averagePriceUnit;
    }

    public void setAveragePriceRange(String averagePriceRange) {
        this.averagePriceRange = averagePriceRange;
    }

    public String getAveragePriceUnit() {
        return averagePriceUnit;
    }

    public void setAveragePriceUnit(String averagePriceUnit) {
        this.averagePriceUnit = averagePriceUnit;
    }

    public String getLowestPrice() {
        return lowestPrice;
    }

    public void setLowestPrice(String lowestPrice) {
        this.lowestPrice = lowestPrice;
    }

    public String getLowestPriceNote() {
        return lowestPriceNote;
    }

    public void setLowestPriceNote(String lowestPriceNote) {
        this.lowestPriceNote = lowestPriceNote;
    }

    public String getPopularPrice() {
        return popularPrice;
    }

    public void setPopularPrice(String popularPrice) {
        this.popularPrice = popularPrice;
    }

    public String getPopularPriceNote() {
        return popularPriceNote;
    }

    public void setPopularPriceNote(String popularPriceNote) {
        this.popularPriceNote = popularPriceNote;
    }

    public String getHighestPrice() {
        return highestPrice;
    }

    public void setHighestPrice(String highestPrice) {
        this.highestPrice = highestPrice;
    }

    public String getHighestPriceNote() {
        return highestPriceNote;
    }

    public void setHighestPriceNote(String highestPriceNote) {
        this.highestPriceNote = highestPriceNote;
    }

    public String getVerdictRoomInfo() {
        return verdictRoomInfo;
    }

    public void setVerdictRoomInfo(String verdictRoomInfo) {
        this.verdictRoomInfo = verdictRoomInfo;
    }

    public String getVerdictHighlight() {
        return verdictHighlight;
    }

    public void setVerdictHighlight(String verdictHighlight) {
        this.verdictHighlight = verdictHighlight;
    }

    public String getVerdictDescription() {
        return verdictDescription;
    }

    public void setVerdictDescription(String verdictDescription) {
        this.verdictDescription = verdictDescription;
    }

    public String getAiAdvisoryTitle() {
        return aiAdvisoryTitle;
    }

    public void setAiAdvisoryTitle(String aiAdvisoryTitle) {
        this.aiAdvisoryTitle = aiAdvisoryTitle;
    }

    public String getAiAdvisoryNote() {
        return aiAdvisoryNote;
    }

    public void setAiAdvisoryNote(String aiAdvisoryNote) {
        this.aiAdvisoryNote = aiAdvisoryNote;
    }

    public double getSuggestedPrice() {
        return suggestedPrice;
    }

    public double getAiSuggestedPrice() {
        return suggestedPrice;
    }

    public String getFormattedSuggestedPrice() {
        return java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("vi", "VN")).format(suggestedPrice);
    }

    public String getComparativeVerdict() {
        return "<b>" + verdictRoomInfo + "</b> đang có mức giá <b>" + verdictHighlight + "</b>. " + verdictDescription;
    }

    public void setSuggestedPrice(double suggestedPrice) {
        this.suggestedPrice = suggestedPrice;
    }

    public int getTotalListingsCount() {
        return totalListingsCount;
    }

    public void setTotalListingsCount(int totalListingsCount) {
        this.totalListingsCount = totalListingsCount;
    }

    public int getPhongTroCount() {
        return phongTroCount;
    }

    public void setPhongTroCount(int phongTroCount) {
        this.phongTroCount = phongTroCount;
    }

    public int getStudioCount() {
        return studioCount;
    }

    public void setStudioCount(int studioCount) {
        this.studioCount = studioCount;
    }

    public int getOGhepCount() {
        return oGhepCount;
    }

    public void setOGhepCount(int oGhepCount) {
        this.oGhepCount = oGhepCount;
    }
}
