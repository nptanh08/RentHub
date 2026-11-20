package com.project.homefinder.feature.tenant.home.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseAdapter;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.databinding.ItemRoomRecommendationBinding;

import java.util.List;

public class RecommendedRoomAdapter extends BaseAdapter<Room, ItemRoomRecommendationBinding> {

    public interface OnFavoriteClickListener {
        void onFavoriteClick(Room room, int position);
    }

    private OnFavoriteClickListener onFavoriteClickListener;

    public void setOnFavoriteClickListener(OnFavoriteClickListener listener) {
        this.onFavoriteClickListener = listener;
    }

    @Override
    protected ItemRoomRecommendationBinding inflateItemBinding(@NonNull LayoutInflater inflater, @NonNull ViewGroup parent) {
        return ItemRoomRecommendationBinding.inflate(inflater, parent, false);
    }

    @Override
    protected void bindData(@NonNull ItemRoomRecommendationBinding binding, Room item, int position) {
        binding.tvRecTitle.setText(item.getTitle());
        binding.tvRecPrice.setText(String.format(java.util.Locale.US, "%.1f tr", item.getPrice() / 1_000_000.0));
        if (item.getReviewCount() > 0 && item.getRating() > 0) {
            binding.tvRecRating.setText(String.format(java.util.Locale.US, "★ %.1f", item.getRating()));
            binding.tvRecReviewCount.setText(binding.getRoot().getContext().getString(R.string.review_count_format, item.getReviewCount()));
        } else {
            binding.tvRecRating.setText("Mới");
            binding.tvRecReviewCount.setText("(Chưa có đánh giá)");
        }
        binding.tvRecDistance.setText(item.getDistanceInfo() != null ? item.getDistanceInfo() : "");

        // Verified Badge
        binding.layoutVerifiedBadge.setVisibility(item.isVerified() ? View.VISIBLE : View.GONE);

        // Favorite Heart State
        if (item.isFavorite()) {
            binding.ivRecFavorite.setImageResource(R.drawable.ic_heart_filled);
            binding.ivRecFavorite.setColorFilter(ContextCompat.getColor(binding.getRoot().getContext(), R.color.favorite_red));
        } else {
            binding.ivRecFavorite.setImageResource(R.drawable.ic_heart_outline);
            binding.ivRecFavorite.setColorFilter(ContextCompat.getColor(binding.getRoot().getContext(), R.color.text_secondary));
        }

        binding.btnRecFavorite.setOnClickListener(v -> {
            item.setFavorite(!item.isFavorite());
            notifyItemChanged(position);
            if (onFavoriteClickListener != null) {
                onFavoriteClickListener.onFavoriteClick(item, position);
            }
        });

        // Commute Icon (Walk or Bike)
        if ("bike".equalsIgnoreCase(item.getCommuteType())) {
            binding.ivCommuteIcon.setImageResource(R.drawable.ic_directions_bike);
        } else {
            binding.ivCommuteIcon.setImageResource(R.drawable.ic_directions_walk);
        }

        // Area & Amenities Chips
        binding.tvChipArea.setText(item.getFormattedArea());
        List<String> amenities = item.getAmenities();
        if (amenities != null && amenities.size() >= 3) {
            binding.tvChip1.setVisibility(View.VISIBLE);
            binding.tvChip1.setText(amenities.get(0));
            binding.tvChip2.setVisibility(View.VISIBLE);
            binding.tvChip2.setText(amenities.get(1));
            binding.tvChip3.setVisibility(View.VISIBLE);
            binding.tvChip3.setText(amenities.get(2));
        } else if (amenities != null && amenities.size() == 2) {
            binding.tvChip1.setVisibility(View.VISIBLE);
            binding.tvChip1.setText(amenities.get(0));
            binding.tvChip2.setVisibility(View.VISIBLE);
            binding.tvChip2.setText(amenities.get(1));
            binding.tvChip3.setVisibility(View.GONE);
        } else if (amenities != null && amenities.size() == 1) {
            binding.tvChip1.setVisibility(View.VISIBLE);
            binding.tvChip1.setText(amenities.get(0));
            binding.tvChip2.setVisibility(View.GONE);
            binding.tvChip3.setVisibility(View.GONE);
        } else {
            binding.tvChip1.setVisibility(View.GONE);
            binding.tvChip2.setVisibility(View.GONE);
            binding.tvChip3.setVisibility(View.GONE);
        }

        // Load Thumbnail (Glide or Vector Placeholder)
        if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
            Glide.with(binding.getRoot().getContext())
                    .load(item.getImageUrl())
                    .placeholder(R.drawable.placeholder_room)
                    .error(R.drawable.placeholder_room)
                    .centerCrop()
                    .into(binding.ivRecThumb);
        } else {
            binding.ivRecThumb.setImageResource(R.drawable.placeholder_room);
        }
    }
}
