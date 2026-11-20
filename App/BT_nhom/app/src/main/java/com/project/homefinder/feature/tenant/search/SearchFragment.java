package com.project.homefinder.feature.tenant.search;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseFragment;
import com.project.homefinder.core.data.model.FilterCriteria;
import com.project.homefinder.databinding.FragmentSearchBinding;
import com.project.homefinder.feature.tenant.home.adapter.RecommendedRoomAdapter;
import com.project.homefinder.feature.tenant.detail.RoomDetailFragment;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class SearchFragment extends BaseFragment<FragmentSearchBinding> {

    public static final String ARG_INITIAL_QUERY = "ARG_INITIAL_QUERY";
    public static final String ARG_SHOW_ALL = "ARG_SHOW_ALL";
    public static final String ARG_OPEN_FILTER = "ARG_OPEN_FILTER";

    private SearchViewModel viewModel;
    private RecommendedRoomAdapter resultAdapter;

    @Override
    protected FragmentSearchBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FragmentSearchBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        resultAdapter = new RecommendedRoomAdapter();
        binding.rvSearchResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSearchResults.setAdapter(resultAdapter);

        // Click xem chi tiết phòng
        resultAdapter.setOnItemClickListener((item, position) -> {
            Bundle bundle = new Bundle();
            bundle.putSerializable(RoomDetailFragment.ARG_ROOM, item);
            navigate(R.id.action_search_to_room_detail, bundle);
        });

        // Click thả tim yêu thích
        resultAdapter.setOnFavoriteClickListener((room, position) -> {
            viewModel.toggleFavorite(room);
            showToast(room.isFavorite()
                    ? "Đã lưu vào danh sách yêu thích!"
                    : "Đã xóa khỏi danh sách yêu thích");
        });

        // Nhận tham số điều hướng từ Trang chủ nếu có
        if (getArguments() != null) {
            if (getArguments().containsKey(ARG_INITIAL_QUERY)) {
                String initialQuery = getArguments().getString(ARG_INITIAL_QUERY, "");
                if (initialQuery != null && !initialQuery.trim().isEmpty()) {
                    binding.etSearchInput.setText(initialQuery.trim());
                    binding.etSearchInput.setSelection(initialQuery.trim().length());
                    viewModel.setKeyword(initialQuery.trim());
                }
            }
            if (getArguments().getBoolean(ARG_SHOW_ALL, false)) {
                viewModel.showAllRooms();
            }
            if (getArguments().getBoolean(ARG_OPEN_FILTER, false)) {
                binding.getRoot().post(this::openFilterBottomSheet);
            }
        }
    }

    @Override
    protected void initListener() {
        // 1. Nút Back
        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        // 2. Nút mở Filter Bottom Sheet
        binding.btnFilterTop.setOnClickListener(v -> openFilterBottomSheet());
        binding.tvActiveFilterIndicator.setOnClickListener(v -> viewModel.resetFilter());

        // 3. Xử lý ô gõ tìm kiếm
        binding.etSearchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s != null ? s.toString() : "";
                binding.btnClearInput.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                viewModel.setKeyword(query);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnClearInput.setOnClickListener(v -> {
            binding.etSearchInput.setText("");
            binding.etSearchInput.requestFocus();
        });

        // 4. Nút tìm kiếm giọng nói
        binding.btnVoiceSearch.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Tìm kiếm giọng nói đang được kích hoạt", Toast.LENGTH_SHORT).show();
        });

        // 5. Xóa tất cả lịch sử tìm kiếm gần đây
        binding.btnClearAllRecents.setOnClickListener(v -> viewModel.clearAllRecentSearches());

        // 6. Click thẻ các trường đại học
        binding.cardUniHubt.setOnClickListener(v -> {
            binding.etSearchInput.setText("HUBT");
            viewModel.addRecentSearch("HUBT");
        });

        binding.cardUniHust.setOnClickListener(v -> {
            binding.etSearchInput.setText("Bách Khoa");
            viewModel.addRecentSearch("Bách Khoa");
        });

        binding.cardUniNeu.setOnClickListener(v -> {
            binding.etSearchInput.setText("Kinh tế Quốc dân");
            viewModel.addRecentSearch("Kinh tế Quốc dân");
        });

        // 7. Click từ khóa phổ biến
        binding.tvTrend1.setOnClickListener(v -> binding.etSearchInput.setText("Chung cư mini full nội thất"));
        binding.tvTrend2.setOnClickListener(v -> binding.etSearchInput.setText("Phòng trọ dưới 3 triệu"));
        binding.tvTrend3.setOnClickListener(v -> binding.etSearchInput.setText("Không chung chủ"));
        binding.tvTrend4.setOnClickListener(v -> binding.etSearchInput.setText("Ở ghép"));
    }

    @Override
    protected void initData() {
        observeViewModel();
    }

    private void observeViewModel() {
        // 1. Chuyển đổi trạng thái (Gợi ý <-> Kết quả tìm kiếm)
        viewModel.hasActiveSearch.observe(getViewLifecycleOwner(), isActive -> {
            if (Boolean.TRUE.equals(isActive)) {
                binding.scrollSuggestions.setVisibility(View.GONE);
                binding.layoutSearchResults.setVisibility(View.VISIBLE);
            } else {
                binding.scrollSuggestions.setVisibility(View.VISIBLE);
                binding.layoutSearchResults.setVisibility(View.GONE);
            }
        });

        // 2. Danh sách phòng kết quả
        viewModel.searchResults.observe(getViewLifecycleOwner(), rooms -> {
            resultAdapter.setData(rooms);
            int count = rooms != null ? rooms.size() : 0;
            binding.tvResultHeader.setText(String.format("Kết quả tìm kiếm (%d phòng)", count));

            if (count == 0 && Boolean.TRUE.equals(viewModel.hasActiveSearch.getValue())) {
                binding.layoutEmptyState.setVisibility(View.VISIBLE);
                binding.rvSearchResults.setVisibility(View.GONE);
            } else {
                binding.layoutEmptyState.setVisibility(View.GONE);
                binding.rvSearchResults.setVisibility(View.VISIBLE);
            }
        });

        // 3. Tiêu chí lọc đang hoạt động
        viewModel.criteria.observe(getViewLifecycleOwner(), criteria -> {
            if (criteria != null && criteria.isFiltered()) {
                binding.tvActiveFilterIndicator.setVisibility(View.VISIBLE);
                binding.tvActiveFilterIndicator.setText("Đang lọc • Đặt lại");
            } else {
                binding.tvActiveFilterIndicator.setVisibility(View.GONE);
            }
        });

        // 4. Lịch sử tìm kiếm gần đây
        viewModel.recentSearches.observe(getViewLifecycleOwner(), recents -> {
            binding.chipGroupRecents.removeAllViews();
            if (recents == null || recents.isEmpty()) {
                binding.layoutRecentHeader.setVisibility(View.GONE);
                return;
            }

            binding.layoutRecentHeader.setVisibility(View.VISIBLE);
            for (String query : recents) {
                Chip chip = new Chip(requireContext());
                chip.setText(query);
                chip.setCloseIconVisible(true);
                chip.setClickable(true);
                chip.setOnClickListener(v -> binding.etSearchInput.setText(query));
                chip.setOnCloseIconClickListener(v -> viewModel.removeRecentSearch(query));
                binding.chipGroupRecents.addView(chip);
            }
        });

        // 5. Trạng thái Loading
        viewModel.isLoading.observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBarSearch.setVisibility(Boolean.TRUE.equals(isLoading) ? View.VISIBLE : View.GONE);
        });
    }

    private void openFilterBottomSheet() {
        FilterCriteria current = viewModel.criteria.getValue();
        FilterBottomSheetDialogFragment bottomSheet = FilterBottomSheetDialogFragment.newInstance(current);
        bottomSheet.setOnFilterAppliedListener(newCriteria -> {
            viewModel.applyFilter(newCriteria);
        });
        bottomSheet.show(getChildFragmentManager(), "FilterBottomSheet");
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.executeSearch();
        }
    }
}
