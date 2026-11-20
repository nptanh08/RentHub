package com.project.homefinder.feature.landlord.rooms;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.databinding.ItemLandlordBuildingCardBinding;
import com.project.homefinder.databinding.ItemLandlordUnitRowBinding;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter hiển thị danh sách phòng theo mô hình "1 Bài Đăng / Cơ Sở Đa Căn" (Multi-unit Property Card)
 * Tránh lặp bài viết cho cùng một tòa nhà/khu trọ, gom nhóm tất cả các căn hộ vào cùng một thẻ tòa nhà
 * hiển thị số tầng, diện tích chi tiết (ví dụ: Tầng 3 • 25 m²), giá và trạng thái rõ ràng.
 */
public class LandlordGroupedRoomsAdapter extends RecyclerView.Adapter<LandlordGroupedRoomsAdapter.BuildingCardViewHolder> {

    public interface OnRoomActionListener {
        void onRoomClick(Room room);
        void onListingToggle(Room room, boolean isActive);
        void onEditListing(Room room);
        void onViewAppointments(Room room);
        void onViewListing(Room room);
        void onContract(Room room);
        void onCollectRent(Room room);
        void onEarlyCheckout(Room room);
        void onPublishNow(Room room);
        void onConfirmRental(Room room);
        void onDuplicateRoom(Room room);
        void onDeleteRoom(Room room);
    }

    /**
     * Model đại diện cho một Khối Bài Viết Cơ Sở / Tòa Nhà Đa Căn
     */
    public static class BuildingCardItem {
        private final String buildingName;
        private final String address;
        private final double minPrice;
        private final double maxPrice;
        private final int totalRooms;
        private final int availableRooms;
        private final int rentedRooms;
        private final Room representativeRoom;
        private final List<Room> units;

        public BuildingCardItem(String buildingName, String address, double minPrice, double maxPrice,
                                int totalRooms, int availableRooms, int rentedRooms,
                                Room representativeRoom, List<Room> units) {
            this.buildingName = buildingName;
            this.address = address;
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
            this.totalRooms = totalRooms;
            this.availableRooms = availableRooms;
            this.rentedRooms = rentedRooms;
            this.representativeRoom = representativeRoom;
            this.units = units;
        }

        public String getBuildingName() { return buildingName; }
        public String getAddress() { return address; }
        public double getMinPrice() { return minPrice; }
        public double getMaxPrice() { return maxPrice; }
        public int getTotalRooms() { return totalRooms; }
        public int getAvailableRooms() { return availableRooms; }
        public int getRentedRooms() { return rentedRooms; }
        public Room getRepresentativeRoom() { return representativeRoom; }
        public List<Room> getUnits() { return units; }
    }

    private final List<BuildingCardItem> buildingCards = new ArrayList<>();
    private OnRoomActionListener actionListener;

    public void setOnRoomActionListener(OnRoomActionListener listener) {
        this.actionListener = listener;
    }

    /**
     * Cập nhật danh sách phòng và tự động gom nhóm thành các Thẻ Cơ Sở / Tòa Nhà Đa Căn
     */
    public void setData(List<Room> rooms) {
        buildingCards.clear();
        if (rooms == null || rooms.isEmpty()) {
            notifyDataSetChanged();
            return;
        }

        // 1. Gom nhóm danh sách phòng theo Tòa nhà / Cơ sở
        Map<String, List<Room>> grouped = new LinkedHashMap<>();
        for (Room r : rooms) {
            String bName = r.getBuildingName();
            if (bName == null || bName.trim().isEmpty()) {
                bName = "Tòa nhà: " + (r.getAddress() != null ? r.getAddress() : "Cơ sở chính");
            }
            if (!grouped.containsKey(bName)) {
                grouped.put(bName, new ArrayList<>());
            }
            grouped.get(bName).add(r);
        }

        // 2. Chuyển đổi thành cấu trúc Thẻ Tòa Nhà Đa Căn (BuildingCardItem)
        for (Map.Entry<String, List<Room>> entry : grouped.entrySet()) {
            String buildingName = entry.getKey();
            List<Room> groupRooms = entry.getValue();

            int total = groupRooms.size();
            int avail = 0;
            int rented = 0;
            double minP = Double.MAX_VALUE;
            double maxP = 0.0;

            for (Room r : groupRooms) {
                boolean isOccupied = "RENTED".equalsIgnoreCase(r.getStatus())
                        || (r.getTenantName() != null && !r.getTenantName().trim().isEmpty())
                        || (r.getLeaseEndDate() != null && !r.getLeaseEndDate().trim().isEmpty())
                        || r.isExpiringSoon();
                if (isOccupied) {
                    rented++;
                } else {
                    avail++;
                }

                double p = r.getPrice();
                if (p > 0) {
                    if (p < minP) minP = p;
                    if (p > maxP) maxP = p;
                }
            }

            if (minP == Double.MAX_VALUE) minP = 0.0;

            Room repRoom = groupRooms.get(0);
            String bAddress = repRoom.getAddress() != null ? repRoom.getAddress() : buildingName;

            buildingCards.add(new BuildingCardItem(
                    buildingName,
                    bAddress,
                    minP,
                    maxP,
                    total,
                    avail,
                    rented,
                    repRoom,
                    groupRooms
            ));
        }

        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return buildingCards.size();
    }

