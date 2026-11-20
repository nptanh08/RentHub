package com.project.homefinder.feature.tenant.favorites;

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
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.databinding.ItemFavoriteRoomBinding;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.FavoriteViewHolder> {

    public interface OnFavoriteActionListener {
        void onRoomClick(Room room);
        void onCallClick(Room room);
        void onFavoriteToggle(Room room, int position);
    }

    private final List<Room> rooms = new ArrayList<>();
    private OnFavoriteActionListener listener;

    public void setOnFavoriteActionListener(OnFavoriteActionListener listener) {
        this.listener = listener;
    }

    public void updateData(List<Room> newRooms) {
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return rooms.size();
            }

            @Override
            public int getNewListSize() {
                return newRooms != null ? newRooms.size() : 0;
            }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                return rooms.get(oldItemPosition).getId().equals(newRooms.get(newItemPosition).getId());
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                Room oldR = rooms.get(oldItemPosition);
                Room newR = newRooms.get(newItemPosition);
                return oldR.isFavorite() == newR.isFavorite()
                        && oldR.getPrice() == newR.getPrice()
                        && String.valueOf(oldR.getStatus()).equals(String.valueOf(newR.getStatus()));
            }
        });

        rooms.clear();
        if (newRooms != null) {
            rooms.addAll(newRooms);
        }
        diffResult.dispatchUpdatesTo(this);
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFavoriteRoomBinding binding = ItemFavoriteRoomBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new FavoriteViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        holder.bind(rooms.get(position));
    }

    @Override
    public int getItemCount() {
        return rooms.size();
    }

    class FavoriteViewHolder extends RecyclerView.ViewHolder {

        private final ItemFavoriteRoomBinding binding;

        public FavoriteViewHolder(@NonNull ItemFavoriteRoomBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Room room) {
            Context context = itemView.getContext();

            // 1. Ảnh phòng
            String imgUrl = room.getImageUrl();
            if (room.getImages() != null && !room.getImages().isEmpty()) {
                imgUrl = room.getImages().get(0);
            }
            Glide.with(context)
                    .load(imgUrl)
                    .transform(new CenterCrop(), new RoundedCorners(24))
                    .placeholder(R.drawable.placeholder_room)
                    .error(R.drawable.placeholder_room)
                    .into(binding.ivRoomImage);

            // 2. Trạng thái phòng (Còn phòng vs Đã cho thuê)
            boolean isRented = "RENTED".equalsIgnoreCase(room.getStatus());
            if (isRented) {
                binding.llStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.status_rented_bg)
                ));
                binding.viewStatusDot.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.status_rented)
                ));
                binding.tvStatusBadge.setText("Đã cho thuê");
                binding.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_rented));

                binding.tvRentedBadge.setVisibility(View.VISIBLE);
                binding.tvRentedBadge.setText("Tạm hết phòng");

                // Đổi nút hành động cho phòng đã thuê
                binding.btnCallAction.setText("Phòng tương tự");
                binding.btnCallAction.setIcon(null);
                binding.btnDetailAction.setText("Xem lại →");
            } else {
                binding.llStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.status_available_bg)
                ));
                binding.viewStatusDot.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.status_available)
                ));
                binding.tvStatusBadge.setText("Còn phòng");
                binding.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_available));

                binding.tvRentedBadge.setVisibility(View.GONE);

                binding.btnCallAction.setText("Gọi ngay");
                binding.btnCallAction.setIconResource(R.drawable.ic_phone);
                binding.btnDetailAction.setText("Chi tiết →");
            }

            // 3. Huy hiệu xác thực
            binding.llVerifiedBadge.setVisibility(room.isVerified() ? View.VISIBLE : View.GONE);

            // 4. Tiêu đề
            binding.tvTitle.setText(room.getTitle());

            // 5. Giá phòng & tiền cọc
            DecimalFormat df = new DecimalFormat("#,###");
            binding.tvPrice.setText(df.format(room.getPrice()) + " đ");
            binding.tvPriceUnit.setText("/tháng");

            if (room.getDeposit() > 0) {
                binding.tvDeposit.setText("• Cọc " + room.getFormattedDeposit());
                binding.tvDeposit.setVisibility(View.VISIBLE);
            } else {
                binding.tvDeposit.setVisibility(View.GONE);
            }

            // 6. Địa chỉ
            String addressText = room.getAddress();
            if (room.getDistanceInfo() != null && !room.getDistanceInfo().isEmpty()) {
                addressText += " (" + room.getDistanceInfo() + ")";
            }
            binding.tvAddress.setText(addressText);

            // 7. Tiện ích tóm tắt (3 chips)
            List<String> amenities = room.getAmenities();
            if (amenities != null && !amenities.isEmpty()) {
                binding.llAmenities.setVisibility(View.VISIBLE);
                binding.tvAmenity1.setText(amenities.get(0));
                binding.tvAmenity1.setVisibility(View.VISIBLE);

                if (amenities.size() > 1) {
                    binding.tvAmenity2.setText(amenities.get(1));
                    binding.tvAmenity2.setVisibility(View.VISIBLE);
                } else {
                    binding.tvAmenity2.setVisibility(View.GONE);
                }

                if (amenities.size() > 2) {
                    binding.tvAmenity3.setText(amenities.get(2));
                    binding.tvAmenity3.setVisibility(View.VISIBLE);
                } else {
                    binding.tvAmenity3.setVisibility(View.GONE);
                }
            } else {
                binding.llAmenities.setVisibility(View.GONE);
            }

            // 8. Nút Yêu thích
            binding.ivFavoriteIcon.setImageResource(
                    room.isFavorite() ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline
            );
            binding.ivFavoriteIcon.setColorFilter(
                    ContextCompat.getColor(context, room.isFavorite() ? R.color.favorite_red : R.color.text_hint)
            );

            // 9. Lắng nghe sự kiện người dùng
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onRoomClick(room);
            });

            binding.btnDetailAction.setOnClickListener(v -> {
                if (listener != null) listener.onRoomClick(room);
            });

            binding.btnCallAction.setOnClickListener(v -> {
                if (listener != null) listener.onCallClick(room);
            });

            binding.btnFavorite.setOnClickListener(v -> {
                if (listener != null) listener.onFavoriteToggle(room, getAdapterPosition());
            });
        }
    }
}
