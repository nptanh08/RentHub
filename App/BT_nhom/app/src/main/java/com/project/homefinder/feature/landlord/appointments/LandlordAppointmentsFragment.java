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
            public void onRejectAppointment(Appointment appointment) {
                showRejectAppointmentDialog(appointment);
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
            binding.cardConfirmedFastItem.setVisibility(val > 0 ? View.VISIBLE : View.GONE);
            String currentFilter = viewModel.currentFilter.getValue();
            boolean isPending = LandlordAppointmentsViewModel.FILTER_PENDING.equalsIgnoreCase(currentFilter);
            binding.layoutConfirmedPreviewSection.setVisibility(isPending && val > 0 ? View.VISIBLE : View.GONE);
        });

        viewModel.latestConfirmedAppointment.observe(getViewLifecycleOwner(), a -> {
            if (a != null) {
                binding.tvConfirmedFastName.setText(a.getTenantName() != null ? a.getTenantName() : "Khách xem phòng");
                binding.tvConfirmedFastDetail.setText((a.getAppointmentTime() != null ? a.getAppointmentTime() : "") + " • " + (a.getRoomTitle() != null ? a.getRoomTitle() : ""));
                String callPhone = a.getTenantPhone();
                binding.btnCallConfirmedFast.setOnClickListener(v -> dialPhoneNumber(callPhone));
            }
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

        // Status messages
        viewModel.statusMessage.observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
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

        // Hiển thị khung xem nhanh lịch đã xác nhận khi đang ở tab Chờ duyệt và thực tế có lịch hẹn đã xác nhận
        Integer confCount = viewModel.confirmedCount.getValue();
        boolean hasConfirmed = confCount != null && confCount > 0;
        binding.layoutConfirmedPreviewSection.setVisibility(isPending && hasConfirmed ? View.VISIBLE : View.GONE);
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

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("📋")
                .setTitle("Chi tiết lịch hẹn " + appointment.getBookingCode())
                .setSubtitle("Lịch hẹn xem phòng " + roomCode + " tại " + address + ":")
                .addInfoRow("Khách xem", !univ.isEmpty() ? (tenantName + " • " + univ) : tenantName)
                .addInfoRow("Số điện thoại", !phone.isEmpty() ? phone : "Chưa cập nhật")
                .addInfoRow("Thời gian hẹn", dateTime, true)
                .addInfoRow("Phòng xem", roomCode + " - " + (appointment.getRoomTitle() != null ? appointment.getRoomTitle() : "Phòng trọ"))
                .addInfoRow("Giá thuê", priceText)
                .addInfoRow("Ghi chú của khách", note)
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
                if (confirmButton instanceof com.google.android.material.button.MaterialButton) {
                    ((com.google.android.material.button.MaterialButton) confirmButton)
                            .setText(R.string.landlord_apt_btn_confirmed_state);
                    confirmButton.setBackgroundTintList(
                            ContextCompat.getColorStateList(requireContext(), R.color.status_available));
                    confirmButton.setEnabled(false);
                }
                viewModel.confirmAppointment(apt.getId() != null ? apt.getId() : apt.getBookingCode());
                
                // 1. Thông báo cho Chủ trọ trên máy này
                com.project.homefinder.core.util.NotificationHelper.addNotification(
                        requireContext(),
                        "✅ Lịch hẹn xem phòng đã duyệt",
                        "Bạn đã duyệt lịch hẹn #" + apt.getBookingCode() + " với khách " + apt.getTenantName() + " (" + apt.getDateTimeFormatted() + ").",
                        true
                );

                // 2. Bắn thông báo Realtime qua Firebase Firestore sang cho Khách thuê (Pixel 7 / thiết bị khác)
                String noteMsg = (landlordNote != null && !landlordNote.trim().isEmpty())
                        ? " Lời nhắn từ chủ trọ: \"" + landlordNote.trim() + "\""
                        : " Chủ nhà đã sẵn sàng đón tiếp bạn theo đúng lịch hẹn.";
                com.project.homefinder.core.util.NotificationHelper.sendRealtimeNotification(
                        requireContext(),
                        "TENANT",
                        apt.getTenantId(),
                        "🎉 Chủ nhà đã xác nhận lịch hẹn của bạn!",
                        "Lịch xem phòng #" + apt.getBookingCode() + " lúc " + apt.getDateTimeFormatted() + " đã được chủ trọ duyệt thành công." + noteMsg,
                        "appointment"
                );
                Toast.makeText(requireContext(),
                        "Đã xác nhận lịch hẹn " + apt.getBookingCode() + " của bạn " + apt.getTenantName() + "!",
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onRejectOrReschedule(Appointment apt) {
                if (!isAdded() || getContext() == null) return;
                showRejectAppointmentDialog(apt);
            }
        });
        sheet.show(getChildFragmentManager(), "LandlordConfirmAppointmentBottomSheet");
    }

    private void showRejectAppointmentDialog(Appointment appointment) {
        String tenantName = appointment.getTenantName() != null ? appointment.getTenantName() : "Khách thuê";
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_WARNING)
                .setIcon("✕")
                .setTitle("Từ chối lịch hẹn xem phòng")
                .setSubtitle("Bạn muốn từ chối lịch hẹn " + appointment.getBookingCode() + " của bạn " + tenantName + "?")
                .addInfoRow("Thời gian khách hẹn", appointment.getDateTimeFormatted())
                .addInfoRow("Phòng xem", appointment.getRoomCode() + " - " + appointment.getRoomTitle())
                .setPrimaryButton("Xác nhận từ chối", dialog -> {
                    viewModel.cancelAppointment(
                            appointment.getId() != null ? appointment.getId() : appointment.getBookingCode(),
                            "Bận khung giờ hẹn");
                    com.project.homefinder.core.util.NotificationHelper.sendRealtimeNotification(
                            requireContext(),
                            "TENANT",
                            appointment.getTenantId(),
                            "❌ Lịch hẹn xem phòng đã bị từ chối",
                            "Chủ trọ đã từ chối lịch hẹn " + appointment.getBookingCode() + " (" + appointment.getDateTimeFormatted() + "). Vui lòng chọn khung giờ khác.",
                            "appointment"
                    );
                    com.project.homefinder.core.util.NotificationHelper.addNotification(
                            requireContext(),
                            "❌ Đã từ chối lịch hẹn " + appointment.getBookingCode(),
                            "Bạn đã từ chối lịch xem phòng của khách " + tenantName + ".",
                            true
                    );
                })
                .setSecondaryButton("Giữ lại lịch", null)
                .show();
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
