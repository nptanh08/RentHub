package com.project.homefinder.core.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.project.homefinder.core.data.model.MonthlyBill;
import com.project.homefinder.core.util.NotificationHelper;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

/**
 * Repository quản lý Hóa đơn tiền phòng hàng tháng (collection "monthly_bills")
 * với Transaction nguyên tử, kiểm tra quyền sở hữu fail-closed và bộ tự động nhắc đóng tiền khi đến hạn.
 */
@Singleton
public class MonthlyBillRepository {

    private static final String TAG = "MonthlyBillRepo";
    private static final String COLLECTION_MONTHLY_BILLS = "monthly_bills";

    public interface Callback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    private static volatile MonthlyBillRepository instance;
    private static final List<MonthlyBill> SHARED_BILLS = new ArrayList<>();
    private static final Set<String> IN_FLIGHT_REMINDER_IDS = Collections.synchronizedSet(new HashSet<>());
    private final Handler mainHandler = createMainHandlerSafe();
    private volatile Context appContext;

    private static Handler createMainHandlerSafe() {
        try {
            Looper looper = Looper.getMainLooper();
            return looper != null ? new Handler(looper) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static MonthlyBillRepository getInstance() {
        if (instance == null) {
            synchronized (MonthlyBillRepository.class) {
                if (instance == null) {
                    instance = new MonthlyBillRepository(null);
                }
            }
        }
        return instance;
    }

    @Inject
    public MonthlyBillRepository(@ApplicationContext Context context) {
        if (context != null) {
            this.appContext = context.getApplicationContext();
        }
        instance = this;
    }

    public void attachContext(Context context) {
        if (context != null) {
            this.appContext = context.getApplicationContext();
        }
    }

    private FirebaseFirestore getFirestoreSafe() {
        try {
            return FirebaseFirestore.getInstance();
        } catch (Exception ignored) {
            return null;
        }
    }

    public void clearSessionCache() {
        synchronized (SHARED_BILLS) {
            SHARED_BILLS.clear();
        }
        IN_FLIGHT_REMINDER_IDS.clear();
    }

    private static MonthlyBill parseBill(DocumentSnapshot doc) {
        if (doc == null || !doc.exists()) return null;
        try {
            MonthlyBill b = doc.toObject(MonthlyBill.class);
            if (b != null && (b.getId() == null || b.getId().isEmpty())) {
                b.setId(doc.getId());
            }
            return b;
        } catch (Exception ex) {
            Log.e(TAG, "Lỗi parse monthly bill: " + doc.getId(), ex);
            return null;
        }
    }

    private static void sortNewestFirst(List<MonthlyBill> list) {
        Collections.sort(list, (a, b) -> Long.compare(
                b != null ? b.getCreatedAt() : 0L,
                a != null ? a.getCreatedAt() : 0L
        ));
    }

    private void upsertCache(MonthlyBill bill) {
        if (bill == null || bill.getId() == null) return;
        synchronized (SHARED_BILLS) {
            SHARED_BILLS.removeIf(item -> bill.getId().equals(item.getId()));
            SHARED_BILLS.add(0, bill);
        }
    }

    public List<MonthlyBill> getCachedBillsForRoom(String roomId) {
        List<MonthlyBill> out = new ArrayList<>();
        if (roomId == null || roomId.trim().isEmpty()) return out;
        String safeId = roomId.trim();
        synchronized (SHARED_BILLS) {
            for (MonthlyBill b : SHARED_BILLS) {
                if (safeId.equals(b.getRoomId())) {
                    out.add(b);
                }
            }
        }
        sortNewestFirst(out);
        return out;
    }

    /**
     * Tạo hoặc cập nhật hóa đơn tháng NGUYÊN TỬ:
     * - Chuẩn hóa kỳ MM/yyyy (01..12) chống tạo trùng "1/2026" vs "01/2026".
     * - Chặn ghi đè hóa đơn đã thanh toán (PAID) hoặc khách đang chờ xác nhận thu (PAID_PENDING_CONFIRM).
     * - Kiểm tra quyền sở hữu landlordId và giữ nguyên lịch sử cooldown nhắc nhở nếu cập nhật hóa đơn UNPAID.
     * - Không đột biến trực tiếp object đầu vào trước khi commit.
     */
    public void createOrUpdateBillAtomically(MonthlyBill inputBill, Callback<MonthlyBill> callback) {
        if (inputBill == null || inputBill.getRoomId() == null || inputBill.getRoomId().trim().isEmpty()) {
            if (callback != null) callback.onError("Thông tin phòng hoặc hóa đơn không hợp lệ.");
            return;
        }
        String normalizedMonth = MonthlyBill.normalizeBillingMonth(inputBill.getBillingMonth());
        if (normalizedMonth.isEmpty()) {
            if (callback != null) callback.onError("Kỳ hóa đơn không hợp lệ. Vui lòng nhập đúng MM/yyyy (tháng 01-12).");
            return;
        }
        String safeLandlordId = inputBill.getLandlordId().trim();
        if (safeLandlordId.isEmpty()) {
            if (callback != null) callback.onError("Không xác định được tài khoản chủ trọ.");
            return;
        }
        String safeTenantId = inputBill.getTenantId().trim();
        if (safeTenantId.isEmpty()) {
            if (callback != null) callback.onError("Không tìm thấy tài khoản khách thuê trên RentHub để gửi hóa đơn.");
            return;
        }
        if (inputBill.getElectricOld() < 0 || inputBill.getElectricNew() < 0
                || inputBill.getElectricNew() < inputBill.getElectricOld()) {
            if (callback != null) callback.onError("Chỉ số điện không hợp lệ (điện mới phải lớn hơn hoặc bằng điện cũ).");
            return;
        }
        if (inputBill.getWaterUnits() < 0) {
            if (callback != null) callback.onError("Số lượng nước không được âm.");
            return;
        }

        MonthlyBill toSave = inputBill.copyForWrite();
        toSave.setRoomId(inputBill.getRoomId().trim());
        toSave.setLandlordId(safeLandlordId);
        toSave.setTenantId(safeTenantId);
        toSave.setBillingMonth(normalizedMonth);
        toSave.recalculateTotals();
        if (toSave.getTotalAmount() <= 0.0) {
            if (callback != null) callback.onError("Tổng tiền hóa đơn phải lớn hơn 0 đ.");
            return;
        }

        String docId = MonthlyBill.buildDocId(toSave.getRoomId(), normalizedMonth);
        toSave.setId(docId);
        toSave.setStatus(MonthlyBill.STATUS_UNPAID);

        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onError("Không thể kết nối máy chủ Firebase.");
            return;
        }

        DocumentReference docRef = db.collection(COLLECTION_MONTHLY_BILLS).document(docId);
        db.runTransaction(tx -> {
            long now = System.currentTimeMillis();
            DocumentSnapshot existingSnap = tx.get(docRef);
            if (existingSnap.exists()) {
                MonthlyBill existing = parseBill(existingSnap);
                if (existing != null) {
                    String existingLandlord = existing.getLandlordId().trim();
                    if (!existingLandlord.isEmpty() && !existingLandlord.equals(safeLandlordId)) {
                        throw new FirebaseFirestoreException("Bạn không có quyền chỉnh sửa hóa đơn của chủ trọ khác.",
                                FirebaseFirestoreException.Code.PERMISSION_DENIED);
                    }
                    if (existing.isPaid()) {
                        throw new FirebaseFirestoreException(
                                "Hóa đơn tháng " + normalizedMonth + " đã thanh toán, không thể tạo trùng hoặc ghi đè.",
                                FirebaseFirestoreException.Code.FAILED_PRECONDITION);
                    }
                    if (existing.isPaidPendingConfirm()) {
                        throw new FirebaseFirestoreException(
                                "Khách thuê đã báo thanh toán hóa đơn tháng " + normalizedMonth
                                        + ". Vui lòng xác nhận đã thu hoặc hoàn lại trước khi chỉnh sửa.",
                                FirebaseFirestoreException.Code.FAILED_PRECONDITION);
                    }
                    // Bảo toàn lịch sử cooldown nhắc nhở và ngày tạo gốc khi cập nhật hóa đơn UNPAID
                    toSave.setReminderSent(existing.isReminderSent());
                    toSave.setLastReminderAt(existing.getLastReminderAt());
                    if (existing.getCreatedAt() > 0L) {
                        toSave.setCreatedAt(existing.getCreatedAt());
                    } else {
                        toSave.setCreatedAt(now);
                    }
                }
            } else {
                toSave.setCreatedAt(now);
            }

            // Nếu hóa đơn mới lập đã nằm trong khung đến hạn (<= 24h), đánh dấu đã nhắc ngay trong cùng transaction
            // để gộp chung thành 1 thông báo duy nhất cho khách (tránh spam 2 thông báo liên tiếp).
            boolean urgentDueNow = toSave.isDueForReminder(now);
            if (urgentDueNow) {
                toSave.setReminderSent(true);
                toSave.setLastReminderAt(now);
            }

            tx.set(docRef, toSave);
            return new Object[]{toSave, urgentDueNow};
        }).addOnSuccessListener(resultArr -> {
            MonthlyBill saved = (MonthlyBill) resultArr[0];
            boolean urgentDueNow = Boolean.TRUE.equals(resultArr[1]);
            upsertCache(saved);
            notifyBillCreated(saved, urgentDueNow);
            if (callback != null) callback.onSuccess(saved);
        }).addOnFailureListener(e -> {
            if (callback != null) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Không thể lưu hóa đơn lên máy chủ.");
            }
        });
    }

