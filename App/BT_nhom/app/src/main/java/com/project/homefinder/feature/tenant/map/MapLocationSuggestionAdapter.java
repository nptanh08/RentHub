package com.project.homefinder.feature.tenant.map;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseAdapter;
import com.project.homefinder.core.data.model.UniversityLocation;
import com.project.homefinder.databinding.ItemMapLocationSuggestionBinding;

public class MapLocationSuggestionAdapter extends BaseAdapter<UniversityLocation, ItemMapLocationSuggestionBinding> {

    public interface OnLocationClickListener {
        void onLocationClick(UniversityLocation item);
    }

    private OnLocationClickListener onLocationClickListener;

    public void setOnLocationClickListener(OnLocationClickListener listener) {
        this.onLocationClickListener = listener;
        setOnItemClickListener((item, position) -> {
            if (onLocationClickListener != null) {
                onLocationClickListener.onLocationClick(item);
            }
        });
    }

    @Override
    protected ItemMapLocationSuggestionBinding inflateItemBinding(@NonNull LayoutInflater inflater, @NonNull ViewGroup parent) {
        return ItemMapLocationSuggestionBinding.inflate(inflater, parent, false);
    }

    @Override
    protected void bindData(@NonNull ItemMapLocationSuggestionBinding binding, UniversityLocation item, int position) {
        binding.tvSuggestionName.setText(item.getName());
        binding.tvSuggestionAddress.setText(item.getAddress());

        if (item.getName() != null && (item.getName().contains("ĐH") || item.getName().contains("Học viện"))) {
            binding.ivSuggestionIcon.setImageResource(R.drawable.ic_cottage);
        } else if (item.getName() != null && item.getName().contains("GPS")) {
            binding.ivSuggestionIcon.setImageResource(R.drawable.ic_my_location);
        } else {
            binding.ivSuggestionIcon.setImageResource(R.drawable.ic_location_pin);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull BaseViewHolder<ItemMapLocationSuggestionBinding> holder, int position) {
        super.onBindViewHolder(holder, position);
        UniversityLocation item = getItem(position);
        holder.itemView.setOnClickListener(v -> {
            if (onLocationClickListener != null) {
                onLocationClickListener.onLocationClick(item);
            }
        });
    }
}
