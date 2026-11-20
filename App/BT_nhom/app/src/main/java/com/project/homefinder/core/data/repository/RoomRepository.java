package com.project.homefinder.core.data.repository;

import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.RoomReview;

import java.util.List;

public interface RoomRepository {

    interface Callback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    void getAllRooms(Callback<List<Room>> callback);

    void getFeaturedRooms(Callback<List<Room>> callback);

    void getRecommendedRooms(Callback<List<Room>> callback);

    void getRoomsByCategory(String category, Callback<List<Room>> callback);

    void searchAndFilterRooms(com.project.homefinder.core.data.model.FilterCriteria criteria, Callback<List<Room>> callback);

    void getRoomById(String roomId, Callback<Room> callback);

    void getRoomsByLandlord(String landlordId, Callback<List<Room>> callback);

    void addRoom(Room room, Callback<String> callback);

    void updateRoom(Room room, Callback<Void> callback);

    void deleteRoom(String roomId, Callback<Void> callback);

    void getFavoriteRooms(Callback<List<Room>> callback);

    void toggleFavorite(String roomId, Callback<Boolean> callback);

    boolean isFavorite(String roomId);

    com.google.firebase.firestore.ListenerRegistration observeRoomById(String roomId, Callback<Room> callback);

    com.google.firebase.firestore.ListenerRegistration observeAllRooms(Callback<List<Room>> callback);

    com.google.firebase.firestore.ListenerRegistration observeRoomsByLandlord(String landlordId, Callback<List<Room>> callback);

    void getRoomReviews(String roomId, Callback<List<RoomReview>> callback);

    void addRoomReview(String roomId, RoomReview review, Callback<Room> callback);

    void clearSessionCache();
}
