package com.project.homefinder.feature.landlord.rooms;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseAdapter;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.databinding.ItemLandlordRoomBinding;

import java.util.List;

public class LandlordRoomsAdapter extends BaseAdapter<Room, ItemLandlordRoomBinding> {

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

    private OnRoomActionListener actionListener;

    public void setOnRoomActionListener(OnRoomActionListener listener) {
        this.actionListener = listener;
    }

    @Override
    protected ItemLandlordRoomBinding inflateItemBinding(@NonNull LayoutInflater inflater, @NonNull ViewGroup parent) {
        return ItemLandlordRoomBinding.inflate(inflater, parent, false);
    }

    @Override
    protected void bindData(@NonNull ItemLandlordRoomBinding binding, Room item, int position) {
        Context context = binding.getRoot().getContext();

        // 1. Mã phòng & Tầng/Diện tích
        String code = item.getRoomCode();
        if (code == null || code.isEmpty()) {
            code = "P." + (position + 101);
        }
        binding.tvRoomCode.setText(code);

        String floorArea = item.getFloor();
        if (floorArea == null || floorArea.isEmpty()) {
            floorArea = item.getFormattedArea();
        }
        binding.tvFloorArea.setText(floorArea);

        // 2. Tiêu đề & Giá
        binding.tvRoomTitle.setText(item.getTitle());
        binding.tvRoomPrice.setText(item.getFormattedPrice());

        // 3. Ảnh phòng (Glide hoặc Placeholder)
        if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(item.getImageUrl())
                    .placeholder(R.drawable.placeholder_room)
                    .error(R.drawable.placeholder_room)
                    .centerCrop()
                    .into(binding.ivRoomThumb);
        } else {
            binding.ivRoomThumb.setImageResource(R.drawable.placeholder_room);
        }

        // 4. Trạng thái phân loại: Sắp trống vs Đã thuê vs Còn phòng
        boolean isOccupied = "RENTED".equalsIgnoreCase(item.getStatus())
                || (item.getTenantName() != null && !item.getTenantName().trim().isEmpty())
                || item.isExpiringSoon();

        // Ẩn nút xóa hoàn toàn nếu phòng đang có người thuê hoặc hợp đồng có hiệu lực
        binding.btnDeleteRoom.setVisibility(isOccupied ? View.GONE : View.VISIBLE);

        if (item.isExpiringSoon()) {
            // --- TRƯỜNG HỢP: SẮP TRỐNG (CẢNH BÁO HẾT HẠN) ---
            binding.layoutExpiringBanner.setVisibility(View.VISIBLE);
            String notice = item.getExpiringNotice() != null && !item.getExpiringNotice().isEmpty()
                    ? item.getExpiringNotice()
                    : context.getString(R.string.landlord_filter_expiring);
            binding.tvExpiringNotice.setText(notice);
            binding.tvExpiringDays.setText("Còn " + item.getExpiringDaysLeft() + " ngày");

            binding.layoutRentedOverlay.setVisibility(View.GONE);
            binding.layoutAmenitiesTags.setVisibility(View.GONE);
            binding.layoutTenantInfo.setVisibility(View.VISIBLE);
            binding.tvTenantInfo.setText("Đang thuê: " + (item.getTenantName() != null ? item.getTenantName() : "Khách thuê")
                    + " (Hết hạn " + (item.getLeaseEndDate() != null ? item.getLeaseEndDate() : "sắp tới") + ")");

            binding.layoutAvailableActions.setVisibility(View.GONE);
            binding.layoutRentedActions.setVisibility(View.GONE);
            binding.layoutExpiringActions.setVisibility(View.VISIBLE);

        } else if ("RENTED".equalsIgnoreCase(item.getStatus())) {
            // --- TRƯỜNG HỢP: ĐÃ CHO THUÊ ---
            binding.layoutExpiringBanner.setVisibility(View.GONE);
            binding.layoutRentedOverlay.setVisibility(View.VISIBLE);
            binding.layoutAmenitiesTags.setVisibility(View.GONE);
            binding.layoutTenantInfo.setVisibility(View.VISIBLE);
            binding.tvTenantInfo.setText((item.getTenantName() != null ? item.getTenantName() : "Khách thuê")
                    + " • Đến " + (item.getLeaseEndDate() != null ? item.getLeaseEndDate() : "Hạn hợp đồng"));

            binding.layoutAvailableActions.setVisibility(View.GONE);
            binding.layoutRentedActions.setVisibility(View.VISIBLE);
            binding.layoutExpiringActions.setVisibility(View.GONE);

        } else {
            // --- TRƯỜNG HỢP: CÒN PHÒNG (AVAILABLE) ---
            binding.layoutExpiringBanner.setVisibility(View.GONE);
            binding.layoutRentedOverlay.setVisibility(View.GONE);
            binding.layoutTenantInfo.setVisibility(View.GONE);
            binding.layoutAmenitiesTags.setVisibility(View.VISIBLE);

            // Gán tags tiện ích thực tế
            List<String> amenities = item.getAmenities();
            if (amenities != null && !amenities.isEmpty()) {
                binding.layoutAmenitiesTags.setVisibility(View.VISIBLE);
                binding.tvAmenity1.setText(amenities.get(0));
                binding.tvAmenity1.setVisibility(View.VISIBLE);
                if (amenities.size() > 1) {
                    binding.tvAmenity2.setText(amenities.get(1));
                    binding.tvAmenity2.setVisibility(View.VISIBLE);
                } else {
                    binding.tvAmenity2.setVisibility(View.GONE);
                }
            } else {
                binding.layoutAmenitiesTags.setVisibility(View.GONE);
            }

            binding.layoutAvailableActions.setVisibility(View.VISIBLE);
            binding.layoutRentedActions.setVisibility(View.GONE);
            binding.layoutExpiringActions.setVisibility(View.GONE);

            // Lịch hẹn xem phòng (Chỉ đếm số lượng thực tế, không đếm khống 1)
            int aptCount = item.getAppointmentCount();
            if (aptCount > 0) {
                binding.btnViewAppointments.setText("Hẹn (" + aptCount + ")");
                binding.dotAppointmentBadge.setVisibility(View.VISIBLE);
            } else {
                binding.btnViewAppointments.setText("Hẹn xem");
                binding.dotAppointmentBadge.setVisibility(View.GONE);
            }
        }