    @NonNull
    @Override
    public BuildingCardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemLandlordBuildingCardBinding binding =
                ItemLandlordBuildingCardBinding.inflate(inflater, parent, false);
        return new BuildingCardViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BuildingCardViewHolder holder, int position) {
        BuildingCardItem item = buildingCards.get(position);
        bindBuildingCard(holder, item);
    }

    private void bindBuildingCard(BuildingCardViewHolder holder, BuildingCardItem buildingItem) {
        ItemLandlordBuildingCardBinding b = holder.binding;
        Context context = b.getRoot().getContext();

        // 1. Tiêu đề tòa nhà & Địa chỉ
        b.tvBuildingTitle.setText(buildingItem.getBuildingName());
        b.tvBuildingAddress.setText(buildingItem.getAddress());

        // 2. Khoảng giá thuê trong cơ sở
        if (buildingItem.getMinPrice() > 0 && buildingItem.getMaxPrice() > 0) {
            if (Double.compare(buildingItem.getMinPrice(), buildingItem.getMaxPrice()) == 0) {
                b.tvBuildingPriceRange.setText(formatPrice(buildingItem.getMinPrice()) + "/tháng");
            } else {
                b.tvBuildingPriceRange.setText(String.format("Khoảng giá: %s - %s/tháng",
                        formatPrice(buildingItem.getMinPrice()), formatPrice(buildingItem.getMaxPrice())));
            }
        } else {
            b.tvBuildingPriceRange.setText("Giá thỏa thuận");
        }

        // 3. Badge thống kê số căn trong cơ sở
        b.tvBuildingStatsBadge.setText(String.format("Đang có %d căn trống / %d căn",
                buildingItem.getAvailableRooms(), buildingItem.getTotalRooms()));

        // 4. Nút "+ Thêm căn" cho Tòa Nhà này
        b.btnAddUnitToBuilding.setOnClickListener(v -> {
            if (actionListener != null && buildingItem.getRepresentativeRoom() != null) {
                actionListener.onDuplicateRoom(buildingItem.getRepresentativeRoom());
            }
        });

        // 5. Danh Sách Các Căn Hộ Của Tòa Nhà (Render trực tiếp bên trong Card Bài Viết)
        b.layoutUnitsContainer.removeAllViews();
        List<Room> units = buildingItem.getUnits();
        LayoutInflater inflater = LayoutInflater.from(context);

        for (int i = 0; i < units.size(); i++) {
            Room unit = units.get(i);
            ItemLandlordUnitRowBinding unitBinding =
                    ItemLandlordUnitRowBinding.inflate(inflater, b.layoutUnitsContainer, false);

            bindUnitRow(unitBinding, context, unit, i == units.size() - 1);
            b.layoutUnitsContainer.addView(unitBinding.getRoot());
        }
    }

    private void bindUnitRow(ItemLandlordUnitRowBinding unitBinding, Context context, Room unit, boolean isLastUnit) {
        // 1. Tầng & Diện tích chi tiết (Hiển thị rõ ràng, không dùng mã phòng thô cứng)
        String floor = unit.getFloor() != null && !unit.getFloor().trim().isEmpty()
                ? unit.getFloor().trim()
                : "Tầng 1";
        String area = unit.getFormattedArea() != null && !unit.getFormattedArea().trim().isEmpty()
                ? unit.getFormattedArea().trim()
                : "25m²";

        unitBinding.tvFloorArea.setText(floor + " • " + area);
        unitBinding.tvUnitTitle.setText(String.format("Căn %s • Diện tích %s", floor, area));

        // 2. Giá thuê
        unitBinding.tvUnitPrice.setText(unit.getFormattedPrice());

        // 3. Ảnh phòng (Thumbnail sạch đẹp, không có badge đen che ảnh)
        if (unit.getImageUrl() != null && !unit.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(unit.getImageUrl())
                    .placeholder(R.drawable.placeholder_room)
                    .error(R.drawable.placeholder_room)
                    .centerCrop()
                    .into(unitBinding.ivUnitThumb);
        } else {
            unitBinding.ivUnitThumb.setImageResource(R.drawable.placeholder_room);
        }

        // 4. Trạng thái phân loại: Sắp trống vs Đã thuê vs Còn phòng
        boolean isOccupied = "RENTED".equalsIgnoreCase(unit.getStatus())
                || (unit.getTenantName() != null && !unit.getTenantName().trim().isEmpty())
                || (unit.getLeaseEndDate() != null && !unit.getLeaseEndDate().trim().isEmpty())
                || unit.isExpiringSoon();

        // Ẩn nút xóa hoàn toàn nếu phòng đang có người thuê hoặc hợp đồng có hiệu lực
        unitBinding.btnDeleteRoom.setVisibility(isOccupied ? View.GONE : View.VISIBLE);

        if (unit.isExpiringSoon()) {
            // --- TRƯỜNG HỢP: SẮP TRỐNG (CẢNH BÁO HẾT HẠN) ---
            unitBinding.layoutExpiringBanner.setVisibility(View.VISIBLE);
            String notice = unit.getExpiringNotice() != null && !unit.getExpiringNotice().isEmpty()
                    ? unit.getExpiringNotice()
                    : context.getString(R.string.landlord_filter_expiring);
            unitBinding.tvExpiringNotice.setText(notice);
            unitBinding.tvExpiringDays.setText("Còn " + unit.getExpiringDaysLeft() + " ngày");

            unitBinding.layoutRentedOverlay.setVisibility(View.GONE);
            unitBinding.layoutAmenitiesTags.setVisibility(View.GONE);
            unitBinding.layoutTenantInfo.setVisibility(View.VISIBLE);
            unitBinding.tvTenantInfo.setText("Đang thuê: " + (unit.getTenantName() != null ? unit.getTenantName() : "Khách thuê")
                    + " (Hết hạn " + (unit.getLeaseEndDate() != null ? unit.getLeaseEndDate() : "sắp tới") + ")");

            unitBinding.layoutAvailableActions.setVisibility(View.GONE);
            unitBinding.layoutRentedActions.setVisibility(View.GONE);
            unitBinding.layoutExpiringActions.setVisibility(View.VISIBLE);

        } else if ("RENTED".equalsIgnoreCase(unit.getStatus())) {
            // --- TRƯỜNG HỢP: ĐÃ CHO THUÊ ---
            unitBinding.layoutExpiringBanner.setVisibility(View.GONE);
            unitBinding.layoutRentedOverlay.setVisibility(View.VISIBLE);
            unitBinding.layoutAmenitiesTags.setVisibility(View.GONE);
            unitBinding.layoutTenantInfo.setVisibility(View.VISIBLE);
            unitBinding.tvTenantInfo.setText((unit.getTenantName() != null ? unit.getTenantName() : "Khách thuê")
                    + " • Đến " + (unit.getLeaseEndDate() != null ? unit.getLeaseEndDate() : "Hạn hợp đồng"));

            unitBinding.layoutAvailableActions.setVisibility(View.GONE);
            unitBinding.layoutRentedActions.setVisibility(View.VISIBLE);
            unitBinding.layoutExpiringActions.setVisibility(View.GONE);

        } else {
            // --- TRƯỜNG HỢP: CÒN PHÒNG (AVAILABLE) ---
            unitBinding.layoutExpiringBanner.setVisibility(View.GONE);
            unitBinding.layoutRentedOverlay.setVisibility(View.GONE);
            unitBinding.layoutTenantInfo.setVisibility(View.GONE);
            unitBinding.layoutAmenitiesTags.setVisibility(View.VISIBLE);

            // Gán tags tiện ích thực tế (không tự bịa khi rỗng)
            List<String> amenities = unit.getAmenities();
            if (amenities != null && !amenities.isEmpty()) {
                unitBinding.layoutAmenitiesTags.setVisibility(View.VISIBLE);
                unitBinding.tvAmenity1.setText(amenities.get(0));
                unitBinding.tvAmenity1.setVisibility(View.VISIBLE);
                if (amenities.size() > 1) {
                    unitBinding.tvAmenity2.setText(amenities.get(1));
                    unitBinding.tvAmenity2.setVisibility(View.VISIBLE);
                } else {
                    unitBinding.tvAmenity2.setVisibility(View.GONE);
                }
            } else {
                unitBinding.layoutAmenitiesTags.setVisibility(View.GONE);
            }

            unitBinding.layoutAvailableActions.setVisibility(View.VISIBLE);
            unitBinding.layoutRentedActions.setVisibility(View.GONE);
            unitBinding.layoutExpiringActions.setVisibility(View.GONE);

            // Lịch hẹn xem phòng (Chỉ đếm số lượng thực tế, không đếm khống 1)
            int aptCount = unit.getAppointmentCount();
            if (aptCount > 0) {
                unitBinding.btnViewAppointments.setText("Hẹn (" + aptCount + ")");
                unitBinding.dotAppointmentBadge.setVisibility(View.VISIBLE);
            } else {
                unitBinding.btnViewAppointments.setText("Hẹn xem");
                unitBinding.dotAppointmentBadge.setVisibility(View.GONE);
            }
        }

        // 5. Thanh Switch Bật / Tắt trạng thái đăng tin
        setupListingSwitch(unitBinding, context, unit);

        // 6. Gán sự kiện Click các nút hành động của căn
        unitBinding.layoutUnitRowRoot.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onRoomClick(unit);
        });

        unitBinding.btnRentRoom.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onConfirmRental(unit);
        });

        unitBinding.btnEditListing.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onEditListing(unit);
        });

        unitBinding.btnViewAppointments.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onViewAppointments(unit);
        });

        unitBinding.btnViewListing.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onViewListing(unit);
        });

        unitBinding.btnDeleteRoom.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onDeleteRoom(unit);
        });

        unitBinding.btnViewContract.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onContract(unit);
        });

        unitBinding.btnCollectRent.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onCollectRent(unit);
        });

        unitBinding.btnReportEarlyCheckout.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onEarlyCheckout(unit);
        });

        unitBinding.btnPublishNow.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onPublishNow(unit);
        });

        unitBinding.btnContractExpiring.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onContract(unit);
        });

        // 7. Divider giữa các căn (Ẩn ở căn cuối cùng trong tòa)
        unitBinding.unitDivider.setVisibility(isLastUnit ? View.GONE : View.VISIBLE);
    }

    private void setupListingSwitch(ItemLandlordUnitRowBinding binding, Context context, Room item) {
        binding.switchListingStatus.setOnCheckedChangeListener(null);
        binding.switchListingStatus.setChecked(item.isListingActive());
        updateSwitchUi(binding, context, item);

        binding.switchListingStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
            item.setListingActive(isChecked);
            updateSwitchUi(binding, context, item);
            if (actionListener != null) {
                actionListener.onListingToggle(item, isChecked);
            }
        });
    }

    private void updateSwitchUi(ItemLandlordUnitRowBinding binding, Context context, Room item) {
        boolean isActive = item.isListingActive();
        String moderation = item.getModerationStatus();

        if ("PENDING_REVIEW".equalsIgnoreCase(moderation) || "PENDING_REVIEW".equalsIgnoreCase(item.getStatus())) {
            binding.switchListingStatus.setEnabled(false);
            binding.tvListingStatus.setText("Trạng thái: Chờ duyệt");
            binding.tvListingActiveHint.setText("Chờ Admin duyệt ⏳");
            binding.tvListingActiveHint.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_pending_bg)));
            binding.tvListingActiveHint.setTextColor(
                    ContextCompat.getColor(context, R.color.status_pending));
        } else if ("REJECTED".equalsIgnoreCase(moderation) || "REJECTED".equalsIgnoreCase(item.getStatus())) {
            binding.switchListingStatus.setEnabled(false);
            binding.tvListingStatus.setText("Trạng thái: Bị từ chối");
            binding.tvListingActiveHint.setText("Bị từ chối ❌");
            binding.tvListingActiveHint.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_rejected_bg)));
            binding.tvListingActiveHint.setTextColor(
                    ContextCompat.getColor(context, R.color.status_rejected));
        } else if (isActive) {
            binding.switchListingStatus.setEnabled(true);
            binding.tvListingStatus.setText("Trạng thái: Còn trống");
            binding.tvListingActiveHint.setText("Đang hiển thị tin");
            binding.tvListingActiveHint.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_available_bg)));
            binding.tvListingActiveHint.setTextColor(
                    ContextCompat.getColor(context, R.color.status_available));
        } else {
            binding.switchListingStatus.setEnabled(true);
            binding.tvListingStatus.setText("Trạng thái: Đang ẩn tin");
            binding.tvListingActiveHint.setText("Đang ẩn tin");
            binding.tvListingActiveHint.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_container_highest)));
            binding.tvListingActiveHint.setTextColor(
                    ContextCompat.getColor(context, R.color.text_secondary));
        }
    }

    private String formatPrice(double price) {
        double inMillions = price / 1_000_000.0;
        DecimalFormat df = new DecimalFormat("#.#");
        return df.format(inMillions) + " tr";
    }

    public static class BuildingCardViewHolder extends RecyclerView.ViewHolder {
        final ItemLandlordBuildingCardBinding binding;

        public BuildingCardViewHolder(@NonNull ItemLandlordBuildingCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
