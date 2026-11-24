package com.project.homefinder.core.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.view.View;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.project.homefinder.MainActivity;
import com.project.homefinder.R;

import org.json.JSONArray;
import org.json.JSONObject;

import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Quản lý lưu trữ và truy xuất danh sách Thông báo (Notifications) cho NotificationsFragment và toàn bộ ứng dụng.
 */
public class NotificationHelper {

    public static final String CHANNEL_ID = "renthub_channel_important";
    public static final String CHANNEL_NAME = "Thông báo RentHub";
    public static final String CHANNEL_DESC = "Hiển thị thông báo nổi quan trọng về lịch hẹn, yêu thích và phòng trọ";

    private static final String PREF_NAME = "renthub_prefs";
    private static final String KEY_NOTIFICATIONS_JSON = "pref_notifications_list_json";
    private static final String KEY_LANDLORD_NOTIFICATIONS_JSON = "pref_landlord_notifications_list_json";
    private static final String KEY_HAS_UNREAD = "pref_notifications_has_unread";
    private static final String KEY_INITIALIZED = "pref_notifications_initialized";
    private static final String KEY_LANDLORD_INITIALIZED = "pref_landlord_notifications_initialized";

    public static class NotificationItem {
        private final String id;
        private final String title;
        private final String message;
        private final String time;
        private final String type; // "room", "appointment", "favorite", "rating"
        private boolean isRead;

        public NotificationItem(String id, String title, String message, String time, String type, boolean isRead) {
            this.id = id;
            this.title = title;
            this.message = message;
            this.time = time;
            this.type = type;
            this.isRead = isRead;
        }

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getMessage() {
            return message;
        }

        public String getTime() {
            return time;
        }

        public String getType() {
            return type;
        }

        public boolean isRead() {
            return isRead;
        }

        public void setRead(boolean read) {
            isRead = read;
        }
    }

    public static void ensureInitialized(Context context) {
        ensureInitialized(context, false);
    }

    public static void ensureInitialized(Context context, boolean isLandlord) {
        // Không tự động khởi tạo thông báo mẫu cục bộ; chỉ hiển thị thông báo thực tế từ Firebase Firestore.
    }

