package com.project.homefinder.feature.tenant.profile;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseFragment;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.util.NotificationHelper;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.databinding.FragmentTenantProfileBinding;
import com.project.homefinder.feature.tenant.map.MapSearchFragment;

import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Màn hình Tab 4: Hồ sơ cá nhân của Khách thuê (SCR_15).
 * Cung cấp tổng quan thông tin tài khoản, thống kê bento, quản lý tài khoản,
 * cài đặt ứng dụng lưu bền vững, CSKH đa kênh và chức năng đăng xuất an toàn.
 */
@AndroidEntryPoint
public class TenantProfileFragment extends BaseFragment<FragmentTenantProfileBinding> {

    private static final String PREFS_NAME = "renthub_prefs";
    private static final String KEY_PUSH_ENABLED = "pref_push_enabled";
    private static final String KEY_LANGUAGE_IDX = "pref_app_language_idx";
    private static final String KEY_THEME_IDX = "pref_app_theme_idx";
    private static final String KEY_APP_RATING_STARS = "pref_app_rating_stars";
    private static final String KEY_APP_RATING_COMMENT = "pref_app_rating_comment";
    private static final String KEY_PASSWORD_UPDATED_AT = "pref_password_updated_at";

    private static final String[] LANGUAGES = {
            "Tiếng Việt (Mặc định)",
            "English (US)"
    };

    private static final String[] THEMES = {
            "Sáng (Mặc định)",
            "Tối (Dark Mode)",
            "Theo hệ thống"
    };

    private TenantProfileViewModel viewModel;
    private ActivityResultLauncher<Intent> editProfileLauncher;
    private boolean isUpdatingSwitchProgrammatically = false;

