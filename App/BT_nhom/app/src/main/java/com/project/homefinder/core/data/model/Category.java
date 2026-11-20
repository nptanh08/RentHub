package com.project.homefinder.core.data.model;

public class Category {
    private String id;
    private String name;
    private int iconRes;
    private boolean isSelected;
    private int nameResId;

    public Category() {}

    public Category(String id, String name, int iconRes, boolean isSelected) {
        this.id = id;
        this.name = name;
        this.iconRes = iconRes;
        this.isSelected = isSelected;
    }

    public Category(String id, int nameResId, int iconRes, boolean isSelected) {
        this.id = id;
        this.nameResId = nameResId;
        this.iconRes = iconRes;
        this.isSelected = isSelected;
    }

    public int getNameResId() {
        return nameResId;
    }

    public void setNameResId(int nameResId) {
        this.nameResId = nameResId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getIconRes() {
        return iconRes;
    }

    public void setIconRes(int iconRes) {
        this.iconRes = iconRes;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}