    public static void createNotificationChannel(Context context) {
        if (context == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        CHANNEL_NAME,
                        NotificationManager.IMPORTANCE_HIGH
                );
                channel.setDescription(CHANNEL_DESC);
                channel.enableLights(true);
                channel.setLightColor(Color.BLUE);
                channel.enableVibration(true);
                channel.setVibrationPattern(new long[]{0, 250, 150, 250});
                channel.setShowBadge(true);
                channel.setLockscreenVisibility(android.app.Notification.VISIBILITY_PUBLIC);
                nm.createNotificationChannel(channel);
            }
        }
    }

    public static void showSystemHeadsUpNotification(Context context, String title, String message, String type) {
        if (context == null) return;
        createNotificationChannel(context);

        // Kiểm tra quyền POST_NOTIFICATIONS trên Android 13+ (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        try {
            Intent intent = new Intent(context, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
            }
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    context,
                    (int) (System.currentTimeMillis() % 100000),
                    intent,
                    pendingFlags
            );

            int smallIcon = R.drawable.ic_notifications;
            Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(smallIcon)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setSound(defaultSoundUri)
                    .setVibrate(new long[]{0, 250, 150, 250})
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setCategory(NotificationCompat.CATEGORY_EVENT);

            NotificationManagerCompat nmc = NotificationManagerCompat.from(context);
            int notifId = (int) (System.currentTimeMillis() % 100000);
            nmc.notify(notifId, builder.build());
        } catch (Exception ignored) {
        }
    }

    public static void addNotification(Context context, String title, String message) {
        addNotification(context, title, message, false);
    }

    public static void addNotification(Context context, String title, String message, boolean isLandlord) {
        if (context == null) return;
        ensureInitialized(context, isLandlord);
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String key = isLandlord ? KEY_LANDLORD_NOTIFICATIONS_JSON : KEY_NOTIFICATIONS_JSON;
        String type = "room";
        try {
            String raw = prefs.getString(key, "[]");
            JSONArray oldArr = new JSONArray(raw);
            JSONArray newArr = new JSONArray();

            if (title != null) {
                if (title.contains("lịch hẹn") || title.contains("Đặt lịch") || title.contains("📅")) {
                    type = "appointment";
                } else if (title.contains("yêu thích") || title.contains("❤️")) {
                    type = "favorite";
                } else if (title.contains("đánh giá") || title.contains("⭐")) {
                    type = "rating";
                } else if (title.contains("thuê") || title.contains("🔑")) {
                    type = "room";
                }
            }

            String timeStr = new SimpleDateFormat("HH:mm - dd/MM", Locale.getDefault()).format(new Date());
            JSONObject item = new JSONObject();
            item.put("id", "notif_" + System.currentTimeMillis());
            item.put("title", title);
            item.put("message", message);
            item.put("time", timeStr);
            item.put("type", type);
            item.put("isRead", false);
            newArr.put(item);

            int limit = Math.min(oldArr.length(), 19);
            for (int i = 0; i < limit; i++) {
                newArr.put(oldArr.getJSONObject(i));
            }

            prefs.edit()
                    .putString(key, newArr.toString())
                    .putBoolean(KEY_HAS_UNREAD, true)
                    .apply();
        } catch (Exception ignored) {
        }

        // Bắn thông báo nổi hệ thống (Android Heads-up Pop-up Notification)
        showSystemHeadsUpNotification(context, title, message, type);
    }

    public static List<NotificationItem> getNotifications(Context context) {
        return getNotifications(context, false);
    }

    public static List<NotificationItem> getNotifications(Context context, boolean isLandlord) {
        List<NotificationItem> list = new ArrayList<>();
        if (context == null) return list;
        ensureInitialized(context, isLandlord);
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String key = isLandlord ? KEY_LANDLORD_NOTIFICATIONS_JSON : KEY_NOTIFICATIONS_JSON;
        try {
            JSONArray arr = new JSONArray(prefs.getString(key, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                list.add(new NotificationItem(
                        obj.optString("id", "notif_" + i),
                        obj.optString("title", "Thông báo"),
                        obj.optString("message", ""),
                        obj.optString("time", "Mới"),
                        obj.optString("type", "room"),
                        obj.optBoolean("isRead", false)
                ));
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    public static void markAllAsRead(Context context) {
        markAllAsRead(context, false);
    }

    public static void markAllAsRead(Context context, boolean isLandlord) {
        if (context == null) return;
        ensureInitialized(context, isLandlord);
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String key = isLandlord ? KEY_LANDLORD_NOTIFICATIONS_JSON : KEY_NOTIFICATIONS_JSON;
        try {
            JSONArray arr = new JSONArray(prefs.getString(key, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                arr.getJSONObject(i).put("isRead", true);
            }
            prefs.edit()
                    .putString(key, arr.toString())
                    .putBoolean(KEY_HAS_UNREAD, false)
                    .apply();
        } catch (Exception ignored) {
        }
    }

    public static void markItemAsRead(Context context, String id) {
        markItemAsRead(context, id, false);
    }

    public static void markItemAsRead(Context context, String id, boolean isLandlord) {
        if (context == null || id == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String key = isLandlord ? KEY_LANDLORD_NOTIFICATIONS_JSON : KEY_NOTIFICATIONS_JSON;
        try {
            JSONArray arr = new JSONArray(prefs.getString(key, "[]"));
            boolean anyUnread = false;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                if (id.equals(obj.optString("id"))) {
                    obj.put("isRead", true);
                }
                if (!obj.optBoolean("isRead", false)) {
                    anyUnread = true;
                }
            }
            prefs.edit()
                    .putString(key, arr.toString())
                    .putBoolean(KEY_HAS_UNREAD, anyUnread)
                    .apply();
        } catch (Exception ignored) {
        }
    }

    public static void deleteNotification(Context context, String id) {
        deleteNotification(context, id, false);
    }

    public static void deleteNotification(Context context, String id, boolean isLandlord) {
        if (context == null || id == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String key = isLandlord ? KEY_LANDLORD_NOTIFICATIONS_JSON : KEY_NOTIFICATIONS_JSON;
        try {
            JSONArray arr = new JSONArray(prefs.getString(key, "[]"));
            JSONArray newArr = new JSONArray();
            boolean anyUnread = false;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                if (!id.equals(obj.optString("id"))) {
                    newArr.put(obj);
                    if (!obj.optBoolean("isRead", false)) {
                        anyUnread = true;
                    }
                }
            }
            prefs.edit()
                    .putString(key, newArr.toString())
                    .putBoolean(KEY_HAS_UNREAD, anyUnread)
                    .apply();
        } catch (Exception ignored) {
        }
    }

    public static boolean hasUnread(Context context) {
        if (context == null) return false;
        ensureInitialized(context);
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_HAS_UNREAD, false);
    }

    private static final String KEY_DEVICE_ID = "pref_device_unique_uuid";
    private static final String COLLECTION_NOTIFICATIONS = "notifications";
    private static ListenerRegistration realtimeListenerRegistration = null;
    private static long appStartTime = System.currentTimeMillis();

    public interface OnNotificationReceivedListener {
        void onNotificationReceived(NotificationItem item, boolean isLandlord);
    }
    private static final List<OnNotificationReceivedListener> notificationListeners = new java.util.concurrent.CopyOnWriteArrayList<>();

    public static void registerNotificationListener(OnNotificationReceivedListener listener) {
        if (listener != null && !notificationListeners.contains(listener)) {
            notificationListeners.add(listener);
        }
    }

    public static void unregisterNotificationListener(OnNotificationReceivedListener listener) {
        if (listener != null) {
            notificationListeners.remove(listener);
        }
    }

    public static String getDeviceId(Context context) {
        if (context == null) return "device_unknown";
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String id = prefs.getString(KEY_DEVICE_ID, null);
        if (id == null) {
            id = UUID.randomUUID().toString();
            prefs.edit().putString(KEY_DEVICE_ID, id).apply();
        }
        return id;
    }

    public static boolean isCurrentDeviceLandlord(Context context) {
        if (context == null) return false;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String role = prefs.getString("user_role", "");
        return "LANDLORD".equalsIgnoreCase(role)
                || "ROLE_LANDLORD".equalsIgnoreCase(role)
                || "CHUTRO".equalsIgnoreCase(role);
    }

    public static boolean isCurrentDeviceAdmin(Context context) {
        if (context == null) return false;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String role = prefs.getString("user_role", "");
        return "ADMIN".equalsIgnoreCase(role)
                || "ROLE_ADMIN".equalsIgnoreCase(role);
    }

    public static void sendRealtimeNotification(Context context, String recipientRole, String title, String message, String type) {
        sendRealtimeNotification(context, recipientRole, null, title, message, type);
    }

    /**
     * Gửi thông báo thời gian thực lên Cloud Firestore gắn chặt recipientUserId để không rò rỉ giữa các tài khoản
     */
    public static void sendRealtimeNotification(Context context, String recipientRole, String recipientUserId, String title, String message, String type) {
        if (title == null || message == null) return;
        try {
            FirebaseFirestore firestore = FirebaseFirestore.getInstance();
            String deviceId = getDeviceId(context);
            Map<String, Object> data = new HashMap<>();
            data.put("id", "notif_" + System.currentTimeMillis());
            data.put("recipientRole", recipientRole != null ? recipientRole : "ALL");
            if (recipientUserId != null && !recipientUserId.trim().isEmpty()) {
                data.put("recipientUserId", recipientUserId.trim());
            }
            data.put("title", title);
            data.put("message", message);
            data.put("type", type != null ? type : "room");
            data.put("createdAt", System.currentTimeMillis());
            data.put("senderDeviceId", deviceId);
            data.put("isRead", false);

            firestore.collection(COLLECTION_NOTIFICATIONS)
                    .add(data)
                    .addOnFailureListener(e -> android.util.Log.w("NotificationHelper", "Lỗi gửi thông báo realtime: " + e.getMessage()));
        } catch (Exception e) {
            android.util.Log.w("NotificationHelper", "Firebase chưa sẵn sàng hoặc Unit Test: " + e.getMessage());
        }
    }

    /**
     * Khởi chạy bộ lắng nghe Realtime Notification toàn cục trên Cloud Firestore (lọc chặt theo userId)
     */
    public static synchronized void startRealtimeListener(Context context) {
        if (context == null) return;
        if (realtimeListenerRegistration != null) return;

        try {
            FirebaseFirestore firestore = FirebaseFirestore.getInstance();
            Context appContext = context.getApplicationContext();

            realtimeListenerRegistration = firestore.collection(COLLECTION_NOTIFICATIONS)
                    .whereGreaterThanOrEqualTo("createdAt", appStartTime)
                    .addSnapshotListener((snapshots, error) -> {
                        if (error != null) {
                            android.util.Log.w("NotificationHelper", "Lỗi snapshot notifications: " + error.getMessage());
                            stopRealtimeListener();
                            return;
                        }
                        if (snapshots == null || snapshots.isEmpty()) return;

                        SharedPreferences prefs = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
                        String currentUserId = prefs.getString("user_id", "");
                        if (currentUserId == null || currentUserId.trim().isEmpty()) {
                            return;
                        }
                        String currentDeviceId = getDeviceId(appContext);

                        for (DocumentChange dc : snapshots.getDocumentChanges()) {
                            if (dc.getType() == DocumentChange.Type.ADDED) {
                                DocumentSnapshot doc = dc.getDocument();
                                String senderDeviceId = doc.getString("senderDeviceId");
                                if (currentDeviceId != null && currentDeviceId.equals(senderDeviceId)) {
                                    continue;
                                }

                                String recipientUserId = doc.getString("recipientUserId");
                                if (recipientUserId == null || recipientUserId.trim().isEmpty()) {
                                    recipientUserId = doc.getString("landlordId");
                                }
                                if (recipientUserId == null || recipientUserId.trim().isEmpty()) {
                                    recipientUserId = doc.getString("userId");
                                }

                                String recipientRole = doc.getString("recipientRole");
                                String title = doc.getString("title");
                                String message = doc.getString("message");
                                if (message == null) {
                                    message = doc.getString("content");
                                }
                                String type = doc.getString("type");
                                String id = doc.getString("id");

                                boolean deviceIsLandlord = isCurrentDeviceLandlord(appContext);

                                // Bắt buộc khớp recipientUserId nếu thông báo gửi tới cá nhân cụ thể;
                                // hỗ trợ thông báo theo vai trò ADMIN cho quản trị viên và broadcast khi recipientRole == "ALL".
                                boolean shouldHandle = false;
                                if (recipientUserId != null && !recipientUserId.trim().isEmpty()) {
                                    shouldHandle = currentUserId.trim().equals(recipientUserId.trim());
                                } else if ("ADMIN".equalsIgnoreCase(recipientRole)) {
                                    shouldHandle = isCurrentDeviceAdmin(appContext);
                                } else if ("ALL".equalsIgnoreCase(recipientRole)) {
                                    shouldHandle = true;
                                }

                                if (shouldHandle && title != null && message != null) {
                                    addNotification(appContext, title, message, deviceIsLandlord);

                                    NotificationItem newItem = new NotificationItem(
                                            id != null ? id : "notif_" + System.currentTimeMillis(),
                                            title, message, "Vừa xong", type, false
                                    );
                                    for (OnNotificationReceivedListener l : notificationListeners) {
                                        try {
                                            l.onNotificationReceived(newItem, deviceIsLandlord);
                                        } catch (Exception ignored) {}
                                    }
                                }
                            }
                        }
                    });
        } catch (Exception e) {
            android.util.Log.w("NotificationHelper", "Không thể khởi tạo realtime listener: " + e.getMessage());
        }
    }

    public static synchronized void stopRealtimeListener() {
        if (realtimeListenerRegistration != null) {
            realtimeListenerRegistration.remove();
            realtimeListenerRegistration = null;
        }
    }

    public static void updateBadgeDot(Context context, View dotView) {
        if (context == null || dotView == null) return;
        dotView.setVisibility(hasUnread(context) ? View.VISIBLE : View.GONE);
    }
}
