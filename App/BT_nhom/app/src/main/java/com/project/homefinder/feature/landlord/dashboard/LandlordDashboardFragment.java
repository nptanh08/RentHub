package com.project.homefinder.feature.landlord.dashboard;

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

import com.project.homefinder.R;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.databinding.FragmentLandlordDashboardBinding;

import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class LandlordDashboardFragment extends Fragment {

    private FragmentLandlordDashboardBinding binding;
    private LandlordDashboardViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLandlordDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(LandlordDashboardViewModel.class);

        initViews();
        initObservers();
    }

    private void initViews() {
        // 1. Nút Khảo sát thị trường (Màn hình Market Benchmarking chuyên biệt cho Chủ trọ)
        binding.btnMarketResearch.setOnClickListener(v -> {
            try {
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.action_landlord_to_market_home);
            } catch (Exception ignored) {}
        });

        // 2. Nút Chuông Thông báo
        binding.btnHeaderNotification.setOnClickListener(v -> navigateSafely(R.id.notificationsFragment));

        // 3. Nút Đăng tin phòng mới (Chuyển thẳng vào form tạo tin)
        binding.btnPostNewRoom.setOnClickListener(v -> {
            if (!navigateSafely(R.id.action_landlord_to_post_room)) {
                showPostRoomDialog();
            }
        });

        // 4. Nút Hợp đồng thuê
        binding.btnContracts.setOnClickListener(v -> {
            showContractsOverviewDialog();
        });

        // 5. Nút Danh sách khách
        binding.btnTenants.setOnClickListener(v -> {
            showTenantsListDialog();
        });

        // 6. Xem tất cả lịch hẹn
        binding.btnViewAllAppointments.setOnClickListener(v -> {
            updateBottomNavSelection(2);
            navigateSafely(R.id.action_landlord_to_appointments);
        });

        // 7. Bấm thẻ Chờ duyệt chuyển đến Lịch hẹn
        binding.cardPendingAppointments.setOnClickListener(v -> {
            updateBottomNavSelection(2);
            navigateSafely(R.id.action_landlord_to_appointments);
        });

        // 8. Bấm link Chi tiết hoặc các thẻ Thống kê phòng chuyển sang Quản lý phòng
        View.OnClickListener openRoomsListener = v -> {
            updateBottomNavSelection(1);
            navigateSafely(R.id.action_landlord_to_rooms);
        };
        binding.tvDetailedStatsLink.setOnClickListener(openRoomsListener);
        binding.cardTotalRooms.setOnClickListener(openRoomsListener);
        binding.cardAvailableRooms.setOnClickListener(openRoomsListener);
        binding.cardRentedRooms.setOnClickListener(openRoomsListener);

        // 9. Nút Đăng tin / Tìm khách cho phòng trống
        binding.btnSendPaymentReminder.setOnClickListener(v -> {
            viewModel.sendPaymentReminder();
            Toast.makeText(requireContext(), "Đang chuyển đến màn hình đăng tin phòng mới!", Toast.LENGTH_SHORT).show();
            try {
                Navigation.findNavController(requireView()).navigate(R.id.action_landlord_to_post_room);
            } catch (Exception ignored) {}
        });

        // 10. Alert banner chi tiết
        binding.cardSystemAlert.setOnClickListener(v -> {
            int total = viewModel.totalRooms.getValue() != null ? viewModel.totalRooms.getValue() : 0;
            int available = viewModel.availableRooms.getValue() != null ? viewModel.availableRooms.getValue() : 0;
            int rented = viewModel.rentedRooms.getValue() != null ? viewModel.rentedRooms.getValue() : 0;

            RentHubDialog.Builder builder = RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("🏢")
                    .setTitle("Tình trạng hệ thống");

            if (total == 0) {
                builder.setSubtitle("Hệ thống quản lý phòng trọ đang hoạt động ổn định. Bạn chưa có phòng trọ nào, hãy đăng tin phòng để bắt đầu quản lý và tìm khách thuê!")
                        .addInfoRow("Trạng thái", "Hệ thống bình thường", false)
                        .addInfoRow("Phòng đang quản lý", "0 phòng", false);
            } else {
                builder.setSubtitle("Hệ thống đang quản lý " + total + " phòng trọ (" + available + " phòng trống, " + rented + " phòng đang cho thuê). Tất cả đều vận hành ổn định.")
                        .addInfoRow("Tổng số phòng", total + " phòng", false)
                        .addInfoRow("Đang cho thuê", rented + " phòng", true)
                        .addInfoRow("Phòng còn trống", available + " phòng", false);
            }
            builder.setPrimaryButton("Đã hiểu", null).show();
        });

        // 11. Bấm vào Avatar trên Top bar mở Profile chủ trọ
        binding.layoutAvatar.setOnClickListener(v -> {
            try {
                Navigation.findNavController(requireView()).navigate(R.id.action_landlord_to_profile);
            } catch (Exception ignored) {}
        });

        // 12. Bottom Navigation Bar
        setupBottomNavigation();
    }

    private void initObservers() {
        viewModel.user.observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                String name = user.getFullName() != null && !user.getFullName().isEmpty()
                        ? user.getFullName() : "Chủ nhà";
                binding.tvLandlordName.setText(name);
                binding.tvGreeting.setText(String.format(Locale.getDefault(), "Xin chào, %s 👋", name));
                binding.tvVerifiedBadge.setVisibility((user.isVerified() || user.isGuaranteeSigned()) ? View.VISIBLE : View.GONE);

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

        viewModel.totalRooms.observe(getViewLifecycleOwner(), count -> {
            int total = count != null ? count : 0;
            binding.tvTotalRoomsValue.setText(String.valueOf(total));
            binding.tvTotalRoomsSuffix.setText(String.format(Locale.getDefault(), "/ %d phòng", total));
            if (binding.tvSystemAlertText != null) {
                if (total == 0) {
                    binding.tvSystemAlertText.setText("Hệ thống vận hành ổn định");
                } else {
                    int rented = viewModel.rentedRooms.getValue() != null ? viewModel.rentedRooms.getValue() : 0;
                    binding.tvSystemAlertText.setText("Hệ thống vận hành ổn định • " + rented + "/" + total + " phòng đang thuê");
                }
            }
        });

        viewModel.availableRooms.observe(getViewLifecycleOwner(), count -> {
            binding.tvAvailableRoomsValue.setText(String.valueOf(count));
            binding.tvVacantRoomsStatCount.setText(String.format(Locale.getDefault(), "🟡 %d phòng trống", count));
            binding.tvUnpaidRoomsCount.setText(String.format(Locale.getDefault(), "%d phòng cần khách", count));
        });

        viewModel.rentedRooms.observe(getViewLifecycleOwner(), count -> {
            binding.tvRentedRoomsValue.setText(String.valueOf(count));
            binding.tvCollectedRoomsCount.setText(String.format(Locale.getDefault(), "🟢 %d phòng đang thuê", count));
        });

        viewModel.occupancyPercent.observe(getViewLifecycleOwner(), percent -> {
            binding.progressBarOccupancy.setProgress(percent);
            binding.progressBarRevenue.setProgress(percent);
            binding.tvOccupancyPercent.setText(String.format(Locale.getDefault(), "%d%%", percent));
            binding.tvOccupancyBadge.setText(String.format(Locale.getDefault(), "✓ Đã lấp đầy %d%%", percent));
        });

        viewModel.pendingAppointmentsCount.observe(getViewLifecycleOwner(), count -> {
            int pending = count != null ? count : 0;
            binding.tvPendingAppointmentsValue.setText(String.valueOf(pending));
            binding.tvPendingCountBadge.setText(String.valueOf(pending));
            binding.tvPendingCountBadge.setVisibility(pending > 0 ? View.VISIBLE : View.GONE);
            binding.tvNotificationBadge.setText(String.valueOf(pending));
            binding.tvNotificationBadge.setVisibility(pending > 0 ? View.VISIBLE : View.GONE);
            if (binding.tvNavAptBadge != null) {
                binding.tvNavAptBadge.setText(String.valueOf(pending));
                binding.tvNavAptBadge.setVisibility(pending > 0 ? View.VISIBLE : View.GONE);
            }

            // Cập nhật câu chào phụ phản ánh dữ liệu thực tế theo thời gian thực
            binding.tvGreetingSubtitle.setText(formatGreetingSubtitle(count));
        });

        viewModel.confirmSuccessEvent.observe(getViewLifecycleOwner(), confirmedApt -> {
            if (confirmedApt != null && isAdded() && getContext() != null) {
                String tenantName = confirmedApt.getTenantName() != null ? confirmedApt.getTenantName() : "";
                String timeText = confirmedApt.getDateTimeFormatted() != null ? confirmedApt.getDateTimeFormatted() : "";
                com.project.homefinder.core.util.NotificationHelper.addNotification(
                        requireContext(),
                        "✅ Lịch hẹn xem phòng đã duyệt",
                        "Bạn đã duyệt lịch hẹn với khách " + tenantName + " lúc " + timeText + ".",
                        true
                );
                com.project.homefinder.core.util.NotificationHelper.sendRealtimeNotification(
                        requireContext(),
                        "TENANT",
                        confirmedApt.getTenantId(),
                        "🎉 Chủ nhà đã xác nhận lịch hẹn của bạn!",
                        "Chủ trọ đã xác nhận lịch xem phòng lúc " + timeText + ". Bạn có thể xem chỉ đường và chuẩn bị qua xem phòng.",
                        "appointment"
                );
                Toast.makeText(requireContext(), "Đã xác nhận lịch hẹn của bạn " + tenantName + "!", Toast.LENGTH_SHORT).show();
                viewModel.consumeConfirmSuccessEvent();
            }
        });

        viewModel.errorMessage.observe(getViewLifecycleOwner(), err -> {
            if (err != null && !err.isEmpty()) {
                Toast.makeText(requireContext(), err, Toast.LENGTH_SHORT).show();
                viewModel.consumeErrorMessage();
            }
        });

        viewModel.projectedRevenue.observe(getViewLifecycleOwner(), rev -> {
            binding.tvProjectedRevenue.setText(rev);
        });

        viewModel.collectedRooms.observe(getViewLifecycleOwner(), col -> {
            if (col != null) {
                binding.tvCollectedProgressText.setText(col);
            }
        });

        viewModel.recentAppointments.observe(getViewLifecycleOwner(), appointments -> {
            if (appointments == null || appointments.isEmpty()) {
                binding.cardAppointment1.setVisibility(View.GONE);
                binding.cardAppointment2.setVisibility(View.GONE);
            } else if (appointments.size() == 1) {
                binding.cardAppointment1.setVisibility(View.VISIBLE);
                binding.cardAppointment2.setVisibility(View.GONE);
                setupCard1Appointment(appointments.get(0));
            } else {
                binding.cardAppointment1.setVisibility(View.VISIBLE);
                binding.cardAppointment2.setVisibility(View.VISIBLE);
                setupCard1Appointment(appointments.get(0));
                setupCard2Appointment(appointments.get(1));
            }
        });
    }

    private void setupCard1Appointment(com.project.homefinder.core.data.model.Appointment apt) {
        if (binding.tvApt1TenantName != null) {
            binding.tvApt1TenantName.setText(apt.getTenantName() != null ? apt.getTenantName() : "Khách xem phòng");
        }
        if (binding.tvApt1TenantSchool != null) {
            String school = apt.getTenantSchool() != null && !apt.getTenantSchool().isEmpty() ? apt.getTenantSchool() : "Khách đặt lịch hẹn";
            binding.tvApt1TenantSchool.setText("🎓 " + school);
        }
        if (binding.tvApt1TimeBadge != null) {
            String time = apt.getDateTimeFormatted() != null ? apt.getDateTimeFormatted() : (apt.getAppointmentTime() != null ? apt.getAppointmentTime() : "Sắp tới");
            binding.tvApt1TimeBadge.setText("⏰ " + time);
        }
        if (binding.tvApt1RoomTitle != null) {
            binding.tvApt1RoomTitle.setText(apt.getRoomTitle() != null ? apt.getRoomTitle() : (apt.getRoomCode() != null ? apt.getRoomCode() : "Phòng trọ"));
        }
        if (binding.tvApt1RoomPrice != null) {
            binding.tvApt1RoomPrice.setText(apt.getRoomPriceText() != null ? apt.getRoomPriceText() : "Xem phòng");
        }
        if (binding.layoutApt1Note != null && binding.tvApt1Note != null) {
            String note = apt.getNote();
            if (note != null && !note.trim().isEmpty()) {
                binding.layoutApt1Note.setVisibility(View.VISIBLE);
                binding.tvApt1Note.setText(note.trim());
            } else {
                binding.layoutApt1Note.setVisibility(View.GONE);
            }
        }

        // Reset trạng thái nút Duyệt mỗi khi thẻ được bind lịch hẹn mới theo Realtime
        binding.btnConfirmApt1.setEnabled(true);
        binding.btnConfirmApt1.setText("Duyệt lịch hẹn");
        binding.btnConfirmApt1.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.primary));

        binding.cardAppointment1.setOnClickListener(v -> {
            updateBottomNavSelection(2);
            navigateSafely(R.id.action_landlord_to_appointments);
        });
        binding.btnConfirmApt1.setOnClickListener(v -> {
            if (!isAdded() || binding == null) return;
            v.setEnabled(false);
            binding.btnConfirmApt1.setText("Đang duyệt...");
            viewModel.confirmAppointment(apt);
        });
        binding.btnCallApt1.setOnClickListener(v -> {
            String phone = apt.getTenantPhone();
            if (phone == null || phone.trim().isEmpty()) {
                Toast.makeText(requireContext(), "Khách chưa cập nhật số điện thoại", Toast.LENGTH_SHORT).show();
                return;
            }
            dialPhoneNumber(phone.trim());
        });
    }

    private void setupCard2Appointment(com.project.homefinder.core.data.model.Appointment apt) {
        if (binding.tvApt2TenantName != null) {
            binding.tvApt2TenantName.setText(apt.getTenantName() != null ? apt.getTenantName() : "Khách xem phòng");
        }
        if (binding.tvApt2TenantSchool != null) {
            String school = apt.getTenantSchool() != null && !apt.getTenantSchool().isEmpty() ? apt.getTenantSchool() : "Khách đặt lịch hẹn";
            binding.tvApt2TenantSchool.setText("🎓 " + school);
        }
        if (binding.tvApt2TimeBadge != null) {
            String time = apt.getDateTimeFormatted() != null ? apt.getDateTimeFormatted() : (apt.getAppointmentTime() != null ? apt.getAppointmentTime() : "Sắp tới");
            binding.tvApt2TimeBadge.setText("📅 " + time);
        }
        if (binding.tvApt2RoomTitle != null) {
            binding.tvApt2RoomTitle.setText(apt.getRoomTitle() != null ? apt.getRoomTitle() : (apt.getRoomCode() != null ? apt.getRoomCode() : "Phòng trọ"));
        }
        if (binding.tvApt2RoomPrice != null) {
            binding.tvApt2RoomPrice.setText(apt.getRoomPriceText() != null ? apt.getRoomPriceText() : "Xem phòng");
        }

        // Reset trạng thái nút Duyệt mỗi khi thẻ được bind lịch hẹn mới theo Realtime
        binding.btnConfirmApt2.setEnabled(true);
        binding.btnConfirmApt2.setText("Duyệt lịch hẹn");
        binding.btnConfirmApt2.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.primary));

        binding.cardAppointment2.setOnClickListener(v -> {
            updateBottomNavSelection(2);
            navigateSafely(R.id.action_landlord_to_appointments);
        });
        binding.btnConfirmApt2.setOnClickListener(v -> {
            if (!isAdded() || binding == null) return;
            v.setEnabled(false);
            binding.btnConfirmApt2.setText("Đang duyệt...");
            viewModel.confirmAppointment(apt);
        });
        binding.btnCallApt2.setOnClickListener(v -> {
            String phone = apt.getTenantPhone();
            if (phone == null || phone.trim().isEmpty()) {
                Toast.makeText(requireContext(), "Khách chưa cập nhật số điện thoại", Toast.LENGTH_SHORT).show();
                return;
            }
            dialPhoneNumber(phone.trim());
        });
    }

    private void setupBottomNavigation() {
        binding.navTabDashboard.setOnClickListener(v -> updateBottomNavSelection(0));

        binding.navTabMyRooms.setOnClickListener(v -> {
            updateBottomNavSelection(1);
            navigateSafely(R.id.action_landlord_to_rooms);
        });

        binding.navTabAppointments.setOnClickListener(v -> {
            updateBottomNavSelection(2);
            navigateSafely(R.id.action_landlord_to_appointments);
        });

        binding.navTabProfile.setOnClickListener(v -> {
            updateBottomNavSelection(3);
            navigateSafely(R.id.action_landlord_to_profile);
        });
    }

    private boolean navigateSafely(@androidx.annotation.IdRes int actionOrDestId) {
        if (!isAdded() || getView() == null) return false;
        try {
            NavController navController = Navigation.findNavController(requireView());
            androidx.navigation.NavDestination current = navController.getCurrentDestination();
            if (current != null && (current.getAction(actionOrDestId) != null
                    || navController.getGraph().findNode(actionOrDestId) != null)) {
                navController.navigate(actionOrDestId);
                return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    private void updateBottomNavSelection(int selectedIndex) {
        int primaryColor = ContextCompat.getColor(requireContext(), R.color.primary);
        int hintColor = ContextCompat.getColor(requireContext(), R.color.text_hint);

        // Dashboard
        binding.ivNavDashboard.setColorFilter(selectedIndex == 0 ? primaryColor : hintColor);
        binding.tvNavDashboard.setTextColor(selectedIndex == 0 ? primaryColor : hintColor);

        // My Rooms
        binding.ivNavMyRooms.setColorFilter(selectedIndex == 1 ? primaryColor : hintColor);
        binding.tvNavMyRooms.setTextColor(selectedIndex == 1 ? primaryColor : hintColor);

        // Appointments
        binding.ivNavAppointments.setColorFilter(selectedIndex == 2 ? primaryColor : hintColor);
        binding.tvNavAppointments.setTextColor(selectedIndex == 2 ? primaryColor : hintColor);

        // Profile
        binding.ivNavProfile.setColorFilter(selectedIndex == 3 ? primaryColor : hintColor);
        binding.tvNavProfile.setTextColor(selectedIndex == 3 ? primaryColor : hintColor);
    }

    private void dialPhoneNumber(String phoneNumber) {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Không thể mở ứng dụng cuộc gọi", Toast.LENGTH_SHORT).show();
        }
    }

    private void showPostRoomDialog() {
        int available = viewModel.availableRooms.getValue() != null ? viewModel.availableRooms.getValue() : 0;
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🏡")
                .setTitle("Đăng tin phòng trống mới")
                .setSubtitle("Bạn muốn đăng thêm phòng trọ mới vào hệ thống RentHub để tiếp cận sinh viên quanh trường ĐH?")
                .addInfoRow("Trạng thái", "Sẵn sàng đăng tin tiếp cận sinh viên", false)
                .addInfoRow("Phòng còn trống", available + " phòng", false)
                .setPrimaryButton("Bắt đầu đăng", dialog -> navigateSafely(R.id.action_landlord_to_post_room))
                .setSecondaryButton("Để sau", null)
                .show();
    }

    private void showContractsOverviewDialog() {
        LandlordContractsBottomSheet bottomSheet = LandlordContractsBottomSheet.newInstance();
        bottomSheet.show(getChildFragmentManager(), "contracts_bottom_sheet");
    }

    private void showTenantsListDialog() {
        LandlordTenantsBottomSheet bottomSheet = LandlordTenantsBottomSheet.newInstance();
        bottomSheet.show(getChildFragmentManager(), "tenants_bottom_sheet");
    }

    private void showMyRoomsDialog() {
        int total = viewModel.totalRooms.getValue() != null ? viewModel.totalRooms.getValue() : 0;
        int available = viewModel.availableRooms.getValue() != null ? viewModel.availableRooms.getValue() : 0;
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🚪")
                .setTitle("Phòng trọ của tôi (" + total + " phòng)")
                .setSubtitle("Quản lý nhanh trạng thái phòng trọ của bạn.")
                .addInfoRow("Tổng số phòng", total + " phòng")
                .addInfoRow("Phòng đang trống", available + " phòng sẵn sàng đón khách", true)
                .setPrimaryButton("Đóng", dialog -> updateBottomNavSelection(0))
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.loadDashboard();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    public static String formatGreetingSubtitle(Integer pendingCount) {
        int pending = pendingCount != null ? pendingCount : 0;
        if (pending > 0) {
            return String.format(Locale.getDefault(), "Hôm nay có %d khách mới muốn xem phòng trọ", pending);
        } else {
            return "Tất cả lịch hẹn xem phòng đã được xử lý xong";
        }
    }
}