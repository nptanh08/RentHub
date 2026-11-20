package com.project.homefinder.core.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.HashSet;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

/**
 * Tiện ích theo dõi trạng thái kết nối mạng theo thời gian thực (Real-time Network Connectivity Monitor).
 * Cung cấp LiveData<Boolean> để UI tự động cập nhật và phương thức kiểm tra tức thì.
 */
@Singleton
public class NetworkMonitor {

    private final ConnectivityManager connectivityManager;
    private final MutableLiveData<Boolean> networkStatus = new MutableLiveData<>();
    private final Set<Network> activeNetworks = new HashSet<>();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private ConnectivityManager.NetworkCallback networkCallback;
    private boolean isMonitoring = false;

    @Inject
    public NetworkMonitor(@ApplicationContext Context context) {
        this.connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        // Khởi tạo trạng thái ban đầu
        boolean initialConnected = isNetworkAvailable(context);
        networkStatus.postValue(initialConnected);
    }

    /**
     * Lấy LiveData để UI quan sát trạng thái mạng (true = Có mạng, false = Mất mạng)
     */
    public LiveData<Boolean> getNetworkStatus() {
        return networkStatus;
    }

    /**
     * Kiểm tra trạng thái hiện tại
     */
    public boolean isConnected() {
        Boolean value = networkStatus.getValue();
        return value != null && value;
    }

    /**
     * Bắt đầu lắng nghe sự thay đổi mạng thời gian thực
     */
    public synchronized void startMonitoring() {
        if (isMonitoring || connectivityManager == null) return;

        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(@NonNull Network network) {
                mainHandler.post(() -> {
                    activeNetworks.add(network);
                    updateStatus();
                });
            }

            @Override
            public void onLost(@NonNull Network network) {
                mainHandler.post(() -> {
                    activeNetworks.remove(network);
                    updateStatus();
                });
            }

            @Override
            public void onCapabilitiesChanged(@NonNull Network network, @NonNull NetworkCapabilities capabilities) {
                boolean hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
                mainHandler.post(() -> {
                    if (hasInternet) {
                        activeNetworks.add(network);
                    } else {
                        activeNetworks.remove(network);
                    }
                    updateStatus();
                });
            }
        };

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                connectivityManager.registerDefaultNetworkCallback(networkCallback);
            } else {
                NetworkRequest request = new NetworkRequest.Builder()
                        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        .build();
                connectivityManager.registerNetworkCallback(request, networkCallback);
            }
            isMonitoring = true;
        } catch (Exception e) {
            // Trường hợp quyền mạng hoặc thiết bị hạn chế
            updateStatus();
        }
    }

    /**
     * Dừng lắng nghe kết nối mạng
     */
    public synchronized void stopMonitoring() {
        if (!isMonitoring || connectivityManager == null || networkCallback == null) return;
        try {
            connectivityManager.unregisterNetworkCallback(networkCallback);
        } catch (Exception ignored) {
        } finally {
            isMonitoring = false;
            networkCallback = null;
            activeNetworks.clear();
        }
    }

    private void updateStatus() {
        boolean connected = !activeNetworks.isEmpty();
        if (networkStatus.getValue() == null || networkStatus.getValue() != connected) {
            networkStatus.postValue(connected);
        }
    }

    /**
     * Phương thức tiện ích tĩnh kiểm tra nhanh kết nối mạng đồng bộ
     */
    public static boolean isNetworkAvailable(Context context) {
        if (context == null) return false;
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network activeNetwork = cm.getActiveNetwork();
            if (activeNetwork == null) return false;
            NetworkCapabilities capabilities = cm.getNetworkCapabilities(activeNetwork);
            if (capabilities == null) return false;
            return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } else {
            android.net.NetworkInfo networkInfo = cm.getActiveNetworkInfo();
            return networkInfo != null && networkInfo.isConnected();
        }
    }
}
