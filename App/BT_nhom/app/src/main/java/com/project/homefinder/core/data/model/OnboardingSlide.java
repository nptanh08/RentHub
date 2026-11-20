package com.project.homefinder.core.data.model;

import java.io.Serializable;

public class OnboardingSlide implements Serializable {
    private String imageUrl;
    private String badgeTopRight;
    private String badgeBottomLeft;
    private String title;
    private String description;

    public OnboardingSlide(String imageUrl, String badgeTopRight, String badgeBottomLeft, String title, String description) {
        this.imageUrl = imageUrl;
        this.badgeTopRight = badgeTopRight;
        this.badgeBottomLeft = badgeBottomLeft;
        this.title = title;
        this.description = description;
    }

    public String getImageUrl() { return imageUrl; }
    public String getBadgeTopRight() { return badgeTopRight; }
    public String getBadgeBottomLeft() { return badgeBottomLeft; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
}
