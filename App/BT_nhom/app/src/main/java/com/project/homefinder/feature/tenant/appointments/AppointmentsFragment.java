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
            public void onRequestCancelClick(Appointment appointment) {
                showRequestCancelConfirmedDialog(appointment);
            }

            @Override
            public void onApproveCancelRequestClick(Appointment appointment) {
                showApproveCancelRequestDialog(appointment);
            }

            @Override
            public void onRejectCancelRequestClick(Appointment appointment) {
                showRejectOrWithdrawCancelRequestDialog(appointment);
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

            @Override
            public void onReviewRoomClick(Appointment appointment) {
                openRoomDetail(appointment, true);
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
                adapter.setData(null);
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

        viewModel.errorMessage.observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.trim().isEmpty()) {
                showToast(error);
                viewModel.consumeErrorMessage();
            }
        });

        viewModel.successMessage.observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.trim().isEmpty()) {
                showToast(msg);
                if (binding != null && isAdded() && getContext() != null) {
                    com.project.homefinder.core.util.NotificationHelper.updateBadgeDot(requireContext(), binding.viewNotificationDot);
                }
                viewModel.consumeSuccessMessage();
            }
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
                    if (appointment.getId() == null || appointment.getId().trim().isEmpty()) {
                        showToast("Không tìm thấy mã định danh lịch hẹn.");
                        return;
                    }
                    viewModel.cancelAppointment(appointment.getId());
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

    private void showRequestCancelConfirmedDialog(Appointment appointment) {
        if (!isAdded() || getContext() == null || appointment == null) return;
        String shortCode = RentHubDialog.formatShortCode(appointment.getBookingCode());
        long now = System.currentTimeMillis();

        // Kiểm tra điều kiện thời gian cho phép hủy (>= 2 giờ trước giờ hẹn)
        if (!appointment.isWithinCancellationWindow(now)) {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_WARNING)
                    .setIcon("⏰")
                    .setTitle("Đã quá thời hạn hủy lịch")
                    .setSubtitle(appointment.getCancellationWindowViolationMessage(now))
                    .addInfoRow("Mã lịch hẹn", shortCode, true)
                    .addInfoRow("Thời gian hẹn", appointment.getDateTimeFormatted())
                    .setSecondaryButton("Đóng", null)
                    .setPrimaryButton("📞 Gọi chủ nhà", dialog -> makePhoneCall(appointment.getLandlordPhone()))
                    .show();
            return;
        }

        android.widget.EditText etReason = buildReasonInput("Nhập lý do yêu cầu hủy lịch (tối thiểu 5 ký tự)...");

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_DANGER)
                .setIcon("🗓️")
                .setTitle("Yêu cầu hủy lịch đã xác nhận")
                .setSubtitle("Lịch hẹn đã được chốt. Yêu cầu hủy cần ghi rõ lý do và chờ chủ nhà xác nhận đồng ý.")
                .addInfoRow("Mã lịch hẹn", shortCode, true)
                .addInfoRow("Phòng trọ", appointment.getRoomTitle())
                .addInfoRow("Thời gian", appointment.getDateTimeFormatted())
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
        String shortCode = RentHubDialog.formatShortCode(appointment.getBookingCode());
        String reason = appointment.getCancelReason();

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_DANGER)
                .setIcon("✓")
                .setTitle("Đồng ý hủy lịch hẹn?")
                .setSubtitle("Chủ nhà đã gửi yêu cầu hủy lịch hẹn này. Khi bạn đồng ý, lịch hẹn sẽ chuyển sang trạng thái Đã hủy.")
                .addInfoRow("Mã lịch hẹn", shortCode, true)
                .addInfoRow("Thời gian", appointment.getDateTimeFormatted())
                .addInfoRow("Lý do từ chủ nhà", reason.isEmpty() ? "Không có" : reason, true)
                .setSecondaryButton("Quay lại", null)
                .setPrimaryButton("Đồng ý hủy", dialog -> viewModel.respondToCancelRequest(appointment, true))
                .show();
    }

    private void showRejectOrWithdrawCancelRequestDialog(Appointment appointment) {
        if (!isAdded() || getContext() == null || appointment == null) return;
        String shortCode = RentHubDialog.formatShortCode(appointment.getBookingCode());
        boolean isWithdraw = appointment.isCancelRequestedBy(Appointment.ROLE_TENANT);

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🔄")
                .setTitle(isWithdraw ? "Rút lại yêu cầu hủy?" : "Từ chối hủy & giữ lịch hẹn?")
                .setSubtitle(isWithdraw
                        ? "Bạn muốn rút lại yêu cầu hủy và tiếp tục giữ lịch hẹn đã xác nhận này?"
                        : "Bạn muốn từ chối yêu cầu hủy của chủ nhà và giữ nguyên buổi hẹn xem phòng này?")
                .addInfoRow("Mã lịch hẹn", shortCode, true)
                .addInfoRow("Thời gian", appointment.getDateTimeFormatted())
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
        et.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));
        et.setHintTextColor(ContextCompat.getColor(requireContext(), R.color.text_hint));
        int pad = (int) (12 * getResources().getDisplayMetrics().density);
        et.setPadding(pad, pad, pad, pad);
        et.setBackgroundResource(R.drawable.bg_pill_search_tag);
        return et;
    }

    private void showAppointmentDetailDialog(Appointment appointment) {
        if (!isAdded() || getContext() == null) return;
        String note = (appointment.getNote() != null && !appointment.getNote().isEmpty())
                ? appointment.getNote()
                : "Không có ghi chú thêm";
        boolean isConfirmed = Appointment.STATUS_CONFIRMED.equalsIgnoreCase(appointment.getStatus());
        boolean isCompleted = Appointment.STATUS_COMPLETED.equalsIgnoreCase(appointment.getStatus());
        boolean isCancelRequested = Appointment.STATUS_CANCEL_REQUESTED.equalsIgnoreCase(appointment.getStatus());
        boolean isCancelled = Appointment.STATUS_CANCELLED.equalsIgnoreCase(appointment.getStatus());
        String statusText = isCompleted ? "Đã hoàn thành xem phòng ✓"
                : (isConfirmed ? "Đã xác nhận ✓"
                : (isCancelRequested ? "Chờ xác nhận hủy ⏳"
                : (isCancelled ? "Đã hủy" : "Đang chờ duyệt")));

        RentHubDialog.Builder builder = RentHubDialog.builder(requireContext())
                .setTheme((isConfirmed || isCompleted) ? RentHubDialog.THEME_SUCCESS : (isCancelRequested ? RentHubDialog.THEME_WARNING : RentHubDialog.THEME_PRIMARY))
                .setIcon("📅")
                .setTitle("Chi tiết lịch hẹn")
                .setSubtitle("Thông tin chi tiết buổi hẹn xem phòng trực tiếp cùng chủ trọ.")
                .addInfoRow("Mã lịch hẹn", RentHubDialog.formatShortCode(appointment.getBookingCode()), true)
                .addInfoRow("Trạng thái", statusText, true)
                .addInfoRow("Phòng trọ", appointment.getRoomTitle())
                .addInfoRow("Thời gian", appointment.getDateTimeFormatted())
                .addInfoRow("Chủ nhà", appointment.getLandlordName() + " • " + appointment.getLandlordPhone())
                .addInfoRow("Ghi chú", note);

        if (!appointment.getCancelReason().isEmpty()) {
            builder.addInfoRow("Lý do hủy", appointment.getCancelReason(), true);
        }

        builder.setSecondaryButton("Đóng", null)
                .setPrimaryButton("📞 Gọi chủ nhà", dialog -> makePhoneCall(appointment.getLandlordPhone()))
                .show();
    }

    private final com.project.homefinder.core.util.NotificationHelper.OnNotificationReceivedListener realtimeNotifListener =
            (item, isLandlord) -> {
                if (!isLandlord && isAdded() && getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (isAdded() && getContext() != null && binding != null) {
                            com.project.homefinder.core.util.NotificationHelper.updateBadgeDot(requireContext(), binding.viewNotificationDot);
                        }
                    });
                }
            };

    @Override
    public void onResume() {
        super.onResume();
        com.project.homefinder.core.util.NotificationHelper.registerNotificationListener(realtimeNotifListener);
        if (isAdded() && getContext() != null && binding != null) {
            com.project.homefinder.core.util.NotificationHelper.updateBadgeDot(requireContext(), binding.viewNotificationDot);
        }
        if (!isRedirecting && viewModel != null) {
            viewModel.loadAppointments();
        }
    }

    @Override
    public void onPause() {
        com.project.homefinder.core.util.NotificationHelper.unregisterNotificationListener(realtimeNotifListener);
        super.onPause();
    }

    private void openRoomDetail(Appointment appointment) {
        openRoomDetail(appointment, false);
    }

    private void openRoomDetail(Appointment appointment, boolean openReviewDialog) {
        roomRepository.getAllRooms(new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                navigateToRoomDetail(appointment, result, openReviewDialog);
            }

            @Override
            public void onError(String errorMessage) {
                navigateToRoomDetail(appointment, null, openReviewDialog);
            }
        });
    }

    private void navigateToRoomDetail(Appointment appointment, List<Room> rooms, boolean openReviewDialog) {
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
        if (openReviewDialog) {
            bundle.putBoolean(RoomDetailFragment.ARG_OPEN_REVIEW, true);
        }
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
