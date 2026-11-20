package com.project.homefinder.feature.auth.onboarding;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.OnboardingSlide;
import com.project.homefinder.databinding.ItemOnboardingSlideBinding;

import java.util.List;

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.SlideViewHolder> {

    private final Context context;
    private final List<OnboardingSlide> slides;

    public OnboardingAdapter(Context context, List<OnboardingSlide> slides) {
        this.context = context;
        this.slides = slides;
    }

    @NonNull
    @Override
    public SlideViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOnboardingSlideBinding binding = ItemOnboardingSlideBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new SlideViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SlideViewHolder holder, int position) {
        holder.bind(slides.get(position));
    }

    @Override
    public int getItemCount() {
        return slides != null ? slides.size() : 0;
    }

    class SlideViewHolder extends RecyclerView.ViewHolder {
        private final ItemOnboardingSlideBinding binding;

        public SlideViewHolder(@NonNull ItemOnboardingSlideBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(OnboardingSlide slide) {
            binding.tvSlideTitle.setText(slide.getTitle());
            binding.tvSlideDescription.setText(slide.getDescription());
            binding.tvBadgeTopRight.setText(slide.getBadgeTopRight());
            binding.tvBadgeBottomLeft.setText(slide.getBadgeBottomLeft());

            // Tải ảnh qua Glide
            Glide.with(context)
                    .load(slide.getImageUrl())
                    .placeholder(R.drawable.ic_renthub_logo)
                    .error(R.drawable.ic_renthub_logo)
                    .into(binding.imgSlide);
        }
    }
}
