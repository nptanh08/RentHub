package com.project.homefinder.feature.auth.login;

import android.text.TextUtils;
import android.util.Patterns;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.project.homefinder.core.base.BaseViewModel;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.util.Resource;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel quản lý logic và trạng thái của Màn hình Đăng nhập (SCR_03).
 * Xử lý kiểm tra dữ liệu đầu vào, gọi Repository và trả kết quả qua LiveData.
 */
@HiltViewModel
public class LoginViewModel extends BaseViewModel {

    private final AuthRepository authRepository;

    private final MutableLiveData<Resource<User>> _loginResult = new MutableLiveData<>();
    public LiveData<Resource<User>> loginResult = _loginResult;

    @Inject
    public LoginViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public void login(String email, String password) {
        // 1. Kiểm tra validation form
        if (TextUtils.isEmpty(email)) {
            _loginResult.postValue(Resource.error("Vui lòng nhập Email hoặc Số điện thoại."));
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches() && !email.matches("\\d{10}")) {
            _loginResult.postValue(Resource.error("Định dạng email hoặc số điện thoại không hợp lệ."));
            return;
        }

        if (TextUtils.isEmpty(password)) {
            _loginResult.postValue(Resource.error("Vui lòng nhập mật khẩu."));
            return;
        }

        if (password.length() < 6) {
            _loginResult.postValue(Resource.error("Mật khẩu phải có tối thiểu 6 ký tự."));
            return;
        }

        // 2. Cập nhật trạng thái bắt đầu đăng nhập
        setLoading(true);
        _loginResult.postValue(Resource.loading());

        // 3. Gọi AuthRepository thực thi
        authRepository.login(email, password, new AuthRepository.Callback<User>() {
            @Override
            public void onSuccess(User user) {
                setLoading(false);
                setSuccessMessage("Đăng nhập thành công!");
                _loginResult.postValue(Resource.success(user));
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                setErrorMessage(errorMessage);
                _loginResult.postValue(Resource.error(errorMessage));
            }
        });
    }

    public void loginWithGoogle(String idToken) {
        setLoading(true);
        _loginResult.postValue(Resource.loading());

        authRepository.loginWithGoogle(idToken, new AuthRepository.Callback<User>() {
            @Override
            public void onSuccess(User user) {
                setLoading(false);
                setSuccessMessage("Đăng nhập Google thành công!");
                _loginResult.postValue(Resource.success(user));
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                setErrorMessage(errorMessage);
                _loginResult.postValue(Resource.error(errorMessage));
            }
        });
    }

    public boolean isUserAlreadyLoggedIn() {
        return authRepository.isUserLoggedIn();
    }
}
