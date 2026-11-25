package com.project.homefinder.feature.landlord.rooms;

import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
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
import com.google.firebase.firestore.ListenerRegistration;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.RentalRecord;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.repository.RentalRecordRepository;
import com.project.homefinder.databinding.BottomSheetRentalHistoryBinding;
import com.project.homefinder.databinding.ItemRentalHistoryRecordBinding;

import java.text.DecimalFormat;
import java.util.List;

public class LandlordRentalHistoryBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_ROOM = "arg_room";
    private BottomSheetRentalHistoryBinding binding;
    private Room room;
    private ListenerRegistration historyListener;

    public static LandlordRentalHistoryBottomSheet newInstance(Room room) {
        LandlordRentalHistoryBottomSheet sheet = new LandlordRentalHistoryBottomSheet();
        Bundle args = new Bundle();
        args.putSerializable(ARG_ROOM, room);
        sheet.setArguments(args);
        return sheet;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            room = (Room) getArguments().getSerializable(ARG_ROOM);
        }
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
        binding = BottomSheetRentalHistoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnCloseHistory.setOnClickListener(v -> dismiss());

        if (room == null) {
            binding.layoutHistoryEmpty.setVisibility(View.VISIBLE);
            return;
        }

        String roomCode = room.getRoomCode() != null ? room.getRoomCode() : "P.---";
        String addr = room.getAddress() != null ? room.getAddress() : "Nhà trọ";
        binding.tvHistoryRoomTitle.setText(roomCode + " • " + addr);

        String roomId = room.getId() != null ? room.getId().trim() : "";
        renderHistoryRecords(RentalRecordRepository.getInstance().getHistoryByRoomId(roomId));
        if (!roomId.isEmpty()) {
            historyListener = RentalRecordRepository.getInstance().observeRecordsByRoomId(roomId,
                    new RentalRecordRepository.Callback<List<RentalRecord>>() {
                        @Override
                        public void onSuccess(List<RentalRecord> result) {
                            if (!isAdded() || binding == null) return;
                            renderHistoryRecords(result);
                        }

                        @Override
                        public void onError(String errorMessage) {}
                    });
        }
    }

    private void renderHistoryRecords(List<RentalRecord> historyList) {
        if (!isAdded() || binding == null || getContext() == null) return;
        binding.layoutHistoryRecordsContainer.removeAllViews();

        if (historyList == null || historyList.isEmpty()) {
            binding.layoutHistoryEmpty.setVisibility(View.VISIBLE);
            return;
        }

        binding.layoutHistoryEmpty.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        DecimalFormat df = new DecimalFormat("#,###");

        for (RentalRecord record : historyList) {
            if (record == null) continue;
            ItemRentalHistoryRecordBinding itemBinding = ItemRentalHistoryRecordBinding.inflate(
                    inflater, binding.layoutHistoryRecordsContainer, false);

            itemBinding.tvHistoryTenantName.setText(record.getTenantName());
            itemBinding.tvHistoryTenantPhone.setText(record.getTenantPhone());

            if (record.isPendingConfirm()) {
                itemBinding.tvHistoryStatusBadge.setText("⏳ Chờ khách ký");
                itemBinding.tvHistoryStatusBadge.setTextColor(Color.parseColor("#E65100"));
                itemBinding.tvHistoryStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        Color.parseColor("#FFF3E0")));
            } else if (record.isOngoingLease()) {
                itemBinding.tvHistoryStatusBadge.setText(record.isRenewalRequested()
                        ? "🔄 Xin gia hạn"
                        : (record.isCheckoutRequested() ? "🚪 Xin trả phòng" : "● Đang lưu trú"));
                itemBinding.tvHistoryStatusBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_available));
                itemBinding.tvHistoryStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(requireContext(), R.color.status_available_bg)));
            } else if (record.isRejected()) {
                itemBinding.tvHistoryStatusBadge.setText("Đã từ chối/Hủy");
                itemBinding.tvHistoryStatusBadge.setTextColor(Color.parseColor("#B71C1C"));
                itemBinding.tvHistoryStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        Color.parseColor("#FFEBEE")));
            } else {
                itemBinding.tvHistoryStatusBadge.setText("Đã trả phòng");
                itemBinding.tvHistoryStatusBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
                itemBinding.tvHistoryStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(requireContext(), R.color.surface_container)));
            }

            String start = record.getStartDate() != null ? record.getStartDate() : "--";
            String end = record.getActualEndDate() != null && !record.getActualEndDate().isEmpty()
                    ? record.getActualEndDate()
                    : (record.getLeaseEndDate() != null ? record.getLeaseEndDate() : "--");
            itemBinding.tvHistoryDuration.setText("Thời gian: " + start + " → " + end);

            String priceStr = record.getMonthlyPrice() > 0 ? (df.format(record.getMonthlyPrice()) + " đ/tháng") : "--";
            String depositStr = record.getDepositAmount() > 0 ? (df.format(record.getDepositAmount()) + " đ") : "--";
            itemBinding.tvHistoryFinancials.setText("Giá thuê: " + priceStr + " • Tiền cọc: " + depositStr);

            if (record.getNote() != null && !record.getNote().isEmpty()) {
                itemBinding.tvHistoryNote.setVisibility(View.VISIBLE);
                itemBinding.tvHistoryNote.setText("Ghi chú: " + record.getNote());
            } else {
                itemBinding.tvHistoryNote.setVisibility(View.GONE);
            }

            binding.layoutHistoryRecordsContainer.addView(itemBinding.getRoot());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (historyListener != null) {
            historyListener.remove();
            historyListener = null;
        }
        binding = null;
    }
}