    /**
     * Khách thuê báo đã thanh toán (UNPAID -> PAID_PENDING_CONFIRM) qua Transaction nguyên tử (fail-closed).
     */
    public void reportTenantPaidAtomically(String billId, String tenantId, String paymentNote, Callback<MonthlyBill> callback) {
        if (billId == null || billId.trim().isEmpty() || tenantId == null || tenantId.trim().isEmpty()) {
            if (callback != null) callback.onError("Thông tin xác thực hóa đơn không hợp lệ.");
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onError("Không thể kết nối máy chủ Firebase.");
            return;
        }
        DocumentReference docRef = db.collection(COLLECTION_MONTHLY_BILLS).document(billId.trim());
        String safeTenantId = tenantId.trim();
        String safeNote = paymentNote != null ? paymentNote.trim() : "";

        db.runTransaction(tx -> {
            MonthlyBill current = parseBill(tx.get(docRef));
            if (current == null) {
                throw new FirebaseFirestoreException("Không tìm thấy hóa đơn trên hệ thống.",
                        FirebaseFirestoreException.Code.NOT_FOUND);
            }
            String ownerTenantId = current.getTenantId().trim();
            if (ownerTenantId.isEmpty() || !ownerTenantId.equals(safeTenantId)) {
                throw new FirebaseFirestoreException("Bạn không có quyền thao tác hóa đơn này.",
                        FirebaseFirestoreException.Code.PERMISSION_DENIED);
            }
            if (!current.isUnpaid()) {
                throw new FirebaseFirestoreException("Hóa đơn đang ở trạng thái: " + current.getStatusDisplayLabel(),
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            long now = System.currentTimeMillis();
            String finalNote = safeNote.isEmpty() ? "Khách thuê đã báo thanh toán" : ("Khách báo đã đóng: " + safeNote);
            Map<String, Object> patch = new HashMap<>();
            patch.put("status", MonthlyBill.STATUS_PAID_PENDING_CONFIRM);
            patch.put("tenantReportedPaidAt", now);
            patch.put("note", finalNote);
            tx.update(docRef, patch);

            MonthlyBill updated = current.copyForWrite();
            updated.setStatus(MonthlyBill.STATUS_PAID_PENDING_CONFIRM);
            updated.setTenantReportedPaidAt(now);
            updated.setNote(finalNote);
            return updated;
        }).addOnSuccessListener(updated -> {
            upsertCache(updated);
            if (appContext != null && !updated.getLandlordId().trim().isEmpty()) {
                NotificationHelper.sendRealtimeNotification(
                        appContext,
                        "LANDLORD",
                        updated.getLandlordId().trim(),
                        "💵 Khách đã báo đóng tiền phòng " + updated.getRoomCode(),
                        "Khách " + updated.getTenantName() + " vừa báo đã thanh toán hóa đơn tháng "
                                + updated.getBillingMonth() + " (" + updated.getFormattedTotal()
                                + "). Vào mục Phòng trọ → Thu tiền để xác nhận đã nhận.",
                        "bill"
                );
            }
            if (callback != null) callback.onSuccess(updated);
        }).addOnFailureListener(e -> {
            if (callback != null) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Không thể gửi xác nhận thanh toán.");
            }
        });
    }

    /**
     * Chủ trọ xác nhận đã thu đủ tiền (UNPAID / PAID_PENDING_CONFIRM -> PAID) qua Transaction (fail-closed).
     */
    public void confirmLandlordPaidAtomically(String billId, String landlordId, Callback<MonthlyBill> callback) {
        if (billId == null || billId.trim().isEmpty() || landlordId == null || landlordId.trim().isEmpty()) {
            if (callback != null) callback.onError("Thông tin xác thực chủ trọ hoặc hóa đơn không hợp lệ.");
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onError("Không thể kết nối máy chủ Firebase.");
            return;
        }
        DocumentReference docRef = db.collection(COLLECTION_MONTHLY_BILLS).document(billId.trim());
        String safeLandlordId = landlordId.trim();

        db.runTransaction(tx -> {
            MonthlyBill current = parseBill(tx.get(docRef));
            if (current == null) {
                throw new FirebaseFirestoreException("Không tìm thấy hóa đơn.", FirebaseFirestoreException.Code.NOT_FOUND);
            }
            String ownerLandlordId = current.getLandlordId().trim();
            if (ownerLandlordId.isEmpty() || !ownerLandlordId.equals(safeLandlordId)) {
                throw new FirebaseFirestoreException("Bạn không có quyền xác nhận hóa đơn này.",
                        FirebaseFirestoreException.Code.PERMISSION_DENIED);
            }
            if (current.isPaid()) {
                throw new FirebaseFirestoreException("Hóa đơn này đã được xác nhận thanh toán trước đó.",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            long now = System.currentTimeMillis();
            Map<String, Object> patch = new HashMap<>();
            patch.put("status", MonthlyBill.STATUS_PAID);
            patch.put("landlordConfirmedPaidAt", now);
            patch.put("note", "Chủ trọ đã xác nhận nhận đủ tiền");
            tx.update(docRef, patch);

            MonthlyBill updated = current.copyForWrite();
            updated.setStatus(MonthlyBill.STATUS_PAID);
            updated.setLandlordConfirmedPaidAt(now);
            updated.setNote("Chủ trọ đã xác nhận nhận đủ tiền");
            return updated;
        }).addOnSuccessListener(updated -> {
            upsertCache(updated);
            if (appContext != null && !updated.getTenantId().trim().isEmpty()) {
                NotificationHelper.sendRealtimeNotification(
                        appContext,
                        "TENANT",
                        updated.getTenantId().trim(),
                        "✅ Chủ trọ đã xác nhận thu tiền tháng " + updated.getBillingMonth(),
                        "Hóa đơn phòng " + updated.getRoomCode() + " (" + updated.getFormattedTotal()
                                + ") đã hoàn tất thanh toán. Cảm ơn bạn!",
                        "bill"
                );
            }
            if (callback != null) callback.onSuccess(updated);
        }).addOnFailureListener(e -> {
            if (callback != null) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Không thể xác nhận đã thu.");
            }
        });
    }

    /**
     * Chủ trọ báo chưa nhận được tiền -> hoàn hóa đơn từ PAID_PENDING_CONFIRM về UNPAID (fail-closed).
     */
    public void rejectTenantPaidReportAtomically(String billId, String landlordId, String reason, Callback<MonthlyBill> callback) {
        if (billId == null || billId.trim().isEmpty() || landlordId == null || landlordId.trim().isEmpty()) {
            if (callback != null) callback.onError("Thông tin xác thực chủ trọ hoặc hóa đơn không hợp lệ.");
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onError("Không thể kết nối máy chủ Firebase.");
            return;
        }
        DocumentReference docRef = db.collection(COLLECTION_MONTHLY_BILLS).document(billId.trim());
        String safeLandlordId = landlordId.trim();
        String finalReason = (reason != null && !reason.trim().isEmpty())
                ? ("Chủ trọ báo chưa nhận được tiền: " + reason.trim())
                : "Chủ trọ báo chưa nhận được tiền, vui lòng kiểm tra lại giao dịch";

        db.runTransaction(tx -> {
            MonthlyBill current = parseBill(tx.get(docRef));
            if (current == null) {
                throw new FirebaseFirestoreException("Không tìm thấy hóa đơn.", FirebaseFirestoreException.Code.NOT_FOUND);
            }
            String ownerLandlordId = current.getLandlordId().trim();
            if (ownerLandlordId.isEmpty() || !ownerLandlordId.equals(safeLandlordId)) {
                throw new FirebaseFirestoreException("Bạn không có quyền thao tác hóa đơn này.",
                        FirebaseFirestoreException.Code.PERMISSION_DENIED);
            }
            if (!current.isPaidPendingConfirm()) {
                throw new FirebaseFirestoreException("Hóa đơn không còn ở trạng thái chờ xác nhận thu.",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            Map<String, Object> patch = new HashMap<>();
            patch.put("status", MonthlyBill.STATUS_UNPAID);
            patch.put("note", finalReason);
            tx.update(docRef, patch);

            MonthlyBill updated = current.copyForWrite();
            updated.setStatus(MonthlyBill.STATUS_UNPAID);
            updated.setNote(finalReason);
            return updated;
        }).addOnSuccessListener(updated -> {
            upsertCache(updated);
            if (appContext != null && !updated.getTenantId().trim().isEmpty()) {
                NotificationHelper.sendRealtimeNotification(
                        appContext,
                        "TENANT",
                        updated.getTenantId().trim(),
                        "⚠️ Chủ trọ chưa nhận được tiền tháng " + updated.getBillingMonth(),
                        "Phòng " + updated.getRoomCode() + ": " + finalReason,
                        "bill"
                );
            }
            if (callback != null) callback.onSuccess(updated);
        }).addOnFailureListener(e -> {
            if (callback != null) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Không thể cập nhật hóa đơn.");
            }
        });
    }

    /**
     * Gửi thông báo nhắc nhở đóng tiền NGUYÊN TỬ:
     * - Nhắc thủ công (isManualReminder=true): bắt buộc xác thực landlordId và báo lỗi nếu hóa đơn không còn UNPAID.
     * - Nhắc tự động (isManualReminder=false): kiểm tra isDueForReminder + cooldown 20h trong Transaction chống spam trùng.
     */
    public void triggerDueReminderAtomically(String billId, String actorLandlordId, boolean isManualReminder,
                                             Callback<MonthlyBill> callback) {
        if (billId == null || billId.trim().isEmpty()) {
            if (callback != null) callback.onError("Mã hóa đơn không hợp lệ.");
            return;
        }
        String safeLandlordId = actorLandlordId != null ? actorLandlordId.trim() : "";
        if (isManualReminder && safeLandlordId.isEmpty()) {
            if (callback != null) callback.onError("Không xác định được tài khoản chủ trọ.");
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onError("Không thể kết nối máy chủ Firebase.");
            return;
        }
        String safeId = billId.trim();
        if (!isManualReminder && !IN_FLIGHT_REMINDER_IDS.add(safeId)) {
            return;
        }
        DocumentReference docRef = db.collection(COLLECTION_MONTHLY_BILLS).document(safeId);

        db.runTransaction(tx -> {
            MonthlyBill current = parseBill(tx.get(docRef));
            if (current == null) {
                if (isManualReminder) {
                    throw new FirebaseFirestoreException("Không tìm thấy hóa đơn.", FirebaseFirestoreException.Code.NOT_FOUND);
                }
                return null;
            }
            if (isManualReminder) {
                String ownerLandlord = current.getLandlordId().trim();
                if (ownerLandlord.isEmpty() || !ownerLandlord.equals(safeLandlordId)) {
                    throw new FirebaseFirestoreException("Bạn không có quyền gửi nhắc nhở cho hóa đơn này.",
                            FirebaseFirestoreException.Code.PERMISSION_DENIED);
                }
                if (!current.isUnpaid()) {
                    throw new FirebaseFirestoreException("Hóa đơn không còn ở trạng thái Chờ thanh toán (" + current.getStatusDisplayLabel() + ").",
                            FirebaseFirestoreException.Code.FAILED_PRECONDITION);
                }
            } else {
                long nowCheck = System.currentTimeMillis();
                if (!current.isUnpaid() || !current.isDueForReminder(nowCheck)) {
                    return null;
                }
            }
            long now = System.currentTimeMillis();
            Map<String, Object> patch = new HashMap<>();
            patch.put("reminderSent", true);
            patch.put("lastReminderAt", now);
            tx.update(docRef, patch);

            MonthlyBill updated = current.copyForWrite();
            updated.setReminderSent(true);
            updated.setLastReminderAt(now);
            return updated;
        }).addOnSuccessListener(reminded -> {
            if (!isManualReminder) IN_FLIGHT_REMINDER_IDS.remove(safeId);
            if (reminded != null) {
                upsertCache(reminded);
                dispatchDueReminderNotifications(reminded, isManualReminder);
            }
            if (callback != null) callback.onSuccess(reminded);
        }).addOnFailureListener(e -> {
            if (!isManualReminder) IN_FLIGHT_REMINDER_IDS.remove(safeId);
            if (callback != null) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Không thể gửi nhắc nhở.");
            }
        });
    }

    /**
     * Lắng nghe Realtime hóa đơn của Khách thuê (cô lập theo tenantId) + tự động nhắc khi đến ngày hạn.
     */
    public ListenerRegistration observeBillsForTenant(String tenantId, Callback<List<MonthlyBill>> callback) {
        if (tenantId == null || tenantId.trim().isEmpty()) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return null;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return null;
        }
        final AtomicBoolean isRemoved = new AtomicBoolean(false);
        final AtomicReference<Runnable> scheduledTask = new AtomicReference<>();

        ListenerRegistration reg = db.collection(COLLECTION_MONTHLY_BILLS)
                .whereEqualTo("tenantId", tenantId.trim())
                .addSnapshotListener((snapshots, error) -> {
                    if (isRemoved.get()) return;
                    if (error != null) {
                        isRemoved.set(true);
                        cancelScheduledTask(scheduledTask);
                        if (callback != null) callback.onError(error.getMessage());
                        return;
                    }
                    List<MonthlyBill> list = parseBillList(snapshots);
                    checkAndTriggerDueReminders(list);
                    scheduleNextReminderCheck(list, scheduledTask, isRemoved);
                    if (callback != null) callback.onSuccess(list);
                });

        return () -> {
            isRemoved.set(true);
            reg.remove();
            cancelScheduledTask(scheduledTask);
        };
    }

    /**
     * Lắng nghe Realtime hóa đơn của một phòng cụ thể (dùng trong dialog Thu tiền của Chủ trọ).
     */
    public ListenerRegistration observeBillsForRoom(String roomId, Callback<List<MonthlyBill>> callback) {
        if (roomId == null || roomId.trim().isEmpty()) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return null;
        }
        String safeRoomId = roomId.trim();
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onSuccess(getCachedBillsForRoom(safeRoomId));
            return null;
        }
        final AtomicBoolean isRemoved = new AtomicBoolean(false);
        final AtomicReference<Runnable> scheduledTask = new AtomicReference<>();

