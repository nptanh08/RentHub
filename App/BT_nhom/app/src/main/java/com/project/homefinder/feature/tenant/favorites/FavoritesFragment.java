package com.project.homefinder.feature.tenant.favorites;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseFragment;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.databinding.FragmentFavoritesBinding;
import com.project.homefinder.feature.tenant.detail.RoomDetailFragment;
import com.project.homefinder.feature.tenant.search.FilterBottomSheetDialogFragment;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class FavoritesFragment extends BaseFragment<FragmentFavoritesBinding> {

    private FavoritesViewModel viewModel;
    private FavoritesAdapter adapter;

    @Override
    protected FragmentFavoritesBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FragmentFavoritesBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        viewModel = new ViewModelProvider(this).get(FavoritesViewModel.class);
        setupRecyclerView();
        setupBottomNav();
    }

    @Override
    protected void initListener() {
        setupFilterChips();
        setupHeaderActions();
    }

    @Override
    protected void initData() {
        observeViewModel();
    }

    private void setupRecyclerView() {
        adapter = new FavoritesAdapter();
        adapter.setOnFavoriteActionListener(new FavoritesAdapter.OnFavoriteActionListener() {
            @Override
            public void onRoomClick(Room room) {
                openRoomDetail(room);
            }

            @Override
            public void onCallClick(Room room) {
                if ("RENTED".equalsIgnoreCase(room.getStatus())) {
                    Toast.makeText(requireContext(), "Đang tìm các phòng trọ tương tự trong khu vực...", Toast.LENGTH_SHORT).show();
                    viewModel.setFilter(FavoritesViewModel.FILTER_ALL);
                } else {
                    makePhoneCall(room.getLandlordPhone());
                }
            }

            @Override
            public void onFavoriteToggle(Room room, int position) {
                confirmRemoveFavorite(room);
            }
        });

        binding.rvFavorites.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvFavorites.setAdapter(adapter);

        binding.llBottomFooter.setOnClickListener(v -> {
            binding.ivFooterRefresh.animate().rotationBy(360).setDuration(500).start();
            viewModel.loadFavoriteRooms();
        });

        binding.btnExploreRooms.setOnClickListener(v -> {
            navigate(R.id.action_favorites_to_home);
        });
    }

    private void setupFilterChips() {
        binding.chipAll.setOnClickListener(v -> viewModel.setFilter(FavoritesViewModel.FILTER_ALL));
        binding.chipAvailable.setOnClickListener(v -> viewModel.setFilter(FavoritesViewModel.FILTER_AVAILABLE));
        binding.chipNearHubt.setOnClickListener(v -> viewModel.setFilter(FavoritesViewModel.FILTER_NEAR_HUBT));
        binding.chipUnder35.setOnClickListener(v -> viewModel.setFilter(FavoritesViewModel.FILTER_UNDER_35));
    }

    private void setupHeaderActions() {
        binding.btnSort.setOnClickListener(v -> viewModel.cycleSort());

        binding.btnFilter.setOnClickListener(v -> {
            FilterBottomSheetDialogFragment filterDialog = FilterBottomSheetDialogFragment.newInstance(viewModel.getCustomCriteria());
            filterDialog.setOnFilterAppliedListener(criteria -> {
                viewModel.applyCustomCriteria(criteria);
                Toast.makeText(requireContext(), "Đã áp dụng bộ lọc tùy chỉnh", Toast.LENGTH_SHORT).show();
            });
            filterDialog.show(getChildFragmentManager(), "FilterBottomSheet");
        });

        binding.btnHeaderNotification.setOnClickListener(v -> {
            navigate(R.id.action_favorites_to_notifications);
        });

        binding.btnProfile.setOnClickListener(v -> {
            navigate(R.id.action_favorites_to_profile);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isAdded() && getContext() != null && binding != null) {
            com.project.homefinder.core.util.NotificationHelper.updateBadgeDot(requireContext(), binding.viewNotificationDot);
            if (viewModel != null) {
                viewModel.loadFavoriteRooms();
            }
        }
    }

    private void setupBottomNav() {
        binding.navTabHome.setOnClickListener(v -> {
            navigate(R.id.action_favorites_to_home);
        });

        binding.navTabFavorite.setOnClickListener(v -> {
            binding.rvFavorites.smoothScrollToPosition(0);
        });

        binding.navTabMap.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putBoolean(com.project.homefinder.feature.tenant.map.MapSearchFragment.ARG_NEARBY_ROOMS_MODE, true);
            navigate(R.id.action_favorites_to_map, bundle);
        });

        binding.navTabCalendar.setOnClickListener(v -> {
            navigate(R.id.action_favorites_to_appointments);
        });

        binding.navTabProfile.setOnClickListener(v -> {
            navigate(R.id.action_favorites_to_profile);
        });
    }

    private void observeViewModel() {
        viewModel.favoriteRooms.observe(getViewLifecycleOwner(), rooms -> {
            adapter.updateData(rooms);
            int size = rooms != null ? rooms.size() : 0;
            boolean isEmpty = size == 0;
            binding.scrollViewFavorites.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            binding.layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.tvFooterText.setText("Đã hiển thị tất cả " + size + " phòng đã lưu.");
        });

        viewModel.totalCount.observe(getViewLifecycleOwner(), count -> {
            binding.tvFavoriteCount.setText(getString(R.string.fav_count_format, count != null ? count : 0));
            binding.chipAll.setText(getString(R.string.fav_chip_all_format, count != null ? count : 0));
        });

        viewModel.availableCount.observe(getViewLifecycleOwner(), count -> {
            binding.chipAvailable.setText(getString(R.string.fav_chip_available_format, count != null ? count : 0));
        });

        viewModel.nearHubtCount.observe(getViewLifecycleOwner(), count -> {
            binding.chipNearHubt.setText(getString(R.string.fav_chip_verified_format, count != null ? count : 0));
        });

        viewModel.under35Count.observe(getViewLifecycleOwner(), count -> {
            binding.chipUnder35.setText(getString(R.string.fav_chip_top_rated_format, count != null ? count : 0));
        });

        viewModel.currentSort.observe(getViewLifecycleOwner(), sort -> {
            if (FavoritesViewModel.SORT_PRICE_ASC.equals(sort)) {
                binding.tvSortLabel.setText(R.string.fav_sort_price_asc);
            } else if (FavoritesViewModel.SORT_PRICE_DESC.equals(sort)) {
                binding.tvSortLabel.setText(R.string.fav_sort_price_desc);
            } else {
                binding.tvSortLabel.setText(R.string.fav_sort_newest);
            }
        });

        viewModel.currentFilter.observe(getViewLifecycleOwner(), this::updateFilterChipsUI);

        viewModel.isCustomFiltered.observe(getViewLifecycleOwner(), isFiltered -> {
            binding.viewFilterBadgeDot.setVisibility(isFiltered ? View.VISIBLE : View.GONE);
            int iconColor = ContextCompat.getColor(requireContext(), 
                    isFiltered ? R.color.primary : R.color.on_surface_variant);
            binding.ivFilterIcon.setColorFilter(iconColor);

            if (isFiltered) {
                binding.btnExploreRooms.setText(R.string.fav_btn_reset_filter);
                binding.btnExploreRooms.setOnClickListener(v -> viewModel.resetCustomFilter());
            } else {
                binding.btnExploreRooms.setText(R.string.fav_btn_explore);
                binding.btnExploreRooms.setOnClickListener(v -> navigate(R.id.action_favorites_to_home));
            }
        });
    }

    private void updateFilterChipsUI(String selectedFilter) {
        int activeBg = ContextCompat.getColor(requireContext(), R.color.primary);
        int activeText = ContextCompat.getColor(requireContext(), R.color.white);
        int inactiveBg = ContextCompat.getColor(requireContext(), R.color.surface_container);
        int inactiveText = ContextCompat.getColor(requireContext(), R.color.on_surface);

        updateChip(binding.chipAll, FavoritesViewModel.FILTER_ALL.equals(selectedFilter), activeBg, activeText, inactiveBg, inactiveText);
        updateChip(binding.chipAvailable, FavoritesViewModel.FILTER_AVAILABLE.equals(selectedFilter), activeBg, activeText, inactiveBg, inactiveText);
        updateChip(binding.chipNearHubt, FavoritesViewModel.FILTER_NEAR_HUBT.equals(selectedFilter), activeBg, activeText, inactiveBg, inactiveText);
        updateChip(binding.chipUnder35, FavoritesViewModel.FILTER_UNDER_35.equals(selectedFilter), activeBg, activeText, inactiveBg, inactiveText);
    }

    private void updateChip(TextView chip, boolean isActive, int activeBg, int activeText, int inactiveBg, int inactiveText) {
        chip.setBackgroundTintList(ColorStateList.valueOf(isActive ? activeBg : inactiveBg));
        chip.setTextColor(isActive ? activeText : inactiveText);
        chip.setTypeface(null, isActive ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
    }

    private void openRoomDetail(Room room) {
        Bundle bundle = new Bundle();
        bundle.putSerializable(RoomDetailFragment.ARG_ROOM, room);
        navigate(R.id.action_favorites_to_room_detail, bundle);
    }

    private void makePhoneCall(String phone) {
        if (phone == null || phone.isEmpty()) {
            Toast.makeText(requireContext(), "Số điện thoại chủ nhà đang cập nhật", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + phone));
        startActivity(intent);
    }

    private void confirmRemoveFavorite(Room room) {
        if (!isAdded() || getContext() == null) return;
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_DANGER)
                .setIcon("💔")
                .setTitle("Bỏ lưu phòng trọ?")
                .setSubtitle("Bạn có chắc chắn muốn xóa phòng này khỏi danh sách Yêu thích của bạn không?")
                .addInfoRow("Phòng trọ", room.getTitle())
                .addInfoRow("Giá thuê", room.getFormattedPrice(), true)
                .setSecondaryButton("Giữ lại", null)
                .setPrimaryButton("Bỏ lưu", dialog -> {
                    viewModel.removeFavorite(room, new com.project.homefinder.core.data.repository.RoomRepository.Callback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            if (binding != null) {
                                Snackbar.make(binding.getRoot(), "Đã xóa phòng khỏi danh sách yêu thích", Snackbar.LENGTH_LONG)
                                        .setAction("Hoàn tác", v -> viewModel.loadFavoriteRooms())
                                        .show();
                            }
                        }

                        @Override
                        public void onError(String errorMessage) {
                            if (getContext() != null) {
                                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                })
                .show();
    }
}
