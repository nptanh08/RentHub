package com.project.homefinder.feature.landlord.rooms;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.google.android.material.button.MaterialButton;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.databinding.FragmentLandlordRoomsBinding;

import java.util.List;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class LandlordRoomsFragment extends Fragment implements LandlordGroupedRoomsAdapter.OnRoomActionListener {

    public static final String ARG_PREFILL_RENTAL_ROOM_ID = "arg_prefill_rental_room_id";
    public static final String ARG_PREFILL_TENANT_NAME = "arg_prefill_tenant_name";
    public static final String ARG_PREFILL_TENANT_PHONE = "arg_prefill_tenant_phone";

    private FragmentLandlordRoomsBinding binding;
    private LandlordRoomsViewModel viewModel;
    private LandlordGroupedRoomsAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLandlordRoomsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(LandlordRoomsViewModel.class);

        initViews();
        initObservers();
    }

    private void initViews() {
        // 1. Cấu hình RecyclerView và Adapter
        adapter = new LandlordGroupedRoomsAdapter();
        adapter.setOnRoomActionListener(this);
        binding.rvLandlordRooms.setLayoutManager(new LinearLayoutManager(requireContext()));
        RecyclerView.ItemAnimator itemAnimator = binding.rvLandlordRooms.getItemAnimator();
        if (itemAnimator instanceof SimpleItemAnimator) {
            ((SimpleItemAnimator) itemAnimator).setSupportsChangeAnimations(false);
        }
        binding.rvLandlordRooms.setAdapter(adapter);

        // 2. Ô Tìm Kiếm Nhanh
        binding.etSearchRooms.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.btnClearSearch.setVisibility(s != null && s.length() > 0 ? View.VISIBLE : View.GONE);
                viewModel.search(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnClearSearch.setOnClickListener(v -> {
            binding.etSearchRooms.setText("");
            binding.etSearchRooms.clearFocus();
        });

        // 3. Các Nút Header
        binding.btnHeaderSearch.setOnClickListener(v -> {
            binding.appBarLayout.setExpanded(true, true);
            binding.etSearchRooms.requestFocus();
            Toast.makeText(requireContext(), "Nhập số phòng hoặc địa chỉ để tìm kiếm", Toast.LENGTH_SHORT).show();
        });

        binding.btnHeaderFilter.setOnClickListener(v -> showAdvancedFilterDialog());

        binding.btnHeaderAddRoom.setOnClickListener(v -> navigateToPostRoom());

        binding.btnHeaderProfile.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(requireView());
            navController.navigate(R.id.action_rooms_to_profile);
        });

        // 4. Các Chip Lọc Ngang
        binding.chipFilterAll.setOnClickListener(v -> viewModel.setFilter(LandlordRoomsViewModel.FILTER_ALL));
        binding.chipFilterAvailable.setOnClickListener(v -> viewModel.setFilter(LandlordRoomsViewModel.FILTER_AVAILABLE));
        binding.chipFilterRented.setOnClickListener(v -> viewModel.setFilter(LandlordRoomsViewModel.FILTER_RENTED));
        binding.chipFilterExpiring.setOnClickListener(v -> viewModel.setFilter(LandlordRoomsViewModel.FILTER_EXPIRING));
        View.OnClickListener openReportedDialog = v -> LandlordReportedListingsDialog.show(
                requireContext(),
                viewModel.reportedListings.getValue(),
                viewModel.getAllCachedRooms(),
                this::onEditListing
        );
        binding.chipFilterReported.setOnClickListener(openReportedDialog);
        binding.cardReportWarningBanner.setOnClickListener(openReportedDialog);

        // 5. Nút "Xem theo nhà ▾"
        binding.btnViewByBuilding.setOnClickListener(v -> showFilterBuildingDialog());

        // 6. Extended FAB "+ Đăng phòng mới" (Vào thẳng màn hình tạo tin, không hiện dialog trung gian fix cứng)
        binding.fabPostNewRoom.setOnClickListener(v -> navigateToPostRoom());

        // 7. Thiết lập Bottom Navigation Bar
        setupBottomNavigation();
    }

    private void initObservers() {
        // Danh sách phòng sau khi áp dụng lọc và tìm kiếm
        viewModel.filteredRooms.observe(getViewLifecycleOwner(), rooms -> {
            if (rooms != null) {
                adapter.setData(rooms);
                binding.layoutEmptyState.setVisibility(rooms.isEmpty() ? View.VISIBLE : View.GONE);
                binding.rvLandlordRooms.setVisibility(rooms.isEmpty() ? View.GONE : View.VISIBLE);
                if (rooms.isEmpty()) {
                    binding.appBarLayout.setExpanded(true, false);
                }
                maybeOpenPrefilledRentalSheet(rooms);
            }
        });

        // Số lượng tổng và các trạng thái
        viewModel.totalCount.observe(getViewLifecycleOwner(), total -> {
            int t = total != null ? total : 0;
            binding.chipFilterAll.setText(getString(R.string.landlord_filter_all_format, t));
        });

        viewModel.facilitiesSummary.observe(getViewLifecycleOwner(), summary -> {
            if (summary != null && !summary.isEmpty()) {
                binding.tvSummaryRooms.setText(summary);
            }
        });

        viewModel.availableCount.observe(getViewLifecycleOwner(), avail -> {
            int a = avail != null ? avail : 0;
            binding.chipFilterAvailable.setText(getString(R.string.landlord_filter_available_format, a));
        });

        viewModel.rentedCount.observe(getViewLifecycleOwner(), rented -> {
            int r = rented != null ? rented : 0;
            binding.chipFilterRented.setText(getString(R.string.landlord_filter_rented_format, r));
        });

        viewModel.expiringCount.observe(getViewLifecycleOwner(), expiring -> {
            int e = expiring != null ? expiring : 0;
            binding.chipFilterExpiring.setText(getString(R.string.landlord_filter_expiring_format, e));
        });

        viewModel.reportedCount.observe(getViewLifecycleOwner(), reported -> {
            int activeCount = reported != null ? reported : 0;
            binding.chipFilterReported.setText("Bị báo cáo (" + activeCount + ")");
            if (activeCount > 0) {
                int red = ContextCompat.getColor(requireContext(), R.color.favorite_red);
                binding.chipFilterReported.setBackgroundTintList(ColorStateList.valueOf(android.graphics.Color.parseColor("#FFEBEE")));
                binding.chipFilterReported.setTextColor(red);
                binding.chipFilterReported.setIconTint(ColorStateList.valueOf(red));

                binding.cardReportWarningBanner.setVisibility(View.VISIBLE);
                binding.tvReportWarningTitle.setText("⚠️ Bạn có " + activeCount + " báo cáo vi phạm / cảnh cáo cần xử lý");
            } else {
                int neutralText = ContextCompat.getColor(requireContext(), R.color.text_secondary);
                binding.chipFilterReported.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.surface_container)));
                binding.chipFilterReported.setTextColor(neutralText);
                binding.chipFilterReported.setIconTint(ColorStateList.valueOf(neutralText));

                binding.cardReportWarningBanner.setVisibility(View.GONE);
            }
        });

        viewModel.activeReportReasonMap.observe(getViewLifecycleOwner(), warningMap -> {
            if (adapter != null) {
                adapter.setActiveReportWarnings(warningMap);
            }
        });

        // Kiểu dáng chip đang chọn
        viewModel.currentFilter.observe(getViewLifecycleOwner(), this::updateFilterChipsUi);

        // Thông báo Toast (consume để không hiện lại khi xoay máy / back stack)
        viewModel.toastMessage.observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
                viewModel.consumeToastMessage();
            }
        });
    }

    private void updateFilterChipsUi(String activeFilter) {
        int primaryColor = ContextCompat.getColor(requireContext(), R.color.primary);
        int surfaceContainer = ContextCompat.getColor(requireContext(), R.color.surface_container);
        int availableBg = ContextCompat.getColor(requireContext(), R.color.status_available_bg);
        int secondaryFixed = ContextCompat.getColor(requireContext(), R.color.secondary_fixed);
        int white = ContextCompat.getColor(requireContext(), R.color.white);
        int textSecondary = ContextCompat.getColor(requireContext(), R.color.text_secondary);
        int statusAvailable = ContextCompat.getColor(requireContext(), R.color.status_available);
        int onSecondaryFixed = ContextCompat.getColor(requireContext(), R.color.on_secondary_fixed);

        // Reset All
        setChipState(binding.chipFilterAll, LandlordRoomsViewModel.FILTER_ALL.equals(activeFilter), primaryColor, white, surfaceContainer, textSecondary);
        setChipState(binding.chipFilterAvailable, LandlordRoomsViewModel.FILTER_AVAILABLE.equals(activeFilter), statusAvailable, white, availableBg, statusAvailable);
        setChipState(binding.chipFilterRented, LandlordRoomsViewModel.FILTER_RENTED.equals(activeFilter), primaryColor, white, surfaceContainer, textSecondary);
        setChipState(binding.chipFilterExpiring, LandlordRoomsViewModel.FILTER_EXPIRING.equals(activeFilter), primaryColor, white, secondaryFixed, onSecondaryFixed);
    }

    private void setChipState(MaterialButton chip, boolean isSelected, int activeBg, int activeText, int inactiveBg, int inactiveText) {
        if (isSelected) {
            chip.setBackgroundTintList(ColorStateList.valueOf(activeBg));
            chip.setTextColor(activeText);
            chip.setIconTint(ColorStateList.valueOf(activeText));
        } else {
            chip.setBackgroundTintList(ColorStateList.valueOf(inactiveBg));
            chip.setTextColor(inactiveText);
            chip.setIconTint(ColorStateList.valueOf(inactiveText));
        }
    }

    private void setupBottomNavigation() {
        binding.navTabDashboard.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(requireView());
            navController.navigate(R.id.action_rooms_to_dashboard);
        });

        binding.navTabMyRooms.setOnClickListener(v -> {
            // Đang ở màn hình Phòng trọ -> cuộn lên đầu danh sách và bung lại thanh tìm kiếm
            binding.rvLandlordRooms.smoothScrollToPosition(0);
            binding.appBarLayout.setExpanded(true, true);
        });

        binding.navTabAppointments.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(requireView());
            navController.navigate(R.id.action_rooms_to_appointments);
        });

        binding.navTabProfile.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(requireView());
            navController.navigate(R.id.action_rooms_to_profile);
        });
    }

    // --- XỬ LÝ SỰ KIỆN TỪ DANH SÁCH PHÒNG (LandlordRoomsAdapter.OnRoomActionListener) ---

    @Override
    public void onRoomClick(Room room) {
        if (room == null) return;
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🏠")
                .setTitle("Phòng " + room.getRoomCode())
                .setSubtitle(room.getTitle())
                .addInfoRow("Cơ sở", room.getAddress())
                .addInfoRow("Giá thuê", room.getFormattedPrice())
                .addInfoRow("Diện tích", room.getFloor() != null ? room.getFloor() : room.getFormattedArea())
                .addInfoRow("Trạng thái", room.isListingActive() ? "Đang hiển thị tin tìm khách" : "Đang ẩn tin")
                .setPrimaryButton("Chỉnh sửa tin", dialog -> onEditListing(room))
                .setSecondaryButton("Đóng", null)
                .show();
    }

    @Override
    public void onListingToggle(Room room, boolean isActive) {
        viewModel.toggleListing(room, isActive);
    }

    @Override
    public void onEditListing(Room room) {
        if (room == null) return;
        try {
            android.os.Bundle args = new android.os.Bundle();
            args.putString("room_id", room.getId());
            args.putSerializable("arg_room", room);
            NavController navController = Navigation.findNavController(requireView());
            navController.navigate(R.id.action_rooms_to_post_room, args);
        } catch (Exception e) {
            if (getContext() != null) {
                Toast.makeText(getContext(), "Không thể mở form chỉnh sửa phòng", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onViewAppointments(Room room) {
        NavController navController = Navigation.findNavController(requireView());
        navController.navigate(R.id.action_rooms_to_appointments);
    }

    @Override
    public void onViewListing(Room room) {
        if (room == null) return;
        try {
            android.os.Bundle args = new android.os.Bundle();
            args.putString("room_id", room.getId());
            args.putString(com.project.homefinder.feature.tenant.detail.RoomDetailFragment.ARG_ROOM_ID, room.getId());
            args.putSerializable(com.project.homefinder.feature.tenant.detail.RoomDetailFragment.ARG_ROOM, room);
            NavController navController = Navigation.findNavController(requireView());
            navController.navigate(R.id.action_rooms_to_room_detail, args);
        } catch (Exception e) {
            if (getContext() != null) {
                Toast.makeText(getContext(), "Không thể mở chi tiết tin đăng", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onContract(Room room) {
        if (room == null) return;
        LandlordRentalHistoryBottomSheet bottomSheet = LandlordRentalHistoryBottomSheet.newInstance(room);
        bottomSheet.show(getChildFragmentManager(), "rental_history_sheet");
    }

    @Override
    public void onCollectRent(Room room) {
        if (room == null) return;
        String tenantName = room.getTenantName() != null && !room.getTenantName().trim().isEmpty() ? room.getTenantName() : "Chưa cập nhật";
        String phone = room.getTenantPhone() != null && !room.getTenantPhone().trim().isEmpty() ? room.getTenantPhone() : "";
        String leaseEnd = room.getLeaseEndDate() != null && !room.getLeaseEndDate().trim().isEmpty() ? room.getLeaseEndDate() : "Chưa cập nhật";
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("👤")
                .setTitle("Thông tin khách thuê " + room.getRoomCode())
                .setSubtitle("Thông tin hợp đồng thuê phòng hiện tại:")
                .addInfoRow("Khách thuê", tenantName, true)
                .addInfoRow("Số điện thoại", !phone.isEmpty() ? phone : "Chưa cập nhật")
                .addInfoRow("Giá thuê ký kết", room.getFormattedPrice())
                .addInfoRow("Hạn hợp đồng", leaseEnd)
                .addInfoRow("Tiền cọc giữ phòng", room.getFormattedDeposit())
                .setPrimaryButton("📞 Gọi khách thuê", dialog -> {
                    if (phone.isEmpty()) {
                        Toast.makeText(requireContext(), "Chưa có số điện thoại khách thuê", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Intent callIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
                    try {
                        startActivity(callIntent);
                    } catch (Exception e) {
                        Toast.makeText(requireContext(), "SĐT khách thuê: " + phone, Toast.LENGTH_SHORT).show();
                    }
                })
                .setSecondaryButton("Xem lịch sử thuê", dialog -> {
                    LandlordRentalHistoryBottomSheet historySheet = LandlordRentalHistoryBottomSheet.newInstance(room);
                    historySheet.show(getChildFragmentManager(), "rental_history_sheet");
                })
                .show();
    }

    @Override
    public void onEarlyCheckout(Room room) {
        if (room == null) return;
        String code = room.getRoomCode() != null ? room.getRoomCode() : "Phòng";
        String tenant = room.getTenantName() != null ? room.getTenantName() : "Khách thuê";

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_DANGER)
                .setIcon("⚠️")
                .setTitle("Thủ tục Trả phòng: " + code)
                .setSubtitle("Khách thuê kết thúc hợp đồng hoặc trả phòng trước hạn. Khi xác nhận, phòng sẽ tự động chuyển về trạng thái Còn trống và thông tin khách sẽ được lưu vào Lịch sử thuê.")
                .addInfoRow("Khách thuê", tenant)
                .addInfoRow("Mã phòng", code)
                .addInfoRow("Tiền cọc gốc", room.getFormattedPrice())
                .addInfoRow("Khấu trừ thiệt hại", "0 đ (Bàn giao tốt)")
                .setPrimaryButton("Xác nhận trả phòng & Lưu lịch sử", dialog -> {
                    viewModel.checkoutRoom(room, "Khách " + tenant + " đã trả phòng");
                    com.project.homefinder.core.util.NotificationHelper.addNotification(
                            requireContext(),
                            "🔄 Trả phòng & Thanh lý thành công",
                            "Phòng " + code + " đã hoàn tất thủ tục trả phòng và chuyển về trạng thái Còn trống.",
                            true
                    );
                })
                .setSecondaryButton("Hủy bỏ", null)
                .show();
    }

    @Override
    public void onPublishNow(Room room) {
        if (room == null) return;
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("📢")
                .setTitle("Đăng tin tìm khách mới: " + room.getRoomCode())
                .setSubtitle("Phòng này sẽ trống vào ngày " + (room.getLeaseEndDate() != null ? room.getLeaseEndDate() : "30/11") + ". Bạn muốn mở đăng tin ngay hôm nay để đón sinh viên khóa mới?")
                .addInfoRow("Giá đăng dự kiến", room.getFormattedPrice())
                .addInfoRow("Kênh phát sóng", "RentHub & Mạng sinh viên quanh HUBT")
                .setPrimaryButton("Bật đăng tin ngay", dialog -> {
                    viewModel.publishExpiringRoom(room);
                })
                .setSecondaryButton("Để sau", null)
                .show();
    }

    private void maybeOpenPrefilledRentalSheet(List<Room> rooms) {
        Bundle args = getArguments();
        if (args == null || !args.containsKey(ARG_PREFILL_RENTAL_ROOM_ID) || rooms == null || rooms.isEmpty()) {
            return;
        }
        String targetRoomId = args.getString(ARG_PREFILL_RENTAL_ROOM_ID);
        String tenantName = args.getString(ARG_PREFILL_TENANT_NAME);
        String tenantPhone = args.getString(ARG_PREFILL_TENANT_PHONE);
        if (targetRoomId == null || targetRoomId.trim().isEmpty()) {
            args.remove(ARG_PREFILL_RENTAL_ROOM_ID);
            return;
        }
        for (Room r : rooms) {
            if (r != null && targetRoomId.trim().equals(r.getId())) {
                args.remove(ARG_PREFILL_RENTAL_ROOM_ID);
                args.remove(ARG_PREFILL_TENANT_NAME);
                args.remove(ARG_PREFILL_TENANT_PHONE);
                if ("RENTED".equalsIgnoreCase(r.getStatus())) {
                    Toast.makeText(requireContext(), "Phòng " + (r.getRoomCode() != null ? r.getRoomCode() : "") + " đã được cho thuê rồi.", Toast.LENGTH_SHORT).show();
                } else {
                    openConfirmRentalSheet(r, tenantName, tenantPhone);
                }
                return;
            }
        }
    }

    @Override
    public void onConfirmRental(Room room) {
        openConfirmRentalSheet(room, null, null);
    }

    private void openConfirmRentalSheet(Room room, String prefillTenantName, String prefillTenantPhone) {
        if (room == null || !isAdded()) return;
        LandlordConfirmRentalBottomSheet bottomSheet = LandlordConfirmRentalBottomSheet.newInstance(room, prefillTenantName, prefillTenantPhone);
        bottomSheet.setOnRentalConfirmedListener((targetRoom, tenantName, tenantPhone, leaseEndDate, deposit) -> {
            viewModel.confirmRental(targetRoom, tenantName, tenantPhone, leaseEndDate, deposit);
            com.project.homefinder.core.util.NotificationHelper.addNotification(
                    requireContext(),
                    "🔑 Cho thuê phòng thành công",
                    "Phòng " + (targetRoom.getRoomCode() != null ? targetRoom.getRoomCode() : "") + " đã bàn giao cho khách " + tenantName + ". Hạn HĐ: " + leaseEndDate + ".",
                    true
            );
        });
        bottomSheet.show(getChildFragmentManager(), "confirm_rental_sheet");
    }

    @Override
    public void onDuplicateRoom(Room room) {
        if (room == null) return;
        LandlordDuplicateRoomBottomSheet bottomSheet = LandlordDuplicateRoomBottomSheet.newInstance(room);
        bottomSheet.setOnRoomDuplicatedListener((sourceRoom, newRoomCode, newFloor, newArea, newPrice) -> {
            viewModel.duplicateRoom(sourceRoom, newRoomCode, newFloor, newArea, newPrice);
        });
        bottomSheet.show(getChildFragmentManager(), "duplicate_room_sheet");
    }

    @Override
    public void onDeleteRoom(Room room) {
        if (room == null) return;
        String code = room.getRoomCode() != null ? room.getRoomCode() : "Phòng";

        // Ràng buộc 1: Phòng đang có khách thuê / hợp đồng hiệu lực (Chặn triệt để)
        boolean isRentedOrOccupied = "RENTED".equalsIgnoreCase(room.getStatus())
                || (room.getTenantName() != null && !room.getTenantName().trim().isEmpty())
                || (room.getLeaseEndDate() != null && !room.getLeaseEndDate().trim().isEmpty())
                || room.isExpiringSoon();

        if (isRentedOrOccupied) {
            String tenant = room.getTenantName() != null && !room.getTenantName().trim().isEmpty() ? room.getTenantName() : "Khách thuê";
            String endDate = room.getLeaseEndDate() != null ? room.getLeaseEndDate() : "Đang hiệu lực";
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_WARNING)
                    .setIcon("⚠️")
                    .setTitle("Không thể xóa phòng đang có khách thuê")
                    .setSubtitle(code + " đang có hợp đồng thuê hoạt động. Để bảo đảm quyền lợi đôi bên và tính toàn vẹn dữ liệu, bạn cần thực hiện thủ tục thanh lý hoặc kết thúc hợp đồng trước khi xóa phòng.")
                    .addInfoRow("Mã phòng", code)
                    .addInfoRow("Khách thuê", tenant)
                    .addInfoRow("Hạn hợp đồng", endDate)
                    .setPrimaryButton("Đã hiểu", null)
                    .show();
            return;
        }

        // Ràng buộc 2: Phòng đang có lịch hẹn xem phòng chưa xử lý
        if (room.getAppointmentCount() > 0) {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_WARNING)
                    .setIcon("📅")
                    .setTitle("Không thể xóa phòng đang có lịch hẹn")
                    .setSubtitle(code + " hiện đang có " + room.getAppointmentCount() + " lịch hẹn xem phòng từ khách thuê chưa được xử lý. Vui lòng phản hồi hoặc hủy lịch hẹn trước khi xóa.")
                    .addInfoRow("Mã phòng", code)
                    .addInfoRow("Lịch hẹn chờ duyệt", room.getAppointmentCount() + " cuộc hẹn")
                    .setPrimaryButton("Đã hiểu", null)
                    .show();
            return;
        }

        // Ràng buộc 3: Đủ điều kiện xóa (Phòng trống, không có lịch hẹn) -> Hộp thoại xác nhận nguy hiểm
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_DANGER)
                .setIcon("🗑️")
                .setTitle("Xác nhận xóa " + code + "?")
                .setSubtitle("Bạn có chắc chắn muốn xóa phòng này khỏi danh mục quản lý? Mọi thông tin giá thuê, hình ảnh và cài đặt sẽ bị xóa vĩnh viễn và không thể khôi phục.")
                .addInfoRow("Mã phòng", code)
                .addInfoRow("Địa chỉ", room.getAddress() != null ? room.getAddress() : "Chưa xác định")
                .addInfoRow("Trạng thái", "Phòng trống (Hợp lệ để xóa)")
                .setPrimaryButton("Xác nhận xóa vĩnh viễn", dialog -> {
                    viewModel.deleteRoom(room);
                })
                .setSecondaryButton("Hủy bỏ", null)
                .show();
    }

    private void navigateToPostRoom() {
        try {
            NavController navController = Navigation.findNavController(requireView());
            navController.navigate(R.id.action_rooms_to_post_room);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Không thể mở trang đăng tin", Toast.LENGTH_SHORT).show();
        }
    }

    private void showFilterBuildingDialog() {
        List<Room> rooms = viewModel.filteredRooms.getValue();
        if (rooms == null || rooms.isEmpty()) {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("🏢")
                    .setTitle("Cơ sở phòng trọ")
                    .setSubtitle("Bạn chưa đăng phòng trọ nào để phân loại cơ sở. Hãy đăng phòng đầu tiên để bắt đầu quản lý!")
                    .setPrimaryButton("Đăng phòng ngay", dialog -> navigateToPostRoom())
                    .setSecondaryButton("Đóng", null)
                    .show();
            return;
        }

        java.util.Map<String, Integer> buildingMap = new java.util.LinkedHashMap<>();
        for (Room r : rooms) {
            String addr = r.getAddress();
            if (addr == null || addr.trim().isEmpty()) {
                addr = r.getBuildingName() != null ? r.getBuildingName() : "Cơ sở hoạt động";
            }
            addr = addr.trim();
            buildingMap.put(addr, buildingMap.getOrDefault(addr, 0) + 1);
        }

        RentHubDialog.Builder builder = RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🏢")
                .setTitle("Chọn cơ sở hiển thị")
                .setSubtitle("Lọc danh sách theo từng cơ sở hoặc xem toàn bộ danh mục phòng:")
                .addInfoRow("Tất cả cơ sở", rooms.size() + " phòng (" + buildingMap.size() + " cơ sở)");

        int idx = 1;
        String firstBuilding = null;
        for (java.util.Map.Entry<String, Integer> entry : buildingMap.entrySet()) {
            if (firstBuilding == null) firstBuilding = entry.getKey();
            builder.addInfoRow("Cơ sở " + idx, entry.getKey() + " (" + entry.getValue() + " phòng)");
            idx++;
        }

        final String filterKeyword = firstBuilding != null ? firstBuilding : "";
        builder.setPrimaryButton("Hiển thị tất cả", dialog -> viewModel.search(""));
        if (!filterKeyword.isEmpty()) {
            builder.setSecondaryButton("Lọc cơ sở 1", dialog -> viewModel.search(filterKeyword));
        } else {
            builder.setSecondaryButton("Đóng", null);
        }
        builder.show();
    }

    private void showAdvancedFilterDialog() {
        List<Room> rooms = viewModel.filteredRooms.getValue();
        int under3m = 0, from3to4m = 0, over4m = 0;
        if (rooms != null) {
            for (Room r : rooms) {
                if (r.getPrice() < 3000000) under3m++;
                else if (r.getPrice() <= 4000000) from3to4m++;
                else over4m++;
            }
        }
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("⚙️")
                .setTitle("Bộ lọc quản lý phòng")
                .setSubtitle("Thống kê phòng theo các phân khúc giá thuê hiện tại:")
                .addInfoRow("Dưới 3 triệu", under3m + " phòng")
                .addInfoRow("3 - 4 triệu", from3to4m + " phòng")
                .addInfoRow("Trên 4 triệu", over4m + " phòng")
                .setPrimaryButton("Đóng", null)
                .setSecondaryButton("Đặt lại bộ lọc", dialog -> viewModel.setFilter(LandlordRoomsViewModel.FILTER_ALL))
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (adapter != null) {
            adapter.setOnRoomActionListener(null);
        }
        if (binding != null) {
            binding.rvLandlordRooms.setAdapter(null);
        }
        binding = null;
    }
}