    @Override
    protected FragmentTenantProfileBinding inflateViewBinding(LayoutInflater inflater, ViewGroup container) {
        return FragmentTenantProfileBinding.inflate(inflater, container, false);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        editProfileLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == android.app.Activity.RESULT_OK) {
                        if (viewModel != null) {
                            viewModel.loadProfile();
                        }
                    }
                }
        );
    }

    @Override
    protected void initView() {
        viewModel = new ViewModelProvider(this).get(TenantProfileViewModel.class);
        loadPersistedSettingsUI();
        setupOnBackPressed();
    }

    private void setupOnBackPressed() {
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        navigate(R.id.action_profile_to_home);
                    }
                });
    }

    @Override
    protected void initListener() {
        // 1. Mở màn hình Sửa thông tin cá nhân (SCR_16)
        View.OnClickListener openEditProfileListener = v -> {
            Intent intent = new Intent(requireContext(), EditProfileActivity.class);
            editProfileLauncher.launch(intent);
        };

        binding.itemPersonalInfo.setOnClickListener(openEditProfileListener);
        binding.btnChangeAvatar.setOnClickListener(openEditProfileListener);
        binding.ivProfileAvatar.setOnClickListener(openEditProfileListener);

        // 2. Quick Stats Bento Clicks
        binding.bentoSavedRooms.setOnClickListener(v -> navigate(R.id.action_profile_to_favorites));
        binding.bentoAppointments.setOnClickListener(v -> navigate(R.id.action_profile_to_appointments));
        binding.bentoContracts.setOnClickListener(v -> showContractsDialog());

        // 3. Nhóm Quản lý tài khoản
        binding.itemSecurity.setOnClickListener(v -> showChangePasswordDialog());

        // 4. Nhóm Cài đặt ứng dụng
        binding.itemPushNotification.setOnClickListener(v -> navigate(R.id.action_profile_to_notifications));

        binding.switchPushNotification.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isUpdatingSwitchProgrammatically) return;
            viewModel.setPushNotification(isChecked);
            SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putBoolean(KEY_PUSH_ENABLED, isChecked).apply();
            updatePushSubtitle(isChecked);
            showToast(isChecked ? "Đã bật nhận thông báo phòng trọ mới" : "Đã tắt nhận thông báo đẩy");
        });

        binding.itemLanguage.setOnClickListener(v -> showLanguageDialog());
        binding.itemTheme.setOnClickListener(v -> showThemeDialog());

        // 5. Nhóm Trợ giúp & Pháp lý
        binding.itemSupportCenter.setOnClickListener(v -> showSupportCenterDialog());
        binding.itemTenantPolicy.setOnClickListener(v -> showTenantProtectionPolicyDialog());
        binding.itemAppReview.setOnClickListener(v -> showAppReviewDialog());

        // 6. Nút Đăng xuất tài khoản
        binding.btnLogout.setOnClickListener(v -> showLogoutConfirmDialog());

        // 7. Bottom Navigation Bar Listeners
        setupBottomNav();
    }

    private void setupBottomNav() {
        binding.navTabHome.setOnClickListener(v -> navigate(R.id.action_profile_to_home));
        binding.navTabFavorite.setOnClickListener(v -> navigate(R.id.action_profile_to_favorites));
        binding.navTabMap.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putBoolean(MapSearchFragment.ARG_NEARBY_ROOMS_MODE, true);
            navigate(R.id.action_profile_to_map, bundle);
        });
        binding.navTabCalendar.setOnClickListener(v -> navigate(R.id.action_profile_to_appointments));
        binding.navTabProfile.setOnClickListener(v -> {
            User user = viewModel.user.getValue();
            if (com.project.homefinder.feature.auth.login.LoginFragment.isLandlordUser(user)) {
                navigate(R.id.action_tenant_profile_to_landlord_profile);
            } else {
                binding.nestedScrollView.smoothScrollTo(0, 0);
            }
        });
    }

    @Override
    protected void initData() {
        viewModel.user.observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                // Tự động chuyển đúng màn hình nếu vai trò là Chủ trọ (Landlord)
                if (com.project.homefinder.feature.auth.login.LoginFragment.isLandlordUser(user)) {
                    navigate(R.id.action_tenant_profile_to_landlord_profile);
                    return;
                }

                binding.tvProfileName.setText(user.getFullName() != null && !user.getFullName().isEmpty()
                        ? user.getFullName() : "Người dùng RentHub");
                binding.tvProfileEmail.setText(user.getEmail() != null && !user.getEmail().isEmpty()
                        ? user.getEmail() : "");

                String roleLabel = getString(R.string.profile_role_tenant);
                if (User.ROLE_LANDLORD.equalsIgnoreCase(user.getRole())) {
                    roleLabel = getString(R.string.profile_role_landlord);
                } else if (User.ROLE_ADMIN.equalsIgnoreCase(user.getRole())) {
                    roleLabel = getString(R.string.profile_role_admin);
                }
                binding.tvProfileRole.setText(roleLabel);

                String phone = user.getPhoneNumber();
                if (phone != null && !phone.trim().isEmpty()) {
                    binding.tvPersonalInfoSubtitle.setText(String.format(Locale.getDefault(),
                            "SĐT: %s • %s", phone.trim(), getString(R.string.profile_personal_info_sub)));
                } else {
                    binding.tvPersonalInfoSubtitle.setText(getString(R.string.profile_personal_info_sub));
                }

                loadAvatar(user.getAvatarUrl());
            }
        });

        viewModel.savedRoomsCount.observe(getViewLifecycleOwner(), count -> {
            binding.tvSavedRoomsCount.setText(String.valueOf(count));
        });

        viewModel.appointmentsCount.observe(getViewLifecycleOwner(), count -> {
            binding.tvAppointmentsCount.setText(String.valueOf(count));
        });

        viewModel.contractsCount.observe(getViewLifecycleOwner(), count -> {
            binding.tvContractsCount.setText(String.valueOf(count));
        });
    }

    private void loadPersistedSettingsUI() {
        if (getContext() == null || binding == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        boolean pushEnabled = prefs.getBoolean(KEY_PUSH_ENABLED, true);
        isUpdatingSwitchProgrammatically = true;
        binding.switchPushNotification.setChecked(pushEnabled);
        isUpdatingSwitchProgrammatically = false;
        viewModel.setPushNotification(pushEnabled);
        updatePushSubtitle(pushEnabled);

        int langIdx = prefs.getInt(KEY_LANGUAGE_IDX, 0);
        if (langIdx < 0 || langIdx >= LANGUAGES.length) langIdx = 0;
        binding.tvLanguageValue.setText(langIdx == 1 ? getString(R.string.lang_en) : getString(R.string.lang_vi));

        int themeIdx = prefs.getInt(KEY_THEME_IDX, 0);
        if (themeIdx < 0 || themeIdx >= THEMES.length) themeIdx = 0;
        String themeText = (themeIdx == 0) ? getString(R.string.theme_light)
                : (themeIdx == 1) ? getString(R.string.theme_dark)
                : getString(R.string.theme_system);
        binding.tvThemeValue.setText(themeText);

        float ratingStars = prefs.getFloat(KEY_APP_RATING_STARS, 0f);
        if (ratingStars > 0f) {
            binding.tvAppReviewSubtitle.setText(String.format(Locale.US,
                    "%.1f ★ • %s", ratingStars, getString(R.string.profile_app_review_sub)));
        } else {
            binding.tvAppReviewSubtitle.setText(getString(R.string.profile_app_review_sub));
        }

        String pwdUpdated = prefs.getString(KEY_PASSWORD_UPDATED_AT, "");
        if (pwdUpdated != null && !pwdUpdated.isEmpty()) {
            binding.tvSecuritySubtitle.setText(String.format(Locale.getDefault(),
                    "%s (%s)", getString(R.string.profile_change_password_sub), pwdUpdated));
        } else {
            binding.tvSecuritySubtitle.setText(getString(R.string.profile_change_password_sub));
        }
    }

    private void updatePushSubtitle(boolean enabled) {
        if (binding == null) return;
        int unreadCount = 0;
        if (getContext() != null) {
            for (NotificationHelper.NotificationItem item : NotificationHelper.getNotifications(requireContext())) {
                if (!item.isRead()) unreadCount++;
            }
        }
        if (enabled) {
            if (unreadCount > 0) {
                binding.tvPushNotificationSubtitle.setText("Đang bật • Bạn có " + unreadCount + " thông báo chưa đọc");
            } else {
                binding.tvPushNotificationSubtitle.setText("Đang bật • Chạm để xem danh sách thông báo");
            }
        } else {
            binding.tvPushNotificationSubtitle.setText("Đang tắt • Bật để nhận tin khi có phòng hợp gu");
        }
    }

    private void loadAvatar(String avatarUrl) {
        if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
            binding.ivProfileAvatar.setImageResource(R.drawable.ic_person);
            return;
        }

        Glide.with(this)
                .load(avatarUrl)
                .transform(new CenterCrop(), new RoundedCorners(200))
                .placeholder(R.drawable.ic_person)
                .error(R.drawable.ic_person)
                .into(binding.ivProfileAvatar);
    }

    private void showLogoutConfirmDialog() {
        if (!isAdded() || getContext() == null) return;
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_DANGER)
                .setIcon("🚪")
                .setTitle("Đăng xuất tài khoản?")
                .setSubtitle("Bạn có chắc chắn muốn đăng xuất khỏi ứng dụng RentHub trên thiết bị này không?")
                .setSecondaryButton("Ở lại", null)
                .setPrimaryButton("Đăng xuất", dialog -> {
                    viewModel.logout();
                    showToast("Đã đăng xuất tài khoản an toàn.");
                    navigate(R.id.action_profile_to_login);
                })
                .show();
    }

    private void showContractsDialog() {
        if (!isAdded() || getContext() == null) return;

        User user = viewModel.user.getValue();
        String phone = user != null && user.getPhoneNumber() != null ? user.getPhoneNumber().trim() : "";
        if (phone.isEmpty()) {
            showEmptyContractsDialog();
            return;
        }

        com.project.homefinder.core.data.repository.RentalRecordRepository.getInstance()
                .fetchRecordsForTenantPhoneFromFirestore(phone, new com.project.homefinder.core.data.repository.RentalRecordRepository.Callback<java.util.List<com.project.homefinder.core.data.model.RentalRecord>>() {
                    @Override
                    public void onSuccess(java.util.List<com.project.homefinder.core.data.model.RentalRecord> records) {
                        if (!isAdded() || getContext() == null) return;
                        if (records == null || records.isEmpty()) {
                            showEmptyContractsDialog();
                            return;
                        }
                        String[] contractItems = new String[records.size()];
                        java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
                        for (int i = 0; i < records.size(); i++) {
                            com.project.homefinder.core.data.model.RentalRecord rec = records.get(i);
                            String statusTag = com.project.homefinder.core.data.model.RentalRecord.STATUS_ACTIVE.equalsIgnoreCase(rec.getStatus())
                                    ? "🟢 [Đang hiệu lực]" : "⚪ [Đã thanh lý]";
                            contractItems[i] = statusTag + " " + rec.getId() + "\n"
                                    + (rec.getRoomCode() != null ? rec.getRoomCode() + " • " : "")
                                    + (rec.getBuildingName() != null ? rec.getBuildingName() : "")
                                    + " • " + df.format(rec.getMonthlyPrice()) + " đ/tháng";
                        }
                        RentHubDialog.builder(requireContext())
                                .setTheme(RentHubDialog.THEME_PRIMARY)
                                .setIcon("📄")
                                .setTitle("Hợp đồng thuê phòng (" + records.size() + ")")
                                .setSubtitle("Danh sách hợp đồng thực tế của bạn trên hệ thống RentHub.")
                                .setOptions(contractItems, -1, (dialog, which) -> {
                                    dialog.dismiss();
                                    com.project.homefinder.core.data.model.RentalRecord rec = records.get(which);
                                    showContractDetailDialog(
                                            rec.getId(),
                                            com.project.homefinder.core.data.model.RentalRecord.STATUS_ACTIVE.equalsIgnoreCase(rec.getStatus()) ? "Đang hiệu lực ✓" : "Đã thanh lý",
                                            rec.getRoomCode() != null ? rec.getRoomCode() : "Phòng thuê",
                                            rec.getBuildingName() != null ? rec.getBuildingName() : "",
                                            "Chủ nhà trọ",
                                            "",
                                            df.format(rec.getMonthlyPrice()) + " đ/tháng",
                                            df.format(rec.getDepositAmount()) + " đ",
                                            (rec.getStartDate() != null ? rec.getStartDate() : "") + " - " + (rec.getLeaseEndDate() != null ? rec.getLeaseEndDate() : ""),
                                            rec.getNote() != null ? rec.getNote() : ""
                                    );
                                })
                                .setSecondaryButton("Đóng", null)
                                .show();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        if (!isAdded() || getContext() == null) return;
                        showEmptyContractsDialog();
                    }
                });
    }

    private void showEmptyContractsDialog() {
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("📄")
                .setTitle("Hợp đồng thuê phòng (0)")
                .setSubtitle("Bạn chưa ký kết hợp đồng thuê phòng nào trên nền tảng RentHub.")
                .addInfoRow("Trạng thái", "Chưa có hợp đồng hiệu lực", false)
                .addInfoRow("Hướng dẫn", "Hợp đồng điện tử sẽ xuất hiện sau khi bạn đặt phòng và hoàn tất thủ tục với chủ trọ", false)
                .setPrimaryButton("Đã hiểu", null)
                .show();
    }

    private void showContractDetailDialog(
            String code, String status, String roomTitle, String address,
            String landlordName, String landlordPhone, String rentPrice,
            String depositInfo, String duration, String utilities
    ) {
        if (!isAdded() || getContext() == null) return;
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_SUCCESS)
                .setIcon("📑")
                .setTitle("Hợp đồng " + code)
                .setSubtitle(roomTitle)
                .addInfoRow("Trạng thái", status, true)
                .addInfoRow("Địa chỉ", address)
                .addInfoRow("Chủ nhà", landlordName + " • " + landlordPhone)
                .addInfoRow("Giá thuê", rentPrice, true)
                .addInfoRow("Tiền đặt cọc", depositInfo)
                .addInfoRow("Thời hạn", duration)
                .addInfoRow("Điện / Nước", utilities)
                .setPrimaryButton("📞 Gọi chủ trọ", d -> dialHotline(landlordPhone))
                .setNeutralButton("📥 Tải bản PDF hợp đồng", d -> {
                    if (isAdded() && getContext() != null) {
                        NotificationHelper.addNotification(
                                requireContext(),
                                "📄 Đã lưu hợp đồng điện tử " + code,
                                "Bản sao hợp đồng '" + roomTitle + "' đã được lưu vào hồ sơ của bạn."
                        );
                    }
                    showToast("Đã tải hợp đồng " + code + " về máy!");
                })
                .setSecondaryButton("Quay lại danh sách", d -> showContractsDialog())
                .show();
    }

    private void showChangePasswordDialog() {
        if (!isAdded() || getContext() == null) return;
        float density = getResources().getDisplayMetrics().density;
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(0, (int) (4 * density), 0, (int) (4 * density));

        TextInputLayout tilOld = new TextInputLayout(requireContext());
        tilOld.setHint("Mật khẩu hiện tại");
        tilOld.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        TextInputEditText etOldPass = new TextInputEditText(tilOld.getContext());
        etOldPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        tilOld.addView(etOldPass);
        container.addView(tilOld);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = (int) (10 * density);

        TextInputLayout tilNew = new TextInputLayout(requireContext());
        tilNew.setLayoutParams(lp);
        tilNew.setHint("Mật khẩu mới (tối thiểu 6 ký tự)");
        tilNew.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        TextInputEditText etNewPass = new TextInputEditText(tilNew.getContext());
        etNewPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        tilNew.addView(etNewPass);
        container.addView(tilNew);

        TextInputLayout tilConfirm = new TextInputLayout(requireContext());
        tilConfirm.setLayoutParams(lp);
        tilConfirm.setHint("Nhập lại mật khẩu mới");
        tilConfirm.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        TextInputEditText etConfirmPass = new TextInputEditText(tilConfirm.getContext());
        etConfirmPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        tilConfirm.addView(etConfirmPass);
        container.addView(tilConfirm);

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🔒")
                .setTitle("Đổi mật khẩu tài khoản")
                .setSubtitle("Nhập mật khẩu hiện tại và mật khẩu mới tối thiểu 6 ký tự để bảo vệ tài khoản.")
                .setCustomView(container)
                .setAutoDismissPrimary(false)
                .setSecondaryButton("Hủy", null)
                .setPrimaryButton("Cập nhật", dialog -> {
                    String oldP = etOldPass.getText() != null ? etOldPass.getText().toString().trim() : "";
                    String newP = etNewPass.getText() != null ? etNewPass.getText().toString().trim() : "";
                    String confirmP = etConfirmPass.getText() != null ? etConfirmPass.getText().toString().trim() : "";

                    tilOld.setError(null);
                    tilNew.setError(null);
                    tilConfirm.setError(null);

                    if (oldP.isEmpty()) {
                        tilOld.setError("Vui lòng nhập mật khẩu hiện tại");
                        return;
                    }
                    if (newP.length() < 6) {
                        tilNew.setError("Mật khẩu mới phải từ 6 ký tự trở lên");
                        return;
                    }
                    if (newP.equals(oldP)) {
                        tilNew.setError("Mật khẩu mới phải khác mật khẩu hiện tại");
                        return;
                    }
                    if (!newP.equals(confirmP)) {
                        tilConfirm.setError("Mật khẩu xác nhận không khớp");
                        return;
                    }

                    Runnable onPasswordSaved = () -> {
                        if (!isAdded() || getContext() == null) return;
                        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                        prefs.edit().putString(KEY_PASSWORD_UPDATED_AT, "Vừa xong").apply();
                        if (binding != null) {
                            binding.tvSecuritySubtitle.setText("Đã cập nhật mật khẩu (Vừa xong)");
                        }
                        NotificationHelper.addNotification(
                                requireContext(),
                                "🔒 Đổi mật khẩu thành công",
                                "Mật khẩu tài khoản RentHub của bạn vừa được cập nhật an toàn."
                        );
                        showToast("Đã cập nhật mật khẩu mới thành công!");
                        if (dialog.isShowing()) {
                            dialog.dismiss();
                        }
                    };

                    com.google.firebase.auth.FirebaseUser fbUser = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
                    if (fbUser == null || fbUser.getEmail() == null || fbUser.getEmail().isEmpty()) {
                        showToast("Phiên đăng nhập Firebase không hợp lệ. Vui lòng đăng nhập lại.");
                        return;
                    }
                    com.google.firebase.auth.AuthCredential credential =
                            com.google.firebase.auth.EmailAuthProvider.getCredential(fbUser.getEmail(), oldP);
                    fbUser.reauthenticate(credential).addOnCompleteListener(reauthTask -> {
                        if (!isAdded() || getContext() == null) return;
                        if (!reauthTask.isSuccessful()) {
                            tilOld.setError("Mật khẩu hiện tại không chính xác");
                            return;
                        }
                        fbUser.updatePassword(newP).addOnCompleteListener(updateTask -> {
                            if (!isAdded() || getContext() == null) return;
                            if (updateTask.isSuccessful()) {
                                onPasswordSaved.run();
                            } else {
                                String err = updateTask.getException() != null
                                        ? updateTask.getException().getMessage()
                                        : "Không thể cập nhật mật khẩu";
                                showToast("Lỗi đổi mật khẩu: " + err);
                            }
                        });
                    });
                })
                .show();
    }

    private void showLanguageDialog() {
        if (!isAdded() || getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int currentIdx = prefs.getInt(KEY_LANGUAGE_IDX, 0);
        if (currentIdx < 0 || currentIdx >= LANGUAGES.length) currentIdx = 0;

        String[] languageOptions = {
                "🇻🇳 Tiếng Việt (Mặc định)\nGiao diện đầy đủ dành cho sinh viên Việt Nam",
                "🇺🇸 English (US)\nInternational Student Interface"
        };

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🌐")
                .setTitle("Ngôn ngữ hiển thị")
                .setSubtitle("Chọn ngôn ngữ bạn muốn sử dụng trên toàn bộ ứng dụng RentHub.")
                .setOptions(languageOptions, currentIdx, (dialog, which) -> {
                    prefs.edit().putInt(KEY_LANGUAGE_IDX, which).apply();
                    if (binding != null) {
                        binding.tvLanguageValue.setText(which == 1 ? getString(R.string.lang_en) : getString(R.string.lang_vi));
                    }
                    dialog.dismiss();

                    String langTag = (which == 1) ? "en" : "vi";
                    androidx.core.os.LocaleListCompat appLocales = androidx.core.os.LocaleListCompat.forLanguageTags(langTag);
                    AppCompatDelegate.setApplicationLocales(appLocales);

                    showToast(which == 1 ? "Switched to English (US)" : "Đã chuyển sang Tiếng Việt");
                })
                .setSecondaryButton("Đóng", null)
                .show();
    }

    private void showThemeDialog() {
        if (!isAdded() || getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int currentIdx = prefs.getInt(KEY_THEME_IDX, 0);
        if (currentIdx < 0 || currentIdx >= THEMES.length) currentIdx = 0;

        String[] themeOptions = {
                "☀️ Sáng (Mặc định)\nGiao diện sáng rõ, tối ưu hiển thị ảnh phòng trọ",
                "🌙 Tối (Dark Mode)\nDịu mắt khi tìm phòng vào ban đêm",
                "📱 Theo hệ thống\nTự động đồng bộ Sáng / Tối theo cài đặt thiết bị"
        };

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🎨")
                .setTitle("Giao diện ứng dụng")
                .setSubtitle("Tùy chỉnh chế độ hiển thị phù hợp với thói quen sử dụng của bạn.")
                .setOptions(themeOptions, currentIdx, (dialog, which) -> {
                    prefs.edit().putInt(KEY_THEME_IDX, which).apply();
                    String selectedThemeText = (which == 0) ? getString(R.string.theme_light)
                            : (which == 1) ? getString(R.string.theme_dark)
                            : getString(R.string.theme_system);
                    if (binding != null) {
                        binding.tvThemeValue.setText(selectedThemeText);
                    }
                    dialog.dismiss();

                    if (which == 0) {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                    } else if (which == 1) {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                    } else {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                    }

                    showToast("Đã áp dụng: " + selectedThemeText);
                })
                .setSecondaryButton("Đóng", null)
                .show();
    }

    private void showSupportCenterDialog() {
        if (!isAdded() || getContext() == null) return;
        String[] options = {
                "📞 Gọi Tổng đài CSKH 24/7 (1900 6868)\nKết nối trực tiếp với chuyên viên hỗ trợ sinh viên",
                "💬 Gửi phiếu yêu cầu hỗ trợ trực tuyến\nBáo cáo phòng trọ, hỗ trợ lịch hẹn hoặc khiếu nại cọc",
                "📧 Gửi Email CSKH (support@renthub.vn)\nGửi kèm hình ảnh hoặc tài liệu hợp đồng cần đối soát"
        };

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🎧")
                .setTitle("Trung tâm hỗ trợ 24/7")
                .setSubtitle("Đội ngũ RentHub luôn đồng hành và bảo vệ quyền lợi thuê phòng của bạn.")
                .setOptions(options, -1, (dialog, which) -> {
                    dialog.dismiss();
                    if (which == 0) {
                        dialHotline("19006868");
                    } else if (which == 1) {
                        showSupportTicketFormDialog();
                    } else {
                        sendSupportEmail();
                    }
                })
                .setSecondaryButton("Đóng", null)
                .show();
    }

    private void showSupportTicketFormDialog() {
        if (!isAdded() || getContext() == null) return;
        float density = getResources().getDisplayMetrics().density;
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(0, (int) (4 * density), 0, (int) (4 * density));

        EditText etIssue = new EditText(requireContext());
        etIssue.setHint("Mô tả chi tiết vấn đề cần hỗ trợ (lịch hẹn, thông tin phòng, chủ nhà...)");
        etIssue.setMinLines(3);
        etIssue.setMaxLines(5);
        etIssue.setTextSize(13.5f);
        etIssue.setGravity(Gravity.TOP | Gravity.START);
        etIssue.setBackgroundResource(R.drawable.bg_input_field_white);
        int inputPad = (int) (12 * density);
        etIssue.setPadding(inputPad, inputPad, inputPad, inputPad);
        container.addView(etIssue);

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("📩")
                .setTitle("Gửi yêu cầu hỗ trợ")
                .setSubtitle("Phiếu hỗ trợ của bạn sẽ được đội ngũ CSKH RentHub phản hồi trong vòng 15 phút.")
                .setCustomView(container)
                .setAutoDismissPrimary(false)
                .setSecondaryButton("Hủy", null)
                .setPrimaryButton("Gửi yêu cầu", dialog -> {
                    String content = etIssue.getText() != null ? etIssue.getText().toString().trim() : "";
                    if (content.length() < 5) {
                        etIssue.setError("Vui lòng mô tả chi tiết hơn (tối thiểu 5 ký tự)");
                        return;
                    }
                    if (isAdded() && getContext() != null) {
                        NotificationHelper.addNotification(
                                requireContext(),
                                "📩 Đã tiếp nhận phiếu hỗ trợ #RH-" + (1000 + (int) (Math.random() * 8999)),
                                "Nội dung: \"" + content + "\". Đội ngũ CSKH RentHub sẽ phản hồi bạn trong vòng 15 phút."
                        );
                    }
                    if (binding != null) {
                        binding.tvSupportSubtitle.setText("Đã gửi phiếu hỗ trợ • Đang xử lý 24/7");
                    }
                    updatePushSubtitle(binding != null && binding.switchPushNotification.isChecked());
                    showToast("Đã gửi yêu cầu hỗ trợ thành công!");
                    if (dialog.isShowing()) {
                        dialog.dismiss();
                    }
                })
                .show();
    }

    private void sendSupportEmail() {
        try {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:support@renthub.vn"));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Hỗ trợ khách thuê RentHub");
            startActivity(Intent.createChooser(emailIntent, "Gửi email hỗ trợ"));
        } catch (Exception e) {
            showToast("Email CSKH RentHub: support@renthub.vn");
        }
    }

    private void showTenantProtectionPolicyDialog() {
        if (!isAdded() || getContext() == null) return;
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_SUCCESS)
                .setIcon("🛡️")
                .setTitle("Chính sách bảo vệ người thuê")
                .setSubtitle("4 cam kết vàng bảo vệ quyền lợi sinh viên khi tìm và đặt thuê phòng trên RentHub:")
                .addInfoRow("1. Bảo vệ cọc 100%", "Hoàn tiền cọc ngay nếu phòng sai mô tả hoặc chủ nhà tự ý hủy phòng", true)
                .addInfoRow("2. Xác thực minh bạch", "Kiểm duyệt địa chỉ thật, giá điện nước đúng quy định")
                .addInfoRow("3. Hợp đồng chuẩn", "Cam kết giữ nguyên giá thuê trong suốt kỳ hạn hợp đồng")
                .addInfoRow("4. Hỗ trợ 24/7", "Giải quyết tranh chấp nhanh qua Tổng đài 1900 6868")
                .setSecondaryButton("Cần hỗ trợ", dialog -> showSupportTicketFormDialog())
                .setPrimaryButton("Tôi đã hiểu", null)
                .show();
    }

    private void showAppReviewDialog() {
        if (!isAdded() || getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        float savedStars = prefs.getFloat(KEY_APP_RATING_STARS, 5.0f);
        String savedComment = prefs.getString(KEY_APP_RATING_COMMENT, "");

        float density = getResources().getDisplayMetrics().density;
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER_HORIZONTAL);
        container.setPadding(0, (int) (4 * density), 0, (int) (4 * density));

        TextView tvRatingStatus = new TextView(requireContext());
        tvRatingStatus.setTextSize(14f);
        tvRatingStatus.setTypeface(null, Typeface.BOLD);
        tvRatingStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
        tvRatingStatus.setText(getRatingDescription((int) savedStars));
        container.addView(tvRatingStatus);

        RatingBar ratingBar = new RatingBar(requireContext());
        ratingBar.setNumStars(5);
        ratingBar.setStepSize(1.0f);
        ratingBar.setRating(savedStars > 0 ? savedStars : 5.0f);
        LinearLayout.LayoutParams rbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rbLp.topMargin = (int) (8 * density);
        ratingBar.setLayoutParams(rbLp);
        ratingBar.setOnRatingBarChangeListener((bar, rating, fromUser) -> {
            if (rating < 1.0f) {
                bar.setRating(1.0f);
                rating = 1.0f;
            }
            tvRatingStatus.setText(getRatingDescription((int) rating));
        });
        container.addView(ratingBar);

        EditText etComment = new EditText(requireContext());
        etComment.setHint("Chia sẻ góp ý của bạn để RentHub phục vụ tốt hơn...");
        etComment.setText(savedComment);
        etComment.setMinLines(2);
        etComment.setMaxLines(4);
        etComment.setTextSize(13.5f);
        etComment.setGravity(Gravity.TOP | Gravity.START);
        etComment.setBackgroundResource(R.drawable.bg_input_field_white);
        int inputPad = (int) (12 * density);
        etComment.setPadding(inputPad, inputPad, inputPad, inputPad);
        LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        etLp.topMargin = (int) (10 * density);
        etComment.setLayoutParams(etLp);
        container.addView(etComment);

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_GOLD)
                .setIcon("⭐")
                .setTitle("Đánh giá ứng dụng RentHub")
                .setSubtitle("Ý kiến của bạn giúp RentHub ngày càng hoàn thiện hơn cho sinh viên.")
                .setCustomView(container)
                .setSecondaryButton("Để sau", null)
                .setPrimaryButton("Gửi đánh giá", dialog -> {
                    float stars = Math.max(1.0f, ratingBar.getRating());
                    String comment = etComment.getText() != null ? etComment.getText().toString().trim() : "";

                    prefs.edit()
                            .putFloat(KEY_APP_RATING_STARS, stars)
                            .putString(KEY_APP_RATING_COMMENT, comment)
                            .apply();

                    if (binding != null) {
                        binding.tvAppReviewSubtitle.setText(String.format(Locale.US,
                                "Bạn đã đánh giá %.1f ★ • Chạm để cập nhật", stars));
                    }

                    if (isAdded() && getContext() != null) {
                        NotificationHelper.addNotification(
                                requireContext(),
                                "⭐ Cảm ơn bạn đã đánh giá " + (int) stars + " sao!",
                                comment.isEmpty()
                                        ? "Đánh giá của bạn giúp RentHub ngày càng hoàn thiện hơn cho sinh viên."
                                        : "Góp ý của bạn: \"" + comment + "\" đã được gửi tới đội ngũ phát triển."
                        );
                    }
                    updatePushSubtitle(binding != null && binding.switchPushNotification.isChecked());
                    showToast("Cảm ơn bạn đã đánh giá " + (int) stars + " sao cho RentHub!");
                })
                .show();
    }

    private String getRatingDescription(int stars) {
        switch (stars) {
            case 1: return "1/5 sao • Cần cải thiện nhiều";
            case 2: return "2/5 sao • Chưa hài lòng";
            case 3: return "3/5 sao • Bình thường";
            case 4: return "4/5 sao • Hài lòng 👍";
            default: return "5/5 sao • Tuyệt vời, rất hữu ích! 😍";
        }
    }

    private void dialHotline(String phoneNumber) {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phoneNumber));
            startActivity(intent);
        } catch (Exception e) {
            showToast("Hotline CSKH RentHub: " + phoneNumber);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.loadProfile();
        }
        loadPersistedSettingsUI();
    }
}
