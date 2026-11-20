package com.project.homefinder.feature.auth.onboarding;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.viewpager2.widget.ViewPager2;

import com.project.homefinder.R;
import com.project.homefinder.core.data.model.OnboardingSlide;
import com.project.homefinder.databinding.FragmentOnboardingBinding;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class OnboardingFragment extends Fragment {

    @Inject
    SharedPreferences sharedPreferences;

    private FragmentOnboardingBinding binding;
    private OnboardingAdapter adapter;
    private List<OnboardingSlide> slides;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupSlideData();
        setupViewPager();
        setupListeners();
    }

    private void setupSlideData() {
        slides = new ArrayList<>();

        // Slide 1 (Bám sát thiết kế)
        slides.add(new OnboardingSlide(
                "https://lh3.googleusercontent.com/aida-public/AB6AXuAvkZLI1f1_WTItKnAbS6u_ceM71fNi7d_8to-NLZraUvYM_8yVBy-jl2dINPm7P3sGI4gbCQF6dF4ObsxqO9cixShjQ1K2PyIu4gfqc_MNePzWkOeJiIEdqbX2tbl6BCJJz_REJCui6iqJHBM6pEdFkk6qq1qwY6kn1BeweqH_toO5QPE2YPTJjXnLVB6pdkI7JRUZZ8dDGbSU7iuhYrM3x7sGXNxcFcNynnqKh8ptmFxFLZMkp49Z",
                "Bán kính 2km",
                "100% Xác thực",
                "Tìm trọ gần bạn nhất",
                "Khám phá hàng trăm phòng trọ, chung cư mini xác thực quanh trường học và công ty chỉ với vài chạm"
        ));

        // Slide 2
        slides.add(new OnboardingSlide(
                "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2",
                "Tiết kiệm chi phí",
                "Giá niêm yết rõ ràng",
                "Giá cả minh bạch",
                "Thông tin tiền phòng, tiền điện, nước và dịch vụ rõ ràng, không phát sinh bất kỳ phụ phí ẩn nào"
        ));

        // Slide 3
        slides.add(new OnboardingSlide(
                "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af",
                "Chủ trọ uy tín",
                "Bảo vệ người thuê",
                "Đặt lịch hẹn an tâm",
                "Chủ động chọn ngày giờ đến xem phòng trực tiếp, kết nối trực tiếp với chủ trọ đã qua kiểm duyệt"
        ));
    }

    private void setupViewPager() {
        adapter = new OnboardingAdapter(requireContext(), slides);
        binding.viewPagerOnboarding.setAdapter(adapter);

        binding.viewPagerOnboarding.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateIndicators(position);

                if (position == slides.size() - 1) {
                    binding.btnNextOrStart.setText("Bắt đầu ngay");
                } else {
                    binding.btnNextOrStart.setText("Tiếp tục");
                }
            }
        });
    }

    private void setupListeners() {
        binding.btnSkip.setOnClickListener(v -> completeOnboarding());

        binding.btnNextOrStart.setOnClickListener(v -> {
            int current = binding.viewPagerOnboarding.getCurrentItem();
            if (current < slides.size() - 1) {
                binding.viewPagerOnboarding.setCurrentItem(current + 1, true);
            } else {
                completeOnboarding();
            }
        });
    }

    private void updateIndicators(int activePosition) {
        updateSingleDot(binding.dot1, activePosition == 0);
        updateSingleDot(binding.dot2, activePosition == 1);
        updateSingleDot(binding.dot3, activePosition == 2);
    }

    private void updateSingleDot(View dot, boolean isActive) {
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) dot.getLayoutParams();
        if (isActive) {
            params.width = (int) (24 * getResources().getDisplayMetrics().density);
            dot.setBackgroundResource(R.drawable.bg_indicator_active);
        } else {
            params.width = (int) (8 * getResources().getDisplayMetrics().density);
            dot.setBackgroundResource(R.drawable.bg_indicator_inactive);
        }
        dot.setLayoutParams(params);
    }

    private void completeOnboarding() {
        if (!isAdded()) return;

        // Lưu cờ không còn là lần đầu mở app
        sharedPreferences.edit().putBoolean("is_first_launch", false).apply();

        // Điều hướng sang LoginFragment bằng NavController
        NavController navController = Navigation.findNavController(requireView());
        navController.navigate(R.id.action_onboarding_to_login);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
