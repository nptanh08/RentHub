package com.project.homefinder.feature.landlord.rooms;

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
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.databinding.BottomSheetLandlordConfirmRentalBinding;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class LandlordConfirmRentalBottomSheet extends BottomSheetDialogFragment {

    public static final String REQUEST_KEY_CONFIRM_RENTAL = "req_confirm_rental";
    public static final String RESULT_ROOM = "res_room";
    public static final String RESULT_TENANT_ID = "res_tenant_id";
    public static final String RESULT_TENANT_NAME = "res_tenant_name";
    public static final String RESULT_TENANT_PHONE = "res_tenant_phone";
    public static final String RESULT_LEASE_END_DATE = "res_lease_end_date";
    public static final String RESULT_DEPOSIT = "res_deposit";

    private static final String ARG_ROOM = "arg_room";
    private static final String ARG_PREFILL_TENANT_ID = "arg_prefill_tenant_id";
    private static final String ARG_PREFILL_TENANT_NAME = "arg_prefill_tenant_name";
    private static final String ARG_PREFILL_TENANT_PHONE = "arg_prefill_tenant_phone";
    private static final String STATE_TERM_MONTHS = "state_term_months";

    private BottomSheetLandlordConfirmRentalBinding binding;
    private Room room;
    private String prefillTenantId;
    private String prefillTenantName;
    private String prefillTenantPhone;

    private int selectedTermMonths = 6;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.US);

    public static LandlordConfirmRentalBottomSheet newInstance(Room room) {
        return newInstance(room, null, null, null);
    }

    public static LandlordConfirmRentalBottomSheet newInstance(Room room, String tenantName, String tenantPhone) {
        return newInstance(room, null, tenantName, tenantPhone);
    }

    public static LandlordConfirmRentalBottomSheet newInstance(Room room, String tenantId, String tenantName, String tenantPhone) {
        LandlordConfirmRentalBottomSheet sheet = new LandlordConfirmRentalBottomSheet();
        Bundle args = new Bundle();
        args.putSerializable(ARG_ROOM, room);
        if (tenantId != null) args.putString(ARG_PREFILL_TENANT_ID, tenantId);
        if (tenantName != null) args.putString(ARG_PREFILL_TENANT_NAME, tenantName);
        if (tenantPhone != null) args.putString(ARG_PREFILL_TENANT_PHONE, tenantPhone);
        sheet.setArguments(args);
        return sheet;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            room = (Room) getArguments().getSerializable(ARG_ROOM);
            prefillTenantId = getArguments().getString(ARG_PREFILL_TENANT_ID);
            prefillTenantName = getArguments().getString(ARG_PREFILL_TENANT_NAME);
            prefillTenantPhone = getArguments().getString(ARG_PREFILL_TENANT_PHONE);
        }
        if (savedInstanceState != null) {
            selectedTermMonths = savedInstanceState.getInt(STATE_TERM_MONTHS, 6);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TERM_MONTHS, selectedTermMonths);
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
        binding = BottomSheetLandlordConfirmRentalBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (room != null) {
            binding.tvSheetSubtitle.setText("Phòng " + room.getRoomCode() + " • " + (room.getAddress() != null ? room.getAddress() : "Hà Nội"));
            if (savedInstanceState == null) {
                DecimalFormat df = new DecimalFormat("#");
                binding.etDepositAmount.setText(df.format(room.getPrice() > 0 ? room.getPrice() : 3200000));
            }
        }
        if (savedInstanceState == null) {
            if (prefillTenantName != null && !prefillTenantName.trim().isEmpty()) {
                binding.etTenantName.setText(prefillTenantName.trim());
            }
            if (prefillTenantPhone != null && !prefillTenantPhone.trim().isEmpty()) {
                binding.etTenantPhone.setText(prefillTenantPhone.trim());
            }
        }

        updateCalculatedEndDate();
        setupTermChips();

        binding.btnCloseSheet.setOnClickListener(v -> dismiss());
        binding.btnCancelRental.setOnClickListener(v -> dismiss());

        binding.btnSubmitRental.setOnClickListener(v -> {
            String tenantName = binding.etTenantName.getText() != null ? binding.etTenantName.getText().toString().trim() : "";
            String tenantPhone = binding.etTenantPhone.getText() != null ? binding.etTenantPhone.getText().toString().trim() : "";
            String depositStr = binding.etDepositAmount.getText() != null ? binding.etDepositAmount.getText().toString().replaceAll("[^0-9]", "") : "";

            if (tenantName.isEmpty()) {
                binding.etTenantName.setError("Vui lòng nhập tên khách thuê");
                binding.etTenantName.requestFocus();
                return;
            }

            if (tenantPhone.isEmpty()) {
                binding.etTenantPhone.setError("Vui lòng nhập số điện thoại khách thuê");
                binding.etTenantPhone.requestFocus();
                return;
            }

            double deposit = depositStr.isEmpty() ? (room != null ? room.getPrice() : 3000000) : Double.parseDouble(depositStr);
            String endDate = getCalculatedEndDateString();

            // Chỉ giữ prefillTenantId nếu SĐT thực tế vẫn khớp với SĐT prefill ban đầu (tránh gửi nhầm tài khoản khi chủ trọ sửa SĐT)
            String effectiveTenantId = "";
            if (prefillTenantId != null && !prefillTenantId.trim().isEmpty()) {
                String normPrefillPhone = RentalRecord.normalizePhone(prefillTenantPhone);
                String normCurrentPhone = RentalRecord.normalizePhone(tenantPhone);
                if (normPrefillPhone.isEmpty() || normPrefillPhone.equals(normCurrentPhone)) {
                    effectiveTenantId = prefillTenantId.trim();
                }
            }

            if (room != null) {
                Bundle result = new Bundle();
                result.putSerializable(RESULT_ROOM, room);
                result.putString(RESULT_TENANT_ID, effectiveTenantId);
                result.putString(RESULT_TENANT_NAME, tenantName);
                result.putString(RESULT_TENANT_PHONE, tenantPhone);
                result.putString(RESULT_LEASE_END_DATE, endDate);
                result.putDouble(RESULT_DEPOSIT, deposit);
                getParentFragmentManager().setFragmentResult(REQUEST_KEY_CONFIRM_RENTAL, result);
            }
            dismiss();
        });
    }

    private void setupTermChips() {
        binding.btnTerm6m.setOnClickListener(v -> {
            selectedTermMonths = 6;
            updateTermUi();
        });
        binding.btnTerm12m.setOnClickListener(v -> {
            selectedTermMonths = 12;
            updateTermUi();
        });
        binding.btnTerm24m.setOnClickListener(v -> {
            selectedTermMonths = 24;
            updateTermUi();
        });
        updateTermUi();
    }

    private void updateTermUi() {
        int primary = ContextCompat.getColor(requireContext(), R.color.primary);
        int primaryFixed = ContextCompat.getColor(requireContext(), R.color.primary_fixed);
        int surfaceContainer = ContextCompat.getColor(requireContext(), R.color.surface_container);
        int textPrimary = ContextCompat.getColor(requireContext(), R.color.text_primary);

        binding.btnTerm6m.setBackgroundTintList(ColorStateList.valueOf(selectedTermMonths == 6 ? primaryFixed : surfaceContainer));
        binding.btnTerm6m.setTextColor(selectedTermMonths == 6 ? primary : textPrimary);

        binding.btnTerm12m.setBackgroundTintList(ColorStateList.valueOf(selectedTermMonths == 12 ? primaryFixed : surfaceContainer));
        binding.btnTerm12m.setTextColor(selectedTermMonths == 12 ? primary : textPrimary);

        binding.btnTerm24m.setBackgroundTintList(ColorStateList.valueOf(selectedTermMonths == 24 ? primaryFixed : surfaceContainer));
        binding.btnTerm24m.setTextColor(selectedTermMonths == 24 ? primary : textPrimary);

        updateCalculatedEndDate();
    }

    private String getCalculatedEndDateString() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, selectedTermMonths);
        return dateFormat.format(cal.getTime());
    }

    private void updateCalculatedEndDate() {
        if (binding == null) return;
        binding.tvCalculatedEndDate.setText("📅 Hạn hợp đồng (" + selectedTermMonths + " tháng): " + getCalculatedEndDateString());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
