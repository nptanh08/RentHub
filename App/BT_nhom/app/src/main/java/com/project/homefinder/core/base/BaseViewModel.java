package com.project.homefinder.core.base;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

/**
 * BaseViewModel chuẩn kiến trúc MVVM.
 * Quản lý trạng thái tải (Loading), thông báo lỗi (Error) và thành công (Success).
 */
public abstract class BaseViewModel extends ViewModel {

    protected final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> isLoading = _isLoading;

    protected final MutableLiveData<String> _errorMessage = new MutableLiveData<>();
    public LiveData<String> errorMessage = _errorMessage;

    protected final MutableLiveData<String> _successMessage = new MutableLiveData<>();
    public LiveData<String> successMessage = _successMessage;

    public void setLoading(boolean loading) {
        _isLoading.postValue(loading);
    }

    public void setErrorMessage(String message) {
        _errorMessage.postValue(message);
    }

    public void consumeErrorMessage() {
        _errorMessage.setValue(null);
    }

    public void setSuccessMessage(String message) {
        _successMessage.postValue(message);
    }

    public void consumeSuccessMessage() {
        _successMessage.setValue(null);
    }
}
