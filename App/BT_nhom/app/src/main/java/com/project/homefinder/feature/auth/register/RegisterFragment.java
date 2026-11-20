package com.project.homefinder.feature.auth.register;

import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseFragment;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.util.Resource;
import com.project.homefinder.databinding.FragmentRegisterBinding;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * SCR_04: Màn hình Đăng ký tài khoản (RentHub Register).
 * Kế thừa BaseFragment, kết nối RegisterViewModel chuẩn MVVM.
 * Phân quyền vai trò Khách tìm phòng (TENANT) hoặc Chủ cho thuê (LANDLORD).
 */
@AndroidEntryPoint
public class RegisterFragment extends BaseFragment<FragmentRegisterBinding> {

    private RegisterViewModel viewModel;
    private String selectedRole = User.ROLE_TENANT;
    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    @Override
    protected FragmentRegisterBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FragmentRegisterBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        // Khởi tạo ViewModel qua ViewModelProvider
        viewModel = new ViewModelProvider(this).get(RegisterViewModel.class);

        // Mặc định chọn vai trò Khách thuê
        selectRole(User.ROLE_TENANT);
    }

    @Override
    protected void initListener() {
        // 1. Nút Quay lại
        binding.btnBack.setOnClickListener(v -> popBackStack());
        binding.tvGoToLogin.setOnClickListener(v -> popBackStack());

        // 2. Chọn vai trò (Role Selector)
        binding.cardTenant.setOnClickListener(v -> selectRole(User.ROLE_TENANT));
        binding.cardLandlord.setOnClickListener(v -> selectRole(User.ROLE_LANDLORD));

        // 3. Ẩn / Hiện Mật khẩu
        binding.btnTogglePassword.setOnClickListener(v -> {
            isPasswordVisible = !isPasswordVisible;
            if (isPasswordVisible) {
                binding.etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                binding.btnTogglePassword.setImageResource(R.drawable.ic_visibility);
            } else {
                binding.etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                binding.btnTogglePassword.setImageResource(R.drawable.ic_visibility_off);
            }
            binding.etPassword.setSelection(binding.etPassword.length());
        });

        // 4. Ẩn / Hiện Xác nhận mật khẩu
        binding.btnToggleConfirmPassword.setOnClickListener(v -> {
            isConfirmPasswordVisible = !isConfirmPasswordVisible;
            if (isConfirmPasswordVisible) {
                binding.etConfirmPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                binding.btnToggleConfirmPassword.setImageResource(R.drawable.ic_visibility);
            } else {
                binding.etConfirmPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                binding.btnToggleConfirmPassword.setImageResource(R.drawable.ic_visibility_off);
            }
            binding.etConfirmPassword.setSelection(binding.etConfirmPassword.length());
        });

        // 5. Nút Đăng ký
        binding.btnRegister.setOnClickListener(v -> {
            hideKeyboard();
            String fullName = binding.etFullName.getText().toString().trim();
            String email = binding.etEmail.getText().toString().trim();
            String phoneNumber = binding.etPhoneNumber.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();
            String confirmPassword = binding.etConfirmPassword.getText().toString().trim();
            boolean termsAccepted = binding.cbTerms.isChecked();

            viewModel.register(fullName, email, phoneNumber, password, confirmPassword, selectedRole, termsAccepted);
        });
    }

    @Override
    protected void initData() {
        observeViewModel();
    }

    private void observeViewModel() {
        // 1. Lắng nghe trạng thái Loading
        viewModel.isLoading.observe(getViewLifecycleOwner(), this::showLoading);

        // 2. Lắng nghe kết quả Đăng ký
        viewModel.registerResult.observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                if (getContext() != null) {
                    com.project.homefinder.core.util.NotificationHelper.startRealtimeListener(requireContext());
                }
                User user = resource.data;
                boolean isLandlordRole = user != null && com.project.homefinder.feature.auth.login.LoginFragment.isLandlord(user.getRole());
                String roleName = isLandlordRole ? "Chủ cho thuê" : "Khách tìm phòng";
                showToast("Đăng ký thành công! Vai trò: " + roleName);
                if (isLandlordRole) {
                    navigate(R.id.action_register_to_landlord_dashboard);
                } else {
                    navigate(R.id.action_register_to_home);
                }
            } else if (resource.status == Resource.Status.ERROR) {
                showToast(resource.message);
                if (resource.message != null && (resource.message.toLowerCase().contains("email") || resource.message.toLowerCase().contains("tài khoản"))) {
                    binding.etEmail.setError(resource.message);
                    binding.etEmail.requestFocus();
                }
            }
        });
    }

    private void selectRole(String role) {
        // set màu thẻ cho role khi đăng ký
        this.selectedRole = role;
        if (User.ROLE_TENANT.equals(role)) {
            // Tenant Active
            binding.cardTenant.setBackgroundResource(R.drawable.bg_role_card_selected);
            binding.tvTitleTenant.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
            binding.badgeCheckTenant.setVisibility(View.VISIBLE);
            binding.iconBoxTenant.setBackgroundResource(R.drawable.bg_btn_primary);

            // Landlord Inactive
            binding.cardLandlord.setBackgroundResource(R.drawable.bg_role_card_unselected);
            binding.tvTitleLandlord.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
            binding.badgeCheckLandlord.setVisibility(View.GONE);
            binding.iconBoxLandlord.setBackgroundResource(R.drawable.bg_circle_icon);
        } else {
            // Landlord Active
            binding.cardLandlord.setBackgroundResource(R.drawable.bg_role_card_selected);
            binding.tvTitleLandlord.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
            binding.badgeCheckLandlord.setVisibility(View.VISIBLE);
            binding.iconBoxLandlord.setBackgroundResource(R.drawable.bg_btn_primary);

            // Tenant Inactive
            binding.cardTenant.setBackgroundResource(R.drawable.bg_role_card_unselected);
            binding.tvTitleTenant.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
            binding.badgeCheckTenant.setVisibility(View.GONE);
            binding.iconBoxTenant.setBackgroundResource(R.drawable.bg_circle_icon);
        }
    }
}
