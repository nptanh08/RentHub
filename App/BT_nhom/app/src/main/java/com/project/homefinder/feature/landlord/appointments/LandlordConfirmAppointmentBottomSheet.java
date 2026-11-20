package com.project.homefinder.feature.landlord.appointments;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.card.MaterialCardView;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.databinding.BottomSheetLandlordConfirmAppointmentBinding;

import java.util.Locale;

public class LandlordConfirmAppointmentBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_APPOINTMENT = "arg_appointment";
    public static final int MAX_NOTE_LENGTH = 150;

    public interface OnAppointmentConfirmedListener {
        void onAppointmentConfirmed(Appointment appointment, String landlordNote);
        void onRejectOrReschedule(Appointment appointment);
    }

    private BottomSheetLandlordConfirmAppointmentBinding binding;
    private Appointment appointment;
    private OnAppointmentConfirmedListener listener;

    // Trạng thái bật/tắt của 4 preset chips (Khởi tạo unselected để khớp 100% placeholder mockup)
    private boolean isPickupSelected = false;
    private boolean isCall10mSelected = false;
    private boolean isParkingSelected = false;
    private boolean isBellSelected = false;

    private String phrasePickup = "Chủ nhà sẽ đón bạn tại tầng 1";
    private String phraseCall10m = "Vui lòng gọi trước khi đến 10 phút";
    private String phraseParking = "Bạn có thể gửi xe an toàn đối diện cổng";
    private String phraseBell = "Tới nơi bạn bấm chuông phòng nhé";

    public static LandlordConfirmAppointmentBottomSheet newInstance(Appointment appointment) {
        LandlordConfirmAppointmentBottomSheet fragment = new LandlordConfirmAppointmentBottomSheet();
        Bundle args = new Bundle();
        args.putSerializable(ARG_APPOINTMENT, appointment);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnAppointmentConfirmedListener(OnAppointmentConfirmedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            appointment = (Appointment) getArguments().getSerializable(ARG_APPOINTMENT);
        }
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
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = BottomSheetLandlordConfirmAppointmentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        bindAppointmentData();
        setupPresetChips();
        setupNoteInputWatcher();
        setupActions();
    }

    private void bindAppointmentData() {
        if (appointment == null) return;

        Context context = requireContext();

        // Nạp chuỗi đa ngôn ngữ cho 4 preset chips
        phrasePickup = getString(R.string.landlord_confirm_phrase_pickup);
        phraseCall10m = getString(R.string.landlord_confirm_phrase_call_10m);
        phraseParking = getString(R.string.landlord_confirm_phrase_parking);

        // 1. Thông tin phòng
        binding.tvSheetRoomTitle.setText(appointment.getRoomTitle() != null ? appointment.getRoomTitle() : "Phòng trọ RentHub");
        String roomCode = appointment.getRoomCode() != null ? appointment.getRoomCode() : "P.201";
        binding.tvSheetRoomCode.setText(roomCode);
        binding.tvSheetRoomPrice.setText(appointment.getRoomPriceText() != null ? appointment.getRoomPriceText() : "3.2 triệu/tháng");

        // 2. Thông tin khách thuê
        String tenantName = appointment.getTenantName() != null && !appointment.getTenantName().isEmpty()
                ? appointment.getTenantName() : "Khách thuê";
        binding.tvSheetTenantName.setText(tenantName);

        // Chữ viết tắt avatar (ví dụ: "TA", "VH")
        String initials = computeInitials(tenantName);
        binding.tvSheetTenantAvatar.setText(initials);

        String school = appointment.getTenantSchool();
        if (school != null && !school.isEmpty()) {
            binding.tvSheetTenantSchool.setText(school + " • Khách thuê mới");
        } else {
            binding.tvSheetTenantSchool.setText(getString(R.string.landlord_confirm_tenant_verified_fallback));
        }

        // 3. Khung giờ hẹn
        String scheduleTime = appointment.getDateTimeFormatted() != null && !appointment.getDateTimeFormatted().isEmpty()
                ? appointment.getDateTimeFormatted()
                : (appointment.getAppointmentTime() + " - " + appointment.getAppointmentDate());
        binding.tvSheetScheduleTime.setText(scheduleTime);

        String timeTag = appointment.getTimeSlotTag();
        if (timeTag != null && !timeTag.isEmpty()) {
            binding.tvSheetTimeTag.setVisibility(View.VISIBLE);
            binding.tvSheetTimeTag.setText(timeTag);
        } else {
            binding.tvSheetTimeTag.setVisibility(View.GONE);
        }

        // Cập nhật nhãn preset chip chuông phòng
        phraseBell = getString(R.string.landlord_confirm_phrase_bell, roomCode);
        binding.tvTextBell.setText(getString(R.string.landlord_confirm_chip_bell, roomCode));

        // Render HTML định dạng in đậm tiêu đề cho Banner Bảo Mật RentHub
        String privacyFull = getString(R.string.landlord_confirm_privacy_full);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            binding.tvSheetPrivacyDesc.setText(Html.fromHtml(privacyFull, Html.FROM_HTML_MODE_LEGACY));
        } else {
            binding.tvSheetPrivacyDesc.setText(Html.fromHtml(privacyFull));
        }
    }

    public static String computeInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "KH";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return (String.valueOf(parts[0].charAt(0)) + parts[parts.length - 1].charAt(0)).toUpperCase(Locale.getDefault());
        } else {
            return name.substring(0, Math.min(2, name.length())).toUpperCase(Locale.getDefault());
        }
    }

    private void setupPresetChips() {
        updateChipAppearance(binding.chipPickup, binding.ivIconPickup, binding.tvTextPickup, isPickupSelected);
        updateChipAppearance(binding.chipCall10m, binding.ivIconCall10m, binding.tvTextCall10m, isCall10mSelected);
        updateChipAppearance(binding.chipParking, binding.ivIconParking, binding.tvTextParking, isParkingSelected);
        updateChipAppearance(binding.chipBell, binding.ivIconBell, binding.tvTextBell, isBellSelected);

        binding.chipPickup.setOnClickListener(v -> {
            isPickupSelected = !isPickupSelected;
            updateChipAppearance(binding.chipPickup, binding.ivIconPickup, binding.tvTextPickup, isPickupSelected);
            handleTogglePhrase(phrasePickup, isPickupSelected);
        });

        binding.chipCall10m.setOnClickListener(v -> {
            isCall10mSelected = !isCall10mSelected;
            updateChipAppearance(binding.chipCall10m, binding.ivIconCall10m, binding.tvTextCall10m, isCall10mSelected);
            handleTogglePhrase(phraseCall10m, isCall10mSelected);
        });

        binding.chipParking.setOnClickListener(v -> {
            isParkingSelected = !isParkingSelected;
            updateChipAppearance(binding.chipParking, binding.ivIconParking, binding.tvTextParking, isParkingSelected);
            handleTogglePhrase(phraseParking, isParkingSelected);
        });

        binding.chipBell.setOnClickListener(v -> {
            isBellSelected = !isBellSelected;
            updateChipAppearance(binding.chipBell, binding.ivIconBell, binding.tvTextBell, isBellSelected);
            handleTogglePhrase(phraseBell, isBellSelected);
        });
    }

    private void updateChipAppearance(MaterialCardView card, ImageView icon, TextView label, boolean isSelected) {
        Context context = card.getContext();
        if (isSelected) {
            card.setCardBackgroundColor(ContextCompat.getColor(context, R.color.secondary_fixed));
            icon.setImageResource(R.drawable.ic_check_circle);
            icon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.on_secondary_fixed)));
            label.setTextColor(ContextCompat.getColor(context, R.color.on_secondary_fixed));
        } else {
            card.setCardBackgroundColor(ContextCompat.getColor(context, R.color.surface_container));
            icon.setImageResource(R.drawable.ic_add);
            icon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_hint)));
            label.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        }
    }

    private void handleTogglePhrase(String phrase, boolean add) {
        String currentText = binding.etLandlordNote.getText() != null
                ? binding.etLandlordNote.getText().toString().trim() : "";
        String result = togglePhraseInNote(currentText, phrase, add, MAX_NOTE_LENGTH);

        if (add && result.equals(currentText) && !currentText.contains(phrase)) {
            Toast.makeText(requireContext(), R.string.landlord_confirm_limit_toast, Toast.LENGTH_SHORT).show();
        } else {
            binding.etLandlordNote.setText(result);
            binding.etLandlordNote.setSelection(result.length());
        }
    }

    public static String togglePhraseInNote(String currentNote, String phrase, boolean add, int maxLength) {
        if (currentNote == null) currentNote = "";
        currentNote = currentNote.trim();

        if (add) {
            if (!currentNote.contains(phrase)) {
                String newText = currentNote.isEmpty() ? phrase : (currentNote + ". " + phrase);
                if (newText.length() <= maxLength) {
                    return newText;
                }
                return currentNote;
            }
            return currentNote;
        } else {
            if (currentNote.contains(phrase)) {
                return currentNote.replace(". " + phrase, "")
                        .replace(phrase + ". ", "")
                        .replace(phrase, "")
                        .trim();
            }
            return currentNote;
        }
    }

    private void setupNoteInputWatcher() {
        binding.etLandlordNote.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = s != null ? s.length() : 0;
                binding.tvCharCounter.setText(getString(R.string.landlord_confirm_counter_format, length));
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupActions() {
        // Nút Đóng
        binding.btnCloseSheet.setOnClickListener(v -> dismissAllowingStateLoss());

        // Nút Gọi khách
        binding.btnSheetCallTenant.setOnClickListener(v -> {
            String phone = (appointment != null && appointment.getTenantPhone() != null)
                    ? appointment.getTenantPhone().trim() : "";
            if (phone.isEmpty()) {
                Toast.makeText(requireContext(), "Khách thuê chưa cập nhật số điện thoại", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phone));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(requireContext(), "Không thể mở ứng dụng cuộc gọi", Toast.LENGTH_SHORT).show();
            }
        });

        // Nút Xác nhận đồng ý
        binding.btnConfirmAccept.setOnClickListener(v -> {
            binding.btnConfirmAccept.setEnabled(false);
            binding.btnConfirmAccept.setText(R.string.landlord_confirm_btn_processing);
            binding.btnConfirmAccept.setIconResource(R.drawable.ic_refresh);

            v.postDelayed(() -> {
                if (!isAdded() || binding == null) return;

                binding.btnConfirmAccept.setText(R.string.landlord_confirm_btn_done);
                binding.btnConfirmAccept.setIconResource(R.drawable.ic_check_circle);
                binding.btnConfirmAccept.setBackgroundTintList(
                        ContextCompat.getColorStateList(requireContext(), R.color.tertiary));

                v.postDelayed(() -> {
                    if (!isAdded()) return;
                    String finalNote = binding != null ? binding.etLandlordNote.getText().toString().trim() : "";
                    if (listener != null) {
                        listener.onAppointmentConfirmed(appointment, finalNote);
                    }
                    dismissAllowingStateLoss();
                }, 400);
            }, 600);
        });

        // Nút Từ chối / Đổi giờ hẹn khác
        binding.btnRejectOrReschedule.setOnClickListener(v -> {
            dismissAllowingStateLoss();
            if (listener != null) {
                listener.onRejectOrReschedule(appointment);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        listener = null;
        binding = null;
    }
}
