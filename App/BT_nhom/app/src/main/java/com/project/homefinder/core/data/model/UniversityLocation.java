package com.project.homefinder.core.data.model;

import java.io.Serializable;

public class UniversityLocation implements Serializable {
    private String id;
    private String name;
    private String shortName;
    private String address;
    private String district;
    private String stats;
    private String searchKeyword;
    private double latitude;
    private double longitude;

    public UniversityLocation(String id, String shortName, String name, String address, String district, String stats, String searchKeyword, double latitude, double longitude) {
        this.id = id;
        this.shortName = shortName;
        this.name = name;
        this.address = address;
        this.district = district;
        this.stats = stats;
        this.searchKeyword = searchKeyword;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getId() {
        return id;
    }

    public String getShortName() {
        return shortName;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getDistrict() {
        return district;
    }

    public String getStats() {
        return stats;
    }

    public String getSearchKeyword() {
        return searchKeyword;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
