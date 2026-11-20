package com.project.homefinder.feature.tenant.search;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.project.homefinder.core.base.BaseViewModel;
import com.project.homefinder.core.data.model.FilterCriteria;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.repository.RoomRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class SearchViewModel extends BaseViewModel {

    private final RoomRepository roomRepository;
// đối tượng chứa đầy đủ tiêu chí lọc
    private final MutableLiveData<FilterCriteria> _criteria = new MutableLiveData<>(new FilterCriteria());
    public LiveData<FilterCriteria> criteria = _criteria;
// các phòng trọ thoả mãn điều kiện
    private final MutableLiveData<List<Room>> _searchResults = new MutableLiveData<>(new ArrayList<>());
    public LiveData<List<Room>> searchResults = _searchResults;
// so luong phong tro thoa man
    private final MutableLiveData<Integer> _matchingCount = new MutableLiveData<>(0);
    public LiveData<Integer> matchingCount = _matchingCount;
// danh sach lsu cac tu khoa tim kiem gan day
    private final MutableLiveData<List<String>> _recentSearches = new MutableLiveData<>();
    public LiveData<List<String>> recentSearches = _recentSearches;
// cow nhan biet ng dung co dang tim kiem hay khong
    private final MutableLiveData<Boolean> _hasActiveSearch = new MutableLiveData<>(false);
    public LiveData<Boolean> hasActiveSearch = _hasActiveSearch;

    @Inject
    public SearchViewModel(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
        loadInitialData();
    }

    private void loadInitialData() {
        _recentSearches.setValue(new ArrayList<>());

        // Nạp kết quả toàn bộ phòng đã duyệt từ Firestore
        executeSearch();
    }

    public void setKeyword(String keyword) {
        FilterCriteria current = _criteria.getValue();
        if (current == null) current = new FilterCriteria();
        current.setKeyword(keyword);
        _criteria.setValue(current);

        boolean active = current.isFiltered();
        _hasActiveSearch.setValue(active);

        executeSearch();
    }

    public void applyFilter(FilterCriteria newCriteria) {
        _criteria.setValue(newCriteria);
        _hasActiveSearch.setValue(true);
        executeSearch();
    }

    public void showAllRooms() {
        _hasActiveSearch.setValue(true);
        executeSearch();
    }

    public void toggleFavorite(Room room) {
        if (room == null || room.getId() == null) return;
        roomRepository.toggleFavorite(room.getId(), null);
    }

    public void resetFilter() {
        FilterCriteria current = _criteria.getValue();
        if (current == null) current = new FilterCriteria();
        String currentKeyword = current.getKeyword();
        current.reset();
        current.setKeyword(currentKeyword); // Giữ lại từ khóa đang gõ nếu có
        _criteria.setValue(current);
        _hasActiveSearch.setValue(current.isFiltered());
        executeSearch();
    }

    public void executeSearch() {
        setLoading(true);
        FilterCriteria current = _criteria.getValue();
        roomRepository.searchAndFilterRooms(current, new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                setLoading(false);
                _searchResults.setValue(result);
                _matchingCount.setValue(result.size());
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                setErrorMessage(errorMessage);
            }
        });
    }

    public void addRecentSearch(String query) {
        if (query == null || query.trim().isEmpty()) return;
        List<String> list = _recentSearches.getValue();
        if (list == null) list = new ArrayList<>();
        list.remove(query);
        list.add(0, query);
        if (list.size() > 8) {
            list = list.subList(0, 8);
        }
        _recentSearches.setValue(new ArrayList<>(list));
    }

    public void removeRecentSearch(String query) {
        List<String> list = _recentSearches.getValue();
        if (list != null) {
            list.remove(query);
            _recentSearches.setValue(new ArrayList<>(list));
        }
    }

    public void clearAllRecentSearches() {
        _recentSearches.setValue(new ArrayList<>());
    }
}
