package com.project.homefinder.core.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;
import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.util.NotificationHelper;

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

@Singleton
public class AppointmentRepositoryImpl implements AppointmentRepository {

    private static final String TAG = "AppointmentRepoImpl";
    private static final String COLLECTION_APPOINTMENTS = "appointments";

    private final FirebaseFirestore firestore;
    private final Context context;
    private final Set<String> inFlightAutoExpireIds = Collections.synchronizedSet(new HashSet<>());
    private final Handler mainHandler = createMainHandlerSafe();

    private static Handler createMainHandlerSafe() {
        try {
            Looper looper = Looper.getMainLooper();
            return looper != null ? new Handler(looper) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Inject
    public AppointmentRepositoryImpl(FirebaseFirestore firestore, @ApplicationContext Context context) {
        this.firestore = firestore;
        this.context = context;
    }

    @Override
    public void clearSessionCache() {
        // Không sử dụng bộ nhớ đệm dùng chung giữa các phiên đăng nhập
    }

    @Override
    public void getAppointments(String tenantId, Callback<List<Appointment>> callback) {
        if (tenantId == null || tenantId.trim().isEmpty() || firestore == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return;
        }

        firestore.collection(COLLECTION_APPOINTMENTS)
                .whereEqualTo("tenantId", tenantId.trim())
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<Appointment> parsed = parseAppointmentsSnapshot(snapshots);
                    autoExpirePendingAppointmentsIfNeeded(parsed);
                    if (callback != null) callback.onSuccess(parsed);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Lỗi đọc lịch hẹn khách thuê từ Firestore: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    @Override
    public ListenerRegistration observeAppointments(String tenantId, Callback<List<Appointment>> callback) {
        if (tenantId == null || tenantId.trim().isEmpty() || firestore == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return null;
        }

        final AtomicReference<Runnable> scheduledExpiryTask = new AtomicReference<>();
        final AtomicBoolean isRemoved = new AtomicBoolean(false);
        final ListenerRegistration reg = firestore.collection(COLLECTION_APPOINTMENTS)
                .whereEqualTo("tenantId", tenantId.trim())
                .addSnapshotListener((snapshots, error) -> {
                    if (isRemoved.get()) return;
                    if (error != null) {
                        cancelScheduledExpiryTask(scheduledExpiryTask);
                        Log.w(TAG, "Lỗi observeAppointments realtime: " + error.getMessage());
                        if (callback != null) callback.onError(error.getMessage());
                        return;
                    }
                    List<Appointment> parsed = parseAppointmentsSnapshot(snapshots);
                    autoExpirePendingAppointmentsIfNeeded(parsed);
                    scheduleNextPendingExpiryCheck(parsed, scheduledExpiryTask, isRemoved);
                    if (callback != null) callback.onSuccess(parsed);
                });

        return () -> {
            isRemoved.set(true);
            reg.remove();
            cancelScheduledExpiryTask(scheduledExpiryTask);
        };
    }

    @Override
    public void getAppointmentsByStatus(String tenantId, String status, Callback<List<Appointment>> callback) {
        getAppointments(tenantId, new Callback<List<Appointment>>() {
            @Override
            public void onSuccess(List<Appointment> all) {
                if (status == null || "ALL".equalsIgnoreCase(status)) {
                    if (callback != null) callback.onSuccess(all);
                    return;
                }
                List<Appointment> filtered = new ArrayList<>();
                for (Appointment a : all) {
                    if (status.equalsIgnoreCase(a.getStatus())) {
                        filtered.add(a);
                    }
                }
                if (callback != null) callback.onSuccess(filtered);
            }

            @Override
            public void onError(String errorMessage) {
                if (callback != null) callback.onError(errorMessage);
            }
        });
    }

    @Override
    public void createAppointment(Appointment appointment, Callback<String> callback) {
        if (appointment == null) {
            if (callback != null) callback.onError("Dữ liệu lịch hẹn không hợp lệ");
            return;
        }
        if (appointment.getTenantId() == null || appointment.getTenantId().trim().isEmpty()) {
            if (callback != null) callback.onError("Vui lòng đăng nhập trước khi đặt lịch xem phòng");
            return;
        }
        if (appointment.getLandlordId() == null || appointment.getLandlordId().trim().isEmpty()) {
            if (callback != null) callback.onError("Phòng này chưa có thông tin chủ nhà hợp lệ");
            return;
        }
        if (appointment.getTenantId().trim().equals(appointment.getLandlordId().trim())) {
            if (callback != null) callback.onError("Bạn không thể tự đặt lịch xem phòng của chính mình");
            return;
        }
        if (appointment.getCreatedAt() <= 0) {
            appointment.setCreatedAt(System.currentTimeMillis());
        }
        if (appointment.getAppointmentTimestamp() <= 0) {
            appointment.setAppointmentTimestamp(appointment.resolveAppointmentTimestampMillis());
        }
        if (appointment.getStatus() == null || appointment.getStatus().isEmpty()) {
            appointment.setStatus(Appointment.STATUS_PENDING);
        }
        if (appointment.getBookingCode() == null || appointment.getBookingCode().trim().isEmpty()) {
            int codeNum = 1000 + (int) (Math.abs(System.nanoTime()) % 9000);
            appointment.setBookingCode("#LH-" + codeNum);
        }
        if (firestore == null) {
            if (callback != null) callback.onError("Chưa kết nối tới Firebase Firestore");
            return;
        }

        firestore.collection(COLLECTION_APPOINTMENTS)
                .add(appointment)
                .addOnSuccessListener(docRef -> {
                    appointment.setId(docRef.getId());
                    docRef.update("id", docRef.getId());
                    if (callback != null) callback.onSuccess(appointment.getBookingCode());
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Lỗi tạo lịch hẹn trên Firestore: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    @Override
    public void cancelAppointment(String appointmentId, Callback<Void> callback) {
        cancelAppointment(appointmentId, "", "", callback);
    }

    @Override
    public void cancelAppointment(String appointmentId, String reason, String cancelledBy, Callback<Void> callback) {
        if (appointmentId == null || appointmentId.trim().isEmpty() || firestore == null) {
            if (callback != null) callback.onError("Mã lịch hẹn không hợp lệ");
            return;
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", Appointment.STATUS_CANCELLED);
        updates.put("cancelledAt", System.currentTimeMillis());
        if (reason != null && !reason.trim().isEmpty()) {
            updates.put("cancelReason", reason.trim());
        }
        if (cancelledBy != null && !cancelledBy.trim().isEmpty()) {
            updates.put("cancelRequestedBy", cancelledBy.trim());
        }
        firestore.collection(COLLECTION_APPOINTMENTS).document(appointmentId)
                .update(updates)
                .addOnSuccessListener(unused -> {
                    if (callback != null) callback.onSuccess(null);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    @Override
    public void requestCancelAppointment(String appointmentId, String requestedBy, String reason, Callback<Void> callback) {
        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            if (callback != null) callback.onError("Mã lịch hẹn không hợp lệ");
            return;
        }
        if (reason == null || reason.trim().length() < Appointment.MIN_CANCEL_REASON_LENGTH) {
            if (callback != null) callback.onError("Vui lòng nhập lý do hủy tối thiểu " + Appointment.MIN_CANCEL_REASON_LENGTH + " ký tự");
            return;
        }
        if (requestedBy == null || requestedBy.trim().isEmpty()) {
            if (callback != null) callback.onError("Không xác định được bên yêu cầu hủy");
            return;
        }
        if (firestore == null) {
            if (callback != null) callback.onError("Chưa kết nối tới Firebase Firestore");
            return;
        }

        final String normalizedRole = requestedBy.trim().toUpperCase();
        final String trimmedReason = reason.trim();
        final DocumentReference docRef = firestore.collection(COLLECTION_APPOINTMENTS).document(appointmentId.trim());

        firestore.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(docRef);
            if (!snapshot.exists()) {
                throw new FirebaseFirestoreException("Không tìm thấy lịch hẹn trên hệ thống.",
                        FirebaseFirestoreException.Code.NOT_FOUND);
            }
            Appointment current = snapshot.toObject(Appointment.class);
            if (current == null) {
                throw new FirebaseFirestoreException("Dữ liệu lịch hẹn không hợp lệ.",
                        FirebaseFirestoreException.Code.DATA_LOSS);
            }
            if (!Appointment.STATUS_CONFIRMED.equalsIgnoreCase(current.getStatus())) {
                throw new FirebaseFirestoreException("Lịch hẹn đã thay đổi trạng thái (không còn ở trạng thái Đã xác nhận).",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            long now = System.currentTimeMillis();
            if (!current.isWithinCancellationWindow(now)) {
                throw new FirebaseFirestoreException(current.getCancellationWindowViolationMessage(now),
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }

            Map<String, Object> updates = new HashMap<>();
            updates.put("status", Appointment.STATUS_CANCEL_REQUESTED);
            updates.put("cancelRequestedBy", normalizedRole);
            updates.put("cancelReason", trimmedReason);
            updates.put("cancelRequestedAt", now);
            transaction.update(docRef, updates);
            return null;
        }).addOnSuccessListener(unused -> {
            if (callback != null) callback.onSuccess(null);
        }).addOnFailureListener(e -> {
            if (callback != null) callback.onError(e != null && e.getMessage() != null ? e.getMessage() : "Không thể gửi yêu cầu hủy");
        });
    }

    @Override
    public void respondToCancelRequest(String appointmentId, String actorRole, boolean approve, Callback<Void> callback) {
        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            if (callback != null) callback.onError("Mã lịch hẹn không hợp lệ");
            return;
        }
        if (actorRole == null || actorRole.trim().isEmpty()) {
            if (callback != null) callback.onError("Không xác định được vai trò người phản hồi");
            return;
        }
        if (firestore == null) {
            if (callback != null) callback.onError("Chưa kết nối tới Firebase Firestore");
            return;
        }

        final String normalizedActor = actorRole.trim().toUpperCase();
        final DocumentReference docRef = firestore.collection(COLLECTION_APPOINTMENTS).document(appointmentId.trim());

        firestore.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(docRef);
            if (!snapshot.exists()) {
                throw new FirebaseFirestoreException("Không tìm thấy lịch hẹn trên hệ thống.",
                        FirebaseFirestoreException.Code.NOT_FOUND);
            }
            Appointment current = snapshot.toObject(Appointment.class);
            if (current == null) {
                throw new FirebaseFirestoreException("Dữ liệu lịch hẹn không hợp lệ.",
                        FirebaseFirestoreException.Code.DATA_LOSS);
            }
            if (!Appointment.STATUS_CANCEL_REQUESTED.equalsIgnoreCase(current.getStatus())) {
                throw new FirebaseFirestoreException("Yêu cầu hủy lịch này không còn hiệu lực (lịch hẹn đã được cập nhật trước đó).",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }

            long now = System.currentTimeMillis();
            Map<String, Object> updates = new HashMap<>();
            if (approve) {
                // Chỉ bên còn lại mới có quyền xác nhận đồng ý hủy
                if (!current.isAwaitingCancelConfirmationFrom(normalizedActor)) {
                    throw new FirebaseFirestoreException("Bạn không có quyền tự xác nhận yêu cầu hủy do chính mình gửi.",
                            FirebaseFirestoreException.Code.PERMISSION_DENIED);
                }
                updates.put("status", Appointment.STATUS_CANCELLED);
                updates.put("cancelledAt", now);
            } else {
                // Bên còn lại từ chối hủy (giữ lịch) hoặc người gửi tự rút lại yêu cầu
                if (!current.isAwaitingCancelConfirmationFrom(normalizedActor)
                        && !current.isCancelRequestedBy(normalizedActor)) {
                    throw new FirebaseFirestoreException("Bạn không có quyền thao tác trên yêu cầu hủy này.",
                            FirebaseFirestoreException.Code.PERMISSION_DENIED);
                }
                if (current.isPastAppointment(now)) {
                    throw new FirebaseFirestoreException("Lịch hẹn đã qua giờ xem phòng, không thể khôi phục lại trạng thái Đã xác nhận.",
                            FirebaseFirestoreException.Code.FAILED_PRECONDITION);
                }
                updates.put("status", Appointment.STATUS_CONFIRMED);
                updates.put("cancelRequestedBy", "");
                updates.put("cancelReason", "");
                updates.put("cancelRequestedAt", 0L);
            }
            transaction.update(docRef, updates);
            return null;
        }).addOnSuccessListener(unused -> {
            if (callback != null) callback.onSuccess(null);
        }).addOnFailureListener(e -> {
            if (callback != null) callback.onError(e != null && e.getMessage() != null ? e.getMessage() : "Không thể cập nhật trạng thái lịch hẹn");
        });
    }

    @Override
    public void cancelRemainingAppointmentsForRoom(String roomId, String rentedTenantPhone, Callback<List<Appointment>> callback) {
        if (roomId == null || roomId.trim().isEmpty() || firestore == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return;
        }

        final String normalizedRentedPhone = normalizePhone(rentedTenantPhone);
        final int MAX_BATCH_OPS = 450;

        firestore.collection(COLLECTION_APPOINTMENTS)
                .whereEqualTo("roomId", roomId.trim())
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (snapshots == null || snapshots.isEmpty()) {
                        if (callback != null) callback.onSuccess(new ArrayList<>());
                        return;
                    }

                    long now = System.currentTimeMillis();
                    List<WriteBatch> batches = new ArrayList<>();
                    WriteBatch currentBatch = firestore.batch();
                    int currentBatchOps = 0;
                    int totalUpdated = 0;
                    List<Appointment> affectedOtherTenants = new ArrayList<>();

                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Appointment apt;
                        try {
                            apt = doc.toObject(Appointment.class);
                        } catch (Exception ex) {
                            Log.e(TAG, "Lỗi parse lịch hẹn khi hủy tự động: " + doc.getId(), ex);
                            continue;
                        }
                        if (apt == null) continue;
                        apt.setId(doc.getId());

                        String st = apt.getStatus();
                        if (Appointment.STATUS_CANCELLED.equalsIgnoreCase(st)
                                || Appointment.STATUS_COMPLETED.equalsIgnoreCase(st)) {
                            continue; // Lịch đã hủy hoặc đã hoàn thành xem phòng được giữ nguyên lịch sử
                        }

                        boolean isPast = apt.isPastAppointment(now);
                        boolean isRentedTenant = !normalizedRentedPhone.isEmpty()
                                && normalizedRentedPhone.equals(normalizePhone(apt.getTenantPhone()));
                        String autoReason = isRentedTenant
                                ? "Đã hoàn tất xem phòng & ký hợp đồng thuê"
                                : "Phòng đã được cho thuê";

                        Map<String, Object> updates = new HashMap<>();
                        updates.put("status", Appointment.STATUS_CANCELLED);
                        updates.put("cancelReason", autoReason);
                        updates.put("cancelRequestedBy", Appointment.ROLE_SYSTEM);
                        updates.put("cancelRequestedAt", 0L);
                        updates.put("cancelledAt", now);

                        if (currentBatchOps >= MAX_BATCH_OPS) {
                            batches.add(currentBatch);
                            currentBatch = firestore.batch();
                            currentBatchOps = 0;
                        }
                        currentBatch.update(doc.getReference(), updates);
                        currentBatchOps++;
                        totalUpdated++;

                        apt.setStatus(Appointment.STATUS_CANCELLED);
                        apt.setCancelReason(autoReason);
                        apt.setCancelRequestedBy(Appointment.ROLE_SYSTEM);
                        apt.setCancelRequestedAt(0L);
                        apt.setCancelledAt(now);

                        // Chỉ gửi thông báo hủy tự động cho các lịch hẹn TƯƠNG LAI của khách thuê khác
                        if (!isRentedTenant && !isPast) {
                            affectedOtherTenants.add(apt);
                        }
                    }

                    if (totalUpdated == 0) {
                        if (callback != null) callback.onSuccess(new ArrayList<>());
                        return;
                    }
                    if (currentBatchOps > 0) {
                        batches.add(currentBatch);
                    }

                    List<Task<Void>> commitTasks = new ArrayList<>();
                    for (WriteBatch b : batches) {
                        commitTasks.add(b.commit());
                    }

                    Tasks.whenAll(commitTasks)
                            .addOnSuccessListener(unused -> {
                                if (callback != null) callback.onSuccess(affectedOtherTenants);
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Lỗi tự động hủy lịch hẹn tồn đọng của phòng " + roomId, e);
                                if (callback != null) callback.onError(e != null ? e.getMessage() : "Lỗi hủy lịch tồn đọng");
                            });
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Lỗi truy vấn lịch hẹn của phòng " + roomId + ": " + e.getMessage());
                    if (callback != null) callback.onError(e != null ? e.getMessage() : "Lỗi truy vấn lịch hẹn");
                });
    }

    public static String normalizePhone(String phone) {
        if (phone == null) return "";
        String digits = phone.replaceAll("\\D", "");
        if (digits.startsWith("84") && digits.length() >= 10) {
            return "0" + digits.substring(2);
        }
        return digits;
    }

    @Override
    public void confirmAppointment(String appointmentId, Callback<Void> callback) {
        if (appointmentId == null || appointmentId.trim().isEmpty() || firestore == null) {
            if (callback != null) callback.onError("Mã lịch hẹn không hợp lệ");
            return;
        }
        final String safeId = appointmentId.trim();
        final DocumentReference docRef = firestore.collection(COLLECTION_APPOINTMENTS).document(safeId);

        firestore.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(docRef);
            if (!snapshot.exists()) {
                throw new FirebaseFirestoreException("Không tìm thấy lịch hẹn trên hệ thống.",
                        FirebaseFirestoreException.Code.NOT_FOUND);
            }
            Appointment current = snapshot.toObject(Appointment.class);
            if (current == null) {
                throw new FirebaseFirestoreException("Dữ liệu lịch hẹn không hợp lệ.",
                        FirebaseFirestoreException.Code.DATA_LOSS);
            }
            current.setId(snapshot.getId());
            if (!Appointment.STATUS_PENDING.equalsIgnoreCase(current.getStatus())) {
                throw new FirebaseFirestoreException("Lịch hẹn này không còn ở trạng thái Chờ duyệt.",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            long now = System.currentTimeMillis();
            if (current.isPendingApprovalExpired(now)) {
                String expireReason = current.getAutoExpireCancelReason(now);
                Map<String, Object> expireUpdates = new HashMap<>();
                expireUpdates.put("status", Appointment.STATUS_CANCELLED);
                expireUpdates.put("cancelReason", expireReason);
                expireUpdates.put("cancelRequestedBy", Appointment.ROLE_SYSTEM);
                expireUpdates.put("cancelRequestedAt", 0L);
                expireUpdates.put("cancelledAt", now);
                transaction.update(docRef, expireUpdates);
                current.setStatus(Appointment.STATUS_CANCELLED);
                current.setCancelReason(expireReason);
                current.setCancelRequestedBy(Appointment.ROLE_SYSTEM);
                current.setCancelledAt(now);
                return current;
            }
            transaction.update(docRef, "status", Appointment.STATUS_CONFIRMED);
            return null;
        }).addOnSuccessListener(expiredInstead -> {
            if (expiredInstead != null) {
                notifyAutoExpired(expiredInstead);
                if (callback != null) {
                    String detail = expiredInstead.getCancelReason();
                    callback.onError(!detail.isEmpty()
                            ? detail
                            : ("Lịch hẹn đã quá thời hạn duyệt " + Appointment.PENDING_APPROVAL_TIMEOUT_HOURS
                            + " giờ và đã được hệ thống tự động hủy."));
                }
            } else {
                if (callback != null) callback.onSuccess(null);
            }
        }).addOnFailureListener(e -> {
            if (callback != null) {
                callback.onError(e != null && e.getMessage() != null ? e.getMessage() : "Không thể xác nhận lịch hẹn");
            }
        });
    }

    @Override
    public void completeAppointment(String appointmentId, Callback<Void> callback) {
        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            if (callback != null) callback.onError("Mã lịch hẹn không hợp lệ");
            return;
        }
        if (firestore == null) {
            if (callback != null) callback.onError("Chưa kết nối tới Firebase Firestore");
            return;
        }

        final DocumentReference docRef = firestore.collection(COLLECTION_APPOINTMENTS).document(appointmentId.trim());
        firestore.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(docRef);
            if (!snapshot.exists()) {
                throw new FirebaseFirestoreException("Không tìm thấy lịch hẹn trên hệ thống.",
                        FirebaseFirestoreException.Code.NOT_FOUND);
            }
            Appointment current = snapshot.toObject(Appointment.class);
            if (current == null) {
                throw new FirebaseFirestoreException("Dữ liệu lịch hẹn không hợp lệ.",
                        FirebaseFirestoreException.Code.DATA_LOSS);
            }
            if (!Appointment.STATUS_CONFIRMED.equalsIgnoreCase(current.getStatus())) {
                throw new FirebaseFirestoreException("Chỉ có thể xác nhận hoàn thành với lịch hẹn đang ở trạng thái Đã xác nhận.",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            Map<String, Object> updates = new HashMap<>();
            updates.put("status", Appointment.STATUS_COMPLETED);
            updates.put("completedAt", System.currentTimeMillis());
            transaction.update(docRef, updates);
            return null;
        }).addOnSuccessListener(unused -> {
            if (callback != null) callback.onSuccess(null);
        }).addOnFailureListener(e -> {
            if (callback != null) callback.onError(e != null && e.getMessage() != null ? e.getMessage() : "Không thể hoàn thành lịch hẹn");
        });
    }

    @Override
    public void getAppointmentById(String appointmentId, Callback<Appointment> callback) {
        if (appointmentId == null || appointmentId.trim().isEmpty() || firestore == null) {
            if (callback != null) callback.onError("Mã lịch hẹn không hợp lệ");
            return;
        }
        firestore.collection(COLLECTION_APPOINTMENTS).document(appointmentId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Appointment apt = doc.toObject(Appointment.class);
                        if (apt != null) {
                            apt.setId(doc.getId());
                            if (callback != null) callback.onSuccess(apt);
                            return;
                        }
                    }
                    if (callback != null) callback.onError("Không tìm thấy lịch hẹn");
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    @Override
    public void getAppointmentsForLandlord(String landlordId, Callback<List<Appointment>> callback) {
        if (landlordId == null || landlordId.trim().isEmpty() || firestore == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return;
        }

        firestore.collection(COLLECTION_APPOINTMENTS)
                .whereEqualTo("landlordId", landlordId.trim())
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<Appointment> parsed = parseAppointmentsSnapshot(snapshots);
                    autoExpirePendingAppointmentsIfNeeded(parsed);
                    if (callback != null) callback.onSuccess(parsed);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Lỗi đọc lịch hẹn chủ trọ từ Firestore: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    @Override
    public ListenerRegistration observeAppointmentsForLandlord(String landlordId, Callback<List<Appointment>> callback) {
        if (landlordId == null || landlordId.trim().isEmpty() || firestore == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return null;
        }

        final AtomicReference<Runnable> scheduledExpiryTask = new AtomicReference<>();
        final AtomicBoolean isRemoved = new AtomicBoolean(false);
        final ListenerRegistration reg = firestore.collection(COLLECTION_APPOINTMENTS)
                .whereEqualTo("landlordId", landlordId.trim())
                .addSnapshotListener((snapshots, error) -> {
                    if (isRemoved.get()) return;
                    if (error != null) {
                        cancelScheduledExpiryTask(scheduledExpiryTask);
                        Log.w(TAG, "Lỗi observeAppointmentsForLandlord realtime: " + error.getMessage());
                        if (callback != null) callback.onError(error.getMessage());
                        return;
                    }
                    List<Appointment> parsed = parseAppointmentsSnapshot(snapshots);
                    autoExpirePendingAppointmentsIfNeeded(parsed);
                    scheduleNextPendingExpiryCheck(parsed, scheduledExpiryTask, isRemoved);
                    if (callback != null) callback.onSuccess(parsed);
                });

        return () -> {
            isRemoved.set(true);
            reg.remove();
            cancelScheduledExpiryTask(scheduledExpiryTask);
        };
    }

    @Override
    public void expireOverduePendingAppointments(List<Appointment> appointments) {
        autoExpirePendingAppointmentsIfNeeded(appointments);
    }

    /**
     * Quét danh sách lịch hẹn vừa nhận và tự động hủy nguyên tử (Firestore Transaction)
     * các lịch hẹn PENDING đã quá hạn duyệt 2 giờ hoặc đã quá giờ xem phòng dự kiến.
     */
    private void autoExpirePendingAppointmentsIfNeeded(List<Appointment> appointments) {
        if (appointments == null || appointments.isEmpty() || firestore == null) return;
        long now = System.currentTimeMillis();
        for (Appointment apt : appointments) {
            if (apt == null || apt.getId() == null || apt.getId().trim().isEmpty()) continue;
            if (apt.isPendingApprovalExpired(now)) {
                autoExpireSingleAppointment(apt.getId().trim());
            }
        }
    }

    private void autoExpireSingleAppointment(String appointmentId) {
        if (firestore == null || !inFlightAutoExpireIds.add(appointmentId)) return;
        DocumentReference docRef = firestore.collection(COLLECTION_APPOINTMENTS).document(appointmentId);

        firestore.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(docRef);
            if (!snapshot.exists()) return null;
            Appointment current = snapshot.toObject(Appointment.class);
            if (current == null) return null;
            current.setId(snapshot.getId());

            long now = System.currentTimeMillis();
            if (!current.isPendingApprovalExpired(now)) {
                // Chủ nhà vừa kịp duyệt hoặc lịch đã đổi trạng thái -> không ghi đè
                return null;
            }
            String reason = current.getAutoExpireCancelReason(now);
            Map<String, Object> updates = new HashMap<>();
            updates.put("status", Appointment.STATUS_CANCELLED);
            updates.put("cancelReason", reason);
            updates.put("cancelRequestedBy", Appointment.ROLE_SYSTEM);
            updates.put("cancelRequestedAt", 0L);
            updates.put("cancelledAt", now);
            transaction.update(docRef, updates);

            current.setStatus(Appointment.STATUS_CANCELLED);
            current.setCancelReason(reason);
            current.setCancelRequestedBy(Appointment.ROLE_SYSTEM);
            current.setCancelledAt(now);
            return current;
        }).addOnSuccessListener(expiredApt -> {
            inFlightAutoExpireIds.remove(appointmentId);
            if (expiredApt != null) {
                notifyAutoExpired(expiredApt);
            }
        }).addOnFailureListener(e -> {
            inFlightAutoExpireIds.remove(appointmentId);
            Log.w(TAG, "Lỗi tự động hủy lịch hẹn quá hạn " + appointmentId + ": " + (e != null ? e.getMessage() : ""));
        });
    }

    private void notifyAutoExpired(Appointment apt) {
        if (context == null || apt == null) return;
        String code = apt.getBookingCode() != null ? apt.getBookingCode() : "";
        String roomLabel = apt.getRoomTitle() != null && !apt.getRoomTitle().trim().isEmpty()
                ? apt.getRoomTitle().trim()
                : (!apt.getRoomCode().trim().isEmpty() ? apt.getRoomCode().trim() : "phòng trọ");
        String reason = apt.getCancelReason();
        if (reason.isEmpty()) {
            reason = "Tự động hủy do quá thời hạn duyệt.";
        }
        String localUid = resolveLocalSignedInUserId();

        String tenantId = apt.getTenantId() != null ? apt.getTenantId().trim() : "";
        if (!tenantId.isEmpty()) {
            String tenantTitle = "⏰ Lịch hẹn " + code + " đã tự động hủy";
            String tenantBody = "Lịch xem '" + roomLabel + "' đã bị hủy tự động. " + reason
                    + " Bạn có thể chọn khung giờ hoặc phòng trọ khác phù hợp hơn.";
            NotificationHelper.sendRealtimeNotification(
                    context, Appointment.ROLE_TENANT, tenantId, tenantTitle, tenantBody, "appointment"
            );
            if (tenantId.equals(localUid)) {
                NotificationHelper.addNotification(context, tenantTitle, tenantBody, false);
            }
        }

        String landlordId = apt.getLandlordId() != null ? apt.getLandlordId().trim() : "";
        if (!landlordId.isEmpty()) {
            String landlordTitle = "⏰ Lịch hẹn chờ duyệt " + code + " đã tự động hủy";
            String landlordBody = "Lịch hẹn xem '" + roomLabel + "' của khách "
                    + (apt.getTenantName() != null ? apt.getTenantName() : "")
                    + " đã tự động hủy. " + reason;
            NotificationHelper.sendRealtimeNotification(
                    context, Appointment.ROLE_LANDLORD, landlordId, landlordTitle, landlordBody, "appointment"
            );
            if (landlordId.equals(localUid)) {
                NotificationHelper.addNotification(context, landlordTitle, landlordBody, true);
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
            if (context != null) {
                String prefUid = context.getSharedPreferences("renthub_prefs", Context.MODE_PRIVATE)
                        .getString("user_id", "");
                if (prefUid != null) return prefUid.trim();
            }
        } catch (Exception ignored) {}
        return "";
    }

    private void scheduleNextPendingExpiryCheck(List<Appointment> appointments,
                                                AtomicReference<Runnable> taskHolder,
                                                AtomicBoolean isRemoved) {
        cancelScheduledExpiryTask(taskHolder);
        if (isRemoved.get() || mainHandler == null || appointments == null || appointments.isEmpty()) return;

        long now = System.currentTimeMillis();
        long earliestDelay = Long.MAX_VALUE;
        boolean hasAlreadyExpiredPending = false;
        for (Appointment apt : appointments) {
            if (apt == null || !apt.isPendingStatus()) continue;
            long expiryMillis = apt.getPendingExpiryTimestampMillis();
            if (expiryMillis <= 0L) continue;
            long diff = expiryMillis - now;
            if (diff <= 0L) {
                hasAlreadyExpiredPending = true;
            } else if (diff < earliestDelay) {
                earliestDelay = diff;
            }
        }
        if (earliestDelay == Long.MAX_VALUE && !hasAlreadyExpiredPending) return;

        final List<Appointment> snapshotCopy = new ArrayList<>(appointments);
        // Nếu đã quá hạn nhưng lần trước rớt mạng, thử lại sau 60s; ngược lại đặt lịch đúng mốc hết hạn (tối đa 2 giờ)
        long delayMs = hasAlreadyExpiredPending
                ? 60_000L
                : Math.min(earliestDelay + 1_000L, Appointment.PENDING_APPROVAL_TIMEOUT_MILLIS + 1_000L);

        Runnable runnable = () -> {
            if (isRemoved.get()) return;
            autoExpirePendingAppointmentsIfNeeded(snapshotCopy);
            if (!isRemoved.get()) {
                scheduleNextPendingExpiryCheck(snapshotCopy, taskHolder, isRemoved);
            }
        };
        taskHolder.set(runnable);
        if (!isRemoved.get()) {
            mainHandler.postDelayed(runnable, delayMs);
        } else {
            cancelScheduledExpiryTask(taskHolder);
        }
    }

    private void cancelScheduledExpiryTask(AtomicReference<Runnable> taskHolder) {
        Runnable prev = taskHolder.getAndSet(null);
        if (prev != null && mainHandler != null) {
            mainHandler.removeCallbacks(prev);
        }
    }

    private List<Appointment> parseAppointmentsSnapshot(QuerySnapshot snapshots) {
        List<Appointment> results = new ArrayList<>();
        if (snapshots != null && !snapshots.isEmpty()) {
            for (DocumentSnapshot doc : snapshots.getDocuments()) {
                try {
                    Appointment apt = doc.toObject(Appointment.class);
                    if (apt != null) {
                        apt.setId(doc.getId());
                        results.add(apt);
                    }
                } catch (Exception ex) {
                    Log.e(TAG, "Lỗi parse lịch hẹn: " + doc.getId(), ex);
                }
            }
        }
        results.sort((a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
        return results;
    }
}
