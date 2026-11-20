package com.project.homefinder.feature.auth.forgot;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseFragment;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.core.util.Resource;
import com.project.homefinder.databinding.FragmentForgotPasswordBinding;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * SCR_05: Màn hình Khôi phục mật khẩu (RentHub Forgot Password).
 * Sử dụng cơ chế gửi liên kết đặt lại mật khẩu bảo mật chính thức từ Firebase Authentication qua email.
 */
@AndroidEntryPoint
public class ForgotPasswordFragment extends BaseFragment<FragmentForgotPasswordBinding> {

    public static final String KEY_EMAIL = "EXTRA_RECOVERY_EMAIL";
    public static final String KEY_OTP = "EXTRA_OTP_CODE";

    private ForgotPasswordViewModel viewModel;

    @Override
    protected FragmentForgotPasswordBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FragmentForgotPasswordBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        viewModel = new ViewModelProvider(this).get(ForgotPasswordViewModel.class);
    }

    @Override
    protected void initListener() {
        // 1. Nút Quay lại
        binding.btnBack.setOnClickListener(v -> popBackStack());
        binding.btnBackToLogin.setOnClickListener(v -> popBackStack());

        // 2. Ô Email hiện/ẩn nút Xóa (Clear)
        binding.etRecoveryEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.btnClearEmail.setVisibility(TextUtils.isEmpty(s) ? View.GONE : View.VISIBLE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnClearEmail.setOnClickListener(v -> binding.etRecoveryEmail.setText(""));

        // 3. Nút Gửi liên kết đặt lại mật khẩu qua Email (Firebase Authentication)
        binding.btnSubmitFirebaseEmail.setOnClickListener(v -> handleSendFirebaseEmail());
    }

    @Override
    protected void initData() {
        viewModel.isLoading.observe(getViewLifecycleOwner(), this::showLoading);

        viewModel.resetResult.observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS) {
                String email = binding.etRecoveryEmail.getText().toString().trim();
                showEmailSentSuccessDialog(email);
            } else if (resource.status == Resource.Status.ERROR) {
                binding.etRecoveryEmail.setError(resource.message);
                binding.etRecoveryEmail.requestFocus();
                showToast(resource.message != null ? resource.message : "Gửi email khôi phục thất bại.");
            }
        });
    }

    /**
     * Gửi email chứa đường liên kết đặt lại mật khẩu chính thức qua Firebase Authentication
     */
    private void handleSendFirebaseEmail() {
        String email = getValidatedEmail();
        if (email == null) return;

        hideKeyboard();
        viewModel.sendPasswordResetEmail(email);
    }

    @Nullable
    private String getValidatedEmail() {
        String email = binding.etRecoveryEmail.getText().toString().trim();
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etRecoveryEmail.setError("Vui lòng nhập địa chỉ email hợp lệ");
            binding.etRecoveryEmail.requestFocus();
            return null;
        }
        return email;
    }

    /**
     * Hộp thoại thông báo khi Firebase gửi email khôi phục thành công
     */
    private void showEmailSentSuccessDialog(String email) {
        if (!isAdded() || getContext() == null) return;
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_SUCCESS)
                .setIcon("📧")
                .setTitle("Đã gửi email khôi phục!")
                .setSubtitle("Liên kết đặt lại mật khẩu bảo mật đã được gửi tới hộp thư của bạn.")
                .addInfoRow("Hộp thư nhận", email, true)
                .addInfoRow("Hiệu lực", "Trong vòng 30 phút")
                .setNoticeBanner("💡 Vui lòng kiểm tra Hộp thư đến (hoặc thư mục Spam/Quảng cáo) và nhấn vào liên kết để tạo mật khẩu mới.")
                .setPrimaryButton("Mở ứng dụng Email", dialog -> {
                    try {
                        Intent intent = new Intent(Intent.ACTION_MAIN);
                        intent.addCategory(Intent.CATEGORY_APP_EMAIL);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    } catch (Exception e) {
                        showToast("Vui lòng mở ứng dụng email trên điện thoại của bạn.");
                    }
                })
                .setSecondaryButton("Quay lại Đăng nhập", dialog -> popBackStack())
                .setStackedButtons(true)
                .setCancelable(false)
                .show();
    }
}
