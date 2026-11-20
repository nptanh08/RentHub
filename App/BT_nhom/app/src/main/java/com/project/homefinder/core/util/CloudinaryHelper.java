package com.project.homefinder.core.util;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tiện ích hỗ trợ tải ảnh trực tiếp lên Cloudinary (Unsigned Upload).
 * Ảnh sau khi upload trả về HTTPS URL công khai để lưu vào Firestore.
 */
public class CloudinaryHelper {

    // Cấu hình Cloudinary chính thức của dự án RentHub (unsigned preset, không chứa API secret)
    public static final String CLOUD_NAME = "qkafpqwk";
    public static final String UPLOAD_PRESET = "renthub_preset";

    private static Handler mainHandler;

    private static synchronized Handler mainHandler() {
        if (mainHandler == null) mainHandler = new Handler(Looper.getMainLooper());
        return mainHandler;
    }

    public interface UploadListener {
        /** Luôn được gọi trên main thread, tối đa một lần cho mỗi request. */
        void onSuccess(String imageUrl);

        /** Luôn được gọi trên main thread, tối đa một lần cho mỗi request. */
        void onError(String errorMessage);
    }

    /**
     * Khởi tạo Cloudinary SDK một lần duy nhất tại Application
     */
    public static void init(Context context) {
        try {
            Map<String, Object> config = new HashMap<>();
            config.put("cloud_name", CLOUD_NAME);
            config.put("secure", true);
            MediaManager.init(context, config);
        } catch (IllegalStateException ignored) {
            // Đã được khởi tạo trước đó
        }
    }

    /**
     * Tải ảnh lên Cloudinary và trả về đường dẫn HTTPS để lưu vào Firestore.
     * Callback đảm bảo chỉ bắn đúng một lần (onSuccess HOẶC onError) và chạy trên main thread.
     *
     * @param imageUri Đường dẫn file ảnh được chọn từ thư viện hoặc camera
     * @param listener Callback nhận kết quả upload
     */
    public static void uploadImage(Uri imageUri, UploadListener listener) {
        final AtomicBoolean delivered = new AtomicBoolean(false);
        try {
            MediaManager.get().upload(imageUri)
                    .unsigned(UPLOAD_PRESET)
                    .callback(new UploadCallback() {
                        @Override
                        public void onStart(String requestId) {}

                        @Override
                        public void onProgress(String requestId, long bytes, long totalBytes) {}

                        @Override
                        public void onSuccess(String requestId, Map resultData) {
                            Object url = resultData != null ? resultData.get("secure_url") : null;
                            if (url instanceof String && ((String) url).startsWith("https://")) {
                                deliverSuccess(delivered, listener, (String) url);
                            } else {
                                deliverError(delivered, listener, "Cloudinary không trả về secure_url hợp lệ");
                            }
                        }

                        @Override
                        public void onError(String requestId, ErrorInfo error) {
                            deliverError(delivered, listener, error != null ? error.getDescription() : "Upload thất bại");
                        }

                        @Override
                        public void onReschedule(String requestId, ErrorInfo error) {
                            // Hủy request bị reschedule để tránh upload hoàn tất muộn rồi bắn onSuccess lần nữa
                            try {
                                MediaManager.get().cancelRequest(requestId);
                            } catch (Exception ignored) {
                            }
                            deliverError(delivered, listener, error != null ? error.getDescription() : "Upload bị gián đoạn");
                        }
                    })
                    .dispatch();
        } catch (Exception e) {
            deliverError(delivered, listener, e.getMessage() != null ? e.getMessage() : "Không khởi tạo được upload");
        }
    }

    private static void deliverSuccess(AtomicBoolean delivered, UploadListener listener, String url) {
        if (listener == null || !delivered.compareAndSet(false, true)) return;
        mainHandler().post(() -> listener.onSuccess(url));
    }

    private static void deliverError(AtomicBoolean delivered, UploadListener listener, String msg) {
        if (listener == null || !delivered.compareAndSet(false, true)) return;
        mainHandler().post(() -> listener.onError(msg));
    }

    /** True nếu URL là ảnh công khai (http/https) có thể load từ mọi thiết bị. */
    public static boolean isRemoteUrl(String url) {
        return url != null && (url.startsWith("https://") || url.startsWith("http://"));
    }
}
