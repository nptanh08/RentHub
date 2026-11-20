package com.project.homefinder.core.data.model;

import com.google.firebase.firestore.IgnoreExtraProperties;

import java.io.Serializable;

@IgnoreExtraProperties
public class RoomReview implements Serializable {
    private String id;
    private String roomId;
    private String userId;
    private String authorName;
    private int rating;
    private String comment;
    private long createdAt;

    public RoomReview() {
        this.createdAt = System.currentTimeMillis();
    }

    public RoomReview(String roomId, String userId, String authorName, int rating, String comment, long createdAt) {
        this.roomId = roomId;
        this.userId = userId;
        this.authorName = authorName;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getAuthorName() { return authorName != null ? authorName : ""; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getComment() { return comment != null ? comment : ""; }
    public void setComment(String comment) { this.comment = comment; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
