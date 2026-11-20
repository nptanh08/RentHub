package com.project.homefinder.feature.landlord.dashboard;

import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.project.homefinder.core.data.model.RentalRecord;
import com.project.homefinder.core.data.repository.RentalRecordRepository;
import com.project.homefinder.databinding.BottomSheetTenantsListBinding;
import com.project.homefinder.databinding.ItemTenantRowBinding;

import java.util.List;

public class LandlordTenantsBottomSheet extends BottomSheetDialogFragment {

    private BottomSheetTenantsListBinding binding;

    public static LandlordTenantsBottomSheet newInstance() {
        return new LandlordTenantsBottomSheet();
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
        binding = BottomSheetTenantsListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnCloseTenantsList.setOnClickListener(v -> dismiss());
        loadTenantsList();
    }

    private void loadTenantsList() {
        binding.layoutTenantsContainer.removeAllViews();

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

        List<RentalRecord> activeList = RentalRecordRepository.getInstance().getActiveRentalsForLandlord(landlordId);

        if (activeList == null || activeList.isEmpty()) {
            binding.layoutTenantsEmpty.setVisibility(View.VISIBLE);
            binding.tvTenantsListSubtitle.setText("Hiện chưa có khách thuê lưu trú");
            return;
        }

        binding.layoutTenantsEmpty.setVisibility(View.GONE);
        binding.tvTenantsListSubtitle.setText("Đang quản lý " + activeList.size() + " khách thuê đang lưu trú");

        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (RentalRecord record : activeList) {
            ItemTenantRowBinding itemBinding = ItemTenantRowBinding.inflate(
                    inflater, binding.layoutTenantsContainer, false);

            itemBinding.tvTenantRowName.setText(record.getTenantName());
            itemBinding.tvTenantRowRoom.setText(record.getRoomCode() + " • " + (record.getBuildingName() != null ? record.getBuildingName() : "Nhà trọ"));
            itemBinding.tvTenantRowLease.setText("Hết hạn: " + (record.getLeaseEndDate() != null ? record.getLeaseEndDate() : "--"));

            itemBinding.btnCallTenant.setOnClickListener(v -> {
                String phone = record.getTenantPhone() != null ? record.getTenantPhone().trim() : "";
                if (phone.isEmpty()) {
                    Toast.makeText(requireContext(), "Khách thuê chưa cập nhật số điện thoại", Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
                    startActivity(dialIntent);
                } catch (Exception e) {
                    Toast.makeText(requireContext(), "SĐT khách thuê: " + phone, Toast.LENGTH_SHORT).show();
                }
            });

            binding.layoutTenantsContainer.addView(itemBinding.getRoot());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
