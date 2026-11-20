package com.project.homefinder.feature.tenant.home;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.project.homefinder.R;
import com.project.homefinder.databinding.BottomSheetLocationSelectBinding;

public class LocationSelectBottomSheetFragment extends BottomSheetDialogFragment {

    public interface OnLocationSelectedListener {
        void onLocationSelected(String locationTitle, String locationSubtitle, String searchKeyword, double lat, double lng, boolean openMap);
        void onRequestGpsPermission();
    }

    private BottomSheetLocationSelectBinding binding;
    private OnLocationSelectedListener listener;

    private String selectedTitle = "Gần ĐH HUBT";
    private String selectedSubtitle = "• Khu vực Vĩnh Tuy, Hai Bà Trưng";
    private String selectedKeyword = "vĩnh tuy";
    private double selectedLat = 20.9984;
    private double selectedLng = 105.8698;

    public static LocationSelectBottomSheetFragment newInstance() {
        return new LocationSelectBottomSheetFragment();
    }

    public void setOnLocationSelectedListener(OnLocationSelectedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        dialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog d = (BottomSheetDialog) dialogInterface;
            View bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
        });
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetLocationSelectBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews();
        setupListeners();
    }

    private void initViews() {
        highlightSelection("hubt");
    }

    private void setupListeners() {
        // Nút Đóng
        binding.btnCloseLocationSheet.setOnClickListener(v -> dismiss());

        // Xóa từ khóa tìm kiếm
        binding.btnClearLocationQuery.setOnClickListener(v -> {
            binding.etLocationQuery.setText("");
            binding.btnClearLocationQuery.setVisibility(View.GONE);
        });

        // Theo dõi nhập từ khóa
        binding.etLocationQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String q = s != null ? s.toString().trim() : "";
                binding.btnClearLocationQuery.setVisibility(q.isEmpty() ? View.GONE : View.VISIBLE);
                if (!q.isEmpty()) {
                    selectedTitle = q;
                    selectedSubtitle = "• Vị trí tự nhập";
                    selectedKeyword = q;
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.etLocationQuery.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                confirmSelection(false);
                return true;
            }
            return false;
        });

        // Nút Cấp quyền / Định vị GPS
        binding.btnEnableGps.setOnClickListener(v -> {
            dismiss();
            if (listener != null) {
                listener.onRequestGpsPermission();
            }
        });

        binding.cardGpsCurrentLocation.setOnClickListener(v -> {
            dismiss();
            if (listener != null) {
                listener.onRequestGpsPermission();
            }
        });

        // Chọn Trường ĐH HUBT (Hot)
        binding.cardUniHubt.setOnClickListener(v -> {
            selectedTitle = "Gần ĐH HUBT (Vĩnh Tuy)";
            selectedSubtitle = "• 29A Ngõ 124 Vĩnh Tuy • Hai Bà Trưng";
            selectedKeyword = "vĩnh tuy";
            selectedLat = 20.9984;
            selectedLng = 105.8698;
            highlightSelection("hubt");
        });

        // Chọn Trường ĐH Bách Khoa (HUST)
        binding.cardUniHust.setOnClickListener(v -> {
            selectedTitle = "Gần ĐH Bách Khoa (HUST)";
            selectedSubtitle = "• Đại Cồ Việt • Hai Bà Trưng";
            selectedKeyword = "bách khoa";
            selectedLat = 21.0050;
            selectedLng = 105.8430;
            highlightSelection("hust");
        });

        // Chọn Trường ĐH Kinh tế Quốc dân (NEU)
        binding.cardUniNeu.setOnClickListener(v -> {
            selectedTitle = "Gần ĐH Kinh Tế Quốc Dân (NEU)";
            selectedSubtitle = "• 207 Giải Phóng • Hai Bà Trưng";
            selectedKeyword = "giải phóng";
            selectedLat = 20.9970;
            selectedLng = 105.8420;
            highlightSelection("neu");
        });

        // Các Chip Quận huyện
        binding.chipDistrictHbt.setOnClickListener(v -> selectDistrict("Hai Bà Trưng", "hai bà trưng", 21.0060, 105.8550, binding.chipDistrictHbt));
        binding.chipDistrictHoangMai.setOnClickListener(v -> selectDistrict("Hoàng Mai", "hoàng mai", 20.9750, 105.8450, binding.chipDistrictHoangMai));
        binding.chipDistrictDongDa.setOnClickListener(v -> selectDistrict("Đống Đa", "đống đa", 21.0180, 105.8280, binding.chipDistrictDongDa));
        binding.chipDistrictCauGiay.setOnClickListener(v -> selectDistrict("Cầu Giấy", "cầu giấy", 21.0333, 105.7940, binding.chipDistrictCauGiay));
        binding.chipDistrictThanhXuan.setOnClickListener(v -> selectDistrict("Thanh Xuân", "thanh xuân", 20.9930, 105.8080, binding.chipDistrictThanhXuan));
        binding.chipDistrictAll.setOnClickListener(v -> selectDistrict("Toàn Hà Nội", "", 21.0000, 105.8400, binding.chipDistrictAll));

        // Nút Quét trên Map
        binding.btnScanOnMap.setOnClickListener(v -> confirmSelection(true));

        // Nút Áp dụng cho Trang chủ
        binding.btnApplyToHome.setOnClickListener(v -> confirmSelection(false));
    }

    private void selectDistrict(String districtName, String keyword, double lat, double lng, TextView clickedChip) {
        selectedTitle = "Quận " + districtName;
        selectedSubtitle = "• Khu vực Hà Nội";
        selectedKeyword = keyword;
        selectedLat = lat;
        selectedLng = lng;
        resetDistrictChips();
        highlightSelection("none");
        clickedChip.setBackgroundResource(R.drawable.bg_chip_selected);
        clickedChip.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
    }

    private void resetDistrictChips() {
        int defaultBg = R.drawable.bg_pill_search_tag;
        int defaultColor = ContextCompat.getColor(requireContext(), R.color.on_surface);

        binding.chipDistrictHbt.setBackgroundResource(defaultBg);
        binding.chipDistrictHbt.setTextColor(defaultColor);

        binding.chipDistrictHoangMai.setBackgroundResource(defaultBg);
        binding.chipDistrictHoangMai.setTextColor(defaultColor);

        binding.chipDistrictDongDa.setBackgroundResource(defaultBg);
        binding.chipDistrictDongDa.setTextColor(defaultColor);

        binding.chipDistrictCauGiay.setBackgroundResource(defaultBg);
        binding.chipDistrictCauGiay.setTextColor(defaultColor);

        binding.chipDistrictThanhXuan.setBackgroundResource(defaultBg);
        binding.chipDistrictThanhXuan.setTextColor(defaultColor);

        binding.chipDistrictAll.setBackgroundResource(defaultBg);
        binding.chipDistrictAll.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
    }

    private void highlightSelection(String uniId) {
        resetDistrictChips();
        // Cập nhật viền thẻ trường
        binding.cardUniHubt.setStrokeColor("hubt".equals(uniId) ? 0xFFFF6F00 : 0xFFE0E0E0);
        binding.cardUniHubt.setStrokeWidth("hubt".equals(uniId) ? 4 : 2);

        binding.cardUniHust.setStrokeColor("hust".equals(uniId) ? 0xFF005EA4 : 0xFFE0E0E0);
        binding.cardUniHust.setStrokeWidth("hust".equals(uniId) ? 4 : 2);

        binding.cardUniNeu.setStrokeColor("neu".equals(uniId) ? 0xFF005EA4 : 0xFFE0E0E0);
        binding.cardUniNeu.setStrokeWidth("neu".equals(uniId) ? 4 : 2);
    }

    private void confirmSelection(boolean openMap) {
        dismiss();
        if (listener != null) {
            listener.onLocationSelected(selectedTitle, selectedSubtitle, selectedKeyword, selectedLat, selectedLng, openMap);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
