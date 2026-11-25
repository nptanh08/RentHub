package com.project.homefinder;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import com.project.homefinder.core.base.BaseActivity;
import com.project.homefinder.core.data.repository.MonthlyBillRepository;
import com.project.homefinder.core.util.NetworkMonitor;
import com.project.homefinder.core.util.NotificationHelper;
import com.project.homefinder.databinding.ActivityMainBinding;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Activity duy nhất (Single Activity Architecture) của ứng dụng RentHub.
 * Kế thừa BaseActivity, chứa NavHostFragment và thanh cảnh báo mạng ngoại tuyến toàn cục (Offline Banner).
 */
@AndroidEntryPoint
public class MainActivity extends BaseActivity<ActivityMainBinding> {

    @Inject
    NetworkMonitor networkMonitor;

    @Inject
    MonthlyBillRepository monthlyBillRepository;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean wasOffline = false;

    private final ActivityResultLauncher<String> requestNotificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                NotificationHelper.createNotificationChannel(this);
            });

    @Override
    protected ActivityMainBinding inflateViewBinding(LayoutInflater inflater) {
        return ActivityMainBinding.inflate(inflater);
    }

    @Override
    protected void initView() {
        // Khởi tạo giao diện ban đầu
        binding.layoutOfflineBanner.setVisibility(View.GONE);
        binding.layoutOnlineBanner.setVisibility(View.GONE);

        // Khởi tạo kênh thông báo nổi và yêu cầu quyền trên Android 13+
        checkAndRequestNotificationPermission();

        // Kích hoạt lắng nghe thông báo thời gian thực đa thiết bị từ Firebase Firestore
        NotificationHelper.startRealtimeListener(this);
    }

    private void checkAndRequestNotificationPermission() {
        NotificationHelper.createNotificationChannel(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    @Override
    protected void initListener() {
        // Nút Thử lại khi mất kết nối mạng
        binding.btnRetryNetwork.setOnClickListener(v -> handleRetryNetwork());
    }

    @Override
    protected void initData() {
        observeNetworkState();
    }

    private void observeNetworkState() {
        if (networkMonitor == null) return;

        networkMonitor.getNetworkStatus().observe(this, isConnected -> {
            if (isConnected != null && isConnected) {
                // Có mạng trở lại
                if (wasOffline) {
                    binding.layoutOfflineBanner.setVisibility(View.GONE);
                    showReconnectedBanner();
                    wasOffline = false;
                } else {
                    binding.layoutOfflineBanner.setVisibility(View.GONE);
                    binding.layoutOnlineBanner.setVisibility(View.GONE);
                }
            } else {
                // Mất kết nối mạng
                wasOffline = true;
                binding.layoutOnlineBanner.setVisibility(View.GONE);
                binding.layoutOfflineBanner.setVisibility(View.VISIBLE);
            }
        });
    }

    private void handleRetryNetwork() {
        showToast(getString(R.string.network_checking));
        boolean connected = NetworkMonitor.isNetworkAvailable(this);
        if (connected) {
            binding.layoutOfflineBanner.setVisibility(View.GONE);
            showReconnectedBanner();
            wasOffline = false;
        } else {
            showToast(getString(R.string.network_still_offline));
        }
    }

    private void showReconnectedBanner() {
        binding.layoutOnlineBanner.setVisibility(View.VISIBLE);
        mainHandler.removeCallbacksAndMessages(null);
        mainHandler.postDelayed(() -> {
            if (!isFinishing() && !isDestroyed()) {
                binding.layoutOnlineBanner.setVisibility(View.GONE);
            }
        }, 2500);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (networkMonitor != null) {
            networkMonitor.startMonitoring();
        }
        android.content.SharedPreferences prefs = getSharedPreferences("renthub_prefs", MODE_PRIVATE);
        String uid = prefs.getString("user_id", "");
        String role = prefs.getString("user_role", "TENANT");
        if (uid != null && !uid.trim().isEmpty()) {
            NotificationHelper.startRealtimeListener(this);
            if (monthlyBillRepository != null && !"ADMIN".equalsIgnoreCase(role != null ? role.trim() : "")) {
                boolean isLandlord = NotificationHelper.isCurrentDeviceLandlord(this);
                monthlyBillRepository.checkDueBillsForSignedInUser(this, uid.trim(), isLandlord);
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (networkMonitor != null) {
            networkMonitor.stopMonitoring();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mainHandler.removeCallbacksAndMessages(null);
    }
}
