package com.project.homefinder.feature.tenant.home.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseAdapter;
import com.project.homefinder.core.data.model.Category;
import com.project.homefinder.databinding.ItemCategoryChipBinding;

public class CategoryAdapter extends BaseAdapter<Category, ItemCategoryChipBinding> {

    private int selectedPosition = 0;

    @Override
    protected ItemCategoryChipBinding inflateItemBinding(@NonNull LayoutInflater inflater, @NonNull ViewGroup parent) {
        return ItemCategoryChipBinding.inflate(inflater, parent, false);
    }

    @Override
    protected void bindData(@NonNull ItemCategoryChipBinding binding, Category item, int position) {
        if (item.getNameResId() != 0) {
            binding.tvCategoryName.setText(item.getNameResId());
        } else {
            binding.tvCategoryName.setText(item.getName());
        }
        binding.ivCategoryIcon.setImageResource(item.getIconRes());

        boolean isSelected = (position == selectedPosition);
        // đổi màu khi click vào icon của danh mục
        if (isSelected) {
            binding.layoutCategoryChip.setBackgroundResource(R.drawable.bg_chip_selected);
            binding.tvCategoryName.setTextColor(ContextCompat.getColor(binding.getRoot().getContext(), R.color.white));
            binding.ivCategoryIcon.setColorFilter(ContextCompat.getColor(binding.getRoot().getContext(), R.color.white));
        } else {
            binding.layoutCategoryChip.setBackgroundResource(R.drawable.bg_chip_unselected);
            binding.tvCategoryName.setTextColor(ContextCompat.getColor(binding.getRoot().getContext(), R.color.text_secondary));
            binding.ivCategoryIcon.setColorFilter(ContextCompat.getColor(binding.getRoot().getContext(), R.color.text_hint));
        }
    }

    public void setSelectedPosition(int position) {
        int oldPosition = selectedPosition;
        selectedPosition = position;
        notifyItemChanged(oldPosition);
        notifyItemChanged(selectedPosition);
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }
}
