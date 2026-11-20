package com.project.homefinder.feature.tenant.detail;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.project.homefinder.R;
import com.project.homefinder.databinding.ItemGalleryImageBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter ViewPager2 cho trình xem ảnh toàn màn hình (SCR_10: Gallery Ảnh).
 */
public class GalleryPagerAdapter extends RecyclerView.Adapter<GalleryPagerAdapter.GalleryViewHolder> {

    private final List<String> images = new ArrayList<>();

    public void setImages(List<String> newImages) {
        images.clear();
        if (newImages != null) {
            images.addAll(newImages);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GalleryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGalleryImageBinding binding = ItemGalleryImageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new GalleryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull GalleryViewHolder holder, int position) {
        holder.bind(images.get(position));
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    static class GalleryViewHolder extends RecyclerView.ViewHolder {
        private final ItemGalleryImageBinding binding;

        public GalleryViewHolder(@NonNull ItemGalleryImageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(String url) {
            Glide.with(binding.getRoot().getContext())
                    .load(url)
                    .placeholder(R.drawable.placeholder_room)
                    .error(R.drawable.placeholder_room)
                    .fitCenter()
                    .into(binding.ivGalleryImage);
        }
    }
}
