package com.project.homefinder.feature.auth.forgot;

import android.text.TextUtils;
import android.util.Patterns;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.project.homefinder.core.base.BaseViewModel;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.util.Resource;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel quản lý logic của Màn hình Quên mật khẩu (SCR_05).
 * Kiểm tra sự tồn tại của Email trong hệ thống trước khi cho phép cấp OTP hoặc gửi link qua Firebase.
 */
@HiltViewModel
public class ForgotPasswordViewModel extends BaseViewModel {

    private final AuthRepository authRepository;

    private final MutableLiveData<Resource<Void>> _resetResult = new MutableLiveData<>();
    public LiveData<Resource<Void>> resetResult = _resetResult;

    @Inject
    public ForgotPasswordViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    /**
     * Kiểm tra xem Email có tồn tại trong hệ thống RentHub không.
     * Áp dụng trước khi cấp mã OTP 6 số.
     */
    public void checkEmailExists(String email, AuthRepository.Callback<Boolean> callback) {
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            callback.onError("Vui lòng nhập địa chỉ email hợp lệ.");
            return;
        }

        setLoading(true);
        authRepository.checkEmailExists(email, new AuthRepository.Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean exists) {
                setLoading(false);
                callback.onSuccess(exists);
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                callback.onError(errorMessage);
            }
        });
    }

    /**
     * Gửi liên kết đặt lại mật khẩu qua Firebase sau khi đã xác thực tài khoản tồn tại.
     */
    public void sendPasswordResetEmail(String email) {
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _resetResult.postValue(Resource.error("Vui lòng nhập địa chỉ email hợp lệ."));
            return;
        }

        setLoading(true);
        _resetResult.postValue(Resource.loading());

        // Bước 1: Kiểm tra tài khoản có tồn tại không
        authRepository.checkEmailExists(email, new AuthRepository.Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean exists) {
                if (!exists) {
                    setLoading(false);
                    setErrorMessage("Email này chưa được đăng ký trong hệ thống RentHub.");
                    _resetResult.postValue(Resource.error("Email này chưa được đăng ký trong hệ thống RentHub. Vui lòng kiểm tra lại hoặc tạo tài khoản mới."));
                    return;
                }

                // Bước 2: Đã tồn tại -> Tiến hành gửi email qua Firebase
                authRepository.sendPasswordResetEmail(email, new AuthRepository.Callback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        setLoading(false);
                        setSuccessMessage("Đã gửi email khôi phục mật khẩu!");
                        _resetResult.postValue(Resource.success(null));
                    }

                    @Override
                    public void onError(String errorMessage) {
                        setLoading(false);
                        setErrorMessage(errorMessage);
                        _resetResult.postValue(Resource.error(errorMessage));
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                setErrorMessage(errorMessage);
                _resetResult.postValue(Resource.error(errorMessage));
            }
        });
    }
}