        ListenerRegistration reg = db.collection(COLLECTION_MONTHLY_BILLS)
                .whereEqualTo("roomId", safeRoomId)
                .addSnapshotListener((snapshots, error) -> {
                    if (isRemoved.get()) return;
                    if (error != null) {
                        isRemoved.set(true);
                        cancelScheduledTask(scheduledTask);
                        if (callback != null) callback.onError(error.getMessage());
                        return;
                    }
                    List<MonthlyBill> list = parseBillList(snapshots);
                    for (MonthlyBill b : list) {
                        upsertCache(b);
                    }
                    checkAndTriggerDueReminders(list);
                    scheduleNextReminderCheck(list, scheduledTask, isRemoved);
                    if (callback != null) callback.onSuccess(list);
                });

        return () -> {
            isRemoved.set(true);
            reg.remove();
            cancelScheduledTask(scheduledTask);
        };
    }

    /**
     * Quét 1 lần khi mở app / vào foreground để tự động bắn thông báo nhắc đóng tiền ngay khi đến ngày hạn.
     */
    public void checkDueBillsForSignedInUser(Context context, String userId, boolean isLandlord) {
        attachContext(context);
        if (userId == null || userId.trim().isEmpty()) return;
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) return;

        final String trimmedUid = userId.trim();
        String field = isLandlord ? "landlordId" : "tenantId";
        db.collection(COLLECTION_MONTHLY_BILLS)
                .whereEqualTo(field, trimmedUid)
                .whereEqualTo("status", MonthlyBill.STATUS_UNPAID)
                .get()
                .addOnSuccessListener(snapshots -> {
                    // Xác minh người dùng vẫn đang đăng nhập đúng phiên (tránh nhắc sau khi đã logout)
                    if (!trimmedUid.equals(resolveLocalSignedInUserId())) return;
                    List<MonthlyBill> unpaid = parseBillList(snapshots);
                    checkAndTriggerDueReminders(unpaid);
                })
                .addOnFailureListener(e -> Log.w(TAG, "Không thể kiểm tra hóa đơn đến hạn: " + e.getMessage()));
    }

    public void checkAndTriggerDueReminders(List<MonthlyBill> bills) {
        if (bills == null || bills.isEmpty()) return;
        long now = System.currentTimeMillis();
        for (MonthlyBill b : bills) {
            if (b != null && b.getId() != null && b.isDueForReminder(now)) {
                triggerDueReminderAtomically(b.getId(), null, false, null);
            }
        }
    }

    private void scheduleNextReminderCheck(List<MonthlyBill> bills,
                                           AtomicReference<Runnable> taskHolder,
                                           AtomicBoolean isRemoved) {
        cancelScheduledTask(taskHolder);
        if (isRemoved.get() || mainHandler == null || bills == null || bills.isEmpty()) return;

        long now = System.currentTimeMillis();
        long earliestDelay = Long.MAX_VALUE;
        for (MonthlyBill b : bills) {
            if (b == null || !b.isUnpaid()) continue;
            long wait = b.getMillisUntilNextReminder(now);
            if (wait > 0L && wait < earliestDelay) {
                earliestDelay = wait;
            }
        }
        if (earliestDelay == Long.MAX_VALUE) return;

        final List<MonthlyBill> snapshotCopy = new ArrayList<>(bills);
        long delayMs = Math.min(earliestDelay + 1_500L, 6L * 60L * 60L * 1000L);

        Runnable runnable = () -> {
            if (isRemoved.get()) return;
            checkAndTriggerDueReminders(snapshotCopy);
        };
        taskHolder.set(runnable);
        if (!isRemoved.get()) {
            mainHandler.postDelayed(runnable, delayMs);
            if (isRemoved.get()) {
                cancelScheduledTask(taskHolder);
            }
        } else {
            cancelScheduledTask(taskHolder);
        }
    }

    private void cancelScheduledTask(AtomicReference<Runnable> taskHolder) {
        Runnable prev = taskHolder.getAndSet(null);
        if (prev != null && mainHandler != null) {
            mainHandler.removeCallbacks(prev);
        }
    }

    private List<MonthlyBill> parseBillList(QuerySnapshot snapshots) {
        List<MonthlyBill> list = new ArrayList<>();
        if (snapshots != null) {
            for (DocumentSnapshot doc : snapshots.getDocuments()) {
                MonthlyBill b = parseBill(doc);
                if (b != null) list.add(b);
            }
        }
        sortNewestFirst(list);
        return list;
    }

    private void notifyBillCreated(MonthlyBill bill, boolean urgentDueNow) {
        if (appContext == null || bill == null) return;
        String tenantId = bill.getTenantId().trim();
        if (tenantId.isEmpty()) return;
        String title = urgentDueNow
                ? ("💰 Hóa đơn đến hạn đóng — Tháng " + bill.getBillingMonth())
                : ("🧾 Hóa đơn tiền phòng tháng " + bill.getBillingMonth());
        String body = "Phòng " + bill.getRoomCode() + " • Tổng cần đóng: " + bill.getFormattedTotal()
                + " (Hạn đóng: " + bill.getDueDateStr() + "). Mở Tài khoản → Hợp đồng để xem chi tiết & xác nhận thanh toán.";
        NotificationHelper.sendRealtimeNotification(appContext, "TENANT", tenantId, title, body, "bill");
        if (tenantId.equals(resolveLocalSignedInUserId())) {
            NotificationHelper.addNotification(appContext, title, body, false);
        }
    }

    private void dispatchDueReminderNotifications(MonthlyBill bill, boolean isManual) {
        if (appContext == null || bill == null) return;
        String localUid = resolveLocalSignedInUserId();
        boolean overdue = bill.isOverdue(System.currentTimeMillis());

        String tenantTitle = overdue
                ? ("⚠️ Quá hạn đóng tiền phòng " + bill.getRoomCode() + " (Tháng " + bill.getBillingMonth() + ")")
                : ("💰 Nhắc nhở đến hạn đóng tiền phòng " + bill.getRoomCode());
        String tenantBody = (isManual ? "Chủ trọ nhắc bạn: " : "Hệ thống tự động nhắc: ")
                + "Hóa đơn tháng " + bill.getBillingMonth() + " tổng " + bill.getFormattedTotal()
                + " (Hạn đóng: " + bill.getDueDateStr() + "). Vui lòng thanh toán và xác nhận trên ứng dụng RentHub.";

        String tenantId = bill.getTenantId().trim();
        if (!tenantId.isEmpty()) {
            NotificationHelper.sendRealtimeNotification(appContext, "TENANT", tenantId, tenantTitle, tenantBody, "bill");
            if (tenantId.equals(localUid)) {
                NotificationHelper.addNotification(appContext, tenantTitle, tenantBody, false);
            }
        }

        String landlordId = bill.getLandlordId().trim();
        if (!isManual && !landlordId.isEmpty()) {
            String landlordTitle = "🔔 Đến hạn thu tiền phòng " + bill.getRoomCode();
            String landlordBody = "Hóa đơn tháng " + bill.getBillingMonth() + " của khách " + bill.getTenantName()
                    + " (" + bill.getFormattedTotal() + ", hạn " + bill.getDueDateStr() + ") đang chờ thanh toán.";
            NotificationHelper.sendRealtimeNotification(appContext, "LANDLORD", landlordId, landlordTitle, landlordBody, "bill");
            if (landlordId.equals(localUid)) {
                NotificationHelper.addNotification(appContext, landlordTitle, landlordBody, true);
            }
        }
    }

    private String resolveLocalSignedInUserId() {
        try {
            com.google.firebase.auth.FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
            if (user != null && user.getUid() != null && !user.getUid().trim().isEmpty()) {
                return user.getUid().trim();
            }
        } catch (Exception ignored) {}
        try {
            if (appContext != null) {
                String prefUid = appContext.getSharedPreferences("renthub_prefs", Context.MODE_PRIVATE)
                        .getString("user_id", "");
                if (prefUid != null) return prefUid.trim();
            }
        } catch (Exception ignored) {}
        return "";
    }

    public static String formatCurrency(double amount) {
        return new DecimalFormat("#,###").format(Math.round(MonthlyBill.sanitizeNonNegative(amount))) + " đ";
    }
}
