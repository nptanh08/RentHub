package com.project.homefinder.feature.auth.register;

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
import kotlinx.coroutines.flow.SharedFlow;

/**
 * ViewModel quản lý logic và trạng thái của Màn hình Đăng ký tài khoản (SCR_04).
 * Kiểm tra toàn diện tính hợp lệ của biểu mẫu (Validation) và phân quyền 2 vai trò Khách / Chủ.
 */
@HiltViewModel
public class RegisterViewModel extends BaseViewModel {

    private final AuthRepository authRepository;

    private final MutableLiveData<Resource<User>> _registerResult = new MutableLiveData<>();
    public LiveData<Resource<User>> registerResult = _registerResult;

    @Inject
    public RegisterViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public void register(String fullName, String email, String phone, String password, String confirmPassword, String role, boolean termsAccepted) {
        // 1. Kiểm tra họ và tên
        if (TextUtils.isEmpty(fullName)) {
            _registerResult.postValue(Resource.error("Vui lòng nhập họ và tên của bạn."));
            return;
        }

        // 2. Kiểm tra email
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _registerResult.postValue(Resource.error("Địa chỉ email không đúng định dạng."));
            return;
        }

        // 3. Kiểm tra số điện thoại
        if (TextUtils.isEmpty(phone) || phone.length() < 9 || !phone.matches("\\d+")) {
            _registerResult.postValue(Resource.error("Số điện thoại không hợp lệ (tối thiểu 9 chữ số)."));
            return;
        }

        // 4. Kiểm tra độ dài mật khẩu
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            _registerResult.postValue(Resource.error("Mật khẩu phải có tối thiểu 6 ký tự."));
            return;
        }

        // 5. Kiểm tra mật khẩu xác nhận
        if (!password.equals(confirmPassword)) {
            _registerResult.postValue(Resource.error("Mật khẩu xác nhận không trùng khớp."));
            return;
        }

        // 6. Kiểm tra đồng ý điều khoản
        if (!termsAccepted) {
            _registerResult.postValue(Resource.error("Vui lòng đồng ý với Điều khoản dịch vụ & Chính sách bảo mật."));
            return;
        }

        // 7. Bắt đầu tiến trình tạo tài khoản
        setLoading(true);
        _registerResult.postValue(Resource.loading());

        authRepository.register(fullName, email, phone, password, role, new AuthRepository.Callback<User>() {
            @Override
            public void onSuccess(User user) {
                setLoading(false);
                setSuccessMessage("Đăng ký tài khoản thành công!");
                _registerResult.postValue(Resource.success(user));
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                setErrorMessage(errorMessage);
                _registerResult.postValue(Resource.error(errorMessage));
            }
        });
    }
}
