package com.project.homefinder.feature.tenant.notifications;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseFragment;
import com.project.homefinder.core.util.NotificationHelper;
import com.project.homefinder.core.util.NotificationHelper.NotificationItem;
import com.project.homefinder.databinding.FragmentNotificationsBinding;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Màn hình Thông báo riêng biệt (NotificationsFragment).
 * Cho phép người dùng theo dõi lịch sử thông báo phòng mới, lịch hẹn, yêu thích và đánh giá.
 */
@AndroidEntryPoint
public class NotificationsFragment extends BaseFragment<FragmentNotificationsBinding> {

    @javax.inject.Inject
    com.project.homefinder.core.data.repository.AuthRepository authRepository;

    private NotificationAdapter adapter;
    private String activeFilter = "all"; // "all", "unread", "appointment"
    private boolean isCurrentLandlord = false;

    @Override
    protected FragmentNotificationsBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FragmentNotificationsBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        com.project.homefinder.core.data.model.User sessionUser = authRepository != null ? authRepository.getCurrentUserSession() : null;
        isCurrentLandlord = com.project.homefinder.feature.auth.login.LoginFragment.isLandlordUser(sessionUser);

        adapter = new NotificationAdapter();
        binding.rvNotifications.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvNotifications.setAdapter(adapter);

        adapter.setOnNotificationClickListener(new NotificationAdapter.OnNotificationClickListener() {
            @Override
            public void onItemClick(NotificationItem item) {
                NotificationHelper.markItemAsRead(requireContext(), item.getId(), isCurrentLandlord);
                refreshNotificationsList();

                String type = item.getType();
                if (isCurrentLandlord) {
                    if ("appointment".equalsIgnoreCase(type)) {
                        navigate(R.id.action_notifications_to_landlord_appointments);
                    } else {
                        navigate(R.id.action_notifications_to_landlord_dashboard);
                    }
                } else {
                    if ("appointment".equalsIgnoreCase(type)) {
                        navigate(R.id.action_notifications_to_appointments);
                    } else if ("favorite".equalsIgnoreCase(type)) {
                        navigate(R.id.action_notifications_to_favorites);
                    } else {
                        navigate(R.id.action_notifications_to_home);
                    }
                }
            }

            @Override
            public void onDeleteClick(NotificationItem item) {
                NotificationHelper.deleteNotification(requireContext(), item.getId(), isCurrentLandlord);
                refreshNotificationsList();
                showToast("Đã xóa thông báo");
            }
        });
    }

    @Override
    protected void initListener() {
        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        binding.btnMarkAllRead.setOnClickListener(v -> {
            NotificationHelper.markAllAsRead(requireContext(), isCurrentLandlord);
            refreshNotificationsList();
            showToast("Đã đánh dấu tất cả là đã đọc");
        });

        binding.chipAllNotif.setOnClickListener(v -> {
            activeFilter = "all";
            updateFilterChipStyles();
            refreshNotificationsList();
        });

        binding.chipUnreadNotif.setOnClickListener(v -> {
            activeFilter = "unread";
            updateFilterChipStyles();
            refreshNotificationsList();
        });

        binding.chipAppointmentNotif.setOnClickListener(v -> {
            activeFilter = "appointment";
            updateFilterChipStyles();
            refreshNotificationsList();
        });
    }

    private final NotificationHelper.OnNotificationReceivedListener notificationListener = (item, isLandlord) -> {
        if (isAdded() && getActivity() != null) {
            getActivity().runOnUiThread(this::refreshNotificationsList);
        }
    };

    @Override
    public void onResume() {
        super.onResume();
        NotificationHelper.registerNotificationListener(notificationListener);
        refreshNotificationsList();
    }

    @Override
    public void onPause() {
        super.onPause();
        NotificationHelper.unregisterNotificationListener(notificationListener);
    }

    @Override
    protected void initData() {
        updateFilterChipStyles();
        refreshNotificationsList();
    }

    private void updateFilterChipStyles() {
        int activeBg = ContextCompat.getColor(requireContext(), R.color.primary);
        int activeText = ContextCompat.getColor(requireContext(), R.color.white);
        int inactiveBg = ContextCompat.getColor(requireContext(), R.color.surface_container);
        int inactiveText = ContextCompat.getColor(requireContext(), R.color.on_surface);

        styleChip(binding.chipAllNotif, "all".equals(activeFilter), activeBg, activeText, inactiveBg, inactiveText);
        styleChip(binding.chipUnreadNotif, "unread".equals(activeFilter), activeBg, activeText, inactiveBg, inactiveText);
        styleChip(binding.chipAppointmentNotif, "appointment".equals(activeFilter), activeBg, activeText, inactiveBg, inactiveText);
    }

    private void styleChip(TextView chip, boolean isActive, int activeBg, int activeText, int inactiveBg, int inactiveText) {
        chip.setBackgroundTintList(ColorStateList.valueOf(isActive ? activeBg : inactiveBg));
        chip.setTextColor(isActive ? activeText : inactiveText);
        chip.setTypeface(null, isActive ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void refreshNotificationsList() {
        if (!isAdded() || getContext() == null || binding == null) return;
        List<NotificationItem> all = NotificationHelper.getNotifications(requireContext(), isCurrentLandlord);
        List<NotificationItem> filtered = new ArrayList<>();

        int unreadCount = 0;
        for (NotificationItem item : all) {
            if (!item.isRead()) {
                unreadCount++;
            }
            if ("unread".equals(activeFilter) && item.isRead()) {
                continue;
            }
            if ("appointment".equals(activeFilter) && !"appointment".equalsIgnoreCase(item.getType())) {
                continue;
            }
            filtered.add(item);
        }

        binding.chipAllNotif.setText("Tất cả (" + all.size() + ")");
        binding.chipUnreadNotif.setText("Chưa đọc (" + unreadCount + ")");

        adapter.setData(filtered);
        boolean isEmpty = filtered.isEmpty();
        binding.rvNotifications.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.layoutEmptyNotif.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }
}
