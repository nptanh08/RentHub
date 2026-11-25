package com.project.homefinder.core.base;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavDirections;
import androidx.navigation.fragment.NavHostFragment;
import androidx.viewbinding.ViewBinding;

/**
 * BaseFragment chuẩn dùng chung cho toàn bộ Fragment trong kiến trúc Single Activity.
 * Quản lý vòng đời ViewBinding chống memory leak, tích hợp NavController, Loading Dialog và các tiện ích.
 *
 * @param <VB> Kiểu ViewBinding của Fragment
 */
public abstract class BaseFragment<VB extends ViewBinding> extends Fragment {

    protected VB binding;
    private Dialog loadingDialog;

    /**
     * Phương thức bắt buộc lớp con cài đặt để inflate ViewBinding
     */
    protected abstract VB inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container);

    /**
     * Khởi tạo giao diện, thiết lập RecyclerView, Toolbar, Adapter, v.v.
     */
    protected abstract void initView();

    /**
     * Đăng ký sự kiện Click, Swipe, TextWatcher
     */
    protected abstract void initListener();

    /**
     * Nạp dữ liệu ban đầu, gọi ViewModel hoặc Firebase
     */
    protected abstract void initData();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = inflateViewBinding(inflater, container);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initLoadingDialog();
        initView();
        initListener();
        initData();
    }

    private void initLoadingDialog() {
        if (getContext() == null) return;
        loadingDialog = new Dialog(requireContext());
        loadingDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        ProgressBar progressBar = new ProgressBar(requireContext());
        loadingDialog.setContentView(progressBar);
        if (loadingDialog.getWindow() != null) {
            loadingDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        loadingDialog.setCancelable(false);
    }

    /**
     * Hiển thị hoặc Ẩn Dialog Loading xoay tròn
     */
    public void showLoading(boolean isLoading) {
        if (!isAdded() || getActivity() == null || getActivity().isFinishing()) return;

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
     * Lấy nhanh NavController của Fragment hiện tại
     */
    protected NavController getNavController() {
        return NavHostFragment.findNavController(this);
    }

    /**
     * Điều hướng an toàn bằng Action ID (chống crash IllegalArgumentException khi bấm đúp tab nhanh)
     */
    protected void navigate(@IdRes int actionId) {
        navigate(actionId, null);
    }

    /**
     * Điều hướng an toàn bằng Bundle đối số (chỉ điều hướng khi đích/action hợp lệ từ màn hình hiện tại)
     */
    protected void navigate(@IdRes int actionId, @Nullable Bundle args) {
        if (!isAdded() || getView() == null) return;
        try {
            NavController navController = getNavController();
            androidx.navigation.NavDestination current = navController.getCurrentDestination();
            if (current != null && (current.getAction(actionId) != null || navController.getGraph().findNode(actionId) != null)) {
                if (args != null) {
                    navController.navigate(actionId, args);
                } else {
                    navController.navigate(actionId);
                }
            }
        } catch (Exception ignored) {}
    }

    /**
     * Quay lại màn hình trước đó trong BackStack
     */
    protected void popBackStack() {
        try {
            getNavController().popBackStack();
        } catch (Exception ignored) {}
    }

    /**
     * Hiển thị thông báo Toast nhanh
     */
    public void showToast(String message) {
        if (getContext() != null && message != null && !message.isEmpty()) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Ẩn bàn phím ảo
     */
    public void hideKeyboard() {
        if (getActivity() == null) return;
        View view = getActivity().getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

    /**
     * Kiểm tra nhanh trạng thái kết nối mạng của thiết bị
     */
    public boolean isNetworkAvailable() {
        return getContext() != null && com.project.homefinder.core.util.NetworkMonitor.isNetworkAvailable(requireContext());
    }

    /**
     * Hiển thị thông báo khi không có mạng với tùy chọn thử lại
     */
    public void showNoInternetDialog(@Nullable Runnable onRetry) {
        if (getContext() != null) {
            com.project.homefinder.core.util.RentHubDialog.showNoInternet(requireContext(), onRetry);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
        // Giải phóng binding để tránh rò rỉ bộ nhớ (Memory Leak)
        binding = null;
    }
}
