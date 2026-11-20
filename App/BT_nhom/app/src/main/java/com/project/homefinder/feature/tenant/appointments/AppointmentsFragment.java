package com.project.homefinder.feature.tenant.appointments;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseFragment;
import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.data.repository.RoomRepository;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.databinding.FragmentAppointmentsBinding;
import com.project.homefinder.feature.tenant.detail.RoomDetailFragment;
import com.project.homefinder.feature.tenant.map.MapSearchFragment;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AppointmentsFragment extends BaseFragment<FragmentAppointmentsBinding> {

    @Inject
    AuthRepository authRepository;

    @Inject
    RoomRepository roomRepository;

    private AppointmentsViewModel viewModel;
    private AppointmentAdapter adapter;
    private boolean isRedirecting = false;

    @Override
    protected FragmentAppointmentsBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FragmentAppointmentsBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        viewModel = new ViewModelProvider(this).get(AppointmentsViewModel.class);

        // Role-Guard: Tự động chuyển hướng chính xác nếu vai trò là Chủ trọ (Landlord)
        User user = authRepository != null ? authRepository.getCurrentUserSession() : null;
        if (com.project.homefinder.feature.auth.login.LoginFragment.isLandlordUser(user)) {
            try {
                isRedirecting = true;
                Navigation.findNavController(requireView()).navigate(R.id.action_appointments_to_landlord_appointments);
                return;
            } catch (Exception ignored) {}
        }

        setupRecyclerView();
    }

    private void setupRecyclerView() {
        adapter = new AppointmentAdapter();
        binding.rvAppointments.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvAppointments.setAdapter(adapter);

        adapter.setOnAppointmentActionListener(new AppointmentAdapter.OnAppointmentActionListener() {
            @Override
            public void onRoomClick(Appointment appointment) {
                openRoomDetail(appointment);
            }

            @Override
            public void onCancelClick(Appointment appointment) {
                confirmCancelAppointment(appointment);
            }

            @Override
            public void onCallClick(Appointment appointment) {
                makePhoneCall(appointment.getLandlordPhone());
            }

            @Override
            public void onLocationClick(Appointment appointment) {
                openMapWithAppointment(appointment);
            }

            @Override
            public void onDetailClick(Appointment appointment) {
                showAppointmentDetailDialog(appointment);
            }
        });
    }

    @Override
    protected void initListener() {
        if (isRedirecting) return;

        // Tab clicks
        binding.tabPending.setOnClickListener(v -> viewModel.setFilterTab(Appointment.STATUS_PENDING));
        binding.tabConfirmed.setOnClickListener(v -> viewModel.setFilterTab(Appointment.STATUS_CONFIRMED));
        binding.tabCancelled.setOnClickListener(v -> viewModel.setFilterTab(Appointment.STATUS_CANCELLED));

        // Nút trong Empty State
        binding.btnEmptyAction.setOnClickListener(v -> {
            String currentTab = viewModel.activeTab.getValue();
            if (Appointment.STATUS_CANCELLED.equalsIgnoreCase(currentTab)) {
                viewModel.setFilterTab(Appointment.STATUS_PENDING);
            } else {
                navigate(R.id.action_appointments_to_home);
            }
        });

        // Header buttons
        binding.btnHeaderNotification.setOnClickListener(v -> navigate(R.id.action_appointments_to_notifications));
        binding.btnHeaderCalendar.setOnClickListener(v -> showToast("Đang đồng bộ với lịch Google Calendar của bạn."));
        binding.btnHeaderProfile.setOnClickListener(v -> openProfileBasedOnRole());

        // Bottom Navigation Bar
        setupBottomNavListeners();
    }

    private void openProfileBasedOnRole() {
        User user = authRepository != null ? authRepository.getCurrentUserSession() : null;
        if (com.project.homefinder.feature.auth.login.LoginFragment.isLandlordUser(user)) {
            navigate(R.id.action_appointments_to_landlord_profile);
        } else {
            navigate(R.id.action_appointments_to_profile);
        }
    }

    private void setupBottomNavListeners() {
        binding.navTabHome.setOnClickListener(v -> navigate(R.id.action_appointments_to_home));
        binding.navTabFavorite.setOnClickListener(v -> navigate(R.id.action_appointments_to_favorites));
        binding.navTabMap.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putBoolean(MapSearchFragment.ARG_NEARBY_ROOMS_MODE, true);
            navigate(R.id.action_appointments_to_map, bundle);
        });
        binding.navTabCalendar.setOnClickListener(v -> {
            // Đang ở Tab Lịch hẹn
            binding.nestedScrollView.smoothScrollTo(0, 0);
        });
        binding.navTabProfile.setOnClickListener(v -> openProfileBasedOnRole());
    }

    @Override
    protected void initData() {
        if (isRedirecting || viewModel == null) return;

        viewModel.appointments.observe(getViewLifecycleOwner(), list -> {
            if (list == null || list.isEmpty()) {
                binding.rvAppointments.setVisibility(View.GONE);
                binding.layoutEmptyState.setVisibility(View.VISIBLE);
                updateEmptyStateMessage(viewModel.activeTab.getValue());
            } else {
                binding.rvAppointments.setVisibility(View.VISIBLE);
                binding.layoutEmptyState.setVisibility(View.GONE);
                adapter.setData(list);
            }
        });

        viewModel.activeTab.observe(getViewLifecycleOwner(), this::updateTabsVisual);

        viewModel.pendingCount.observe(getViewLifecycleOwner(), count -> {
            binding.tvTabPendingBadge.setText(String.valueOf(count));
        });

        viewModel.confirmedCount.observe(getViewLifecycleOwner(), count -> {
            binding.tvTabConfirmedBadge.setText(String.valueOf(count));
        });

        viewModel.cancelledCount.observe(getViewLifecycleOwner(), count -> {
            binding.tvTabCancelledBadge.setText(String.valueOf(count));
        });

        viewModel.loadAppointments();
    }

    private void updateTabsVisual(String activeTab) {
        if (activeTab == null) activeTab = Appointment.STATUS_PENDING;

        styleTab(binding.tabPending, binding.tvTabPendingTitle, binding.tvTabPendingBadge,
                Appointment.STATUS_PENDING.equalsIgnoreCase(activeTab));

        styleTab(binding.tabConfirmed, binding.tvTabConfirmedTitle, binding.tvTabConfirmedBadge,
                Appointment.STATUS_CONFIRMED.equalsIgnoreCase(activeTab));

        styleTab(binding.tabCancelled, binding.tvTabCancelledTitle, binding.tvTabCancelledBadge,
                Appointment.STATUS_CANCELLED.equalsIgnoreCase(activeTab));
    }

    private void styleTab(LinearLayout tabLayout, TextView title, TextView badge, boolean isActive) {
        if (isActive) {
            tabLayout.setBackgroundResource(R.drawable.bg_map_pin_active);
            title.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            badge.setBackgroundResource(R.drawable.bg_badge_pill);
            badge.getBackground().setTint(Color.parseColor("#33FFFFFF"));
            badge.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            tabLayout.setElevation(4f);
        } else {
            tabLayout.setBackgroundResource(R.drawable.bg_pill_search_tag);
            title.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            badge.setBackgroundResource(R.drawable.bg_badge_pill);
            badge.getBackground().setTint(ContextCompat.getColor(requireContext(), R.color.surface_container));
            badge.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            tabLayout.setElevation(0f);
        }
    }

    private void updateEmptyStateMessage(String currentTab) {
        if (Appointment.STATUS_CANCELLED.equalsIgnoreCase(currentTab)) {
            binding.tvEmptyTitle.setText(R.string.apt_empty_cancelled_title);
            binding.tvEmptySubtitle.setText(R.string.apt_empty_cancelled_desc);
            binding.btnEmptyAction.setText(R.string.apt_btn_view_pending);
        } else if (Appointment.STATUS_CONFIRMED.equalsIgnoreCase(currentTab)) {
            binding.tvEmptyTitle.setText(R.string.apt_empty_confirmed_title);
            binding.tvEmptySubtitle.setText(R.string.apt_empty_confirmed_desc);
            binding.btnEmptyAction.setText(R.string.apt_btn_explore_rooms);
        } else {
            binding.tvEmptyTitle.setText(R.string.apt_empty_pending_title);
            binding.tvEmptySubtitle.setText(R.string.apt_empty_pending_desc);
            binding.btnEmptyAction.setText(R.string.apt_btn_find_room);
        }
    }

    private void confirmCancelAppointment(Appointment appointment) {
        if (!isAdded() || getContext() == null) return;
        String shortCode = RentHubDialog.formatShortCode(appointment.getBookingCode());

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_DANGER)
                .setIcon("🗓️")
                .setTitle("Hủy lịch hẹn xem phòng?")
                .setSubtitle("Bạn có chắc chắn muốn hủy lịch hẹn này không? Chủ trọ sẽ nhận được thông báo hủy lịch.")
                .addInfoRow("Mã lịch hẹn", shortCode, true)
                .addInfoRow("Phòng trọ", appointment.getRoomTitle())
                .addInfoRow("Thời gian", appointment.getDateTimeFormatted())
                .setSecondaryButton("Giữ lịch", null)
                .setPrimaryButton("Hủy lịch hẹn", dialog -> {
                    String id = appointment.getId() != null ? appointment.getId() : appointment.getBookingCode();
                    viewModel.cancelAppointment(id);
                    if (isAdded() && getContext() != null) {
                        com.project.homefinder.core.util.NotificationHelper.addNotification(
                                requireContext(),
                                "📅 Đã hủy lịch hẹn " + shortCode,
                                "Bạn đã hủy lịch hẹn xem phòng tại '" + appointment.getRoomTitle() + "'."
                        );
                        com.project.homefinder.core.util.NotificationHelper.sendRealtimeNotification(
                                requireContext(),
                                "LANDLORD",
                                appointment.getLandlordId(),
                                "⚠️ Khách hủy lịch hẹn xem phòng",
                                "Khách " + (appointment.getTenantName() != null ? appointment.getTenantName() : "thuê") + " vừa hủy lịch hẹn xem phòng " + appointment.getRoomTitle() + " (" + appointment.getDateTimeFormatted() + ").",
                                "appointment"
                        );
                        if (binding != null) {
                            com.project.homefinder.core.util.NotificationHelper.updateBadgeDot(requireContext(), binding.viewNotificationDot);
                        }
                    }
                    showToast("Đã hủy lịch hẹn " + shortCode);
                })
                .show();
    }

    private void makePhoneCall(String phone) {
        if (phone == null || phone.isEmpty()) {
            showToast("Số điện thoại không khả dụng");
            return;
        }
        Intent callIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
        startActivity(callIntent);
    }

    private void openMapWithAppointment(Appointment appointment) {
        Bundle bundle = new Bundle();
        bundle.putString(MapSearchFragment.ARG_KEYWORD, appointment.getRoomAddress());
        navigate(R.id.action_appointments_to_map, bundle);
    }

    private void showAppointmentDetailDialog(Appointment appointment) {
        if (!isAdded() || getContext() == null) return;
        String note = (appointment.getNote() != null && !appointment.getNote().isEmpty())
                ? appointment.getNote()
                : "Không có ghi chú thêm";
        boolean isConfirmed = "confirmed".equalsIgnoreCase(appointment.getStatus());
        boolean isCancelled = "cancelled".equalsIgnoreCase(appointment.getStatus());
        String statusText = isConfirmed ? "Đã xác nhận ✓" : (isCancelled ? "Đã hủy" : "Đang chờ duyệt");

        RentHubDialog.builder(requireContext())
                .setTheme(isConfirmed ? RentHubDialog.THEME_SUCCESS : RentHubDialog.THEME_PRIMARY)
                .setIcon("📅")
                .setTitle("Chi tiết lịch hẹn")
                .setSubtitle("Thông tin chi tiết buổi hẹn xem phòng trực tiếp cùng chủ trọ.")
                .addInfoRow("Mã lịch hẹn", RentHubDialog.formatShortCode(appointment.getBookingCode()), true)
                .addInfoRow("Trạng thái", statusText, true)
                .addInfoRow("Phòng trọ", appointment.getRoomTitle())
                .addInfoRow("Thời gian", appointment.getDateTimeFormatted())
                .addInfoRow("Chủ nhà", appointment.getLandlordName() + " • " + appointment.getLandlordPhone())
                .addInfoRow("Ghi chú", note)
                .setSecondaryButton("Đóng", null)
                .setPrimaryButton("📞 Gọi chủ nhà", dialog -> makePhoneCall(appointment.getLandlordPhone()))
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isAdded() && getContext() != null && binding != null) {
            com.project.homefinder.core.util.NotificationHelper.updateBadgeDot(requireContext(), binding.viewNotificationDot);
        }
        if (viewModel != null) {
            viewModel.loadAppointments();
        }
    }

    private void openRoomDetail(Appointment appointment) {
        roomRepository.getAllRooms(new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                navigateToRoomDetail(appointment, result);
            }

            @Override
            public void onError(String errorMessage) {
                navigateToRoomDetail(appointment, null);
            }
        });
    }

    private void navigateToRoomDetail(Appointment appointment, List<Room> rooms) {
        if (!isAdded() || getView() == null) return;
        Room targetRoom = null;
        if (rooms != null) {
            for (Room r : rooms) {
                if (r.getId() != null && r.getId().equals(appointment.getRoomId())) {
                    targetRoom = r;
                    break;
                }
            }
        }
        if (targetRoom == null) {
            targetRoom = new Room();
            targetRoom.setId(appointment.getRoomId());
            targetRoom.setTitle(appointment.getRoomTitle());
            targetRoom.setAddress(appointment.getRoomAddress());
            targetRoom.setPrice(appointment.getRoomPrice());
            targetRoom.setImageUrl(appointment.getRoomImageUrl());
            targetRoom.setLandlordName(appointment.getLandlordName());
            targetRoom.setLandlordPhone(appointment.getLandlordPhone());
        }

        Bundle bundle = new Bundle();
        bundle.putSerializable(RoomDetailFragment.ARG_ROOM, targetRoom);
        navigate(R.id.action_appointments_to_room_detail, bundle);
    }

    private void showAccountDialog() {
        if (!isAdded() || getContext() == null) return;
        User user = authRepository.getCurrentUserSession();
        String name = (user != null && user.getFullName() != null) ? user.getFullName() : "Người dùng RentHub";
        String email = (user != null && user.getEmail() != null) ? user.getEmail() : "";
        String role = (user != null && user.getRole() != null) ? user.getRole() : User.ROLE_TENANT;

        String roleName = User.ROLE_LANDLORD.equals(role) ? "Chủ cho thuê phòng" : "Khách tìm thuê phòng";

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("👤")
                .setTitle("Tài khoản của bạn")
                .addInfoRow("Họ và tên", name)
                .addInfoRow("Email", email)
                .addInfoRow("Vai trò", roleName, true)
                .setSecondaryButton("Đóng", null)
                .setPrimaryDanger(true)
                .setPrimaryButton("Đăng xuất", dialog -> {
                    authRepository.logout();
                    showToast("Đã đăng xuất tài khoản thành công!");
                    navigate(R.id.action_appointments_to_login);
                })
                .show();
    }
}
