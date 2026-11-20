package com.project.homefinder.feature.landlord.dashboard;

import android.app.Dialog;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.RentalRecord;
import com.project.homefinder.core.data.repository.RentalRecordRepository;
import com.project.homefinder.databinding.BottomSheetContractsListBinding;
import com.project.homefinder.databinding.ItemContractRowBinding;

import java.text.DecimalFormat;
import java.util.List;

public class LandlordContractsBottomSheet extends BottomSheetDialogFragment {

    private BottomSheetContractsListBinding binding;

    public static LandlordContractsBottomSheet newInstance() {
        return new LandlordContractsBottomSheet();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        dialog.setOnShowListener(d -> {
            View sheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (sheet != null) {
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(sheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
        });
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetContractsListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnCloseContracts.setOnClickListener(v -> dismiss());
        loadContractsList();
    }

    private void loadContractsList() {
        binding.layoutContractsContainer.removeAllViews();

        String landlordId = null;
        try {
            if (com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser() != null) {
                landlordId = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();
            }
            if (landlordId == null || landlordId.isEmpty()) {
                android.content.SharedPreferences prefs = requireContext().getSharedPreferences("renthub_prefs", android.content.Context.MODE_PRIVATE);
                landlordId = prefs.getString("user_id", "");
            }
        } catch (Exception ignored) {}

        List<RentalRecord> allContracts = RentalRecordRepository.getInstance().getRecordsForLandlord(landlordId);
        if (allContracts == null || allContracts.isEmpty()) {
            if (binding.layoutContractsEmpty != null) {
                binding.layoutContractsEmpty.setVisibility(View.VISIBLE);
            }
            binding.tvContractsSubtitle.setText("0 hợp đồng đang hiệu lực • 0 đã thanh lý");
            return;
        }

        if (binding.layoutContractsEmpty != null) {
            binding.layoutContractsEmpty.setVisibility(View.GONE);
        }

        int activeCount = 0;
        for (RentalRecord r : allContracts) {
            if (RentalRecord.STATUS_ACTIVE.equalsIgnoreCase(r.getStatus())) {
                activeCount++;
            }
        }

        binding.tvContractsSubtitle.setText(activeCount + " hợp đồng đang hiệu lực • " + (allContracts.size() - activeCount) + " đã thanh lý");

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        DecimalFormat df = new DecimalFormat("#,###");

        for (RentalRecord record : allContracts) {
            ItemContractRowBinding itemBinding = ItemContractRowBinding.inflate(
                    inflater, binding.layoutContractsContainer, false);

            String code = record.getId() != null ? record.getId() : "HD_DEFAULT";
            if (!code.startsWith("#")) code = "#" + code;
            itemBinding.tvContractCode.setText(code);

            itemBinding.tvContractRoomTitle.setText(record.getRoomCode() + " • " + (record.getBuildingName() != null ? record.getBuildingName() : "Nhà trọ"));

            boolean isActive = RentalRecord.STATUS_ACTIVE.equalsIgnoreCase(record.getStatus());
            if (isActive) {
                itemBinding.tvContractStatusBadge.setText("Đang hiệu lực");
                itemBinding.tvContractStatusBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_available));
                itemBinding.tvContractStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(requireContext(), R.color.status_available_bg)));
            } else {
                itemBinding.tvContractStatusBadge.setText("Đã thanh lý");
                itemBinding.tvContractStatusBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
                itemBinding.tvContractStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(requireContext(), R.color.surface_container)));
            }

            itemBinding.tvContractTenantInfo.setText("Khách thuê: " + record.getTenantName() + " (" + record.getTenantPhone() + ")");

            String start = record.getStartDate() != null ? record.getStartDate() : "--";
            String end = record.getLeaseEndDate() != null ? record.getLeaseEndDate() : "--";
            itemBinding.tvContractDates.setText("Thời hạn: " + start + " → " + end);

            String priceStr = record.getMonthlyPrice() > 0 ? (df.format(record.getMonthlyPrice()) + " đ/tháng") : "--";
            String depositStr = record.getDepositAmount() > 0 ? (df.format(record.getDepositAmount()) + " đ") : "--";
            itemBinding.tvContractFinancials.setText("Giá thuê: " + priceStr + " • Tiền cọc: " + depositStr);

            binding.layoutContractsContainer.addView(itemBinding.getRoot());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
