package com.project.homefinder.feature.landlord.dashboard;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.firestore.ListenerRegistration;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.RentalRecord;
import com.project.homefinder.core.data.repository.RentalRecordRepository;
import com.project.homefinder.core.util.ContractPdfExporter;
import com.project.homefinder.core.util.NotificationHelper;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.databinding.BottomSheetContractsListBinding;
import com.project.homefinder.databinding.ItemContractRowBinding;

import java.text.DecimalFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LandlordContractsBottomSheet extends BottomSheetDialogFragment {

    private BottomSheetContractsListBinding binding;
    private ListenerRegistration contractsListener;
    private final Set<String> inFlightContractIds = new HashSet<>();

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
        startObservingContracts();
    }

    private void startObservingContracts() {
        String landlordId = resolveLandlordId();
        if (landlordId.isEmpty()) {
            renderContracts(null);
            return;
        }
        renderContracts(RentalRecordRepository.getInstance().getRecordsForLandlord(landlordId));

        if (contractsListener != null) {
            contractsListener.remove();
        }
        contractsListener = RentalRecordRepository.getInstance()
                .observeRecordsForLandlord(landlordId, new RentalRecordRepository.Callback<List<RentalRecord>>() {
                    @Override
                    public void onSuccess(List<RentalRecord> result) {
                        if (!isAdded() || binding == null) return;
                        renderContracts(result);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        // Giữ nguyên dữ liệu đang hiển thị nếu lỗi mạng tạm thời
                    }
                });
    }

    private String resolveLandlordId() {
        String landlordId = null;
        try {
            if (com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser() != null) {
                landlordId = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();
            }
            if ((landlordId == null || landlordId.isEmpty()) && getContext() != null) {
                android.content.SharedPreferences prefs = getContext().getSharedPreferences("renthub_prefs", Context.MODE_PRIVATE);
                landlordId = prefs.getString("user_id", "");
            }
        } catch (Exception ignored) {}
        return landlordId != null ? landlordId.trim() : "";
    }

    private void renderContracts(List<RentalRecord> allContracts) {
        if (!isAdded() || binding == null || getContext() == null) return;
        binding.layoutContractsContainer.removeAllViews();

        if (allContracts == null || allContracts.isEmpty()) {
            if (binding.layoutContractsEmpty != null) {
                binding.layoutContractsEmpty.setVisibility(View.VISIBLE);
            }
            binding.tvContractsSubtitle.setText("0 hợp đồng đang hiệu lực • 0 chờ xác nhận");
            return;
        }

        if (binding.layoutContractsEmpty != null) {
            binding.layoutContractsEmpty.setVisibility(View.GONE);
        }

        int activeCount = 0;
        int pendingActionCount = 0;
        for (RentalRecord r : allContracts) {
            if (r == null) continue;
            if (r.isOngoingLease()) activeCount++;
            if (r.isPendingConfirm() || r.isRenewalRequested() || r.isCheckoutRequested()) {
                pendingActionCount++;
            }
        }

        binding.tvContractsSubtitle.setText(activeCount + " đang hiệu lực • "
                + pendingActionCount + " đang chờ xử lý • " + allContracts.size() + " tổng số");

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        DecimalFormat df = new DecimalFormat("#,###");

        for (RentalRecord record : allContracts) {
            if (record == null) continue;
            ItemContractRowBinding itemBinding = ItemContractRowBinding.inflate(
                    inflater, binding.layoutContractsContainer, false);

            String code = record.getId() != null ? record.getId() : "HD_DEFAULT";
            if (!code.startsWith("#")) code = "#" + code;
            itemBinding.tvContractCode.setText(code);

            itemBinding.tvContractRoomTitle.setText(
                    (record.getRoomCode() != null ? record.getRoomCode() : "Phòng")
                            + " • " + (record.getBuildingName() != null ? record.getBuildingName() : "Nhà trọ")
            );

            styleStatusBadge(itemBinding, record);

            String tenantPhone = record.getTenantPhone() != null ? record.getTenantPhone() : "";
            itemBinding.tvContractTenantInfo.setText("Khách thuê: "
                    + (record.getTenantName() != null ? record.getTenantName() : "Khách thuê")
                    + (!tenantPhone.isEmpty() ? (" (" + tenantPhone + ")") : ""));

            String start = record.getStartDate() != null ? record.getStartDate() : "--";
            String end = record.getLeaseEndDate() != null ? record.getLeaseEndDate() : "--";
            itemBinding.tvContractDates.setText("Thời hạn: " + start + " → " + end);

            String priceStr = record.getMonthlyPrice() > 0 ? (df.format(record.getMonthlyPrice()) + " đ/tháng") : "--";
            String depositStr = record.getDepositAmount() > 0 ? (df.format(record.getDepositAmount()) + " đ") : "--";
            itemBinding.tvContractFinancials.setText("Giá thuê: " + priceStr + " • Tiền cọc: " + depositStr);

            itemBinding.getRoot().setOnClickListener(v -> showContractActionDialog(record));
            binding.layoutContractsContainer.addView(itemBinding.getRoot());
        }
    }

    private void styleStatusBadge(ItemContractRowBinding itemBinding, RentalRecord record) {
        if (record.isPendingConfirm()) {
            itemBinding.tvContractStatusBadge.setText("⏳ Chờ khách ký");
            itemBinding.tvContractStatusBadge.setTextColor(Color.parseColor("#E65100"));
            itemBinding.tvContractStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFF3E0")));
        } else if (record.isRenewalRequested()) {
            itemBinding.tvContractStatusBadge.setText("🔄 Xin gia hạn");
            itemBinding.tvContractStatusBadge.setTextColor(Color.parseColor("#1565C0"));
            itemBinding.tvContractStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E3F2FD")));
        } else if (record.isCheckoutRequested()) {
            itemBinding.tvContractStatusBadge.setText("🚪 Xin trả phòng");
            itemBinding.tvContractStatusBadge.setTextColor(Color.parseColor("#C62828"));
            itemBinding.tvContractStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
        } else if (record.isActive()) {
            itemBinding.tvContractStatusBadge.setText("Đang hiệu lực");
            itemBinding.tvContractStatusBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_available));
            itemBinding.tvContractStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.status_available_bg)));
        } else if (record.isRejected()) {
            itemBinding.tvContractStatusBadge.setText("Đã từ chối/Hủy");
            itemBinding.tvContractStatusBadge.setTextColor(Color.parseColor("#B71C1C"));
            itemBinding.tvContractStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
        } else {
            itemBinding.tvContractStatusBadge.setText("Đã thanh lý");
            itemBinding.tvContractStatusBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            itemBinding.tvContractStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.surface_container)));
        }
    }

    private void showContractActionDialog(RentalRecord record) {
        if (!isAdded() || getContext() == null || record == null) return;
        DecimalFormat df = new DecimalFormat("#,###");
        String code = record.getId() != null ? record.getId() : "HD";
        String roomLabel = (record.getRoomCode() != null ? record.getRoomCode() : "Phòng")
                + " • " + (record.getBuildingName() != null ? record.getBuildingName() : "");

        RentHubDialog.Builder builder = RentHubDialog.builder(requireContext())
                .setIcon("📑")
                .setTitle("Hợp đồng #" + code)
                .setSubtitle(roomLabel)
                .addInfoRow("Trạng thái", record.getStatusDisplayLabel(), true)
                .addInfoRow("Khách thuê", (record.getTenantName() != null ? record.getTenantName() : "")
                        + (record.getTenantPhone() != null && !record.getTenantPhone().isEmpty() ? (" • " + record.getTenantPhone()) : ""))
                .addInfoRow("Thời hạn", (record.getStartDate() != null ? record.getStartDate() : "--")
                        + " → " + (record.getLeaseEndDate() != null ? record.getLeaseEndDate() : "--"))
                .addInfoRow("Giá thuê / Cọc", df.format(record.getMonthlyPrice()) + " đ/tháng • Cọc " + df.format(record.getDepositAmount()) + " đ");

        if (record.getTenantRequestNote() != null && !record.getTenantRequestNote().trim().isEmpty()) {
            builder.addInfoRow("Yêu cầu từ khách", record.getTenantRequestNote().trim(), true);
        }

        // Gắn thẻ Mã QR định danh & đối chiếu hợp đồng điện tử
        builder.setCustomView(com.project.homefinder.core.util.QrCodeGenerator.createContractQrCardView(requireContext(), record));

        if (record.isRenewalRequested()) {
            int months = Math.max(1, record.getRequestedExtendMonths());
            String newEndDate = RentalRecord.addMonthsToDate(record.getLeaseEndDate(), months);
            builder.setTheme(RentHubDialog.THEME_PRIMARY)
                    .addInfoRow("Hạn mới nếu duyệt", newEndDate + " (+" + months + " tháng)", true)
                    .setPrimaryButton("✅ Duyệt gia hạn", d -> approveRenewal(record))
                    .setSecondaryButton("Từ chối gia hạn", d -> rejectTenantRequest(record, RentalRecord.STATUS_RENEWAL_REQUESTED, "gia hạn hợp đồng"))
                    .setNeutralButton("📥 Xuất PDF", d -> exportPdf(record));
        } else if (record.isCheckoutRequested()) {
            builder.setTheme(RentHubDialog.THEME_WARNING)
                    .setPrimaryButton("✅ Duyệt trả phòng & Thanh lý", d -> approveCheckout(record))
                    .setSecondaryButton("Từ chối yêu cầu", d -> rejectTenantRequest(record, RentalRecord.STATUS_CHECKOUT_REQUESTED, "trả phòng"))
                    .setNeutralButton("📥 Xuất PDF", d -> exportPdf(record));
        } else if (record.isPendingConfirm()) {
            builder.setTheme(RentHubDialog.THEME_WARNING)
                    .setPrimaryButton("Hủy đề nghị hợp đồng", d -> cancelPendingOffer(record))
                    .setNeutralButton("📥 Xuất PDF", d -> exportPdf(record))
                    .setSecondaryButton("Đóng", null);
        } else {
            builder.setTheme(RentHubDialog.THEME_PRIMARY)
                    .setPrimaryButton("📥 Xuất bản PDF", d -> exportPdf(record))
                    .setNeutralButton("📞 Gọi khách", d -> dialPhone(record.getTenantPhone()))
                    .setSecondaryButton("Đóng", null);
        }

        builder.show();
    }

    private void approveRenewal(RentalRecord record) {
        if (record == null || record.getId() == null || !isAdded() || getContext() == null) return;
        String contractId = record.getId().trim();
        if (!inFlightContractIds.add(contractId)) return;
        final Context appContext = requireContext().getApplicationContext();

        RentalRecordRepository.getInstance().approveRenewalAtomically(contractId,
                new RentalRecordRepository.Callback<RentalRecord>() {
                    @Override
                    public void onSuccess(RentalRecord updated) {
                        inFlightContractIds.remove(contractId);
                        if (updated.getTenantId() != null && !updated.getTenantId().trim().isEmpty()) {
                            NotificationHelper.sendRealtimeNotification(
                                    appContext,
                                    "TENANT",
                                    updated.getTenantId().trim(),
                                    "✅ Chủ trọ đã duyệt gia hạn hợp đồng!",
                                    "Hợp đồng phòng " + (updated.getRoomCode() != null ? updated.getRoomCode() : "")
                                            + " đã được gia hạn, hạn mới đến " + updated.getLeaseEndDate() + ".",
                                    "contract"
                            );
                        }
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), "Đã duyệt gia hạn hợp đồng đến " + updated.getLeaseEndDate() + "!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        inFlightContractIds.remove(contractId);
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), "Không thể duyệt gia hạn: " + errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void approveCheckout(RentalRecord record) {
        if (record == null || record.getId() == null || !isAdded() || getContext() == null) return;
        String contractId = record.getId().trim();
        if (!inFlightContractIds.add(contractId)) return;
        final Context appContext = requireContext().getApplicationContext();

        RentalRecordRepository.getInstance().approveCheckoutAtomically(contractId,
                new RentalRecordRepository.Callback<RentalRecord>() {
                    @Override
                    public void onSuccess(RentalRecord updated) {
                        inFlightContractIds.remove(contractId);
                        if (updated.getTenantId() != null && !updated.getTenantId().trim().isEmpty()) {
                            NotificationHelper.sendRealtimeNotification(
                                    appContext,
                                    "TENANT",
                                    updated.getTenantId().trim(),
                                    "✅ Đã xác nhận trả phòng & thanh lý hợp đồng",
                                    "Chủ trọ đã hoàn tất thanh lý hợp đồng phòng " + (updated.getRoomCode() != null ? updated.getRoomCode() : "")
                                            + " vào ngày " + updated.getActualEndDate() + ".",
                                    "contract"
                            );
                        }
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), "Đã thanh lý hợp đồng và mở lại phòng trống!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        inFlightContractIds.remove(contractId);
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), "Không thể thanh lý hợp đồng: " + errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void rejectTenantRequest(RentalRecord record, String expectedStatus, String actionLabel) {
        if (record == null || record.getId() == null || !isAdded() || getContext() == null) return;
        String contractId = record.getId().trim();
        if (!inFlightContractIds.add(contractId)) return;
        final Context appContext = requireContext().getApplicationContext();

        RentalRecordRepository.getInstance().rejectTenantLeaseRequestAtomically(contractId, expectedStatus, actionLabel,
                new RentalRecordRepository.Callback<RentalRecord>() {
                    @Override
                    public void onSuccess(RentalRecord updated) {
                        inFlightContractIds.remove(contractId);
                        if (updated.getTenantId() != null && !updated.getTenantId().trim().isEmpty()) {
                            NotificationHelper.sendRealtimeNotification(
                                    appContext,
                                    "TENANT",
                                    updated.getTenantId().trim(),
                                    "ℹ️ Phản hồi yêu cầu " + actionLabel,
                                    "Chủ trọ chưa đồng ý yêu cầu " + actionLabel + " cho phòng "
                                            + (updated.getRoomCode() != null ? updated.getRoomCode() : "")
                                            + ". Vui lòng liên hệ trực tiếp để trao đổi thêm.",
                                    "contract"
                            );
                        }
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), "Đã phản hồi từ chối yêu cầu " + actionLabel, Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        inFlightContractIds.remove(contractId);
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), "Lỗi cập nhật hợp đồng: " + errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void cancelPendingOffer(RentalRecord record) {
        if (record == null || record.getId() == null || !isAdded() || getContext() == null) return;
        String contractId = record.getId().trim();
        if (!inFlightContractIds.add(contractId)) return;
        final Context appContext = requireContext().getApplicationContext();

        RentalRecordRepository.getInstance().rejectPendingContractAtomically(contractId,
                "Chủ trọ đã thu hồi đề nghị hợp đồng",
                new RentalRecordRepository.Callback<RentalRecord>() {
                    @Override
                    public void onSuccess(RentalRecord updated) {
                        inFlightContractIds.remove(contractId);
                        if (updated.getTenantId() != null && !updated.getTenantId().trim().isEmpty()) {
                            NotificationHelper.sendRealtimeNotification(
                                    appContext,
                                    "TENANT",
                                    updated.getTenantId().trim(),
                                    "ℹ️ Đề nghị hợp đồng đã được thu hồi",
                                    "Chủ trọ đã hủy đề nghị hợp đồng thuê phòng " + (updated.getRoomCode() != null ? updated.getRoomCode() : "") + ".",
                                    "contract"
                            );
                        }
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), "Đã hủy đề nghị hợp đồng.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        inFlightContractIds.remove(contractId);
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), "Không thể hủy đề nghị: " + errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void exportPdf(RentalRecord record) {
        if (!isAdded() || getContext() == null) return;
        Toast.makeText(requireContext(), "Đang tạo file PDF hợp đồng...", Toast.LENGTH_SHORT).show();
        ContractPdfExporter.exportContractPdfAsync(requireContext(), record, res -> {
            if (!isAdded() || getContext() == null) return;
            if (res.success) {
                Toast.makeText(requireContext(), "Đã xuất PDF: " + res.displayPath, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(requireContext(), "Không thể xuất PDF: " + res.errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void dialPhone(String phone) {
        if (!isAdded() || getContext() == null) return;
        if (phone == null || phone.trim().isEmpty()) {
            Toast.makeText(requireContext(), "Chưa có số điện thoại khách thuê", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.trim())));
        } catch (Exception e) {
            Toast.makeText(requireContext(), "SĐT khách thuê: " + phone.trim(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (contractsListener != null) {
            contractsListener.remove();
            contractsListener = null;
        }
        binding = null;
    }
}
