package com.project.homefinder.core.data.repository;

import com.project.homefinder.core.data.model.MarketInsights;
import com.project.homefinder.core.data.model.MarketRoomItem;

import java.util.List;

public interface MarketRepository {

    interface Callback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    void getMarketInsights(String locationQuery, Callback<MarketInsights> callback);

    void getMarketInsights(String locationQuery, String radius, Callback<MarketInsights> callback);

    void getMarketCompetitorRooms(String category, Callback<List<MarketRoomItem>> callback);

    void getMarketCompetitorRooms(String locationQuery, String category, Callback<List<MarketRoomItem>> callback);

    void applySuggestedPrice(String roomCode, double newPrice, Callback<Void> callback);

    void updateRoomPrice(String roomCode, double newPrice, Callback<Void> callback);

    void setCurrentBenchmarkRoom(com.project.homefinder.core.data.model.Room room);

    void clearSessionCache();
}
