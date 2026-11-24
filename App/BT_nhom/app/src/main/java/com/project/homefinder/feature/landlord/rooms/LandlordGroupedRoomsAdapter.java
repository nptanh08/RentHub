package com.project.homefinder.feature.landlord.rooms;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.databinding.ItemLandlordBuildingHeaderBinding;
import com.project.homefinder.databinding.ItemLandlordUnitRowBinding;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Adapter hiển thị danh sách phòng theo mô hình "1 Bài Đăng / Cơ Sở Đa Căn" (Multi-unit Property Card)
 * nhưng phẳng hóa thành 2 ViewType (BuildingHeader + UnitRow) để RecyclerView tái sử dụng ViewHolder
 * chuẩn chỉnh — tránh inflate toàn bộ hàng chục phòng cùng lúc trên Main Thread gây giật / ANR.
 */
public class LandlordGroupedRoomsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_BUILDING_HEADER = 0;
    private static final int VIEW_TYPE_UNIT_ROW = 1;

    private static final DecimalFormat PRICE_FORMAT = new DecimalFormat("#.#");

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

    private interface RowItem {
        int getViewType();
        String getItemKey();
        String getContentSignature();
    }

    private static final class BuildingHeaderItem implements RowItem {
        final String buildingName;
        final String address;
        final double minPrice;
        final double maxPrice;
        final int totalRooms;
        final int availableRooms;
        final Room representativeRoom;
        final String contentSignature;

        BuildingHeaderItem(String buildingName, String address, double minPrice, double maxPrice,
                           int totalRooms, int availableRooms, Room representativeRoom) {
            this.buildingName = buildingName;
            this.address = address;
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
            this.totalRooms = totalRooms;
            this.availableRooms = availableRooms;
            this.representativeRoom = representativeRoom;
            this.contentSignature = buildingName + "|" + address + "|" + minPrice + "|" + maxPrice
                    + "|" + totalRooms + "|" + availableRooms
                    + "|" + (representativeRoom != null ? safe(representativeRoom.getId()) : "");
        }

        @Override
        public int getViewType() {
            return VIEW_TYPE_BUILDING_HEADER;
        }

        @Override
        public String getItemKey() {
            return "H:" + buildingName;
        }

        @Override
        public String getContentSignature() {
            return contentSignature;
        }
    }

    private static final class UnitRowItem implements RowItem {
        final Room room;
        final boolean isLastInBuilding;
        final String itemKey;
        final String contentSignature;

        UnitRowItem(Room room, String buildingName, int indexInBuilding, boolean isLastInBuilding) {
            this.room = room;
            this.isLastInBuilding = isLastInBuilding;
            String id = room.getId() != null ? room.getId().trim() : "";
            this.itemKey = !id.isEmpty()
                    ? ("U:" + id)
                    : ("U:" + buildingName + "#" + indexInBuilding + "#" + safe(room.getRoomCode()));
            this.contentSignature = buildRoomSignature(room, isLastInBuilding);
        }

        private static String buildRoomSignature(Room r, boolean isLast) {
            List<String> amenities = r.getAmenities();
            String a1 = (amenities != null && !amenities.isEmpty()) ? safe(amenities.get(0)) : "";
            String a2 = (amenities != null && amenities.size() > 1) ? safe(amenities.get(1)) : "";
            return safe(r.getId())
                    + "|" + safe(r.getTitle())
                    + "|" + safe(r.getRoomCode())
                    + "|" + safe(r.getFloor())
                    + "|" + r.getArea()
                    + "|" + r.getPrice()
                    + "|" + r.getDeposit()
                    + "|" + safe(r.getImageUrl())
                    + "|" + safe(r.getStatus())
                    + "|" + safe(r.getModerationStatus())
                    + "|" + r.isListingActive()
                    + "|" + safe(r.getTenantName())
                    + "|" + safe(r.getTenantPhone())
                    + "|" + safe(r.getLeaseEndDate())
                    + "|" + r.isExpiringSoon()
                    + "|" + r.getExpiringDaysLeft()
                    + "|" + safe(r.getExpiringNotice())
                    + "|" + r.getAppointmentCount()
                    + "|" + a1 + "," + a2
                    + "|" + isLast;
        }

        @Override
        public int getViewType() {
            return VIEW_TYPE_UNIT_ROW;
        }

        @Override
        public String getItemKey() {
            return itemKey;
        }

        @Override
        public String getContentSignature() {
            return contentSignature;
        }
    }

    private final List<RowItem> rows = new ArrayList<>();
    private final Map<String, String> activeReportWarnings = new LinkedHashMap<>();
    private OnRoomActionListener actionListener;

    public void setOnRoomActionListener(OnRoomActionListener listener) {
        this.actionListener = listener;
    }

    public void setActiveReportWarnings(Map<String, String> warnings) {
        Map<String, String> incoming = warnings != null ? warnings : new LinkedHashMap<>();
        if (incoming.equals(activeReportWarnings)) {
            return;
        }
        Map<String, String> previous = new LinkedHashMap<>(activeReportWarnings);
        activeReportWarnings.clear();
        activeReportWarnings.putAll(incoming);

        for (int i = 0; i < rows.size(); i++) {
            RowItem row = rows.get(i);
            if (row instanceof UnitRowItem) {
                String roomId = ((UnitRowItem) row).room.getId();
                if (roomId != null) {
                    String oldWarn = previous.get(roomId);
                    String newWarn = activeReportWarnings.get(roomId);
                    if (!Objects.equals(oldWarn, newWarn)) {
                        notifyItemChanged(i);
                    }
                }
            }
        }
    }

    /**
     * Cập nhật danh sách phòng, gom nhóm theo tòa nhà/cơ sở và phẳng hóa thành danh sách RowItem,
     * đồng thời dùng DiffUtil để chỉ rebind những mục thực sự thay đổi.
     */
    public void setData(List<Room> rooms) {
        List<RowItem> newRows = new ArrayList<>();
        if (rooms != null && !rooms.isEmpty()) {
            // 1. Gom nhóm danh sách phòng theo Tòa nhà / Cơ sở
            Map<String, List<Room>> grouped = new LinkedHashMap<>();
            for (Room r : rooms) {
                if (r == null) continue;
                String bName = r.getBuildingName();
                if (bName == null || bName.trim().isEmpty()) {
                    bName = "Tòa nhà: " + (r.getAddress() != null ? r.getAddress() : "Cơ sở chính");
                }
                List<Room> group = grouped.get(bName);
                if (group == null) {
                    group = new ArrayList<>();
                    grouped.put(bName, group);
                }
                group.add(r);
            }

            // 2. Chuyển đổi thành Header + các UnitRow phẳng hóa (tái sử dụng ViewHolder)
            for (Map.Entry<String, List<Room>> entry : grouped.entrySet()) {
                String buildingName = entry.getKey();
                List<Room> groupRooms = entry.getValue();
                if (groupRooms.isEmpty()) continue;

                int total = groupRooms.size();
                int avail = 0;
                double minP = Double.MAX_VALUE;
                double maxP = 0.0;

                for (Room r : groupRooms) {
                    boolean isOccupied = "RENTED".equalsIgnoreCase(r.getStatus())
                            || (r.getTenantName() != null && !r.getTenantName().trim().isEmpty())
                            || (r.getLeaseEndDate() != null && !r.getLeaseEndDate().trim().isEmpty())
                            || r.isExpiringSoon();
                    if (!isOccupied) {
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

                newRows.add(new BuildingHeaderItem(
                        buildingName, bAddress, minP, maxP, total, avail, repRoom
                ));

                for (int i = 0; i < groupRooms.size(); i++) {
                    newRows.add(new UnitRowItem(
                            groupRooms.get(i), buildingName, i, i == groupRooms.size() - 1
                    ));
                }
            }
        }

        List<RowItem> oldRows = new ArrayList<>(rows);
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return oldRows.size();
            }

            @Override
            public int getNewListSize() {
                return newRows.size();
            }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                return oldRows.get(oldItemPosition).getItemKey()
                        .equals(newRows.get(newItemPosition).getItemKey());
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                return oldRows.get(oldItemPosition).getContentSignature()
                        .equals(newRows.get(newItemPosition).getContentSignature());
            }
        });

        rows.clear();
        rows.addAll(newRows);
        diffResult.dispatchUpdatesTo(this);
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position).getViewType();
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_BUILDING_HEADER) {
            ItemLandlordBuildingHeaderBinding binding =
                    ItemLandlordBuildingHeaderBinding.inflate(inflater, parent, false);
            return new BuildingHeaderViewHolder(binding);
        } else {
            ItemLandlordUnitRowBinding binding =
                    ItemLandlordUnitRowBinding.inflate(inflater, parent, false);
            return new UnitRowViewHolder(binding);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        RowItem item = rows.get(position);
        if (holder instanceof BuildingHeaderViewHolder && item instanceof BuildingHeaderItem) {
            bindBuildingHeader((BuildingHeaderViewHolder) holder, (BuildingHeaderItem) item);
        } else if (holder instanceof UnitRowViewHolder && item instanceof UnitRowItem) {
            UnitRowItem unitRow = (UnitRowItem) item;
            bindUnitRow((UnitRowViewHolder) holder,
                    holder.itemView.getContext(),
                    unitRow.room,
                    unitRow.isLastInBuilding);
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder holder) {
        super.onViewRecycled(holder);
        if (holder instanceof UnitRowViewHolder) {
            try {
                Glide.with(((UnitRowViewHolder) holder).binding.ivUnitThumb)
                        .clear(((UnitRowViewHolder) holder).binding.ivUnitThumb);
            } catch (IllegalArgumentException ignored) {
                // Activity/Fragment đã bị hủy trong quá trình teardown; Glide tự giải phóng request.
            }
        }
    }

    private Room resolveRoomAt(int position) {
        if (position == RecyclerView.NO_POSITION || position < 0 || position >= rows.size()) {
            return null;
        }
        RowItem item = rows.get(position);
        if (item instanceof UnitRowItem) {
            return ((UnitRowItem) item).room;
        }
        if (item instanceof BuildingHeaderItem) {
            return ((BuildingHeaderItem) item).representativeRoom;
        }
        return null;
    }

    private void bindBuildingHeader(BuildingHeaderViewHolder holder, BuildingHeaderItem buildingItem) {
        ItemLandlordBuildingHeaderBinding b = holder.binding;

        // 1. Tiêu đề tòa nhà & Địa chỉ
        b.tvBuildingTitle.setText(buildingItem.buildingName);
        b.tvBuildingAddress.setText(buildingItem.address);

        // 2. Khoảng giá thuê trong cơ sở
        if (buildingItem.minPrice > 0 && buildingItem.maxPrice > 0) {
            if (Double.compare(buildingItem.minPrice, buildingItem.maxPrice) == 0) {
                b.tvBuildingPriceRange.setText(formatPrice(buildingItem.minPrice) + "/tháng");
            } else {
                b.tvBuildingPriceRange.setText(String.format("Khoảng giá: %s - %s/tháng",
                        formatPrice(buildingItem.minPrice), formatPrice(buildingItem.maxPrice)));
            }
        } else {
            b.tvBuildingPriceRange.setText("Giá thỏa thuận");
        }

        // 3. Badge thống kê số căn trong cơ sở
        b.tvBuildingStatsBadge.setText(String.format("Đang có %d căn trống / %d căn",
                buildingItem.availableRooms, buildingItem.totalRooms));
    }

    private void bindUnitRow(UnitRowViewHolder holder, Context context, Room unit, boolean isLastUnit) {
        ItemLandlordUnitRowBinding unitBinding = holder.binding;

        // Viền liền mạch với Header tòa nhà + bo góc dưới và khoảng cách ở căn cuối cùng
        unitBinding.layoutUnitRowRoot.setBackgroundResource(
                isLastUnit ? R.drawable.bg_building_unit_bottom : R.drawable.bg_building_unit_middle
        );
        ViewGroup.LayoutParams lp = unitBinding.layoutUnitRowRoot.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            int desiredBottomMargin = isLastUnit ? dpToPx(context, 16) : 0;
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
            if (mlp.bottomMargin != desiredBottomMargin) {
                mlp.bottomMargin = desiredBottomMargin;
                unitBinding.layoutUnitRowRoot.setLayoutParams(mlp);
            }
        }

        // 1. Tầng & Diện tích chi tiết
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

        // 3. Ảnh phòng (Decode đúng kích thước thumbnail để tránh tốn RAM/CPU trên emulator)
        if (unit.getImageUrl() != null && !unit.getImageUrl().isEmpty()) {
            Glide.with(unitBinding.ivUnitThumb)
                    .load(unit.getImageUrl())
                    .override(240, 240)
                    .placeholder(R.drawable.placeholder_room)
                    .error(R.drawable.placeholder_room)
                    .centerCrop()
                    .into(unitBinding.ivUnitThumb);
        } else {
            Glide.with(unitBinding.ivUnitThumb).clear(unitBinding.ivUnitThumb);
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

            int aptCount = unit.getAppointmentCount();
            if (aptCount > 0) {
                unitBinding.btnViewAppointments.setText("Hẹn (" + aptCount + ")");
                unitBinding.dotAppointmentBadge.setVisibility(View.VISIBLE);
            } else {
                unitBinding.btnViewAppointments.setText("Hẹn xem");
                unitBinding.dotAppointmentBadge.setVisibility(View.GONE);
            }
        }

        // 5. Thanh Switch Bật / Tắt trạng thái đăng tin (dùng cờ isBindingSwitch để không bắn callback khi bind)
        holder.isBindingSwitch = true;
        try {
            unitBinding.switchListingStatus.setChecked(unit.isListingActive());
            unitBinding.switchListingStatus.jumpDrawablesToCurrentState();
            updateSwitchUi(unitBinding, context, unit);
        } finally {
            holder.isBindingSwitch = false;
        }

        // 6. Divider giữa các căn (Ẩn ở căn cuối cùng trong tòa)
        unitBinding.unitDivider.setVisibility(isLastUnit ? View.GONE : View.VISIBLE);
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
        } else if ("HIDDEN".equalsIgnoreCase(moderation) || "HIDDEN".equalsIgnoreCase(item.getStatus())) {
            binding.switchListingStatus.setEnabled(false);
            String warn = item.getId() != null ? activeReportWarnings.get(item.getId()) : null;
            binding.tvListingStatus.setText(warn != null && !warn.isEmpty() ? ("⚠️ " + warn) : "Trạng thái: Bị Admin tạm ẩn");
            binding.tvListingActiveHint.setText("Tạm ẩn vi phạm 🚫");
            binding.tvListingActiveHint.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_rejected_bg)));
            binding.tvListingActiveHint.setTextColor(
                    ContextCompat.getColor(context, R.color.status_rejected));
        } else if (isActive) {
            binding.switchListingStatus.setEnabled(true);
            String warn = item.getId() != null ? activeReportWarnings.get(item.getId()) : null;
            if (warn != null && !warn.isEmpty()) {
                binding.tvListingStatus.setText("⚠️ " + warn);
                binding.tvListingActiveHint.setText("Cần kiểm tra ⚠️");
                binding.tvListingActiveHint.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_pending_bg)));
                binding.tvListingActiveHint.setTextColor(
                        ContextCompat.getColor(context, R.color.status_pending));
            } else {
                binding.tvListingStatus.setText("Trạng thái: Còn trống");
                binding.tvListingActiveHint.setText("Đang hiển thị tin");
                binding.tvListingActiveHint.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_available_bg)));
                binding.tvListingActiveHint.setTextColor(
                        ContextCompat.getColor(context, R.color.status_available));
            }
        } else {
            binding.switchListingStatus.setEnabled(true);
            String warn = item.getId() != null ? activeReportWarnings.get(item.getId()) : null;
            if (warn != null && !warn.isEmpty()) {
                binding.tvListingStatus.setText("⚠️ " + warn);
                binding.tvListingActiveHint.setText("Cần kiểm tra ⚠️");
                binding.tvListingActiveHint.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_pending_bg)));
                binding.tvListingActiveHint.setTextColor(
                        ContextCompat.getColor(context, R.color.status_pending));
            } else {
                binding.tvListingStatus.setText("Trạng thái: Đang ẩn tin");
                binding.tvListingActiveHint.setText("Đang ẩn tin");
                binding.tvListingActiveHint.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_container_highest)));
                binding.tvListingActiveHint.setTextColor(
                        ContextCompat.getColor(context, R.color.text_secondary));
            }
        }
    }

    private static String formatPrice(double price) {
        double inMillions = price / 1_000_000.0;
        synchronized (PRICE_FORMAT) {
            return PRICE_FORMAT.format(inMillions) + " tr";
        }
    }

    private static int dpToPx(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }

    private static String safe(String s) {
        return s != null ? s : "";
    }

    public class BuildingHeaderViewHolder extends RecyclerView.ViewHolder {
        final ItemLandlordBuildingHeaderBinding binding;

        public BuildingHeaderViewHolder(@NonNull ItemLandlordBuildingHeaderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.btnAddUnitToBuilding.setOnClickListener(v -> {
                Room room = resolveRoomAt(getBindingAdapterPosition());
                if (actionListener != null && room != null) {
                    actionListener.onDuplicateRoom(room);
                }
            });
        }
    }

    public class UnitRowViewHolder extends RecyclerView.ViewHolder {
        final ItemLandlordUnitRowBinding binding;
        boolean isBindingSwitch = false;

        public UnitRowViewHolder(@NonNull ItemLandlordUnitRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            binding.switchListingStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isBindingSwitch) return;
                Room room = resolveRoomAt(getBindingAdapterPosition());
                if (room == null) return;
                room.setListingActive(isChecked);
                updateSwitchUi(binding, buttonView.getContext(), room);
                if (actionListener != null) {
                    actionListener.onListingToggle(room, isChecked);
                }
            });

            binding.layoutUnitRowRoot.setOnClickListener(v -> {
                Room room = resolveRoomAt(getBindingAdapterPosition());
                if (actionListener != null && room != null) actionListener.onRoomClick(room);
            });

            binding.btnRentRoom.setOnClickListener(v -> {
                Room room = resolveRoomAt(getBindingAdapterPosition());
                if (actionListener != null && room != null) actionListener.onConfirmRental(room);
            });

            binding.btnEditListing.setOnClickListener(v -> {
                Room room = resolveRoomAt(getBindingAdapterPosition());
                if (actionListener != null && room != null) actionListener.onEditListing(room);
            });

            binding.btnViewAppointments.setOnClickListener(v -> {
                Room room = resolveRoomAt(getBindingAdapterPosition());
                if (actionListener != null && room != null) actionListener.onViewAppointments(room);
            });

            binding.btnViewListing.setOnClickListener(v -> {
                Room room = resolveRoomAt(getBindingAdapterPosition());
                if (actionListener != null && room != null) actionListener.onViewListing(room);
            });

            binding.btnDeleteRoom.setOnClickListener(v -> {
                Room room = resolveRoomAt(getBindingAdapterPosition());
                if (actionListener != null && room != null) actionListener.onDeleteRoom(room);
            });

            binding.btnViewContract.setOnClickListener(v -> {
                Room room = resolveRoomAt(getBindingAdapterPosition());
                if (actionListener != null && room != null) actionListener.onContract(room);
            });

            binding.btnCollectRent.setOnClickListener(v -> {
                Room room = resolveRoomAt(getBindingAdapterPosition());
                if (actionListener != null && room != null) actionListener.onCollectRent(room);
            });

            binding.btnReportEarlyCheckout.setOnClickListener(v -> {
                Room room = resolveRoomAt(getBindingAdapterPosition());
                if (actionListener != null && room != null) actionListener.onEarlyCheckout(room);
            });

            binding.btnPublishNow.setOnClickListener(v -> {
                Room room = resolveRoomAt(getBindingAdapterPosition());
                if (actionListener != null && room != null) actionListener.onPublishNow(room);
            });

            binding.btnContractExpiring.setOnClickListener(v -> {
                Room room = resolveRoomAt(getBindingAdapterPosition());
                if (actionListener != null && room != null) actionListener.onContract(room);
            });
        }
    }
}
