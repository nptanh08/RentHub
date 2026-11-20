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
import com.project.homefinder.databinding.ItemRoomFeaturedBinding;

public class FeaturedRoomAdapter extends BaseAdapter<Room, ItemRoomFeaturedBinding> {

    public interface OnFavoriteClickListener {
        void onFavoriteClick(Room room, int position);
    }

    private OnFavoriteClickListener onFavoriteClickListener;

    public void setOnFavoriteClickListener(OnFavoriteClickListener listener) {
        this.onFavoriteClickListener = listener;
    }

    @Override
    protected ItemRoomFeaturedBinding inflateItemBinding(@NonNull LayoutInflater inflater, @NonNull ViewGroup parent) {
        return ItemRoomFeaturedBinding.inflate(inflater, parent, false);
    }

    @Override
    protected void bindData(@NonNull ItemRoomFeaturedBinding binding, Room item, int position) {
        binding.tvRoomTitle.setText(item.getTitle());
        binding.tvRoomPriceBadge.setText(item.getFormattedPrice());
        binding.tvRoomArea.setText(item.getFormattedArea());
        binding.tvDistanceInfo.setText(item.getDistanceInfo());
        String tag = item.getHighlightTag();
        if (tag != null && !tag.trim().isEmpty()) {
            binding.tvHighlightTag.setVisibility(View.VISIBLE);
            binding.tvHighlightTag.setText(tag.trim());
        } else {
            binding.tvHighlightTag.setVisibility(View.GONE);
        }

        // Load Thumbnail (Glide or Vector Placeholder)
        if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
            Glide.with(binding.getRoot().getContext())
                    .load(item.getImageUrl())
                    .placeholder(R.drawable.placeholder_room)
                    .error(R.drawable.placeholder_room)
                    .centerCrop()
                    .into(binding.ivRoomThumb);
        } else {
            binding.ivRoomThumb.setImageResource(R.drawable.placeholder_room);
        }

        // Favorite Heart State
        if (item.isFavorite()) {
            binding.ivFavoriteHeart.setImageResource(R.drawable.ic_heart_filled);
            binding.ivFavoriteHeart.setColorFilter(ContextCompat.getColor(binding.getRoot().getContext(), R.color.favorite_red));
        } else {
            binding.ivFavoriteHeart.setImageResource(R.drawable.ic_heart_outline);
            binding.ivFavoriteHeart.setColorFilter(ContextCompat.getColor(binding.getRoot().getContext(), R.color.text_hint));
        }

        binding.btnFavorite.setOnClickListener(v -> {
            item.setFavorite(!item.isFavorite());
            notifyItemChanged(position);
            if (onFavoriteClickListener != null) {
                onFavoriteClickListener.onFavoriteClick(item, position);
            }
        });
    }
}
