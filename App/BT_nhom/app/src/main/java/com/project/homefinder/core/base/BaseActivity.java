package com.project.homefinder.core.base;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewbinding.ViewBinding;

/**
 * BaseActivity chuẩn dùng chung cho toàn bộ Activity trong ứng dụng.
 * Tích hợp ViewBinding tự động, ẩn/hiện bàn phím, loading dialog và các hook khởi tạo.
 *
 * @param <VB> Kiểu ViewBinding của Activity
 */
public abstract class BaseActivity<VB extends ViewBinding> extends AppCompatActivity {

    protected VB binding;
    private Dialog loadingDialog;

    /**
     * Phương thức bắt buộc lớp con cài đặt để inflate ViewBinding
     */
    protected abstract VB inflateViewBinding(LayoutInflater inflater);

    /**
     * Khởi tạo giao diện, View, Toolbar, v.v.
     */
    protected abstract void initView();

    /**
     * Đăng ký các sự kiện click, gesture
     */
    protected abstract void initListener();

    /**
     * Nạp dữ liệu ban đầu từ Intent / ViewModel / Repository
     */
    protected abstract void initData();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = inflateViewBinding(getLayoutInflater());
        setContentView(binding.getRoot());

        initLoadingDialog();
        initView();
        initListener();
        initData();
    }

    private void initLoadingDialog() {
        loadingDialog = new Dialog(this);
        loadingDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        ProgressBar progressBar = new ProgressBar(this);
        loadingDialog.setContentView(progressBar);
        if (loadingDialog.getWindow() != null) {
            loadingDialog.getWindow()
                    .setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        loadingDialog.setCancelable(false);
    }

    /**
     * Hiển thị / Ẩn Loading Dialog xoay tròn
     */
    public void showLoading(boolean isLoading) {
        if (isFinishing() || isDestroyed()) return;

        if (isLoading) {
            if (loadingDialog != null && !loadingDialog.isShowing()) {
                loadingDialog.show();
            }
        } else {
            if (loadingDialog != null && loadingDialog.isShowing()) {
                loadingDialog.dismiss();
            }
        }
    }

    /**
     * Hiển thị thông báo Toast nhanh
     */
    public void showToast(String message) {
        if (message != null && !message.isEmpty()) {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Ẩn bàn phím ảo
     */
    public void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager)
                    getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

    /**
     * Kiểm tra nhanh trạng thái kết nối mạng của thiết bị
     */
    public boolean isNetworkAvailable() {
        return com.project.homefinder.core.util.NetworkMonitor.isNetworkAvailable(this);
    }

    /**
     * Hiển thị thông báo khi không có mạng với tùy chọn thử lại
     */
    public void showNoInternetDialog(@Nullable Runnable onRetry) {
        com.project.homefinder.core.util.RentHubDialog.showNoInternet(this, onRetry);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
        binding = null;
    }
}
