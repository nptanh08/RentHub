package com.project.homefinder.feature.auth.login;

import android.content.Intent;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseFragment;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.util.Resource;
import com.project.homefinder.databinding.FragmentLoginBinding;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * SCR_03: Màn hình Đăng nhập (RentHub Login).
 * Kế thừa BaseFragment, kết nối LoginViewModel chuẩn kiến trúc MVVM.
 * Hỗ trợ đăng nhập Email/Password và Đăng nhập bằng Google (Google Sign-In).
 */
@AndroidEntryPoint
public class LoginFragment extends BaseFragment<FragmentLoginBinding> {

    private LoginViewModel viewModel;
    private boolean isPasswordVisible = false;

    private GoogleSignInClient googleSignInClient;
    private ActivityResultLauncher<Intent> googleSignInLauncher;

    @Override
    protected FragmentLoginBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FragmentLoginBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        // 1. Khởi tạo ViewModel qua ViewModelProvider
        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        // 2. Cấu hình Google Sign-In Client
        setupGoogleSignIn();
    }

    private void setupGoogleSignIn() {
//Cấu hình Google SDK lấy mã định danh token OAuth2 để chuyển cho Firebase Authentication xác thực.
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken( getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso);

        // 3. Đăng ký nhận kết quả Intent chọn tài khoản Google
        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getData() != null) {
                        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                        try {
                            GoogleSignInAccount account = task.getResult(ApiException.class);
                            if (account != null && account.getIdToken() != null) {
                                viewModel.loginWithGoogle(account.getIdToken());
                            } else {
                                showToast("Không lấy được mã xác thực Google Token.");
                            }
                        } catch (ApiException e) {
                            int statusCode = e.getStatusCode();
                            if (statusCode == 10) {
                                showToast("Lỗi cấu hình Google (Mã 10: DEVELOPER_ERROR). Vui lòng kiểm tra Web Client ID & SHA-1.");
                            } else if (statusCode == 12500) {
                                showToast("Lỗi xác thực Google (Mã 12500). Vui lòng kiểm tra mã SHA-1 trên Firebase Console.");
                            } else if (statusCode == 12501) {
                                // Người dùng bấm hủy / đóng hộp thoại chọn Google
                            } else {
                                showToast("Đăng nhập Google thất bại (Mã lỗi: " + statusCode + ")");
                            }
                        }
                    }
                }
        );
    }

    @Override
    protected void initListener() {
        // 1. Lắng nghe ô Email để ẩn/hiện nút Xóa nhanh
        binding.etEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.btnClearEmail.setVisibility(TextUtils.isEmpty(s) ? View.GONE : View.VISIBLE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnClearEmail.setOnClickListener(v -> binding.etEmail.setText(""));

        // 2. Ẩn / Hiện mật khẩu với Icon con mắt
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

        // 3. Chuyển sang màn hình Quên mật khẩu & Đăng ký
        binding.tvForgotPassword.setOnClickListener(v -> navigate(R.id.action_login_to_forgot_password));
        binding.tvGoToRegister.setOnClickListener(v -> navigate(R.id.action_login_to_register));

        // 4. Bấm nút Đăng nhập bằng Email / Mật khẩu
        binding.btnLogin.setOnClickListener(v -> {
            hideKeyboard();
            String email = binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();
            viewModel.login(email, password);
        });

        // 4.1 & 4.2: Ẩn nút đăng nhập demo hardcode để bắt buộc xác thực bằng tài khoản Firebase thật
        if (binding.btnQuickLandlord != null) {
            binding.btnQuickLandlord.setVisibility(View.GONE);
        }
        if (binding.btnQuickTenant != null) {
            binding.btnQuickTenant.setVisibility(View.GONE);
        }

        // 5. Bấm nút Đăng nhập bằng Google
        binding.btnGoogleSignIn.setOnClickListener(v -> {
            hideKeyboard();
            // Đăng xuất Google client cũ trước để luôn hiển thị popup chọn tài khoản
            googleSignInClient.signOut().addOnCompleteListener(task -> {
                Intent signInIntent = googleSignInClient.getSignInIntent();
                googleSignInLauncher.launch(signInIntent);
            });
        });
    }

    @Override
    protected void initData() {
        observeViewModel();
    }

    private void observeViewModel() {
        // 1. Lắng nghe trạng thái Loading
        viewModel.isLoading.observe(getViewLifecycleOwner(), this::showLoading);

        // 2. Lắng nghe kết quả Đăng nhập
        viewModel.loginResult.observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                handleLoginSuccess(resource.data);
            } else if (resource.status == Resource.Status.ERROR) {
                showToast(resource.message);
            }
        });
    }

    /**
     * Xử lý điều hướng thông minh theo từng vai trò (Role-based Routing)
     */
    private void handleLoginSuccess(User user) {
        if (getContext() != null) {
            com.project.homefinder.core.util.NotificationHelper.startRealtimeListener(requireContext());
        }
        String role = user != null ? user.getRole() : null;
        String displayName = (user != null && user.getFullName() != null && !user.getFullName().isEmpty())
                ? user.getFullName()
                : (user != null && user.getEmail() != null ? user.getEmail() : "Người dùng");

        if (isAdmin(role)) {
            showToast(getString(R.string.login_welcome_admin, displayName));
            navigate(R.id.action_login_to_admin);
        } else if (isLandlordUser(user)) {
            showToast(getString(R.string.login_welcome_landlord, displayName));
            navigate(R.id.action_login_to_landlord_dashboard);
        } else {
            // Khách thuê (Tenant)
            showToast(getString(R.string.login_welcome_tenant, displayName));
            navigate(R.id.action_login_to_home);
        }
    }

    public static boolean isAdmin(String role) {
        if (role == null) return false;
        return User.ROLE_ADMIN.equalsIgnoreCase(role)
                || "ROLE_ADMIN".equalsIgnoreCase(role)
                || "ADMIN".equalsIgnoreCase(role);
    }

    public static boolean isLandlord(String role) {
        if (role == null) return false;
        String r = role.trim();
        return User.ROLE_LANDLORD.equalsIgnoreCase(r)
                || "ROLE_LANDLORD".equalsIgnoreCase(r)
                || "LANDLORD".equalsIgnoreCase(r)
                || "CHỦ TRỌ".equalsIgnoreCase(r)
                || "CHUTRO".equalsIgnoreCase(r)
                || "CHU_TRO".equalsIgnoreCase(r)
                || "CHỦ CHO THUÊ".equalsIgnoreCase(r)
                || "CHỦ NHÀ".equalsIgnoreCase(r)
                || "OWNER".equalsIgnoreCase(r);
    }

    public static boolean isLandlordUser(User user) {
        if (user == null) return false;
        return isLandlord(user.getRole());
    }
}
