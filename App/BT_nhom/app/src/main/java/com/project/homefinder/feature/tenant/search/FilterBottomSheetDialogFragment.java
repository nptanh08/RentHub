package com.project.homefinder.feature.tenant.search;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.project.homefinder.core.data.model.FilterCriteria;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.databinding.BottomSheetFilterBinding;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FilterBottomSheetDialogFragment extends BottomSheetDialogFragment {

    public interface OnFilterAppliedListener {
        void onFilterApplied(FilterCriteria criteria);
    }

    private BottomSheetFilterBinding binding;
    private FilterCriteria criteria;
    private OnFilterAppliedListener listener;

    public static FilterBottomSheetDialogFragment newInstance(FilterCriteria currentCriteria) {
        FilterBottomSheetDialogFragment fragment = new FilterBottomSheetDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable("criteria", currentCriteria);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnFilterAppliedListener(OnFilterAppliedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        dialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog d = (BottomSheetDialog) dialogInterface;
            FrameLayout bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                BottomSheetBehavior<FrameLayout> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
                // Đảm bảo mở cao tối ưu 85% màn hình để khách thuê xem rõ toàn bộ bộ lọc
                int displayHeight = getResources().getDisplayMetrics().heightPixels;
                bottomSheet.getLayoutParams().height = (int) (displayHeight * 0.85);
                bottomSheet.requestLayout();
            }
        });
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetFilterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            criteria = (FilterCriteria) getArguments().getSerializable("criteria");
        }
        if (criteria == null) {
            criteria = new FilterCriteria();
        }

        setupViewsWithInitialData();
        setupListeners();
    }

    private void setupViewsWithInitialData() {
        // 1. Khoảng giá
        float min = (float) criteria.getMinPrice();
        float max = (float) criteria.getMaxPrice();
        if (min < 500_000f) min = 500_000f;
        if (max > 15_000_000f) max = 15_000_000f;
        if (min > max) min = 500_000f;

        binding.sliderPriceRange.setValues(min, max);
        updatePriceBadge(min, max);

        // 2. Khu vực
        String district = criteria.getDistrict();
        if (district == null || district.isEmpty() || "all".equalsIgnoreCase(district)) {
            binding.chipDistrictAll.setChecked(true);
        } else if (district.contains("Hai Bà Trưng")) {
            binding.chipDistrictHaiBaTrung.setChecked(true);
        } else if (district.contains("Hoàng Mai")) {
            binding.chipDistrictHoangMai.setChecked(true);
        } else if (district.contains("Đống Đa")) {
            binding.chipDistrictDongDa.setChecked(true);
        } else if (district.contains("Thanh Xuân")) {
            binding.chipDistrictThanhXuan.setChecked(true);
        } else if (district.contains("Cầu Giấy")) {
            binding.chipDistrictCauGiay.setChecked(true);
        }

        // 3. Loại phòng
        String category = criteria.getCategory();
        if (category == null || category.isEmpty() || Room.CAT_ALL.equalsIgnoreCase(category)) {
            binding.chipCatAll.setChecked(true);
        } else if (Room.CAT_PHONG_TRO.equalsIgnoreCase(category)) {
            binding.chipCatPhongTro.setChecked(true);
        } else if (Room.CAT_CHUNG_CU_MINI.equalsIgnoreCase(category)) {
            binding.chipCatCCMN.setChecked(true);
        } else if (Room.CAT_CAN_HO.equalsIgnoreCase(category)) {
            binding.chipCatCanHo.setChecked(true);
        } else if (Room.CAT_O_GHEP.equalsIgnoreCase(category)) {
            binding.chipCatOGhep.setChecked(true);
        }

        // 4. Tiện ích
        List<String> amenities = criteria.getSelectedAmenities();
        if (amenities != null) {
            binding.chipAmenityAc.setChecked(amenities.contains("Điều hòa"));
            binding.chipAmenityHeater.setChecked(amenities.contains("Nóng lạnh") || amenities.contains("Bình nóng lạnh"));
            binding.chipAmenityMezzanine.setChecked(amenities.contains("Gác lửng"));
            binding.chipAmenityFreeTime.setChecked(amenities.contains("Giờ giấc tự do") || amenities.contains("Tự do giờ giấc"));
            binding.chipAmenityParking.setChecked(amenities.contains("Chỗ để xe"));
            binding.chipAmenityBalcony.setChecked(amenities.contains("Ban công"));
            binding.chipAmenityWasher.setChecked(amenities.contains("Máy giặt"));
            binding.chipAmenityElevator.setChecked(amenities.contains("Thang máy"));
        }
    }

    private void setupListeners() {
        // Slider Price Listener
        binding.sliderPriceRange.addOnChangeListener((slider, value, fromUser) -> {
            List<Float> values = slider.getValues();
            if (values.size() >= 2) {
                updatePriceBadge(values.get(0), values.get(1));
            }
        });

        // Preset Price Buttons
        binding.btnPresetUnder2m.setOnClickListener(v -> {
            binding.sliderPriceRange.setValues(500_000f, 2_000_000f);
            updatePriceBadge(500_000f, 2_000_000f);
        });
        binding.btnPreset2To45m.setOnClickListener(v -> {
            binding.sliderPriceRange.setValues(2_000_000f, 4_500_000f);
            updatePriceBadge(2_000_000f, 4_500_000f);
        });
        binding.btnPreset45To7m.setOnClickListener(v -> {
            binding.sliderPriceRange.setValues(4_500_000f, 7_000_000f);
            updatePriceBadge(4_500_000f, 7_000_000f);
        });
        binding.btnPresetAbove7m.setOnClickListener(v -> {
            binding.sliderPriceRange.setValues(7_000_000f, 15_000_000f);
            updatePriceBadge(7_000_000f, 15_000_000f);
        });

        // Reset All Button
        binding.btnResetFilter.setOnClickListener(v -> resetAllViews());

        // Apply Button
        binding.btnApplyFilter.setOnClickListener(v -> {
            gatherCriteriaFromViews();
            if (listener != null) {
                listener.onFilterApplied(criteria);
            }
            dismiss();
        });
    }

    private void updatePriceBadge(float min, float max) {
        DecimalFormat df = new DecimalFormat("#.#");
        String minStr = df.format(min / 1_000_000.0) + " tr";
        String maxStr = max >= 15_000_000f ? "15 tr+" : df.format(max / 1_000_000.0) + " tr";
        binding.tvPriceRangeBadge.setText(minStr + " - " + maxStr);
    }

    private void resetAllViews() {
        binding.sliderPriceRange.setValues(500_000f, 15_000_000f);
        updatePriceBadge(500_000f, 15_000_000f);
        binding.chipDistrictAll.setChecked(true);
        binding.chipCatAll.setChecked(true);
        binding.chipGroupAmenities.clearCheck();
    }

    private void gatherCriteriaFromViews() {
        List<Float> prices = binding.sliderPriceRange.getValues();
        criteria.setMinPrice(prices.get(0));
        criteria.setMaxPrice(prices.get(1));

        // District
        int checkedDistrictId = binding.chipGroupDistrict.getCheckedChipId();
        if (checkedDistrictId == binding.chipDistrictHaiBaTrung.getId()) {
            criteria.setDistrict("Hai Bà Trưng");
        } else if (checkedDistrictId == binding.chipDistrictHoangMai.getId()) {
            criteria.setDistrict("Hoàng Mai");
        } else if (checkedDistrictId == binding.chipDistrictDongDa.getId()) {
            criteria.setDistrict("Đống Đa");
        } else if (checkedDistrictId == binding.chipDistrictThanhXuan.getId()) {
            criteria.setDistrict("Thanh Xuân");
        } else if (checkedDistrictId == binding.chipDistrictCauGiay.getId()) {
            criteria.setDistrict("Cầu Giấy");
        } else {
            criteria.setDistrict("");
        }

        // Category
        int checkedCatId = binding.chipGroupCategory.getCheckedChipId();
        if (checkedCatId == binding.chipCatPhongTro.getId()) {
            criteria.setCategory(Room.CAT_PHONG_TRO);
        } else if (checkedCatId == binding.chipCatCCMN.getId()) {
            criteria.setCategory(Room.CAT_CHUNG_CU_MINI);
        } else if (checkedCatId == binding.chipCatCanHo.getId()) {
            criteria.setCategory(Room.CAT_CAN_HO);
        } else if (checkedCatId == binding.chipCatOGhep.getId()) {
            criteria.setCategory(Room.CAT_O_GHEP);
        } else {
            criteria.setCategory(Room.CAT_ALL);
        }

        // Amenities
        List<String> amenities = new ArrayList<>();
        if (binding.chipAmenityAc.isChecked()) amenities.add("Điều hòa");
        if (binding.chipAmenityHeater.isChecked()) amenities.add("Nóng lạnh");
        if (binding.chipAmenityMezzanine.isChecked()) amenities.add("Gác lửng");
        if (binding.chipAmenityFreeTime.isChecked()) amenities.add("Tự do giờ giấc");
        if (binding.chipAmenityParking.isChecked()) amenities.add("Chỗ để xe");
        if (binding.chipAmenityBalcony.isChecked()) amenities.add("Ban công");
        if (binding.chipAmenityWasher.isChecked()) amenities.add("Máy giặt");
        if (binding.chipAmenityElevator.isChecked()) amenities.add("Thang máy");
        criteria.setSelectedAmenities(amenities);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
