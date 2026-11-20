package com.project.homefinder.feature.landlord.market;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.project.homefinder.core.data.model.MarketInsights;
import com.project.homefinder.core.data.model.MarketRoomItem;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.data.repository.MarketRepository;
import com.project.homefinder.core.data.repository.RoomRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class LandlordMarketBenchmarkingViewModel extends ViewModel {

    public static final int SORT_PRICE_ASC = 0;
    public static final int SORT_PRICE_DESC = 1;
    public static final int SORT_DISTANCE = 2;
    public static final int SORT_POPULARITY = 3;

    private final MarketRepository marketRepository;
    private final AuthRepository authRepository;
    private final RoomRepository roomRepository;

    private final MutableLiveData<MarketInsights> insights = new MutableLiveData<>();
    private final MutableLiveData<List<MarketRoomItem>> competitorRooms = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Room>> landlordOwnRooms = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Room> currentBenchmarkRoom = new MutableLiveData<>();
    private final MutableLiveData<String> selectedCategory = new MutableLiveData<>("all");
    private final MutableLiveData<String> selectedCampus = new MutableLiveData<>("HUBT");
    private final MutableLiveData<String> selectedRadius = new MutableLiveData<>("500m");
    private final MutableLiveData<Integer> currentSortMode = new MutableLiveData<>(SORT_PRICE_ASC);
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> toastMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> priceAppliedEvent = new MutableLiveData<>(false);
    private boolean isAscendingSort = true;

    @Inject
    public LandlordMarketBenchmarkingViewModel(
            MarketRepository marketRepository,
            AuthRepository authRepository,
            RoomRepository roomRepository
    ) {
        this.marketRepository = marketRepository;
        this.authRepository = authRepository;
        this.roomRepository = roomRepository;
        loadLandlordRooms();
    }

    public LiveData<List<Room>> getLandlordOwnRooms() {
        return landlordOwnRooms;
    }

    public LiveData<Room> getCurrentBenchmarkRoom() {
        return currentBenchmarkRoom;
    }

    public void loadLandlordRooms() {
        if (roomRepository != null) {
            User user = (authRepository != null) ? authRepository.getCurrentUserSession() : null;
            String landlordId = user != null ? user.getUserId() : "";

            if (landlordId == null || landlordId.trim().isEmpty()) {
                landlordOwnRooms.postValue(new ArrayList<>());
                currentBenchmarkRoom.postValue(null);
                marketRepository.setCurrentBenchmarkRoom(null);
                loadMarketData();
                return;
            }

            roomRepository.getRoomsByLandlord(landlordId, new RoomRepository.Callback<List<Room>>() {
                @Override
                public void onSuccess(List<Room> result) {
                    if (result != null && !result.isEmpty()) {
                        landlordOwnRooms.postValue(result);
                        Room benchmark = result.get(0);
                        currentBenchmarkRoom.postValue(benchmark);
                        marketRepository.setCurrentBenchmarkRoom(benchmark);
                    } else {
                        landlordOwnRooms.postValue(new ArrayList<>());
                        currentBenchmarkRoom.postValue(null);
                        marketRepository.setCurrentBenchmarkRoom(null);
                    }
                    loadMarketData();
                }

                @Override
                public void onError(String errorMessage) {
                    landlordOwnRooms.postValue(new ArrayList<>());
                    currentBenchmarkRoom.postValue(null);
                    marketRepository.setCurrentBenchmarkRoom(null);
                    loadMarketData();
                }
            });
        } else {
            loadMarketData();
        }
    }

    public void selectBenchmarkRoom(Room room) {
        if (room == null) return;
        currentBenchmarkRoom.setValue(room);
        marketRepository.setCurrentBenchmarkRoom(room);
        marketRepository.updateRoomPrice(room.getRoomCode(), room.getPrice(), new MarketRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                loadMarketData();
            }

            @Override
            public void onError(String errorMessage) {
                loadMarketData();
            }
        });
    }

    public LiveData<MarketInsights> getInsights() {
        return insights;
    }

    public LiveData<List<MarketRoomItem>> getCompetitorRooms() {
        return competitorRooms;
    }

    public LiveData<String> getSelectedCategory() {
        return selectedCategory;
    }

    public LiveData<String> getSelectedCampus() {
        return selectedCampus;
    }

    public LiveData<String> getSelectedRadius() {
        return selectedRadius;
    }

    public LiveData<Integer> getCurrentSortMode() {
        return currentSortMode;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getToastMessage() {
        return toastMessage;
    }

    public LiveData<Boolean> getPriceAppliedEvent() {
        return priceAppliedEvent;
    }

    public void loadMarketData() {
        isLoading.postValue(true);
        String campus = selectedCampus.getValue() != null ? selectedCampus.getValue() : "HUBT";
        String radius = selectedRadius.getValue() != null ? selectedRadius.getValue() : "500m";
        marketRepository.getMarketInsights(campus, radius, new MarketRepository.Callback<MarketInsights>() {
            @Override
            public void onSuccess(MarketInsights result) {
                insights.postValue(result);
                loadRoomsForCategory(selectedCategory.getValue());
            }

            @Override
            public void onError(String errorMessage) {
                isLoading.postValue(false);
                toastMessage.postValue(errorMessage);
            }
        });
    }

    public void changeCampusLocation(String campusCode, String radius) {
        if (campusCode != null && !campusCode.isEmpty()) {
            selectedCampus.setValue(campusCode);
        }
        if (radius != null && !radius.isEmpty()) {
            selectedRadius.setValue(radius);
        }
        loadMarketData();
    }

    public void setCategory(String category) {
        if (category == null || category.equals(selectedCategory.getValue())) {
            return;
        }
        selectedCategory.setValue(category);
        loadRoomsForCategory(category);
    }

    private void loadRoomsForCategory(String category) {
        isLoading.postValue(true);
        String campus = selectedCampus.getValue() != null ? selectedCampus.getValue() : "HUBT";
        marketRepository.getMarketCompetitorRooms(campus, category, new MarketRepository.Callback<List<MarketRoomItem>>() {
            @Override
            public void onSuccess(List<MarketRoomItem> result) {
                isLoading.postValue(false);
                // Apply current sort
                int sort = currentSortMode.getValue() != null ? currentSortMode.getValue() : SORT_PRICE_ASC;
                List<MarketRoomItem> sorted = applySortToList(result, sort);
                competitorRooms.postValue(sorted);
            }

            @Override
            public void onError(String errorMessage) {
                isLoading.postValue(false);
                toastMessage.postValue(errorMessage);
            }
        });
    }

    public void applySuggestedPrice() {
        Room current = currentBenchmarkRoom.getValue();
        if (current == null) {
            toastMessage.setValue("Chưa có phòng mốc được chọn để áp dụng giá.");
            return;
        }
        MarketInsights currentInsights = insights.getValue();
        double suggestedPrice = (currentInsights != null) ? currentInsights.getAiSuggestedPrice() : 3200000.0;
        String code = (current.getRoomCode() != null && !current.getRoomCode().isEmpty())
                ? current.getRoomCode() : "Phòng của bạn";
        setCustomRoomPrice(code, suggestedPrice);
    }

    public void setCustomRoomPrice(String roomCode, double newPrice) {
        isLoading.setValue(true);
        marketRepository.updateRoomPrice(roomCode, newPrice, new MarketRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                isLoading.postValue(false);
                syncRoomPriceToRepository(newPrice);
                priceAppliedEvent.postValue(true);
                // Reload data to reflect updated price in UI
                loadRoomsForCategory(selectedCategory.getValue());
            }

            @Override
            public void onError(String errorMessage) {
                isLoading.postValue(false);
                toastMessage.postValue(errorMessage);
            }
        });
    }

    private void syncRoomPriceToRepository(double newPrice) {
        if (roomRepository != null) {
            String landlordId = (authRepository != null && authRepository.getCurrentUserSession() != null)
                    ? authRepository.getCurrentUserSession().getUserId()
                    : "";
            if (landlordId.isEmpty()) return;

            Room current = currentBenchmarkRoom.getValue();
            final String targetCode = (current != null && current.getRoomCode() != null) ? current.getRoomCode() : "";

            roomRepository.getRoomsByLandlord(landlordId, new RoomRepository.Callback<List<Room>>() {
                @Override
                public void onSuccess(List<Room> result) {
                    if (result != null) {
                        for (Room r : result) {
                            if ((!targetCode.isEmpty() && targetCode.equalsIgnoreCase(r.getRoomCode()))
                                    || (current != null && current.getId() != null && current.getId().equals(r.getId()))) {
                                r.setPrice(newPrice);
                                roomRepository.updateRoom(r, null);
                                break;
                            }
                        }
                    }
                }

                @Override
                public void onError(String errorMessage) {}
            });
        }
    }

    public void toggleSort() {
        isAscendingSort = !isAscendingSort;
        sortCompetitors(isAscendingSort ? SORT_PRICE_ASC : SORT_PRICE_DESC);
    }

    public void sortCompetitors(int sortMode) {
        currentSortMode.setValue(sortMode);
        List<MarketRoomItem> currentList = competitorRooms.getValue();
        if (currentList == null || currentList.size() <= 1) return;

        List<MarketRoomItem> sortedList = applySortToList(currentList, sortMode);
        competitorRooms.setValue(sortedList);
    }

    private List<MarketRoomItem> applySortToList(List<MarketRoomItem> list, int sortMode) {
        if (list == null || list.size() <= 1) return list;
        List<MarketRoomItem> sortedList = new ArrayList<>(list);

        Collections.sort(sortedList, new Comparator<MarketRoomItem>() {
            @Override
            public int compare(MarketRoomItem o1, MarketRoomItem o2) {
                // Giữ phòng của chủ trọ ở vị trí đầu tiên
                if (o1.isLandlordOwnRoom()) return -1;
                if (o2.isLandlordOwnRoom()) return 1;

                switch (sortMode) {
                    case SORT_PRICE_ASC:
                        return Double.compare(o1.getPrice(), o2.getPrice());
                    case SORT_PRICE_DESC:
                        return Double.compare(o2.getPrice(), o1.getPrice());
                    case SORT_DISTANCE:
                        return Integer.compare(extractDistanceMeters(o1.getDistanceText()), extractDistanceMeters(o2.getDistanceText()));
                    case SORT_POPULARITY:
                    default:
                        return o2.getTitle().compareTo(o1.getTitle());
                }
            }
        });

        return sortedList;
    }

    private int extractDistanceMeters(String text) {
        if (text == null || text.isEmpty()) return 9999;
        try {
            String lower = text.toLowerCase();
            if (lower.contains("km")) {
                int kmIdx = lower.indexOf("km");
                int start = Math.max(0, kmIdx - 4);
                String numStr = lower.substring(start, kmIdx).replaceAll("[^0-9.]", "");
                if (!numStr.isEmpty()) {
                    return (int) (Double.parseDouble(numStr) * 1000);
                }
            } else if (lower.contains("m")) {
                int mIdx = lower.indexOf("m");
                int start = Math.max(0, mIdx - 5);
                String numStr = lower.substring(start, mIdx).replaceAll("[^0-9]", "");
                if (!numStr.isEmpty()) {
                    return Integer.parseInt(numStr);
                }
            }
        } catch (Exception ignored) {}
        return 9999;
    }
}
