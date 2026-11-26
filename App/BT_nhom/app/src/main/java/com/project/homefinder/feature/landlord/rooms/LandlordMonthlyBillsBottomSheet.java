package com.project.homefinder.feature.landlord.rooms;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.firestore.ListenerRegistration;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.MonthlyBill;
import com.project.homefinder.core.data.model.RentalRecord;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.repository.MonthlyBillRepository;
import com.project.homefinder.core.data.repository.RentalRecordRepository;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.core.util.VietQrGenerator;
import com.project.homefinder.databinding.BottomSheetLandlordMonthlyBillsBinding;
import com.project.homefinder.databinding.ItemContractRowBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * BottomSheet Thu tiền & Lập hóa đơn hàng tháng cho Chủ trọ (tự tính điện/nước/dịch vụ + VietQR + tự động nhắc khi đến hạn).
 */
public class LandlordMonthlyBillsBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_ROOM = "arg_room";
    private static final String STATE_DUE_DAY = "state_due_day";
    private static final String STATE_AUTO_PREFILLED_ELEC = "state_auto_prefilled_elec";
    private static final String STATE_BANK_BIN = "state_bank_bin";
    private static final String STATE_BANK_NAME = "state_bank_name";

    private BottomSheetLandlordMonthlyBillsBinding binding;
    private Room room;
    private ListenerRegistration billsListener;
    private int selectedDueDay = 5; // 0 = Hôm nay, 5 / 10 / 15 = Ngày trong tháng
    private boolean autoPrefilledElectricOld = false;
    private String selectedBankBin = "";
    private String selectedBankName = "";
    private final Set<String> inFlightBillIds = new HashSet<>();
    private Dialog activeDialog;

    public static LandlordMonthlyBillsBottomSheet newInstance(Room room) {
        LandlordMonthlyBillsBottomSheet sheet = new LandlordMonthlyBillsBottomSheet();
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
        if (savedInstanceState != null) {
            selectedDueDay = savedInstanceState.getInt(STATE_DUE_DAY, 5);
            autoPrefilledElectricOld = savedInstanceState.getBoolean(STATE_AUTO_PREFILLED_ELEC, false);
            selectedBankBin = savedInstanceState.getString(STATE_BANK_BIN, "");
            selectedBankName = savedInstanceState.getString(STATE_BANK_NAME, "");
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_DUE_DAY, selectedDueDay);
        outState.putBoolean(STATE_AUTO_PREFILLED_ELEC, autoPrefilledElectricOld);
        outState.putString(STATE_BANK_BIN, selectedBankBin);
        outState.putString(STATE_BANK_NAME, selectedBankName);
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
        binding = BottomSheetLandlordMonthlyBillsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MonthlyBillRepository.getInstance().attachContext(requireContext());

        binding.btnCloseBillsSheet.setOnClickListener(v -> dismiss());

        if (room == null) {
            dismiss();
            return;
        }

        String roomCode = room.getRoomCode() != null && !room.getRoomCode().trim().isEmpty() ? room.getRoomCode().trim() : "Phòng";
        String tenantName = room.getTenantName() != null && !room.getTenantName().trim().isEmpty() ? room.getTenantName().trim() : "Khách thuê";
        binding.tvBillSheetTitle.setText("Thu tiền & Hóa đơn • " + roomCode);
        binding.tvBillSheetSubtitle.setText("Khách thuê: " + tenantName + " • Tự động nhắc đóng tiền khi đến hạn");

        if (savedInstanceState == null) {
            prefillDefaultBillInputs();
            loadSavedLandlordBankInfo();
        }
        setupDueDayChips();
        setupBankSelector();
        setupLiveCalculationWatchers();
        recalculatePreview();

        binding.btnSendMonthlyBill.setOnClickListener(v -> submitNewMonthlyBill());
        startObservingRoomBills();
    }

    private void setupBankSelector() {
        updateBankSelectorLabel();
        binding.tvBankSelector.setOnClickListener(v -> showBankPickerDialog());
    }

    private void updateBankSelectorLabel() {
        if (binding == null || getContext() == null) return;
        if (!selectedBankName.isEmpty()) {
            binding.tvBankSelector.setText(selectedBankName + " ▾");
            binding.tvBankSelector.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        } else {
            binding.tvBankSelector.setText("Chọn ngân hàng ▾");
            binding.tvBankSelector.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        }
    }

    private void showBankPickerDialog() {
        if (!isAdded() || getContext() == null) return;
        List<VietQrGenerator.BankOption> banks = VietQrGenerator.SUPPORTED_BANKS;
        String[] labels = new String[banks.size() + 1];
        labels[0] = "Không gắn VietQR (thu tiền mặt)\nChỉ tạo hóa đơn tiền phòng thông thường";
        int checkedIndex = selectedBankBin.isEmpty() ? 0 : -1;
        for (int i = 0; i < banks.size(); i++) {
            VietQrGenerator.BankOption b = banks.get(i);
            labels[i + 1] = b.shortName + "\n" + b.fullName + " (BIN: " + b.bin + ")";
            if (b.bin.equals(selectedBankBin)) {
                checkedIndex = i + 1;
            }
        }
        if (activeDialog != null && activeDialog.isShowing()) {
            activeDialog.dismiss();
        }
        activeDialog = RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🏦")
                .setTitle("Chọn ngân hàng nhận tiền")
                .setSubtitle("Hệ thống tự sinh mã VietQR chuẩn NAPAS 247 điền sẵn đúng số tiền & nội dung.")
                .setOptions(labels, checkedIndex, (dialog, which) -> {
                    dialog.dismiss();
                    if (which == 0) {
                        selectedBankBin = "";
                        selectedBankName = "";
                    } else if (which > 0 && which <= banks.size()) {
                        VietQrGenerator.BankOption picked = banks.get(which - 1);
                        selectedBankBin = picked.bin;
                        selectedBankName = picked.shortName;
                    }
                    updateBankSelectorLabel();
                })
                .setSecondaryButton("Đóng", null)
                .show();
    }

    private void loadSavedLandlordBankInfo() {
        String landlordId = resolveLandlordId();
        if (landlordId.isEmpty()) return;
        try {
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(landlordId)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (!isAdded() || binding == null || doc == null || !doc.exists()) return;
                        String savedBin = doc.getString("bankBin");
                        String savedName = doc.getString("bankName");
                        String savedAcc = doc.getString("bankAccountNumber");
                        String savedAccName = doc.getString("bankAccountName");

                        if (selectedBankBin.isEmpty() && savedBin != null && !savedBin.trim().isEmpty()) {
                            selectedBankBin = savedBin.trim();
                            VietQrGenerator.BankOption opt = VietQrGenerator.findBankByBin(selectedBankBin);
                            selectedBankName = (savedName != null && !savedName.trim().isEmpty())
                                    ? savedName.trim()
                                    : (opt != null ? opt.shortName : "");
                            updateBankSelectorLabel();
                        }
                        if (binding.etBankAccountNumber.getText() != null
                                && binding.etBankAccountNumber.getText().toString().trim().isEmpty()
                                && savedAcc != null && !savedAcc.trim().isEmpty()) {
                            binding.etBankAccountNumber.setText(savedAcc.trim());
                        }
                        if (binding.etBankAccountName.getText() != null
                                && binding.etBankAccountName.getText().toString().trim().isEmpty()) {
                            if (savedAccName != null && !savedAccName.trim().isEmpty()) {
                                binding.etBankAccountName.setText(savedAccName.trim());
                            } else if (room != null && room.getLandlordName() != null && !room.getLandlordName().trim().isEmpty()) {
                                binding.etBankAccountName.setText(
                                        VietQrGenerator.stripVietnameseAccents(room.getLandlordName()).toUpperCase(Locale.US));
                            }
                        }
                    });
        } catch (Exception ignored) {}
    }

    private void persistLandlordBankInfoAsync(String landlordId, String bin, String bankName, String accNum, String accName) {
        if (landlordId == null || landlordId.trim().isEmpty()) return;
        if (!VietQrGenerator.isValidBankBin(bin) || accNum.length() < 6) return;
        try {
            Map<String, Object> updates = new HashMap<>();
            updates.put("bankBin", bin);
            updates.put("bankName", bankName);
            updates.put("bankAccountNumber", accNum);
            updates.put("bankAccountName", accName);
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(landlordId.trim())
                    .set(updates, com.google.firebase.firestore.SetOptions.merge());
        } catch (Exception ignored) {}
    }

    private void prefillDefaultBillInputs() {
        String currentMonth = new SimpleDateFormat("MM/yyyy", Locale.US).format(new Date());
        binding.etBillingMonth.setText(currentMonth);
        binding.etBillRoomPrice.setText(String.valueOf(Math.round(Math.max(0, room.getPrice()))));
        binding.etElectricOld.setText("0");
        binding.etElectricNew.setText("0");

        double elecPrice = MonthlyBill.parsePriceDigits(room.getElectricityPrice(), 3800.0);
        double waterPrice = MonthlyBill.parsePriceDigits(room.getWaterPrice(), 100000.0);
        double serviceFee = MonthlyBill.parsePriceDigits(room.getServiceFee(), 0.0);

        binding.etElectricPrice.setText(String.valueOf(Math.round(elecPrice)));
        binding.etWaterUnits.setText("1");
        binding.etWaterPrice.setText(String.valueOf(Math.round(waterPrice)));
        binding.etServiceFee.setText(String.valueOf(Math.round(serviceFee)));
    }

    private void setupDueDayChips() {
        binding.btnDueToday.setOnClickListener(v -> {
            selectedDueDay = 0;
            updateDueDayUi();
        });
        binding.btnDueDay5.setOnClickListener(v -> {
            selectedDueDay = 5;
            updateDueDayUi();
        });
        binding.btnDueDay10.setOnClickListener(v -> {
            selectedDueDay = 10;
            updateDueDayUi();
        });
        binding.btnDueDay15.setOnClickListener(v -> {
            selectedDueDay = 15;
            updateDueDayUi();
        });
        updateDueDayUi();
    }

    private void updateDueDayUi() {
        int primary = ContextCompat.getColor(requireContext(), R.color.primary);
        int primaryFixed = ContextCompat.getColor(requireContext(), R.color.primary_fixed);
        int surfaceContainer = ContextCompat.getColor(requireContext(), R.color.surface_container);
        int textPrimary = ContextCompat.getColor(requireContext(), R.color.text_primary);

        styleDueChip(binding.btnDueToday, selectedDueDay == 0, primary, primaryFixed, surfaceContainer, textPrimary);
        styleDueChip(binding.btnDueDay5, selectedDueDay == 5, primary, primaryFixed, surfaceContainer, textPrimary);
        styleDueChip(binding.btnDueDay10, selectedDueDay == 10, primary, primaryFixed, surfaceContainer, textPrimary);
        styleDueChip(binding.btnDueDay15, selectedDueDay == 15, primary, primaryFixed, surfaceContainer, textPrimary);

        String dueDateStr = MonthlyBill.computeDueDateString(selectedDueDay, System.currentTimeMillis());
        binding.tvDueDatePreview.setText("🔔 Hạn đóng: " + dueDateStr + " (Hệ thống tự nhắc trước 24h & đúng hạn)");
    }

    private void styleDueChip(com.google.android.material.button.MaterialButton btn, boolean selected,
                              int primary, int primaryFixed, int surfaceContainer, int textPrimary) {
        btn.setBackgroundTintList(ColorStateList.valueOf(selected ? primaryFixed : surfaceContainer));
        btn.setTextColor(selected ? primary : textPrimary);
    }

    private void setupLiveCalculationWatchers() {
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                recalculatePreview();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };
        binding.etBillRoomPrice.addTextChangedListener(watcher);
        binding.etElectricOld.addTextChangedListener(watcher);
        binding.etElectricNew.addTextChangedListener(watcher);
        binding.etElectricPrice.addTextChangedListener(watcher);
        binding.etWaterUnits.addTextChangedListener(watcher);
        binding.etWaterPrice.addTextChangedListener(watcher);
        binding.etServiceFee.addTextChangedListener(watcher);
    }

    private void recalculatePreview() {
        if (binding == null) return;
        double roomPrice = parseDouble(binding.etBillRoomPrice);
        int elecOld = parseInt(binding.etElectricOld);
        int elecNew = parseInt(binding.etElectricNew);
        double elecUnit = parseDouble(binding.etElectricPrice);
        int waterUnits = parseInt(binding.etWaterUnits);
        double waterUnit = parseDouble(binding.etWaterPrice);
        double serviceFee = parseDouble(binding.etServiceFee);

        double elecCost = MonthlyBill.calculateElectricCost(elecOld, elecNew, elecUnit);
        double waterCost = MonthlyBill.calculateWaterCost(waterUnits, waterUnit);
        double total = MonthlyBill.calculateTotal(roomPrice, elecCost, waterCost, serviceFee);

        int elecUsed = Math.max(0, elecNew - elecOld);
        binding.tvBillBreakdownSummary.setText("Điện " + elecUsed + " kWh + Nước + Phòng:");
        binding.tvBillCalculatedTotal.setText(MonthlyBillRepository.formatCurrency(total));
    }

    private void submitNewMonthlyBill() {
        if (binding == null || room == null || getContext() == null) return;
        String rawMonth = binding.etBillingMonth.getText() != null ? binding.etBillingMonth.getText().toString().trim() : "";
        String billingMonth = MonthlyBill.normalizeBillingMonth(rawMonth);
        if (billingMonth.isEmpty()) {
            binding.etBillingMonth.setError("Nhập đúng MM/yyyy (tháng 01-12, VD: 11/2026)");
            binding.etBillingMonth.requestFocus();
            return;
        }
        int elecOld = parseInt(binding.etElectricOld);
        int elecNew = parseInt(binding.etElectricNew);
        if (elecNew < elecOld) {
            binding.etElectricNew.setError("Điện mới phải >= điện cũ");
            binding.etElectricNew.requestFocus();
            return;
        }

        double roomPrice = parseDouble(binding.etBillRoomPrice);
        double elecUnit = parseDouble(binding.etElectricPrice);
        int waterUnits = parseInt(binding.etWaterUnits);
        double waterUnit = parseDouble(binding.etWaterPrice);
        double serviceFee = parseDouble(binding.etServiceFee);

        long now = System.currentTimeMillis();
        String dueDateStr = MonthlyBill.computeDueDateString(selectedDueDay, now);
        long dueMillis = MonthlyBill.parseDateStartMillis(dueDateStr);

        RentalRecord activeContract = RentalRecordRepository.getInstance().getActiveRecordByRoomId(room.getId());
        String resolvedTenantId = (activeContract != null && activeContract.getTenantId() != null)
                ? activeContract.getTenantId().trim() : "";
        String tenantPhone = (activeContract != null && activeContract.getTenantPhone() != null && !activeContract.getTenantPhone().isEmpty())
                ? activeContract.getTenantPhone().trim()
                : (room.getTenantPhone() != null ? room.getTenantPhone().trim() : "");
        String tenantName = (activeContract != null && activeContract.getTenantName() != null && !activeContract.getTenantName().isEmpty())
                ? activeContract.getTenantName().trim()
                : (room.getTenantName() != null ? room.getTenantName().trim() : "Khách thuê");

        MonthlyBill bill = new MonthlyBill();
        bill.setRoomId(room.getId());
        bill.setRoomCode(room.getRoomCode());
        bill.setRoomTitle(room.getTitle());
        bill.setBuildingName(room.getAddress() != null && !room.getAddress().isEmpty() ? room.getAddress() : room.getBuildingName());
        bill.setContractId(activeContract != null ? activeContract.getId() : "");
        bill.setLandlordId(resolveLandlordId());
        bill.setLandlordName(room.getLandlordName());
        bill.setLandlordPhone(room.getLandlordPhone());
        bill.setTenantId(resolvedTenantId);
        bill.setTenantName(tenantName);
        bill.setTenantPhone(tenantPhone);
        bill.setBillingMonth(billingMonth);
        bill.setDueDayOfMonth(selectedDueDay);
        bill.setDueDateStr(dueDateStr);
        bill.setDueTimestampMillis(dueMillis);
        bill.setRoomPrice(roomPrice);
        bill.setElectricOld(elecOld);
        bill.setElectricNew(elecNew);
        bill.setElectricUnitPrice(elecUnit);
        bill.setWaterUnits(waterUnits);
        bill.setWaterUnitPrice(waterUnit);
        bill.setServiceFee(serviceFee);
        bill.recalculateTotals();

        if (!Double.isFinite(bill.getTotalAmount()) || bill.getTotalAmount() <= 0.0) {
            Toast.makeText(getContext(), "Tổng tiền hóa đơn phải lớn hơn 0 đ.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Gắn thông tin ngân hàng tạo VietQR (nếu Chủ trọ nhập) & tự lưu lại cho các tháng sau
        String rawAcc = binding.etBankAccountNumber.getText() != null
                ? binding.etBankAccountNumber.getText().toString().trim() : "";
        String cleanAcc = VietQrGenerator.sanitizeAccountNumber(rawAcc);
        String accNameInput = binding.etBankAccountName.getText() != null
                ? binding.etBankAccountName.getText().toString().trim() : "";

        if (!cleanAcc.isEmpty() && !VietQrGenerator.isValidBankBin(selectedBankBin)) {
            Toast.makeText(getContext(), "Vui lòng chọn ngân hàng nhận tiền để tạo mã VietQR.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (VietQrGenerator.isValidBankBin(selectedBankBin) && cleanAcc.isEmpty()) {
            binding.etBankAccountNumber.setError("Nhập số tài khoản hoặc chọn 'Không gắn VietQR'");
            binding.etBankAccountNumber.requestFocus();
            return;
        }
        if (VietQrGenerator.isValidBankBin(selectedBankBin) && !cleanAcc.isEmpty()) {
            if (cleanAcc.length() < 6) {
                binding.etBankAccountNumber.setError("Số tài khoản tối thiểu 6 ký tự");
                binding.etBankAccountNumber.requestFocus();
                return;
            }
            String resolvedAccName = !accNameInput.isEmpty()
                    ? VietQrGenerator.stripVietnameseAccents(accNameInput).toUpperCase(Locale.US)
                    : VietQrGenerator.stripVietnameseAccents(room.getLandlordName()).toUpperCase(Locale.US);
            bill.setBankBin(selectedBankBin);
            bill.setBankName(selectedBankName);
            bill.setBankAccountNumber(cleanAcc);
            bill.setBankAccountName(resolvedAccName);
            bill.setTransferContent(VietQrGenerator.buildDefaultTransferNote(bill));
            persistLandlordBankInfoAsync(bill.getLandlordId(), selectedBankBin, selectedBankName, cleanAcc, resolvedAccName);
        }

        binding.btnSendMonthlyBill.setEnabled(false);
        final Context appContext = requireContext().getApplicationContext();

        if (!resolvedTenantId.isEmpty()) {
            commitBill(bill, appContext);
            return;
        }

        // Fallback 1: Đọc hợp đồng đang hiệu lực của phòng trực tiếp từ Firestore (phòng trường hợp cold-start)
        RentalRecordRepository.getInstance().fetchActiveRecordByRoomId(room.getId(),
                new RentalRecordRepository.Callback<RentalRecord>() {
                    @Override
                    public void onSuccess(RentalRecord fetched) {
                        if (fetched != null) {
                            if (fetched.getId() != null && !fetched.getId().trim().isEmpty()) {
                                bill.setContractId(fetched.getId().trim());
                            }
                            if (fetched.getTenantName() != null && !fetched.getTenantName().trim().isEmpty()) {
                                bill.setTenantName(fetched.getTenantName().trim());
                            }
                            if (fetched.getTenantPhone() != null && !fetched.getTenantPhone().trim().isEmpty()) {
                                bill.setTenantPhone(fetched.getTenantPhone().trim());
                            }
                            if (fetched.getTenantId() != null && !fetched.getTenantId().trim().isEmpty()) {
                                bill.setTenantId(fetched.getTenantId().trim());
                                commitBill(bill, appContext);
                                return;
                            }
                        }
                        resolveTenantByPhoneOrAbort(bill, appContext);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        resolveTenantByPhoneOrAbort(bill, appContext);
                    }
                });
    }

    private void resolveTenantByPhoneOrAbort(MonthlyBill bill, Context appContext) {
        String phone = bill.getTenantPhone() != null ? bill.getTenantPhone().trim() : "";
        if (phone.isEmpty()) {
            notifyMissingTenantAccount();
            return;
        }
        RentalRecordRepository.getInstance().findTenantIdByPhone(phone,
                new RentalRecordRepository.Callback<String>() {
                    @Override
                    public void onSuccess(String foundUid) {
                        if (foundUid != null && !foundUid.trim().isEmpty()) {
                            bill.setTenantId(foundUid.trim());
                            commitBill(bill, appContext);
                        } else {
                            notifyMissingTenantAccount();
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        notifyMissingTenantAccount();
                    }
                });
    }

    private void notifyMissingTenantAccount() {
        if (!isAdded() || binding == null || getContext() == null) return;
        binding.btnSendMonthlyBill.setEnabled(true);
        Toast.makeText(getContext(),
                "Không tìm thấy tài khoản khách thuê trên RentHub cho phòng này. Vui lòng xác nhận hợp đồng hoặc kiểm tra lại SĐT khách thuê!",
                Toast.LENGTH_LONG).show();
    }

    private void commitBill(MonthlyBill bill, Context appContext) {
        MonthlyBillRepository.getInstance().attachContext(appContext);
        MonthlyBillRepository.getInstance().createOrUpdateBillAtomically(bill,
                new MonthlyBillRepository.Callback<MonthlyBill>() {
                    @Override
                    public void onSuccess(MonthlyBill saved) {
                        if (!isAdded() || binding == null || getContext() == null) return;
                        binding.btnSendMonthlyBill.setEnabled(true);
                        Toast.makeText(getContext(),
                                "Đã gửi hóa đơn tháng " + saved.getBillingMonth() + " (" + saved.getFormattedTotal() + ")!",
                                Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        if (!isAdded() || binding == null || getContext() == null) return;
                        binding.btnSendMonthlyBill.setEnabled(true);
                        Toast.makeText(getContext(), errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void startObservingRoomBills() {
        String roomId = room.getId() != null ? room.getId().trim() : "";
        if (roomId.isEmpty()) return;

        renderBillsHistory(MonthlyBillRepository.getInstance().getCachedBillsForRoom(roomId));
        billsListener = MonthlyBillRepository.getInstance().observeBillsForRoom(roomId,
                new MonthlyBillRepository.Callback<List<MonthlyBill>>() {
                    @Override
                    public void onSuccess(List<MonthlyBill> result) {
                        if (!isAdded() || binding == null) return;
                        // Tự điền chỉ số điện cũ từ chỉ số điện mới của kỳ gần nhất
                        if (!autoPrefilledElectricOld && result != null && !result.isEmpty()) {
                            MonthlyBill latest = result.get(0);
                            if (latest != null && latest.getElectricNew() > 0 && parseInt(binding.etElectricOld) == 0) {
                                autoPrefilledElectricOld = true;
                                binding.etElectricOld.setText(String.valueOf(latest.getElectricNew()));
                                if (parseInt(binding.etElectricNew) < latest.getElectricNew()) {
                                    binding.etElectricNew.setText(String.valueOf(latest.getElectricNew()));
                                }
                            }
                        }
                        renderBillsHistory(result);
                    }

                    @Override
                    public void onError(String errorMessage) {}
                });
    }

    private void renderBillsHistory(List<MonthlyBill> bills) {
        if (!isAdded() || binding == null || getContext() == null) return;
        binding.layoutBillsHistoryContainer.removeAllViews();
        int count = bills != null ? bills.size() : 0;
        binding.tvBillsHistoryTitle.setText("Lịch sử hóa đơn các tháng (" + count + ")");

        if (bills == null || bills.isEmpty()) {
            binding.tvBillsHistoryEmpty.setVisibility(View.VISIBLE);
            return;
        }
        binding.tvBillsHistoryEmpty.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (MonthlyBill bill : bills) {
            if (bill == null) continue;
            ItemContractRowBinding row = ItemContractRowBinding.inflate(
                    inflater, binding.layoutBillsHistoryContainer, false);

            row.tvContractCode.setText("Tháng " + bill.getBillingMonth());
            row.tvContractRoomTitle.setText(bill.getFormattedTotal());

            if (bill.isPaid()) {
                row.tvContractStatusBadge.setText("Đã thu ✓");
                row.tvContractStatusBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_available));
                row.tvContractStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(requireContext(), R.color.status_available_bg)));
            } else if (bill.isPaidPendingConfirm()) {
                row.tvContractStatusBadge.setText("💵 Khách báo đã đóng");
                row.tvContractStatusBadge.setTextColor(Color.parseColor("#1565C0"));
                row.tvContractStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E3F2FD")));
            } else if (bill.isOverdue(System.currentTimeMillis())) {
                row.tvContractStatusBadge.setText("⚠️ Quá hạn đóng");
                row.tvContractStatusBadge.setTextColor(Color.parseColor("#C62828"));
                row.tvContractStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
            } else {
                row.tvContractStatusBadge.setText("⏳ Chờ đóng");
                row.tvContractStatusBadge.setTextColor(Color.parseColor("#E65100"));
                row.tvContractStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFF3E0")));
            }

            row.tvContractTenantInfo.setText("Phòng: " + MonthlyBillRepository.formatCurrency(bill.getRoomPrice())
                    + " • Điện (" + bill.getElectricUsed() + " kWh): " + MonthlyBillRepository.formatCurrency(bill.getElectricCost()));
            row.tvContractDates.setText("Nước: " + MonthlyBillRepository.formatCurrency(bill.getWaterCost())
                    + " • Dịch vụ: " + MonthlyBillRepository.formatCurrency(bill.getServiceFee()));
            row.tvContractFinancials.setText("Hạn đóng: " + bill.getDueDateStr()
                    + (bill.isReminderSent() ? " • Đã nhắc tự động" : ""));

            row.getRoot().setOnClickListener(v -> showLandlordBillActionDialog(bill));
            binding.layoutBillsHistoryContainer.addView(row.getRoot());
        }
    }

    private void showLandlordBillActionDialog(MonthlyBill bill) {
        if (!isAdded() || getContext() == null || bill == null) return;
        RentHubDialog.Builder builder = RentHubDialog.builder(requireContext())
                .setIcon("🧾")
                .setTitle("Hóa đơn tháng " + bill.getBillingMonth())
                .setSubtitle("Phòng " + bill.getRoomCode() + " • Khách: " + bill.getTenantName())
                .addInfoRow("Trạng thái", bill.getStatusDisplayLabel(), true)
                .addInfoRow("Tiền phòng", MonthlyBillRepository.formatCurrency(bill.getRoomPrice()))
                .addInfoRow("Tiền điện", bill.getElectricOld() + " → " + bill.getElectricNew()
                        + " (" + bill.getElectricUsed() + " kWh) = " + MonthlyBillRepository.formatCurrency(bill.getElectricCost()))
                .addInfoRow("Tiền nước", bill.getWaterUnits() + " × "
                        + MonthlyBillRepository.formatCurrency(bill.getWaterUnitPrice()) + " = "
                        + MonthlyBillRepository.formatCurrency(bill.getWaterCost()))
                .addInfoRow("Dịch vụ / Wifi", MonthlyBillRepository.formatCurrency(bill.getServiceFee()))
                .addInfoRow("TỔNG CỘNG", bill.getFormattedTotal(), true)
                .addInfoRow("Hạn thanh toán", bill.getDueDateStr());

        if (!bill.getNote().isEmpty()) {
            builder.addInfoRow("Ghi chú", bill.getNote());
        }

        if (!bill.isPaid() && bill.hasBankTransferInfo()) {
            builder.setCustomView(VietQrGenerator.createVietQrPaymentCardView(requireContext(), bill));
        }

        String landlordId = resolveLandlordId();
        final Context appContext = requireContext().getApplicationContext();

        if (bill.isPaidPendingConfirm()) {
            builder.setTheme(RentHubDialog.THEME_PRIMARY)
                    .setPrimaryButton("✅ Xác nhận đã thu đủ", d -> confirmBillPaid(bill, landlordId, appContext))
                    .setSecondaryButton("Chưa nhận được tiền", d -> rejectBillPaidReport(bill, landlordId, appContext));
        } else if (bill.isUnpaid()) {
            builder.setTheme(RentHubDialog.THEME_WARNING)
                    .setPrimaryButton("✅ Đánh dấu đã thu", d -> confirmBillPaid(bill, landlordId, appContext))
                    .setNeutralButton("🔔 Gửi nhắc đóng tiền", d -> sendManualReminder(bill, landlordId, appContext))
                    .setSecondaryButton("Đóng", null);
        } else {
            builder.setTheme(RentHubDialog.THEME_SUCCESS)
                    .setPrimaryButton("Đóng", null);
        }
        if (activeDialog != null && activeDialog.isShowing()) {
            activeDialog.dismiss();
        }
        activeDialog = builder.show();
    }

    private void confirmBillPaid(MonthlyBill bill, String landlordId, Context appContext) {
        if (bill == null || bill.getId() == null) return;
        if (!inFlightBillIds.add(bill.getId())) return;
        MonthlyBillRepository.getInstance().attachContext(appContext);
        MonthlyBillRepository.getInstance().confirmLandlordPaidAtomically(bill.getId(), landlordId,
                new MonthlyBillRepository.Callback<MonthlyBill>() {
                    @Override
                    public void onSuccess(MonthlyBill updated) {
                        inFlightBillIds.remove(bill.getId());
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), "Đã xác nhận thu đủ tiền tháng " + updated.getBillingMonth() + "!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        inFlightBillIds.remove(bill.getId());
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void rejectBillPaidReport(MonthlyBill bill, String landlordId, Context appContext) {
        if (bill == null || bill.getId() == null) return;
        if (!inFlightBillIds.add(bill.getId())) return;
        MonthlyBillRepository.getInstance().attachContext(appContext);
        MonthlyBillRepository.getInstance().rejectTenantPaidReportAtomically(bill.getId(), landlordId, "",
                new MonthlyBillRepository.Callback<MonthlyBill>() {
                    @Override
                    public void onSuccess(MonthlyBill updated) {
                        inFlightBillIds.remove(bill.getId());
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), "Đã hoàn hóa đơn về trạng thái Chờ thanh toán.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        inFlightBillIds.remove(bill.getId());
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void sendManualReminder(MonthlyBill bill, String landlordId, Context appContext) {
        if (bill == null || bill.getId() == null) return;
        if (!inFlightBillIds.add(bill.getId())) return;
        MonthlyBillRepository.getInstance().attachContext(appContext);
        MonthlyBillRepository.getInstance().triggerDueReminderAtomically(bill.getId(), landlordId, true,
                new MonthlyBillRepository.Callback<MonthlyBill>() {
                    @Override
                    public void onSuccess(MonthlyBill result) {
                        inFlightBillIds.remove(bill.getId());
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), "Đã gửi thông báo nhắc đóng tiền tới khách thuê!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        inFlightBillIds.remove(bill.getId());
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private String resolveLandlordId() {
        try {
            if (com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser() != null) {
                String uid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();
                if (uid != null && !uid.trim().isEmpty()) {
                    return uid.trim();
                }
            }
            if (getContext() != null) {
                String cachedUid = getContext().getSharedPreferences("renthub_prefs", Context.MODE_PRIVATE).getString("user_id", "");
                if (cachedUid != null && !cachedUid.trim().isEmpty()) {
                    return cachedUid.trim();
                }
            }
        } catch (Exception ignored) {}
        return room != null && room.getLandlordId() != null ? room.getLandlordId().trim() : "";
    }

    private int parseInt(EditText et) {
        if (et == null || et.getText() == null) return 0;
        String s = et.getText().toString().replaceAll("[^0-9]", "");
        if (s.isEmpty()) return 0;
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return 0;
        }
    }

    private double parseDouble(EditText et) {
        if (et == null || et.getText() == null) return 0.0;
        String s = et.getText().toString().replaceAll("[^0-9]", "");
        if (s.isEmpty()) return 0.0;
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            return 0.0;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (activeDialog != null) {
            if (activeDialog.isShowing()) {
                activeDialog.dismiss();
            }
            activeDialog = null;
        }
        if (billsListener != null) {
            billsListener.remove();
            billsListener = null;
        }
        binding = null;
    }
}
