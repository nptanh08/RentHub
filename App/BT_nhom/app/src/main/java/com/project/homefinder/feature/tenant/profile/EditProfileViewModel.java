package com.project.homefinder.feature.tenant.profile;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AuthRepository;

import java.util.regex.Pattern;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel quản lý dữ liệu và logic cập nhật hồ sơ cá nhân (SCR_16).
 */
@HiltViewModel
public class EditProfileViewModel extends ViewModel {

    private final AuthRepository authRepository;

    private static final Pattern PHONE_PATTERN = Pattern.compile("^(03|05|07|08|09)\\d{8}$");

    private final MutableLiveData<User> _currentUser = new MutableLiveData<>();
    public final LiveData<User> currentUser = _currentUser;

    private final MutableLiveData<String> _selectedAvatarUrl = new MutableLiveData<>();
    public final LiveData<String> selectedAvatarUrl = _selectedAvatarUrl;

    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>(false);
    public final LiveData<Boolean> isLoading = _isLoading;

    private final MutableLiveData<String> _errorMessage = new MutableLiveData<>();
    public final LiveData<String> errorMessage = _errorMessage;

    private final MutableLiveData<Boolean> _updateSuccess = new MutableLiveData<>(false);
    public final LiveData<Boolean> updateSuccess = _updateSuccess;

    @Inject
    public EditProfileViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
        loadUser();
    }

    public void loadUser() {
        User user = authRepository.getCurrentUserSession();
        if (user != null) {
            _currentUser.setValue(user);
            _selectedAvatarUrl.setValue(user.getAvatarUrl());
        }
    }

    public void setAvatarUrl(String url) {
        _selectedAvatarUrl.setValue(url);
    }

    private final MutableLiveData<Boolean> _isAvatarUploading = new MutableLiveData<>(false);
    public final LiveData<Boolean> isAvatarUploading = _isAvatarUploading;

    /**
     * Upload ảnh avatar local (file:// đã copy vào internal storage) lên Cloudinary.
     * Chỉ HTTPS URL trả về mới được lưu vào Firestore để mọi thiết bị/role đều xem được.
     */
    public void uploadAvatar(android.net.Uri localUri) {
        if (localUri == null) return;
        final String previous = _selectedAvatarUrl.getValue();
        _selectedAvatarUrl.setValue(localUri.toString()); // preview tức thì
        _isAvatarUploading.setValue(true);
        _errorMessage.setValue(null);
        com.project.homefinder.core.util.CloudinaryHelper.uploadImage(localUri,
                new com.project.homefinder.core.util.CloudinaryHelper.UploadListener() {
                    @Override
                    public void onSuccess(String imageUrl) {
                        _isAvatarUploading.setValue(false);
                        _selectedAvatarUrl.setValue(imageUrl);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        _isAvatarUploading.setValue(false);
                        _selectedAvatarUrl.setValue(previous);
                        _errorMessage.setValue("Không tải được ảnh đại diện lên máy chủ: "
                                + (errorMessage != null ? errorMessage : "lỗi không xác định"));
                    }
                });
    }

    static boolean isLocalOnlyUrl(String url) {
        return url != null && (url.startsWith("file://") || url.startsWith("content://"));
    }

    public boolean validateAndSave(String fullName, String phoneNumber) {
        if (fullName == null || fullName.trim().isEmpty()) {
            _errorMessage.setValue("Vui lòng nhập họ và tên của bạn.");
            return false;
        }

        if (fullName.trim().length() < 3) {
            _errorMessage.setValue("Họ và tên quá ngắn, vui lòng nhập đầy đủ.");
            return false;
        }

        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            _errorMessage.setValue("Vui lòng nhập số điện thoại liên hệ.");
            return false;
        }

        String cleanPhone = phoneNumber.trim().replaceAll("\\s+", "");
        if (!PHONE_PATTERN.matcher(cleanPhone).matches()) {
            _errorMessage.setValue("Số điện thoại không hợp lệ. Vui lòng nhập 10 chữ số (03x, 05x, 07x, 08x, 09x).");
            return false;
        }

        if (Boolean.TRUE.equals(_isAvatarUploading.getValue())) {
            _errorMessage.setValue("Ảnh đại diện đang được tải lên, vui lòng đợi trong giây lát.");
            return false;
        }

        _isLoading.setValue(true);
        String avatar = _selectedAvatarUrl.getValue();
        if (avatar == null || avatar.isEmpty() || isLocalOnlyUrl(avatar)) {
            // Không bao giờ lưu đường dẫn nội bộ thiết bị lên Firestore
            User current = _currentUser.getValue();
            avatar = current != null ? current.getAvatarUrl() : null;
            if (isLocalOnlyUrl(avatar)) avatar = null;
        }

        authRepository.updateUserProfile(fullName.trim(), cleanPhone, avatar, new AuthRepository.Callback<User>() {
            @Override
            public void onSuccess(User updatedUser) {
                _isLoading.postValue(false);
                _currentUser.postValue(updatedUser);
                _updateSuccess.postValue(true);
            }

            @Override
            public void onError(String error) {
                _isLoading.postValue(false);
                _errorMessage.postValue(error != null ? error : "Không thể cập nhật hồ sơ, vui lòng thử lại.");
            }
        });

        return true;
    }
}
