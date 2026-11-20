package com.project.homefinder.feature.tenant.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.Navigation;
import androidx.viewpager2.widget.ViewPager2;

import com.project.homefinder.core.base.BaseFragment;
import com.project.homefinder.databinding.FragmentImageGalleryBinding;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * SCR_10: Màn hình Xem bộ sưu tập ảnh phòng trọ toàn màn hình (Fullscreen Image Gallery Fragment).
 * Thuộc kiến trúc Single Activity (chạy trong MainActivity qua Jetpack Navigation).
 * Hỗ trợ vuốt chuyển ảnh mượt mà trên nền tối, phóng to ảnh và hiển thị chỉ số ảnh (Ảnh X / Y).
 */
@AndroidEntryPoint
public class ImageGalleryFragment extends BaseFragment<FragmentImageGalleryBinding> {

    public static final String ARG_IMAGES = "ARG_IMAGES";
    public static final String ARG_CURRENT_INDEX = "ARG_CURRENT_INDEX";

    private List<String> images = new ArrayList<>();
    private int currentIndex = 0;
    private GalleryPagerAdapter adapter;

    @Override
    protected FragmentImageGalleryBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FragmentImageGalleryBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        if (getArguments() != null) {
            ArrayList<String> extraList = getArguments().getStringArrayList(ARG_IMAGES);
            if (extraList != null && !extraList.isEmpty()) {
                images = extraList;
            }
            currentIndex = getArguments().getInt(ARG_CURRENT_INDEX, 0);
        }

        // Khởi tạo Adapter
        adapter = new GalleryPagerAdapter();
        adapter.setImages(images);
        binding.vpGallery.setAdapter(adapter);

        // Cuộn tới vị trí ảnh người dùng đã bấm
        if (currentIndex >= 0 && currentIndex < images.size()) {
            binding.vpGallery.setCurrentItem(currentIndex, false);
        }

        updateCounter(currentIndex, images.size());

        // Lắng nghe đổi trang
        binding.vpGallery.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateCounter(position, images.size());
            }
        });
    }

    private void updateCounter(int position, int total) {
        binding.tvGalleryCounter.setText(String.format("Ảnh %d / %d", position + 1, Math.max(1, total)));
    }

    @Override
    protected void initListener() {
        binding.btnGalleryBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
    }

    @Override
    protected void initData() {}
}
