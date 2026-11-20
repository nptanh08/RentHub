package com.project.homefinder.core.data.repository;

import android.content.Context;
import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.project.homefinder.core.data.model.Appointment;

import java.util.ArrayList;
import java.util.List;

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
                    if (callback != null) callback.onSuccess(results);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Lỗi đọc lịch hẹn khách thuê từ Firestore: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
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
        if (appointment.getCreatedAt() <= 0) {
            appointment.setCreatedAt(System.currentTimeMillis());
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
        if (appointmentId == null || appointmentId.trim().isEmpty() || firestore == null) {
            if (callback != null) callback.onError("Mã lịch hẹn không hợp lệ");
            return;
        }
        firestore.collection(COLLECTION_APPOINTMENTS).document(appointmentId)
                .update("status", Appointment.STATUS_CANCELLED)
                .addOnSuccessListener(unused -> {
                    if (callback != null) callback.onSuccess(null);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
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
                                Log.e(TAG, "Lỗi parse lịch hẹn chủ trọ: " + doc.getId(), ex);
                            }
                        }
                    }
                    results.sort((a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
                    if (callback != null) callback.onSuccess(results);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Lỗi đọc lịch hẹn chủ trọ từ Firestore: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }
}
