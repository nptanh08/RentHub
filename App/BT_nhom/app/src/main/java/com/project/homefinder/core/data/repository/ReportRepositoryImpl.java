package com.project.homefinder.core.data.repository;

import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;
import com.project.homefinder.core.data.model.ViolationReport;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class ReportRepositoryImpl implements ReportRepository {

    private static final String TAG = "ReportRepositoryImpl";
    public static final String COLLECTION_REPORTS = "reports";

    private final FirebaseFirestore firestore;

    @Inject
    public ReportRepositoryImpl(FirebaseFirestore firestore) {
        this.firestore = firestore;
    }

    @Override
    public void submitReport(ViolationReport report, Callback<String> callback) {
        if (report == null) {
            if (callback != null) callback.onError("Dữ liệu báo cáo không hợp lệ");
            return;
        }
        String roomId = report.getTargetRoomId().trim();
        String reporterId = report.getReporterId().trim();
        String landlordId = report.getLandlordId().trim();
        String category = report.getReportCategory().trim();
        String reason = report.getReportReason().trim();

        if (roomId.isEmpty()) {
            if (callback != null) callback.onError("Không xác định được mã phòng trọ cần báo cáo");
            return;
        }
        if (reporterId.isEmpty()) {
            if (callback != null) callback.onError("Vui lòng đăng nhập để gửi báo cáo vi phạm");
            return;
        }
        if (!landlordId.isEmpty() && reporterId.equals(landlordId)) {
            if (callback != null) callback.onError("Bạn không thể tự báo cáo tin đăng phòng của chính mình");
            return;
        }
        if (category.isEmpty()) {
            if (callback != null) callback.onError("Vui lòng chọn loại vi phạm");
            return;
        }
        if (reason.length() < ViolationReport.MIN_REASON_LENGTH) {
            if (callback != null) callback.onError("Vui lòng mô tả chi tiết lý do tối thiểu "
                    + ViolationReport.MIN_REASON_LENGTH + " ký tự");
            return;
        }
        if (firestore == null) {
            if (callback != null) callback.onError("Chưa kết nối tới Firebase Firestore");
            return;
        }

        // Chống spam: kiểm tra xem người dùng này đã có báo cáo PENDING cho cùng phòng chưa
        firestore.collection(COLLECTION_REPORTS)
                .whereEqualTo("targetRoomId", roomId)
                .whereEqualTo("reporterId", reporterId)
                .get()
                .addOnSuccessListener(existingSnap -> {
                    if (existingSnap != null) {
                        for (DocumentSnapshot doc : existingSnap.getDocuments()) {
                            String st = doc.getString("status");
                            if (st == null || ViolationReport.STATUS_PENDING.equalsIgnoreCase(st)) {
                                if (callback != null) {
                                    callback.onError("Bạn đã gửi báo cáo cho phòng này và đang chờ Quản trị viên xác minh.");
                                }
                                return;
                            }
                        }
                    }

                    DocumentReference docRef = firestore.collection(COLLECTION_REPORTS).document();
                    String reportId = docRef.getId();
                    report.setId(reportId);
                    report.setTargetRoomId(roomId);
                    report.setRoomId(roomId);
                    report.setReporterId(reporterId);
                    report.setLandlordId(landlordId);
                    report.setReportCategory(category);
                    report.setReportReason(reason);
                    report.setStatus(ViolationReport.STATUS_PENDING);
                    report.setAdminNotes("");
                    report.setCreatedAt(System.currentTimeMillis());
                    report.setResolvedAt(0L);

                    docRef.set(report)
                            .addOnSuccessListener(unused -> {
                                if (callback != null) callback.onSuccess(reportId);
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Lỗi gửi báo cáo lên Firestore", e);
                                if (callback != null) callback.onError(e != null && e.getMessage() != null
                                        ? e.getMessage() : "Không thể gửi báo cáo vi phạm");
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Lỗi kiểm tra báo cáo trùng trên Firestore", e);
                    if (callback != null) callback.onError(e != null && e.getMessage() != null
                            ? e.getMessage() : "Không thể kiểm tra báo cáo trên hệ thống");
                });
    }

    @Override
    public ListenerRegistration observeReportsByLandlord(String landlordId, Callback<List<ViolationReport>> callback) {
        if (landlordId == null || landlordId.trim().isEmpty() || firestore == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return null;
        }

        return firestore.collection(COLLECTION_REPORTS)
                .whereEqualTo("landlordId", landlordId.trim())
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.w(TAG, "Lỗi observeReportsByLandlord realtime: " + error.getMessage());
                        if (callback != null) callback.onError(error.getMessage());
                        return;
                    }
                    if (callback != null) callback.onSuccess(parseReportsSnapshot(snapshots));
                });
    }

    @Override
    public ListenerRegistration observeAllReports(Callback<List<ViolationReport>> callback) {
        if (firestore == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return null;
        }

        return firestore.collection(COLLECTION_REPORTS)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.w(TAG, "Lỗi observeAllReports realtime: " + error.getMessage());
                        if (callback != null) callback.onError(error.getMessage());
                        return;
                    }
                    if (callback != null) callback.onSuccess(parseReportsSnapshot(snapshots));
                });
    }

    @Override
    public void markReportsAsFixedByLandlord(String roomId, String landlordId, Callback<Void> callback) {
        if (roomId == null || roomId.trim().isEmpty()
                || landlordId == null || landlordId.trim().isEmpty()
                || firestore == null) {
            if (callback != null) callback.onSuccess(null);
            return;
        }
        final String targetRoom = roomId.trim();
        final int MAX_BATCH_OPS = 450;

        firestore.collection(COLLECTION_REPORTS)
                .whereEqualTo("landlordId", landlordId.trim())
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (snapshots == null || snapshots.isEmpty()) {
                        if (callback != null) callback.onSuccess(null);
                        return;
                    }
                    long now = System.currentTimeMillis();
                    List<WriteBatch> batches = new ArrayList<>();
                    WriteBatch currentBatch = firestore.batch();
                    int ops = 0;
                    int totalUpdated = 0;

                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        String docTargetId = doc.getString("targetRoomId");
                        String docLegacyId = doc.getString("roomId");
                        boolean roomMatched = (docTargetId != null && targetRoom.equals(docTargetId.trim()))
                                || (docLegacyId != null && targetRoom.equals(docLegacyId.trim()));
                        if (!roomMatched) continue;

                        String st = doc.getString("status");
                        String existingNotes = doc.getString("adminNotes");
                        boolean hasExistingNotes = existingNotes != null && !existingNotes.trim().isEmpty();
                        Map<String, Object> updates = new HashMap<>();
                        if (ViolationReport.STATUS_HIDDEN_ROOM.equalsIgnoreCase(st)
                                || "RESOLVED_HIDDEN".equalsIgnoreCase(st)) {
                            updates.put("status", ViolationReport.STATUS_LANDLORD_FIXED);
                            updates.put("landlordFixedAt", now);
                            String suffix = "Chủ trọ đã chỉnh sửa lại tin và gửi yêu cầu Admin duyệt mở lại.";
                            updates.put("adminNotes", hasExistingNotes ? (existingNotes.trim() + " • " + suffix) : suffix);
                        } else if (ViolationReport.STATUS_RESOLVED_WARNED.equalsIgnoreCase(st)) {
                            updates.put("status", ViolationReport.STATUS_RESOLVED_CLOSED);
                            updates.put("closedAt", now);
                            if (doc.getLong("resolvedAt") == null) {
                                updates.put("resolvedAt", now);
                            }
                            String suffix = "Chủ trọ đã cập nhật lại thông tin phòng theo yêu cầu cảnh cáo.";
                            updates.put("adminNotes", hasExistingNotes ? (existingNotes.trim() + " • " + suffix) : suffix);
                        } else {
                            continue;
                        }

                        if (ops >= MAX_BATCH_OPS) {
                            batches.add(currentBatch);
                            currentBatch = firestore.batch();
                            ops = 0;
                        }
                        currentBatch.update(doc.getReference(), updates);
                        ops++;
                        totalUpdated++;
                    }

                    if (totalUpdated == 0) {
                        if (callback != null) callback.onSuccess(null);
                        return;
                    }
                    if (ops > 0) batches.add(currentBatch);

                    List<Task<Void>> tasks = new ArrayList<>();
                    for (WriteBatch b : batches) tasks.add(b.commit());
                    Tasks.whenAll(tasks)
                            .addOnSuccessListener(unused -> {
                                if (callback != null) callback.onSuccess(null);
                            })
                            .addOnFailureListener(e -> {
                                Log.w(TAG, "Lỗi cập nhật trạng thái khắc phục báo cáo: " + (e != null ? e.getMessage() : ""));
                                if (callback != null) callback.onError(e != null ? e.getMessage() : "Lỗi cập nhật báo cáo");
                            });
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Lỗi đọc báo cáo khi chủ trọ sửa tin: " + (e != null ? e.getMessage() : ""));
                    if (callback != null) callback.onError(e != null ? e.getMessage() : "Lỗi truy vấn báo cáo");
                });
    }

    private List<ViolationReport> parseReportsSnapshot(QuerySnapshot snapshots) {
        List<ViolationReport> results = new ArrayList<>();
        if (snapshots != null && !snapshots.isEmpty()) {
            for (DocumentSnapshot doc : snapshots.getDocuments()) {
                try {
                    ViolationReport report = doc.toObject(ViolationReport.class);
                    if (report != null) {
                        report.setId(doc.getId());
                        results.add(report);
                    }
                } catch (Exception ex) {
                    Log.e(TAG, "Lỗi parse báo cáo vi phạm: " + doc.getId(), ex);
                }
            }
        }
        results.sort((a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
        return results;
    }
}