        // 5. Thanh Switch Bật / Tắt trạng thái đăng tin
        setupListingSwitch(binding, context, item);

        // 6. Gán sự kiện Click các nút hành động
        binding.cardRoomItem.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onRoomClick(item);
        });

        binding.btnRentRoom.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onConfirmRental(item);
        });

        binding.btnDuplicateRoom.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onDuplicateRoom(item);
        });

        binding.btnEditListing.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onEditListing(item);
        });

        binding.btnViewAppointments.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onViewAppointments(item);
        });

        binding.btnViewListing.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onViewListing(item);
        });

        binding.btnContract.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onContract(item);
        });

        binding.btnCollectRent.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onCollectRent(item);
        });

        binding.btnEarlyCheckout.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onEarlyCheckout(item);
        });

        binding.btnPublishNow.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onPublishNow(item);
        });

        binding.btnContractExpiring.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onContract(item);
        });

        binding.btnDeleteRoom.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onDeleteRoom(item);
        });
    }

    private void setupListingSwitch(ItemLandlordRoomBinding binding, Context context, Room item) {
        updateListingSwitchUi(binding, context, item);
        binding.switchListingStatus.setOnCheckedChangeListener(null);
        binding.switchListingStatus.setChecked(item.isListingActive());
        binding.switchListingStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isChecked && "AVAILABLE".equalsIgnoreCase(item.getStatus())) {
                buttonView.setOnCheckedChangeListener(null);
                buttonView.setChecked(true);
                setupListingSwitch(binding, context, item);
                if (actionListener != null) {
                    actionListener.onConfirmRental(item);
                }
                return;
            }
            item.setListingActive(isChecked);
            if (isChecked && "RENTED".equalsIgnoreCase(item.getStatus()) && !item.isExpiringSoon()) {
                item.setStatus("AVAILABLE");
            }
            updateListingSwitchUi(binding, context, item);
            if (actionListener != null) {
                actionListener.onListingToggle(item, isChecked);
            }
        });
    }

    private void updateListingSwitchUi(ItemLandlordRoomBinding binding, Context context, Room item) {
        boolean active = item.isListingActive();
        String moderation = item.getModerationStatus();
        if ("PENDING_REVIEW".equalsIgnoreCase(moderation) || "PENDING_REVIEW".equalsIgnoreCase(item.getStatus())) {
            binding.tvStatusLabel.setText(context.getString(R.string.landlord_status_label, "Chờ duyệt"));
            binding.tvStatusLabel.setTextColor(ContextCompat.getColor(context, R.color.status_pending));
            binding.tvListingTag.setText("Chờ Admin duyệt ⏳");
            binding.tvListingTag.setTextColor(ContextCompat.getColor(context, R.color.status_pending));
            binding.tvListingTag.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_pending_bg)));
        } else if ("REJECTED".equalsIgnoreCase(moderation) || "REJECTED".equalsIgnoreCase(item.getStatus())) {
            binding.tvStatusLabel.setText(context.getString(R.string.landlord_status_label, "Bị từ chối"));
            binding.tvStatusLabel.setTextColor(ContextCompat.getColor(context, R.color.status_rejected));
            binding.tvListingTag.setText("Bị từ chối ❌");
            binding.tvListingTag.setTextColor(ContextCompat.getColor(context, R.color.status_rejected));
            binding.tvListingTag.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_rejected_bg)));
        } else if ("HIDDEN".equalsIgnoreCase(moderation) || "HIDDEN".equalsIgnoreCase(item.getStatus())) {
            binding.tvStatusLabel.setText(context.getString(R.string.landlord_status_label, "Bị Admin tạm ẩn"));
            binding.tvStatusLabel.setTextColor(ContextCompat.getColor(context, R.color.status_rejected));
            binding.tvListingTag.setText("Tạm ẩn vi phạm 🚫");
            binding.tvListingTag.setTextColor(ContextCompat.getColor(context, R.color.status_rejected));
            binding.tvListingTag.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_rejected_bg)));
        } else if (active) {
            binding.tvStatusLabel.setText(context.getString(R.string.landlord_status_label, context.getString(R.string.landlord_status_available)));
            binding.tvStatusLabel.setTextColor(ContextCompat.getColor(context, R.color.status_available));
            binding.tvListingTag.setText(context.getString(R.string.landlord_tag_active_listing));
            binding.tvListingTag.setTextColor(ContextCompat.getColor(context, R.color.status_available));
            binding.tvListingTag.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_available_bg)));
        } else {
            binding.tvStatusLabel.setText(context.getString(R.string.landlord_status_label, context.getString(R.string.landlord_status_rented)));
            binding.tvStatusLabel.setTextColor(ContextCompat.getColor(context, R.color.text_hint));
            binding.tvListingTag.setText(context.getString(R.string.landlord_tag_hidden_listing));
            binding.tvListingTag.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
            binding.tvListingTag.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_container)));
        }
    }
}
