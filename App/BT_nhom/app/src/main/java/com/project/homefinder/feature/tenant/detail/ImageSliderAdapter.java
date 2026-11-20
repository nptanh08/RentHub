package com.project.homefinder.feature.tenant.detail;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.project.homefinder.R;
import com.project.homefinder.databinding.ItemImageSliderBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter ViewPager2 cho hero image slider ở đầu màn hình Chi tiết phòng trọ (SCR_09).
 */
public class ImageSliderAdapter extends RecyclerView.Adapter<ImageSliderAdapter.SliderViewHolder> {

    private final List<String> images = new ArrayList<>();
    private OnImageClickListener onImageClickListener;

    public interface OnImageClickListener {
        void onImageClick(int position);
    }

    public void setOnImageClickListener(OnImageClickListener listener) {
        this.onImageClickListener = listener;
    }

    public void setImages(List<String> newImages) {
        images.clear();
        if (newImages != null) {
            images.addAll(newImages);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SliderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemImageSliderBinding binding = ItemImageSliderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new SliderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SliderViewHolder holder, int position) {
        String url = images.get(position);
        holder.bind(url, position);
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    class SliderViewHolder extends RecyclerView.ViewHolder {
        private final ItemImageSliderBinding binding;

        public SliderViewHolder(@NonNull ItemImageSliderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(String url, int position) {
            Glide.with(binding.getRoot().getContext())
                    .load(url)
                    .placeholder(R.drawable.placeholder_room)
                    .error(R.drawable.placeholder_room)
                    .centerCrop()
                    .into(binding.ivSliderImage);

            itemView.setOnClickListener(v -> {
                if (onImageClickListener != null) {
                    onImageClickListener.onImageClick(position);
                }
            });
        }
    }
}
