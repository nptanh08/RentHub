package com.project.homefinder.feature.tenant.appointments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseFragment;
import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.core.util.Resource;
import com.project.homefinder.databinding.FragmentBookAppointmentBinding;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class BookAppointmentFragment extends BaseFragment<FragmentBookAppointmentBinding> {

    public static final String ARG_ROOM = "arg_room";

    private AppointmentsViewModel viewModel;
    private Room room;

    private final String[] dates = new String[6];
    private String selectedDate = "";
    private String selectedTime = "14:00";
    private int selectedDateIndex = 0;
    private int selectedTimeIndex = 2; // 14:00

    private final List<LinearLayout> dateChipViews = new ArrayList<>();
    private final List<TextView> timeSlotViews = new ArrayList<>();

    @Override
    protected FragmentBookAppointmentBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FragmentBookAppointmentBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        viewModel = new ViewModelProvider(this).get(AppointmentsViewModel.class);

        if (getArguments() != null) {
            room = (Room) getArguments().getSerializable(ARG_ROOM);
        }
        if (room == null) {
            showToast("Không tìm thấy thông tin phòng để đặt lịch");
            Navigation.findNavController(requireView()).navigateUp();
            return;
        }

        bindRoomDetails();
        initDateChips();
        initTimeSlots();
        initTenantInfo();
    }

    @Override
    protected void initListener() {
        binding.btnBack.setOnClickListener(v -> {
            if (!getNavController().popBackStack()) {
                Navigation.findNavController(v).navigateUp();
            }
        });

        // Đếm ký tự ghi chú (max 200)
        binding.etAppointmentNote.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = s != null ? s.length() : 0;
                binding.tvCharCounter.setText(length + "/200");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Xác nhận gửi lịch hẹn
        binding.btnConfirmBooking.setOnClickListener(v -> submitBooking());
    }

    @Override
    protected void initData() {
        viewModel.createAppointmentResult.observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;
            if (resource.status == Resource.Status.LOADING) {
                binding.btnConfirmBooking.setEnabled(false);
                binding.btnConfirmBooking.setText("Đang gửi yêu cầu...");
            } else if (resource.status == Resource.Status.SUCCESS) {
                binding.btnConfirmBooking.setEnabled(true);
                binding.btnConfirmBooking.setText("✓ Đã gửi yêu cầu thành công!");
                if (isAdded() && getContext() != null && room != null) {
                    String tenantName = binding.etTenantName.getText() != null ? binding.etTenantName.getText().toString().trim() : "";
                    String tenantPhone = binding.etTenantPhone.getText() != null ? binding.etTenantPhone.getText().toString().trim() : "";
                    if (tenantName.isEmpty()) tenantName = "Bạn sinh viên";
                    
                    // 1. Thông báo cho Khách thuê trên máy hiện tại
                    com.project.homefinder.core.util.NotificationHelper.addNotification(
                            requireContext(),
                            "📅 Đặt lịch xem phòng thành công",
                            "Lịch hẹn xem '" + room.getTitle() + "' vào lúc " + selectedTime + " (" + selectedDate + ") đã được gửi tới chủ trọ.",
                            false
                    );

                    // 2. Bắn thông báo Realtime qua Firebase Firestore tới đúng chủ trọ sở hữu phòng này
                    com.project.homefinder.core.util.NotificationHelper.sendRealtimeNotification(
                            requireContext(),
                            "LANDLORD",
                            room.getLandlordId(),
                            "📅 Khách đặt lịch xem phòng mới",
                            "Khách thuê " + tenantName + (tenantPhone.isEmpty() ? "" : " (" + tenantPhone + ")")
                                    + " vừa đặt lịch xem '" + room.getTitle() + "' lúc " + selectedTime + " (" + selectedDate + ").",
                            "appointment"
                    );
                }
                showBookingSuccessDialog(resource.data);
            } else if (resource.status == Resource.Status.ERROR) {
                binding.btnConfirmBooking.setEnabled(true);
                binding.btnConfirmBooking.setText("Xác nhận gửi lịch hẹn");
                showToast(resource.message != null ? resource.message : "Gửi yêu cầu thất bại");
            }
        });
    }

    private void bindRoomDetails() {
        binding.tvMiniRoomTitle.setText(room.getTitle() != null ? room.getTitle() : "Phòng trọ RentHub");
        String address = room.getAddress() != null ? room.getAddress() : "Khu vực HUBT, Hà Nội";
        binding.tvMiniRoomLocation.setText(address + (room.getDistanceInfo() != null ? " • " + room.getDistanceInfo() : ""));
        binding.tvMiniRoomPrice.setText(formatPrice(room.getPrice()));
        binding.tvMiniRoomCode.setText("• Mã #" + (room.getId() != null ? room.getId().toUpperCase() : "RH-841"));

        if (room.getImageUrl() != null && !room.getImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(room.getImageUrl())
                    .transform(new CenterCrop(), new RoundedCorners(24))
                    .placeholder(R.drawable.placeholder_room)
                    .into(binding.ivMiniRoom);
        }
    }

    private void initTenantInfo() {
        User currentUser = viewModel.getCurrentUser();
        if (currentUser != null) {
            if (currentUser.getFullName() != null && !currentUser.getFullName().isEmpty()) {
                binding.etTenantName.setText(currentUser.getFullName());
            }
            if (currentUser.getPhoneNumber() != null && !currentUser.getPhoneNumber().isEmpty()) {
                binding.etTenantPhone.setText(currentUser.getPhoneNumber());
            }
        }
    }

    private void initDateChips() {
        dateChipViews.clear();
        dateChipViews.add(binding.dateChip1);
        dateChipViews.add(binding.dateChip2);
        dateChipViews.add(binding.dateChip3);
        dateChipViews.add(binding.dateChip4);
        dateChipViews.add(binding.dateChip5);
        dateChipViews.add(binding.dateChip6);

        java.util.Calendar baseCal = java.util.Calendar.getInstance();
        int curMonth = baseCal.get(java.util.Calendar.MONTH) + 1;
        int curYear = baseCal.get(java.util.Calendar.YEAR);
        if (binding.tvMonthBadge != null) {
            binding.tvMonthBadge.setText("Tháng " + curMonth + ", " + curYear);
        }

        java.text.SimpleDateFormat fullFormat = new java.text.SimpleDateFormat("EEEE, dd/MM/yyyy", new java.util.Locale("vi", "VN"));
        java.text.SimpleDateFormat dayNumFormat = new java.text.SimpleDateFormat("dd", java.util.Locale.getDefault());

        for (int i = 0; i < dateChipViews.size(); i++) {
            java.util.Calendar itemCal = (java.util.Calendar) baseCal.clone();
            itemCal.add(java.util.Calendar.DAY_OF_YEAR, i);

            String fullDate = fullFormat.format(itemCal.getTime());
            if (fullDate != null && fullDate.length() > 0) {
                fullDate = Character.toUpperCase(fullDate.charAt(0)) + fullDate.substring(1);
            }
            dates[i] = fullDate;

            String dayName;
            int dayOfWeek = itemCal.get(java.util.Calendar.DAY_OF_WEEK);
            switch (dayOfWeek) {
                case java.util.Calendar.SUNDAY: dayName = "CN"; break;
                case java.util.Calendar.MONDAY: dayName = "T2"; break;
                case java.util.Calendar.TUESDAY: dayName = "T3"; break;
                case java.util.Calendar.WEDNESDAY: dayName = "T4"; break;
                case java.util.Calendar.THURSDAY: dayName = "T5"; break;
                case java.util.Calendar.FRIDAY: dayName = "T6"; break;
                case java.util.Calendar.SATURDAY: dayName = "T7"; break;
                default: dayName = "T" + dayOfWeek;
            }

            String dayNumber = dayNumFormat.format(itemCal.getTime());

            LinearLayout chip = dateChipViews.get(i);
            if (chip.getChildCount() >= 2) {
                TextView tvDay = (TextView) chip.getChildAt(0);
                TextView tvNumber = (TextView) chip.getChildAt(1);
                tvDay.setText(dayName);
                tvNumber.setText(dayNumber);
            }

            final int index = i;
            chip.setOnClickListener(v -> {
                selectedDateIndex = index;
                selectedDate = dates[index];
                updateDateChipsVisual();
            });
        }

        if (dates.length > 0 && dates[0] != null) {
            selectedDate = dates[0];
        }
        updateDateChipsVisual();
    }

    private void updateDateChipsVisual() {
        for (int i = 0; i < dateChipViews.size(); i++) {
            LinearLayout chip = dateChipViews.get(i);
            boolean isSelected = (i == selectedDateIndex);

            TextView tvDay = (TextView) chip.getChildAt(0);
            TextView tvNumber = (TextView) chip.getChildAt(1);

            if (isSelected) {
                chip.setBackgroundResource(R.drawable.bg_map_pin_active);
                chip.setElevation(8f);
                tvDay.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
                tvNumber.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            } else {
                chip.setBackgroundResource(R.drawable.bg_pill_search_tag);
                chip.setElevation(0f);
                tvDay.setTextColor(ContextCompat.getColor(requireContext(), (i == 5) ? R.color.favorite_red : R.color.text_secondary));
                tvNumber.setTextColor(ContextCompat.getColor(requireContext(), (i == 5) ? R.color.favorite_red : R.color.on_surface));
            }

            if (chip.getChildCount() > 2) {
                View child2 = chip.getChildAt(2);
                if (child2 instanceof TextView) {
                    TextView badge = (TextView) child2;
                    badge.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                            ContextCompat.getColor(requireContext(), isSelected ? R.color.white : R.color.primary_light)));
                    badge.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
                } else {
                    child2.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                            ContextCompat.getColor(requireContext(), isSelected ? R.color.white : R.color.primary)));
                }
            }
        }
    }

    private void initTimeSlots() {
        timeSlotViews.clear();
        timeSlotViews.add(binding.btnTimeSlot1);
        timeSlotViews.add(binding.btnTimeSlot2);
        timeSlotViews.add(binding.btnTimeSlot3);
        timeSlotViews.add(binding.btnTimeSlot4);
        timeSlotViews.add(binding.btnTimeSlot5);
        timeSlotViews.add(binding.btnTimeSlot6);

        String[] times = new String[]{"09:00", "10:30", "14:00", "15:30", "17:00", "18:30"};

        for (int i = 0; i < timeSlotViews.size(); i++) {
            final int index = i;
            timeSlotViews.get(i).setOnClickListener(v -> {
                selectedTimeIndex = index;
                selectedTime = times[index];
                updateTimeSlotsVisual(times);
            });
        }
        updateTimeSlotsVisual(times);
    }

    private void updateTimeSlotsVisual(String[] times) {
        for (int i = 0; i < timeSlotViews.size(); i++) {
            TextView btn = timeSlotViews.get(i);
            boolean isSelected = (i == selectedTimeIndex);

            if (isSelected) {
                btn.setBackgroundResource(R.drawable.bg_map_pin_active);
                btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
                btn.setText("✓ " + times[i]);
                btn.setElevation(4f);
            } else {
                btn.setBackgroundResource(R.drawable.bg_pill_search_tag);
                btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));
                btn.setText(times[i]);
                btn.setElevation(0f);
            }
        }
    }

    private void submitBooking() {
        if (!isNetworkAvailable()) {
            showNoInternetDialog(this::submitBooking);
            return;
        }
        String tenantName = binding.etTenantName.getText() != null ? binding.etTenantName.getText().toString().trim() : "";
        String tenantPhone = binding.etTenantPhone.getText() != null ? binding.etTenantPhone.getText().toString().trim() : "";
        String note = binding.etAppointmentNote.getText() != null ? binding.etAppointmentNote.getText().toString().trim() : "";

        if (tenantName.isEmpty()) {
            binding.etTenantName.setError("Vui lòng nhập họ và tên");
            binding.etTenantName.requestFocus();
            return;
        }

        if (tenantPhone.isEmpty() || tenantPhone.length() < 9) {
            binding.etTenantPhone.setError("Vui lòng nhập số điện thoại hợp lệ");
            binding.etTenantPhone.requestFocus();
            return;
        }

        User currentUser = (viewModel != null) ? viewModel.getCurrentUser() : null;
        if (currentUser == null || currentUser.getUserId() == null || currentUser.getUserId().trim().isEmpty()) {
            showToast("Vui lòng đăng nhập để đặt lịch xem phòng");
            return;
        }
        String tenantId = currentUser.getUserId().trim();

        String landlordId = (room != null && room.getLandlordId() != null) ? room.getLandlordId().trim() : "";
        if (landlordId.isEmpty()) {
            showToast("Phòng này chưa có thông tin chủ trọ hợp lệ");
            return;
        }
        if (tenantId.equals(landlordId)) {
            showToast("Bạn không thể tự đặt lịch xem phòng của chính mình");
            return;
        }
        if (com.project.homefinder.feature.auth.login.LoginFragment.isLandlordUser(currentUser)) {
            showToast("Tài khoản Chủ trọ không thể đặt lịch xem phòng");
            return;
        }

        Appointment appointment = new Appointment();
        appointment.setTenantId(tenantId);
        appointment.setLandlordId(landlordId);
        appointment.setRoomId(room.getId());
        appointment.setRoomCode(room.getRoomCode());
        appointment.setRoomTitle(room.getTitle());
        appointment.setRoomAddress(room.getAddress());
        appointment.setRoomPrice(room.getPrice());
        appointment.setRoomPriceText(formatPrice(room.getPrice()) + "/tháng");
        appointment.setRoomImageUrl(room.getImageUrl());

        appointment.setTenantName(tenantName);
        appointment.setTenantPhone(tenantPhone);

        appointment.setLandlordName(room.getLandlordName() != null && !room.getLandlordName().isEmpty()
                ? room.getLandlordName() : "Chủ nhà trọ");
        appointment.setLandlordPhone(room.getLandlordPhone() != null ? room.getLandlordPhone() : "");
        appointment.setLandlordInitials(getInitials(appointment.getLandlordName()));
        appointment.setLandlordSubtitle(room.getLandlordResponseRate() != null ? room.getLandlordResponseRate() : "");

        appointment.setAppointmentDate(selectedDate);
        appointment.setAppointmentTime(selectedTime);
        appointment.setDateTimeFormatted(selectedTime + " - " + selectedDate);
        appointment.setAppointmentTimestamp(appointment.resolveAppointmentTimestampMillis());
        appointment.setCountdownBadge("Mới đặt");
        appointment.setNote(note);
        appointment.setStatus(Appointment.STATUS_PENDING);
        appointment.setCreatedAt(System.currentTimeMillis());

        viewModel.createAppointment(appointment);
    }

    private void showBookingSuccessDialog(String bookingCode) {
        if (!isAdded() || getContext() == null) return;
        String landlordName = (room != null && room.getLandlordName() != null && !room.getLandlordName().isEmpty())
                ? room.getLandlordName()
                : "Chủ trọ RentHub";
        String roomTitle = (room != null && room.getTitle() != null)
                ? room.getTitle()
                : "Phòng trọ RentHub";

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_SUCCESS)
                .setIcon("🎉")
                .setTitle("Gửi lịch hẹn thành công!")
                .setSubtitle("Yêu cầu hẹn xem phòng của bạn đã được chuyển tới chủ nhà xác nhận.")
                .addInfoRow("Mã lịch hẹn", RentHubDialog.formatShortCode(bookingCode), true)
                .addInfoRow("Phòng trọ", roomTitle)
                .addInfoRow("Chủ nhà", landlordName)
                .addInfoRow("Thời gian hẹn", selectedTime + " • " + selectedDate, true)
                .setNoticeBanner("⏱️ Chủ nhà sẽ liên hệ lại với bạn trong vòng 15–30 phút để xác nhận giờ đón.")
                .setPrimaryButton("Xem danh sách lịch hẹn", dialog -> {
                    if (isAdded() && getView() != null) {
                        Navigation.findNavController(requireView()).navigate(R.id.action_book_to_appointments);
                    }
                })
                .setSecondaryButton("Quay lại phòng", dialog -> getNavController().popBackStack())
                .setStackedButtons(true)
                .setCancelable(false)
                .show();
    }

    private String formatPrice(double price) {
        if (price >= 1000000) {
            double tr = price / 1000000.0;
            return new DecimalFormat("#.#").format(tr) + " tr";
        }
        return new DecimalFormat("#,###").format(price) + " đ";
    }

    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "CH";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[parts.length - 2].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        dateChipViews.clear();
        timeSlotViews.clear();
    }
}
