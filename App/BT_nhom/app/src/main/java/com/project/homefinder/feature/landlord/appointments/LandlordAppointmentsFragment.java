package com.project.homefinder.feature.landlord.appointments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.project.homefinder.R;
import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.databinding.FragmentLandlordAppointmentsBinding;

import java.util.List;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class LandlordAppointmentsFragment extends Fragment {

    private FragmentLandlordAppointmentsBinding binding;
    private LandlordAppointmentsViewModel viewModel;
    private LandlordAppointmentsAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLandlordAppointmentsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(LandlordAppointmentsViewModel.class);

        setupRecyclerView();
        setupFilterTabs();
        setupTopBarActions();
        setupConfirmedPreviewSection();
        setupBottomNavigation();
        initObservers();
    }

    private void setupRecyclerView() {
        adapter = new LandlordAppointmentsAdapter();
        adapter.setOnAppointmentActionListener(new LandlordAppointmentsAdapter.OnAppointmentActionListener() {
            @Override
            public void onItemClick(Appointment appointment) {
                showAppointmentDetailDialog(appointment);
            }

            @Override
            public void onCallTenant(Appointment appointment) {
                String phone = appointment.getTenantPhone();
                dialPhoneNumber(phone);
            }

            @Override
            public void onChatTenant(Appointment appointment) {
                showChatWithTenantDialog(appointment);
            }

            @Override
            public void onConfirmAppointment(Appointment appointment, View confirmButton) {
                showConfirmBottomSheet(appointment, confirmButton);
            }

            @Override
            public void onCompleteAppointment(Appointment appointment) {
                showCompleteAppointmentDialog(appointment);
            }

            @Override
            public void onRentRoomFromAppointment(Appointment appointment) {
                navigateToConfirmRental(appointment);
            }

            @Override
            public void onRejectAppointment(Appointment appointment) {
                showRejectAppointmentDialog(appointment);
            }

            @Override
            public void onRequestCancelAppointment(Appointment appointment) {
                showRequestCancelConfirmedDialog(appointment);
            }

            @Override
            public void onApproveCancelRequest(Appointment appointment) {
                showApproveCancelRequestDialog(appointment);
            }

            @Override
            public void onRejectCancelRequest(Appointment appointment) {
                showRejectOrWithdrawCancelRequestDialog(appointment);
            }

            @Override
            public void onRoomPreviewClick(Appointment appointment) {
                String priceText = appointment.getRoomPriceText();
                if (priceText == null || priceText.trim().isEmpty()) {
                    priceText = appointment.getRoomPrice() > 0
                            ? String.format(Locale.getDefault(), "%,.0f đ/tháng", appointment.getRoomPrice())
                            : "Đang cập nhật";
                }
                String availability = appointment.getRoomAvailability();
                if (availability == null || availability.trim().isEmpty()) {
                    availability = "Đang cập nhật";
                }
                RentHubDialog.builder(requireContext())
                        .setTheme(RentHubDialog.THEME_PRIMARY)
                        .setIcon("🏠")
                        .setTitle(appointment.getRoomCode() != null && !appointment.getRoomCode().trim().isEmpty() ? appointment.getRoomCode() : "Phòng xem")
                        .setSubtitle(appointment.getRoomTitle() != null ? appointment.getRoomTitle() : "Phòng trọ")
                        .addInfoRow("Giá thuê", priceText)
                        .addInfoRow("Trạng thái", availability)
                        .setPrimaryButton("Đóng", null)
                        .show();
            }
        });

        binding.rvAppointments.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvAppointments.setAdapter(adapter);
    }

    private void setupFilterTabs() {
        binding.tabPending.setOnClickListener(v -> viewModel.setFilter(LandlordAppointmentsViewModel.FILTER_PENDING));
        binding.tabConfirmed.setOnClickListener(v -> viewModel.setFilter(LandlordAppointmentsViewModel.FILTER_CONFIRMED));
        binding.tabCancelled.setOnClickListener(v -> viewModel.setFilter(LandlordAppointmentsViewModel.FILTER_CANCELLED));

        binding.btnFilterDate.setOnClickListener(v -> {
            int pCount = viewModel.pendingCount.getValue() != null ? viewModel.pendingCount.getValue() : 0;
            int cCount = viewModel.confirmedCount.getValue() != null ? viewModel.confirmedCount.getValue() : 0;
            int xCount = viewModel.cancelledCount.getValue() != null ? viewModel.cancelledCount.getValue() : 0;
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("📅")
                    .setTitle("Tổng quan lịch hẹn từ Firebase")
                    .setSubtitle("Thống kê số lượng lịch hẹn xem phòng thực tế của tài khoản bạn:")
                    .addInfoRow("Chờ xác nhận", pCount + " lịch hẹn")
                    .addInfoRow("Đã xác nhận", cCount + " lịch hẹn")
                    .addInfoRow("Đã hủy / từ chối", xCount + " lịch hẹn")
                    .setPrimaryButton("Đóng", null)
                    .show();
        });

        binding.cardSpeedTip.setOnClickListener(v -> {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("💡")
                    .setTitle("Mẹo chốt phòng nhanh")
                    .setSubtitle("Xác nhận lịch hẹn trong vòng 15 phút giúp tăng 80% cơ hội khách thuê tới xem. Sau khi xác nhận, bạn có thể gọi điện trực tiếp hoặc trao đổi qua tin nhắn RentHub với sinh viên.")
                    .setPrimaryButton("Đã hiểu", null)
                    .show();
        });
    }

    private void setupTopBarActions() {
        binding.btnMarketSurvey.setOnClickListener(v -> {
            try {
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.action_landlord_appointments_to_market);
            } catch (Exception ignored) {}
        });

        binding.btnNotifications.setOnClickListener(v -> {
            try {
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.action_landlord_appointments_to_notifications);
            } catch (Exception ignored) {}
        });

        binding.btnProfile.setOnClickListener(v -> {
            try {
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.action_landlord_appointments_to_profile);
            } catch (Exception ignored) {}
        });

        binding.layoutLandlordAvatar.setOnClickListener(v -> {
            try {
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.action_landlord_appointments_to_profile);
            } catch (Exception ignored) {}
        });
    }

    private void setupConfirmedPreviewSection() {
        View.OnClickListener showConfirmedListener = v -> {
            viewModel.setFilter(LandlordAppointmentsViewModel.FILTER_CONFIRMED);
        };
        binding.btnViewAllConfirmed.setOnClickListener(showConfirmedListener);
        binding.cardConfirmedFastItem.setOnClickListener(showConfirmedListener);

        binding.btnCallConfirmedFast.setOnClickListener(v -> {
            Appointment confirmedApt = viewModel.latestConfirmedAppointment.getValue();
            dialPhoneNumber(confirmedApt != null ? confirmedApt.getTenantPhone() : null);
        });
    }

    private void setupBottomNavigation() {
        binding.navTabDashboard.setOnClickListener(v -> {
            try {
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.action_landlord_appointments_to_dashboard);
            } catch (Exception ignored) {}
        });

        binding.navTabMyRooms.setOnClickListener(v -> {
            try {
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.action_landlord_appointments_to_rooms);
            } catch (Exception ignored) {}
        });

        binding.navTabAppointments.setOnClickListener(v -> {
            binding.nestedScrollView.smoothScrollTo(0, 0);
        });

        binding.navTabProfile.setOnClickListener(v -> {
            try {
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.action_landlord_appointments_to_profile);
            } catch (Exception ignored) {}
        });
    }

    private void initObservers() {
        // User / Landlord Observer
        viewModel.user.observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                String name = user.getFullName() != null && !user.getFullName().isEmpty()
                        ? user.getFullName() : "Chủ cơ sở";
                binding.tvLandlordName.setText(name);

                if (name.length() >= 2) {
                    String[] parts = name.trim().split("\\s+");
                    if (parts.length >= 2) {
                        String initials = String.valueOf(parts[0].charAt(0)) + parts[parts.length - 1].charAt(0);
                        binding.tvAvatarInitials.setText(initials.toUpperCase(Locale.getDefault()));
                    } else {
                        binding.tvAvatarInitials.setText(name.substring(0, Math.min(2, name.length())).toUpperCase(Locale.getDefault()));
                    }
                }
            }
        });

        // Tab counts
        viewModel.pendingCount.observe(getViewLifecycleOwner(), count -> {
            int val = count != null ? count : 0;
            binding.tvTabPendingTitle.setText(getString(R.string.landlord_apt_tab_pending_count, val));
            if (binding.tvNavAptBadge != null) {
                binding.tvNavAptBadge.setText(String.valueOf(val));
                binding.tvNavAptBadge.setVisibility(val > 0 ? View.VISIBLE : View.GONE);
            }
            binding.tvUrgentSubtitle.setText(getString(R.string.landlord_apt_urgent_subtitle, val));
        });

        viewModel.confirmedCount.observe(getViewLifecycleOwner(), count -> {
            int val = count != null ? count : 0;
            binding.tvTabConfirmedTitle.setText(getString(R.string.landlord_apt_tab_confirmed_count, val));
            binding.btnViewAllConfirmed.setText(getString(R.string.landlord_apt_view_all_confirmed, val));
            updateConfirmedPreviewVisibility();
        });

        viewModel.latestConfirmedAppointment.observe(getViewLifecycleOwner(), a -> {
            if (a != null) {
                binding.tvConfirmedFastName.setText(a.getTenantName() != null ? a.getTenantName() : "Khách xem phòng");
                binding.tvConfirmedFastDetail.setText((a.getAppointmentTime() != null ? a.getAppointmentTime() : "") + " • " + (a.getRoomTitle() != null ? a.getRoomTitle() : ""));
                String callPhone = a.getTenantPhone();
                binding.btnCallConfirmedFast.setOnClickListener(v -> dialPhoneNumber(callPhone));
            } else {
                binding.tvConfirmedFastName.setText("");
                binding.tvConfirmedFastDetail.setText("");
                binding.btnCallConfirmedFast.setOnClickListener(null);
            }
            updateConfirmedPreviewVisibility();
        });

        viewModel.cancelledCount.observe(getViewLifecycleOwner(), count -> {
            int val = count != null ? count : 0;
            binding.tvTabCancelledTitle.setText(getString(R.string.landlord_apt_tab_cancelled_count, val));
        });

        // Active filter tab styling
        viewModel.currentFilter.observe(getViewLifecycleOwner(), filter -> {
            updateTabStyles(filter);
        });

        // Appointments list
        viewModel.appointments.observe(getViewLifecycleOwner(), list -> {
            if (list == null || list.isEmpty()) {
                adapter.setData(null);
                binding.layoutEmptyState.setVisibility(View.VISIBLE);
                binding.rvAppointments.setVisibility(View.GONE);
            } else {
                binding.layoutEmptyState.setVisibility(View.GONE);
                binding.rvAppointments.setVisibility(View.VISIBLE);
                adapter.setData(list);
            }
        });

        // Status messages (consume sau khi hiển thị để tránh re-emit khi xoay máy)
        viewModel.statusMessage.observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
                viewModel.consumeStatusMessage();
            }
        });
    }

    private void updateTabStyles(String activeFilter) {
        int primaryBg = ContextCompat.getColor(requireContext(), R.color.primary);
        int surfaceBg = ContextCompat.getColor(requireContext(), R.color.surface_container);
        int textActive = ContextCompat.getColor(requireContext(), R.color.white);
        int textInactive = ContextCompat.getColor(requireContext(), R.color.text_secondary);

        boolean isPending = LandlordAppointmentsViewModel.FILTER_PENDING.equalsIgnoreCase(activeFilter);
        boolean isConfirmed = LandlordAppointmentsViewModel.FILTER_CONFIRMED.equalsIgnoreCase(activeFilter);
        boolean isCancelled = LandlordAppointmentsViewModel.FILTER_CANCELLED.equalsIgnoreCase(activeFilter);

        binding.tabPending.setCardBackgroundColor(isPending ? primaryBg : surfaceBg);
        binding.tvTabPendingTitle.setTextColor(isPending ? textActive : textInactive);

        binding.tabConfirmed.setCardBackgroundColor(isConfirmed ? primaryBg : surfaceBg);
        binding.tvTabConfirmedTitle.setTextColor(isConfirmed ? textActive : textInactive);

        binding.tabCancelled.setCardBackgroundColor(isCancelled ? primaryBg : surfaceBg);
        binding.tvTabCancelledTitle.setTextColor(isCancelled ? textActive : textInactive);

        // Hiển thị khung xem nhanh lịch đã xác nhận khi đang ở tab Chờ duyệt và thực sự có lịch confirmed sắp tới
        updateConfirmedPreviewVisibility();
    }

    private void updateConfirmedPreviewVisibility() {
        if (binding == null || viewModel == null) return;
        String currentFilter = viewModel.currentFilter.getValue();
        boolean isPending = LandlordAppointmentsViewModel.FILTER_PENDING.equalsIgnoreCase(currentFilter);
        boolean hasUpcomingConfirmed = viewModel.latestConfirmedAppointment.getValue() != null;
        binding.cardConfirmedFastItem.setVisibility(hasUpcomingConfirmed ? View.VISIBLE : View.GONE);
        binding.layoutConfirmedPreviewSection.setVisibility(isPending && hasUpcomingConfirmed ? View.VISIBLE : View.GONE);
    }

    private void dialPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            Toast.makeText(requireContext(), "Khách thuê chưa cập nhật số điện thoại", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + phoneNumber.trim()));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Không thể mở ứng dụng cuộc gọi", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendSmsToTenant(String phone, String tenantName, String roomCode, String dateTime) {
        if (phone == null || phone.trim().isEmpty()) {
            Toast.makeText(requireContext(), "Khách thuê chưa cập nhật số điện thoại", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("smsto:" + phone.trim()));
            String msg = "Chào bạn " + (tenantName != null ? tenantName : "") + ", mình là chủ trọ phòng "
                    + (roomCode != null ? roomCode : "") + " trên RentHub. Về lịch hẹn xem phòng lúc "
                    + (dateTime != null ? dateTime : "") + "...";
            intent.putExtra("sms_body", msg);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Không thể mở ứng dụng tin nhắn SMS", Toast.LENGTH_SHORT).show();
        }
    }

    private void showChatWithTenantDialog(Appointment appointment) {
        String tenantName = appointment.getTenantName() != null ? appointment.getTenantName() : "Khách thuê";
        String phone = appointment.getTenantPhone() != null ? appointment.getTenantPhone().trim() : "";
        String roomCode = appointment.getRoomCode() != null ? appointment.getRoomCode() : "phòng trọ";
        String dateTime = appointment.getDateTimeFormatted();
        String badge = appointment.getTenantVerifiedBadge();
        String tenantRow = (badge != null && !badge.trim().isEmpty()) ? (tenantName + " (" + badge + ")") : tenantName;

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("💬")
                .setTitle("Liên hệ với " + tenantName)
                .setSubtitle("Chọn kênh liên hệ thuận tiện nhất với khách thuê:")
                .addInfoRow("Khách thuê", tenantRow)
                .addInfoRow("Số điện thoại", !phone.isEmpty() ? phone : "Chưa cập nhật")
                .addInfoRow("Khung giờ hẹn", dateTime)
                .setPrimaryButton("✉️ Gửi tin nhắn SMS", dialog -> {
                    sendSmsToTenant(phone, tenantName, roomCode, dateTime);
                })
                .setNeutralButton("📞 Gọi điện thoại", dialog -> {
                    dialPhoneNumber(phone);
                })
                .setSecondaryButton("Đóng", null)
                .show();
    }

    private void showAppointmentDetailDialog(Appointment appointment) {
        String tenantName = appointment.getTenantName() != null ? appointment.getTenantName() : "Khách thuê";
        String phone = appointment.getTenantPhone() != null ? appointment.getTenantPhone().trim() : "";
        String roomCode = appointment.getRoomCode() != null && !appointment.getRoomCode().trim().isEmpty() ? appointment.getRoomCode() : "Phòng trọ";
        String dateTime = appointment.getDateTimeFormatted();
        String univ = appointment.getTenantSchool() != null && !appointment.getTenantSchool().isEmpty()
                ? appointment.getTenantSchool() : "";
        String note = appointment.getNote() != null && !appointment.getNote().isEmpty() ? appointment.getNote() : "Không có ghi chú thêm";
        String address = appointment.getRoomAddress() != null && !appointment.getRoomAddress().trim().isEmpty()
                ? appointment.getRoomAddress().trim() : "Cơ sở của bạn";
        String priceText = appointment.getRoomPriceText();
        if (priceText == null || priceText.trim().isEmpty()) {
            priceText = appointment.getRoomPrice() > 0
                    ? String.format(Locale.getDefault(), "%,.0f đ/tháng", appointment.getRoomPrice())
                    : "Đang cập nhật";
        }

        RentHubDialog.Builder detailBuilder = RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("📋")
                .setTitle("Chi tiết lịch hẹn " + appointment.getBookingCode())
                .setSubtitle("Lịch hẹn xem phòng " + roomCode + " tại " + address + ":")
                .addInfoRow("Khách xem", !univ.isEmpty() ? (tenantName + " • " + univ) : tenantName)
                .addInfoRow("Số điện thoại", !phone.isEmpty() ? phone : "Chưa cập nhật")
                .addInfoRow("Thời gian hẹn", dateTime, true)
                .addInfoRow("Phòng xem", roomCode + " - " + (appointment.getRoomTitle() != null ? appointment.getRoomTitle() : "Phòng trọ"))
                .addInfoRow("Giá thuê", priceText)
                .addInfoRow("Ghi chú của khách", note);

        if (!appointment.getCancelReason().isEmpty()) {
            detailBuilder.addInfoRow("Lý do hủy", appointment.getCancelReason(), true);
        }

        detailBuilder
                .setPrimaryButton("✉️ Nhắn tin SMS", dialog -> {
                    sendSmsToTenant(phone, tenantName, roomCode, dateTime);
                })
                .setNeutralButton("📞 Gọi trực tiếp", dialog -> {
                    dialPhoneNumber(phone);
                })
                .setSecondaryButton("Đóng", null)
                .show();
    }

    private void showConfirmBottomSheet(Appointment appointment, View confirmButton) {
        LandlordConfirmAppointmentBottomSheet sheet = LandlordConfirmAppointmentBottomSheet.newInstance(appointment);
        sheet.setOnAppointmentConfirmedListener(new LandlordConfirmAppointmentBottomSheet.OnAppointmentConfirmedListener() {
            @Override
            public void onAppointmentConfirmed(Appointment apt, String landlordNote) {
                if (!isAdded() || getContext() == null) return;
                viewModel.confirmAppointment(apt, landlordNote);
            }

            @Override
            public void onRejectOrReschedule(Appointment apt) {
                if (!isAdded() || getContext() == null) return;
                showRejectAppointmentDialog(apt);
            }
        });
        sheet.show(getChildFragmentManager(), "LandlordConfirmAppointmentBottomSheet");
    }

    private void showCompleteAppointmentDialog(Appointment appointment) {
        if (!isAdded() || getContext() == null || appointment == null) return;
        String code = appointment.getBookingCode() != null ? appointment.getBookingCode() : "";
        String tenantName = appointment.getTenantName() != null ? appointment.getTenantName() : "Khách thuê";
        String roomLabel = (!appointment.getRoomCode().isEmpty() ? appointment.getRoomCode() + " - " : "")
                + (appointment.getRoomTitle() != null ? appointment.getRoomTitle() : "Phòng trọ");

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_SUCCESS)
                .setIcon("✓")
                .setTitle("Xác nhận đã xem phòng xong?")
                .setSubtitle("Xác nhận khách " + tenantName + " đã hoàn thành buổi xem phòng trực tiếp. Hệ thống sẽ cập nhật trạng thái Realtime và mời khách gửi đánh giá thực tế.")
                .addInfoRow("Mã lịch hẹn", code, true)
                .addInfoRow("Phòng xem", roomLabel)
                .addInfoRow("Thời gian hẹn", appointment.getDateTimeFormatted())
                .setSecondaryButton("Để sau", null)
                .setPrimaryButton("Xác nhận đã xem", dialog -> viewModel.completeAppointment(appointment))
                .show();
    }

    private void navigateToConfirmRental(Appointment appointment) {
        if (!isAdded() || getView() == null || appointment == null) return;
        Bundle bundle = new Bundle();
        if (appointment.getRoomId() != null && !appointment.getRoomId().trim().isEmpty()) {
            bundle.putString(com.project.homefinder.feature.landlord.rooms.LandlordRoomsFragment.ARG_PREFILL_RENTAL_ROOM_ID,
                    appointment.getRoomId().trim());
        }
        if (appointment.getTenantId() != null && !appointment.getTenantId().trim().isEmpty()) {
            bundle.putString(com.project.homefinder.feature.landlord.rooms.LandlordRoomsFragment.ARG_PREFILL_TENANT_ID,
                    appointment.getTenantId().trim());
        }
        if (appointment.getTenantName() != null) {
            bundle.putString(com.project.homefinder.feature.landlord.rooms.LandlordRoomsFragment.ARG_PREFILL_TENANT_NAME,
                    appointment.getTenantName().trim());
        }
        if (appointment.getTenantPhone() != null) {
            bundle.putString(com.project.homefinder.feature.landlord.rooms.LandlordRoomsFragment.ARG_PREFILL_TENANT_PHONE,
                    appointment.getTenantPhone().trim());
        }
        try {
            Navigation.findNavController(requireView())
                    .navigate(R.id.action_landlord_appointments_to_rooms, bundle);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Không thể chuyển sang màn hình Phòng Của Tôi", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRejectAppointmentDialog(Appointment appointment) {
        if (!isAdded() || getContext() == null || appointment == null) return;
        String tenantName = appointment.getTenantName() != null ? appointment.getTenantName() : "Khách thuê";
        String code = appointment.getBookingCode() != null ? appointment.getBookingCode() : "";
        String roomLabel = (!appointment.getRoomCode().isEmpty() ? appointment.getRoomCode() + " - " : "")
                + (appointment.getRoomTitle() != null ? appointment.getRoomTitle() : "Phòng trọ");
        android.widget.EditText etReason = buildReasonInput("Nhập lý do từ chối (tối thiểu 5 ký tự)...");

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_WARNING)
                .setIcon("✕")
                .setTitle("Từ chối lịch hẹn xem phòng")
                .setSubtitle("Bạn muốn từ chối lịch hẹn " + code + " của bạn " + tenantName + "?")
                .addInfoRow("Thời gian khách hẹn", appointment.getDateTimeFormatted())
                .addInfoRow("Phòng xem", roomLabel)
                .setCustomView(etReason)
                .setAutoDismissPrimary(false)
                .setPrimaryButton("Xác nhận từ chối", dialog -> {
                    String reason = etReason.getText() != null ? etReason.getText().toString().trim() : "";
                    if (reason.length() < Appointment.MIN_CANCEL_REASON_LENGTH) {
                        etReason.setError("Vui lòng nhập lý do từ chối tối thiểu " + Appointment.MIN_CANCEL_REASON_LENGTH + " ký tự");
                        etReason.requestFocus();
                        return;
                    }
                    dialog.dismiss();
                    viewModel.cancelAppointment(appointment, reason);
                })
                .setSecondaryButton("Giữ lại lịch", null)
                .show();
    }

    private void showRequestCancelConfirmedDialog(Appointment appointment) {
        if (!isAdded() || getContext() == null || appointment == null) return;
        String code = appointment.getBookingCode() != null ? appointment.getBookingCode() : "";
        String tenantName = appointment.getTenantName() != null ? appointment.getTenantName() : "Khách thuê";
        String roomLabel = (!appointment.getRoomCode().isEmpty() ? appointment.getRoomCode() + " - " : "")
                + (appointment.getRoomTitle() != null ? appointment.getRoomTitle() : "Phòng trọ");
        long now = System.currentTimeMillis();

        // Kiểm tra điều kiện thời gian cho phép hủy (>= 2 giờ trước giờ hẹn)
        if (!appointment.isWithinCancellationWindow(now)) {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_WARNING)
                    .setIcon("⏰")
                    .setTitle("Đã quá thời hạn hủy lịch")
                    .setSubtitle(appointment.getCancellationWindowViolationMessage(now))
                    .addInfoRow("Mã lịch hẹn", code, true)
                    .addInfoRow("Khách thuê", tenantName)
                    .addInfoRow("Thời gian hẹn", appointment.getDateTimeFormatted())
                    .setSecondaryButton("Đóng", null)
                    .setPrimaryButton("📞 Gọi cho khách", dialog -> dialPhoneNumber(appointment.getTenantPhone()))
                    .show();
            return;
        }

        android.widget.EditText etReason = buildReasonInput("Nhập lý do yêu cầu hủy lịch (tối thiểu 5 ký tự)...");

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_DANGER)
                .setIcon("🗓️")
                .setTitle("Yêu cầu hủy lịch đã xác nhận")
                .setSubtitle("Lịch hẹn đã chốt với " + tenantName + ". Yêu cầu hủy cần ghi rõ lý do và chờ khách thuê xác nhận.")
                .addInfoRow("Mã lịch hẹn", code, true)
                .addInfoRow("Phòng xem", roomLabel)
                .addInfoRow("Thời gian hẹn", appointment.getDateTimeFormatted())
                .setNoticeBanner("⏱️ Chỉ hỗ trợ gửi yêu cầu hủy trước giờ hẹn tối thiểu " + Appointment.CANCEL_DEADLINE_HOURS + " giờ.")
                .setCustomView(etReason)
                .setAutoDismissPrimary(false)
                .setSecondaryButton("Giữ lịch", null)
                .setPrimaryButton("Gửi yêu cầu hủy", dialog -> {
                    String reason = etReason.getText() != null ? etReason.getText().toString().trim() : "";
                    if (reason.length() < Appointment.MIN_CANCEL_REASON_LENGTH) {
                        etReason.setError("Vui lòng nhập lý do hủy tối thiểu " + Appointment.MIN_CANCEL_REASON_LENGTH + " ký tự");
                        etReason.requestFocus();
                        return;
                    }
                    dialog.dismiss();
                    viewModel.requestCancelConfirmedAppointment(appointment, reason);
                })
                .show();
    }

    private void showApproveCancelRequestDialog(Appointment appointment) {
        if (!isAdded() || getContext() == null || appointment == null) return;
        String code = appointment.getBookingCode() != null ? appointment.getBookingCode() : "";
        String tenantName = appointment.getTenantName() != null ? appointment.getTenantName() : "Khách thuê";
        String reason = appointment.getCancelReason();

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_DANGER)
                .setIcon("✓")
                .setTitle("Đồng ý yêu cầu hủy lịch?")
                .setSubtitle("Khách " + tenantName + " đã gửi yêu cầu hủy lịch hẹn này. Xác nhận đồng ý sẽ chuyển lịch sang trạng thái Đã hủy.")
                .addInfoRow("Mã lịch hẹn", code, true)
                .addInfoRow("Thời gian hẹn", appointment.getDateTimeFormatted())
                .addInfoRow("Lý do từ khách", reason.isEmpty() ? "Không có" : reason, true)
                .setSecondaryButton("Quay lại", null)
                .setPrimaryButton("Đồng ý hủy lịch", dialog -> viewModel.respondToCancelRequest(appointment, true))
                .show();
    }

    private void showRejectOrWithdrawCancelRequestDialog(Appointment appointment) {
        if (!isAdded() || getContext() == null || appointment == null) return;
        String code = appointment.getBookingCode() != null ? appointment.getBookingCode() : "";
        String tenantName = appointment.getTenantName() != null ? appointment.getTenantName() : "Khách thuê";
        boolean isWithdraw = appointment.isCancelRequestedBy(Appointment.ROLE_LANDLORD);

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🔄")
                .setTitle(isWithdraw ? "Rút lại yêu cầu hủy?" : "Từ chối hủy & giữ lịch hẹn?")
                .setSubtitle(isWithdraw
                        ? "Bạn muốn rút lại yêu cầu hủy và tiếp tục đón khách " + tenantName + " theo lịch đã hẹn?"
                        : "Bạn muốn từ chối yêu cầu hủy của " + tenantName + " và giữ nguyên buổi hẹn xem phòng này?")
                .addInfoRow("Mã lịch hẹn", code, true)
                .addInfoRow("Thời gian hẹn", appointment.getDateTimeFormatted())
                .setSecondaryButton("Đóng", null)
                .setPrimaryButton(isWithdraw ? "Rút yêu cầu" : "Giữ lịch hẹn",
                        dialog -> viewModel.respondToCancelRequest(appointment, false))
                .show();
    }

    private android.widget.EditText buildReasonInput(String hint) {
        android.widget.EditText et = new android.widget.EditText(requireContext());
        et.setHint(hint);
        et.setMinLines(2);
        et.setMaxLines(4);
        et.setTextSize(13f);
        et.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        et.setHintTextColor(ContextCompat.getColor(requireContext(), R.color.text_hint));
        int pad = (int) (12 * getResources().getDisplayMetrics().density);
        et.setPadding(pad, pad, pad, pad);
        et.setBackgroundResource(R.drawable.bg_pill_search_tag);
        return et;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.loadAppointments();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (adapter != null) {
            adapter.setOnAppointmentActionListener(null);
        }
        if (binding != null && binding.rvAppointments != null) {
            binding.rvAppointments.setAdapter(null);
        }
        binding = null;
    }
}
