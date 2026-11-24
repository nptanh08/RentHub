package com.project.homefinder.core.data.repository;

import android.content.Context;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

@Singleton
public class AppointmentRepositoryImpl implements AppointmentRepository {

    private static final String TAG = "AppointmentRepoImpl";
    private static final String COLLECTION_APPOINTMENTS = "appointments";

    private final FirebaseFirestore firestore;
    private final Context context;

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
                    if (callback != null) callback.onSuccess(parseAppointmentsSnapshot(snapshots));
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

        return firestore.collection(COLLECTION_APPOINTMENTS)
                .whereEqualTo("tenantId", tenantId.trim())
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.w(TAG, "Lỗi observeAppointments realtime: " + error.getMessage());
                        if (callback != null) callback.onError(error.getMessage());
                        return;
                    }
                    if (callback != null) callback.onSuccess(parseAppointmentsSnapshot(snapshots));
                });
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
        firestore.collection(COLLECTION_APPOINTMENTS).document(appointmentId)
                .update("status", Appointment.STATUS_CONFIRMED)
                .addOnSuccessListener(unused -> {
                    if (callback != null) callback.onSuccess(null);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e.getMessage());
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
                    if (callback != null) callback.onSuccess(parseAppointmentsSnapshot(snapshots));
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

        return firestore.collection(COLLECTION_APPOINTMENTS)
                .whereEqualTo("landlordId", landlordId.trim())
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.w(TAG, "Lỗi observeAppointmentsForLandlord realtime: " + error.getMessage());
                        if (callback != null) callback.onError(error.getMessage());
                        return;
                    }
                    if (callback != null) callback.onSuccess(parseAppointmentsSnapshot(snapshots));
                });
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
