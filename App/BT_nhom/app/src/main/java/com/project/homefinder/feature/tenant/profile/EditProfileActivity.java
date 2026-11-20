package com.project.homefinder.feature.tenant.profile;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseActivity;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.databinding.ActivityEditProfileBinding;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Activity chỉnh sửa hồ sơ cá nhân của Khách thuê (SCR_16).
 * Cho phép cập nhật Họ và tên, Số điện thoại và thay đổi Ảnh đại diện (Avatar).
 */
@AndroidEntryPoint
public class EditProfileActivity extends BaseActivity<ActivityEditProfileBinding> {

    private EditProfileViewModel viewModel;

    // Danh sách avatar mẫu sinh viên chất lượng cao
    private static final String PRESET_AVATAR_1 = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80";
    private static final String PRESET_AVATAR_2 = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=400&q=80";
    private static final String PRESET_AVATAR_3 = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=400&q=80";

    private ActivityResultLauncher<String> imagePickerLauncher;

    @Override
    protected ActivityEditProfileBinding inflateViewBinding(LayoutInflater inflater) {
        return ActivityEditProfileBinding.inflate(inflater);
    }

    @Override
    protected void initView() {
        viewModel = new ViewModelProvider(this).get(EditProfileViewModel.class);

        // Đăng ký Image Picker từ hệ thống Android.
        // Phải sao chép file vào internal storage ngay trong callback vì URI permission
        // từ GetContent chỉ có hiệu lực trong phiên callback — nếu dùng trực tiếp sẽ
        // gây SecurityException khi Glide / ViewModel cố đọc lại sau đó.
        imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                Uri persistentUri = copyAvatarToInternalStorage(uri);
                // Upload lên Cloudinary (ViewModel), chỉ HTTPS URL mới được lưu vào Firestore
                viewModel.uploadAvatar(persistentUri != null ? persistentUri : uri);
            }
        });

        // Tải các avatar mẫu lên 3 ô tròn gợi ý
        loadPresetThumbnail(binding.presetAvatar1, PRESET_AVATAR_1);
        loadPresetThumbnail(binding.presetAvatar2, PRESET_AVATAR_2);
        loadPresetThumbnail(binding.presetAvatar3, PRESET_AVATAR_3);
    }

    @Override
    protected void initListener() {
        binding.btnBack.setOnClickListener(v -> finish());

        // Nút lưu thay đổi
        binding.btnSaveProfile.setOnClickListener(v -> {
            if (!isNetworkAvailable()) {
                showNoInternetDialog(() -> binding.btnSaveProfile.performClick());
                return;
            }
            String name = binding.etFullName.getText() != null ? binding.etFullName.getText().toString().trim() : "";
            String phone = binding.etPhoneNumber.getText() != null ? binding.etPhoneNumber.getText().toString().trim() : "";
            viewModel.validateAndSave(name, phone);
        });

        // Nút bấm vào camera để đổi avatar
        binding.btnPickAvatar.setOnClickListener(v -> showAvatarSourceDialog());
        binding.ivEditAvatar.setOnClickListener(v -> showAvatarSourceDialog());

        // Chọn nhanh các avatar mẫu
        binding.presetAvatar1.setOnClickListener(v -> selectPreset(PRESET_AVATAR_1, binding.presetAvatar1));
        binding.presetAvatar2.setOnClickListener(v -> selectPreset(PRESET_AVATAR_2, binding.presetAvatar2));
        binding.presetAvatar3.setOnClickListener(v -> selectPreset(PRESET_AVATAR_3, binding.presetAvatar3));
    }

    @Override
    protected void initData() {
        viewModel.currentUser.observe(this, user -> {
            if (user != null) {
                if (binding.etFullName.getText().toString().isEmpty()) {
                    binding.etFullName.setText(user.getFullName() != null ? user.getFullName() : "");
                }
                if (binding.etPhoneNumber.getText().toString().isEmpty()) {
                    binding.etPhoneNumber.setText(user.getPhoneNumber() != null ? user.getPhoneNumber() : "");
                }
                binding.etEmail.setText(user.getEmail() != null ? user.getEmail() : "");

                loadAvatarImage(user.getAvatarUrl());
            }
        });

        viewModel.selectedAvatarUrl.observe(this, this::loadAvatarImage);

        viewModel.isAvatarUploading.observe(this, uploading -> {
            boolean busy = Boolean.TRUE.equals(uploading);
            binding.progressBarSave.setVisibility(busy ? View.VISIBLE : View.GONE);
            binding.btnSaveProfile.setEnabled(!busy);
            binding.btnSaveProfile.setText(busy ? "Đang tải ảnh lên..." : "Lưu thay đổi");
        });

        viewModel.isLoading.observe(this, loading -> {
            binding.progressBarSave.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnSaveProfile.setEnabled(!loading);
            binding.btnSaveProfile.setText(loading ? "Đang lưu..." : "Lưu thay đổi");
        });

        viewModel.errorMessage.observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                binding.tvErrorMessage.setText(error);
                binding.tvErrorMessage.setVisibility(View.VISIBLE);
            } else {
                binding.tvErrorMessage.setVisibility(View.GONE);
            }
        });

        viewModel.updateSuccess.observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                com.project.homefinder.core.util.NotificationHelper.addNotification(
                        this,
                        "👤 Đã cập nhật thông tin cá nhân",
                        "Hồ sơ cá nhân (Họ tên, Số điện thoại & Ảnh đại diện) của bạn đã được lưu thành công."
                );
                Toast.makeText(this, "Cập nhật hồ sơ cá nhân thành công!", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            }
        });
    }

    private void selectPreset(String url, View selectedView) {
        viewModel.setAvatarUrl(url);
        loadAvatarImage(url);

        android.content.res.ColorStateList activeColor = ContextCompat.getColorStateList(this, R.color.primary);
        android.content.res.ColorStateList inactiveColor = ContextCompat.getColorStateList(this, R.color.outline_variant);

        binding.presetAvatar1.setStrokeColor(selectedView == binding.presetAvatar1 ? activeColor : inactiveColor);
        binding.presetAvatar2.setStrokeColor(selectedView == binding.presetAvatar2 ? activeColor : inactiveColor);
        binding.presetAvatar3.setStrokeColor(selectedView == binding.presetAvatar3 ? activeColor : inactiveColor);
    }

    private void showAvatarSourceDialog() {
        String[] options = {
                "🖼️ Chọn ảnh từ thư viện thiết bị\nTải ảnh chân dung từ máy của bạn",
                "🎓 Ảnh đại diện sinh viên mẫu 1\nPhong cách năng động, hiện đại",
                "✨ Ảnh đại diện sinh viên mẫu 2\nPhong cách trẻ trung, thân thiện"
        };
        RentHubDialog.builder(this)
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("📷")
                .setTitle("Thay đổi ảnh đại diện")
                .setSubtitle("Chọn nguồn ảnh đại diện hiển thị trên hồ sơ RentHub của bạn.")
                .setOptions(options, -1, (dialog, which) -> {
                    dialog.dismiss();
                    if (which == 0) {
                        try {
                            imagePickerLauncher.launch("image/*");
                        } catch (Exception e) {
                            Toast.makeText(this, "Không thể mở bộ chọn ảnh trên máy.", Toast.LENGTH_SHORT).show();
                        }
                    } else if (which == 1) {
                        selectPreset(PRESET_AVATAR_1, binding.presetAvatar1);
                    } else {
                        selectPreset(PRESET_AVATAR_2, binding.presetAvatar2);
                    }
                })
                .setSecondaryButton("Đóng", null)
                .show();
    }

    private void loadAvatarImage(String url) {
        if (url == null || url.trim().isEmpty()) {
            binding.ivEditAvatar.setImageResource(R.drawable.ic_person);
            return;
        }
        Glide.with(this)
                .load(url)
                .transform(new CenterCrop(), new RoundedCorners(200))
                .placeholder(R.drawable.ic_person)
                .error(R.drawable.ic_person)
                .into(binding.ivEditAvatar);
    }

    /**
     * Sao chép file ảnh từ content:// URI vào internal storage để tránh SecurityException.
     * content:// URI từ GetContent chỉ có quyền truy cập trong phiên callback.
     * Sau khi sao chép, trả về Uri.fromFile() trỏ vào file đã lưu — Glide có thể đọc bất cứ lúc nào.
     */
    private Uri copyAvatarToInternalStorage(Uri uri) {
        try {
            File dir = new File(getFilesDir(), "avatar_photos");
            if (!dir.exists()) dir.mkdirs();
            String fileName = "avatar_" + System.currentTimeMillis()
                    + "_" + UUID.randomUUID().toString().substring(0, 8) + ".jpg";
            File dest = new File(dir, fileName);
            try (InputStream in = getContentResolver().openInputStream(uri);
                 OutputStream out = new FileOutputStream(dest)) {
                if (in == null) return uri;
                byte[] buf = new byte[8192];
                int r;
                while ((r = in.read(buf)) != -1) out.write(buf, 0, r);
                out.flush();
            }
            return Uri.fromFile(dest);
        } catch (Exception e) {
            android.util.Log.e("EditProfileActivity", "copyAvatarToInternalStorage failed", e);
            return uri; // fallback: trả về URI gốc, Glide sẽ dùng error drawable nếu hết quyền
        }
    }

    private void loadPresetThumbnail(com.google.android.material.imageview.ShapeableImageView iv, String url) {
        Glide.with(this)
                .load(url)
                .transform(new CenterCrop(), new RoundedCorners(200))
                .placeholder(R.drawable.placeholder_room)
                .error(R.drawable.placeholder_room)
                .into(iv);
    }
}
