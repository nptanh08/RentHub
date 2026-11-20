package com.project.homefinder.feature.tenant.favorites;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.project.homefinder.core.base.BaseViewModel;
import com.project.homefinder.core.data.model.FilterCriteria;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.repository.RoomRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class FavoritesViewModel extends BaseViewModel {

    public static final String FILTER_ALL = "all";
    public static final String FILTER_AVAILABLE = "available";
    public static final String FILTER_NEAR_HUBT = "near_hubt";
    public static final String FILTER_UNDER_35 = "under_35";

    public static final String SORT_NEWEST = "Mới lưu";
    public static final String SORT_PRICE_ASC = "Giá tăng dần";
    public static final String SORT_PRICE_DESC = "Giá giảm dần";

    private final RoomRepository roomRepository;

    private final MutableLiveData<List<Room>> _favoriteRooms = new MutableLiveData<>(new ArrayList<>());
    public LiveData<List<Room>> favoriteRooms = _favoriteRooms;

    private final MutableLiveData<Integer> _totalCount = new MutableLiveData<>(0);
    public LiveData<Integer> totalCount = _totalCount;

    private final MutableLiveData<Integer> _availableCount = new MutableLiveData<>(0);
    public LiveData<Integer> availableCount = _availableCount;

    private final MutableLiveData<Integer> _nearHubtCount = new MutableLiveData<>(0);
    public LiveData<Integer> nearHubtCount = _nearHubtCount;

    private final MutableLiveData<Integer> _under35Count = new MutableLiveData<>(0);
    public LiveData<Integer> under35Count = _under35Count;

    private final MutableLiveData<String> _currentFilter = new MutableLiveData<>(FILTER_ALL);
    public LiveData<String> currentFilter = _currentFilter;

    private final MutableLiveData<String> _currentSort = new MutableLiveData<>(SORT_NEWEST);
    public LiveData<String> currentSort = _currentSort;

    private final MutableLiveData<Boolean> _isCustomFiltered = new MutableLiveData<>(false);
    public LiveData<Boolean> isCustomFiltered = _isCustomFiltered;

    private FilterCriteria customCriteria = new FilterCriteria();

    // Cache toàn bộ danh sách phòng yêu thích trong bộ nhớ RAM
    private List<Room> allFavoriteRooms = new ArrayList<>();

    @Inject
    public FavoritesViewModel(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
        loadFavoriteRooms();
    }

    public FilterCriteria getCustomCriteria() {
        return customCriteria;
    }

    public void applyCustomCriteria(FilterCriteria criteria) {
        if (criteria != null) {
            this.customCriteria = criteria;
            _isCustomFiltered.setValue(criteria.isFiltered());
        } else {
            this.customCriteria.reset();
            _isCustomFiltered.setValue(false);
        }
        applyFilterAndSort();
    }

    public void resetCustomFilter() {
        this.customCriteria.reset();
        _isCustomFiltered.setValue(false);
        applyFilterAndSort();
    }

    public void loadFavoriteRooms() {
        setLoading(true);
        roomRepository.getFavoriteRooms(new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                setLoading(false);
                allFavoriteRooms = result != null ? new ArrayList<>(result) : new ArrayList<>();
                calculateCounts();
                applyFilterAndSort();
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                setErrorMessage(errorMessage);
            }
        });
    }

    private void calculateCounts() {
        int total = allFavoriteRooms.size();
        int avail = 0;
        int near = 0;
        int under35 = 0;

        for (Room r : allFavoriteRooms) {
            if ("AVAILABLE".equalsIgnoreCase(r.getStatus()) && r.isListingActive()) {
                avail++;
            }
            if (r.isVerified()) {
                near++;
            }
            if (r.getRating() >= 4.7) {
                under35++;
            }
        }

        _totalCount.setValue(total);
        _availableCount.setValue(avail);
        _nearHubtCount.setValue(near);
        _under35Count.setValue(under35);
    }

    public void setFilter(String filter) {
        _currentFilter.setValue(filter);
        applyFilterAndSort();
    }

    public void cycleSort() {
        String current = _currentSort.getValue();
        if (SORT_NEWEST.equals(current)) {
            _currentSort.setValue(SORT_PRICE_ASC);
        } else if (SORT_PRICE_ASC.equals(current)) {
            _currentSort.setValue(SORT_PRICE_DESC);
        } else {
            _currentSort.setValue(SORT_NEWEST);
        }
        applyFilterAndSort();
    }

    private void applyFilterAndSort() {
        String filter = _currentFilter.getValue() != null ? _currentFilter.getValue() : FILTER_ALL;
        List<Room> filtered = new ArrayList<>();

        for (Room r : allFavoriteRooms) {
            // 1. Áp dụng bộ lọc tùy chỉnh từ BottomSheet (nếu có)
            if (customCriteria != null && customCriteria.isFiltered()) {
                // Kiểm tra giá
                if (r.getPrice() < customCriteria.getMinPrice() || r.getPrice() > customCriteria.getMaxPrice()) {
                    continue;
                }
                // Kiểm tra quận/huyện
                String district = customCriteria.getDistrict();
                if (district != null && !district.trim().isEmpty() && !"all".equalsIgnoreCase(district)) {
                    if (r.getAddress() == null || !r.getAddress().toLowerCase().contains(district.toLowerCase())) {
                        continue;
                    }
                }
                // Kiểm tra loại phòng
                String category = customCriteria.getCategory();
                if (category != null && !category.trim().isEmpty() && !Room.CAT_ALL.equalsIgnoreCase(category)) {
                    if (!category.equalsIgnoreCase(r.getCategory())) {
                        continue;
                    }
                }
                // Kiểm tra tiện ích bắt buộc
                List<String> requiredAmenities = customCriteria.getSelectedAmenities();
                if (requiredAmenities != null && !requiredAmenities.isEmpty()) {
                    List<String> roomAmenities = r.getAmenities() != null ? r.getAmenities() : new ArrayList<>();
                    boolean hasAll = true;
                    for (String req : requiredAmenities) {
                        boolean found = false;
                        for (String am : roomAmenities) {
                            if (am.toLowerCase().contains(req.toLowerCase())) {
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            hasAll = false;
                            break;
                        }
                    }
                    if (!hasAll) {
                        continue;
                    }
                }
            }

            // 2. Áp dụng bộ lọc nhanh dạng Chip ngang
            switch (filter) {
                case FILTER_AVAILABLE:
                    if ("AVAILABLE".equalsIgnoreCase(r.getStatus()) && r.isListingActive()) {
                        filtered.add(r);
                    }
                    break;
                case FILTER_NEAR_HUBT:
                    if (r.isVerified()) {
                        filtered.add(r);
                    }
                    break;
                case FILTER_UNDER_35:
                    if (r.getRating() >= 4.7) {
                        filtered.add(r);
                    }
                    break;
                case FILTER_ALL:
                default:
                    filtered.add(r);
                    break;
            }
        }

        // 3. Sắp xếp danh sách
        String sort = _currentSort.getValue() != null ? _currentSort.getValue() : SORT_NEWEST;
        if (SORT_PRICE_ASC.equals(sort)) {
            Collections.sort(filtered, Comparator.comparingDouble(Room::getPrice));
        } else if (SORT_PRICE_DESC.equals(sort)) {
            Collections.sort(filtered, (r1, r2) -> Double.compare(r2.getPrice(), r1.getPrice()));
        }

        _favoriteRooms.setValue(filtered);
    }

    public void removeFavorite(Room room, RoomRepository.Callback<Boolean> callback) {
        if (room == null) return;
        roomRepository.toggleFavorite(room.getId(), new RoomRepository.Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean isFav) {
                if (!isFav) {
                    allFavoriteRooms.removeIf(r -> r.getId().equals(room.getId()));
                    calculateCounts();
                    applyFilterAndSort();
                }
                if (callback != null) {
                    callback.onSuccess(isFav);
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (callback != null) {
                    callback.onError(errorMessage);
                }
            }
        });
    }
}
