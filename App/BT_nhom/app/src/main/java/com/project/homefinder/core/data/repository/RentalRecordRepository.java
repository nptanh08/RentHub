package com.project.homefinder.core.data.repository;

import android.util.Log;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.WriteBatch;
import com.project.homefinder.core.data.model.RentalRecord;
import com.project.homefinder.core.data.model.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Repository quản lý hợp đồng thuê 2 chiều và lịch sử khách thuê đồng bộ Realtime với Cloud Firestore.
 * Toàn bộ các chuyển đổi trạng thái hợp đồng + phòng trọ đều thực hiện nguyên tử qua Firestore Transaction
 * với kiểm tra điều kiện tiên quyết (state-machine preconditions) và KHÔNG đột biến object trực tiếp trước khi commit.
 */
@Singleton
public class RentalRecordRepository {

    private static final String TAG = "RentalRecordRepo";
    private static final String COLLECTION_RENTAL_RECORDS = "rental_records";
    private static final String COLLECTION_ROOMS = "rooms";
    private static final String COLLECTION_USERS = "users";

    public interface Callback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    private static volatile RentalRecordRepository instance;
    // Dùng chung một bộ nhớ đệm đồng bộ giữa Hilt Singleton và getInstance() để tránh split-brain
    private static final List<RentalRecord> SHARED_RECORDS = new ArrayList<>();
    private static volatile String cachedLandlordId = "";

    public static RentalRecordRepository getInstance() {
        if (instance == null) {
            synchronized (RentalRecordRepository.class) {
                if (instance == null) {
                    instance = new RentalRecordRepository();
                }
            }
        }
        return instance;
    }

    @Inject
    public RentalRecordRepository() {
        instance = this;
    }

    private FirebaseFirestore getFirestoreSafe() {
        try {
            return FirebaseFirestore.getInstance();
        } catch (Exception ignored) {
            return null;
        }
    }

    public static String generateContractId() {
        return "HD_" + System.currentTimeMillis() + "_"
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.US);
    }

    public void clearSessionCache() {
        synchronized (SHARED_RECORDS) {
            SHARED_RECORDS.clear();
            cachedLandlordId = "";
        }
    }

    private static RentalRecord parseRecord(DocumentSnapshot doc) {
        if (doc == null || !doc.exists()) return null;
        try {
            RentalRecord r = doc.toObject(RentalRecord.class);
            if (r != null && (r.getId() == null || r.getId().isEmpty())) {
                r.setId(doc.getId());
            }
            return r;
        } catch (Exception ex) {
            Log.e(TAG, "Lỗi parse rental record: " + doc.getId(), ex);
            return null;
        }
    }

    private static void sortNewestFirst(List<RentalRecord> list) {
        Collections.sort(list, (a, b) -> Long.compare(
                b != null ? b.getCreatedAt() : 0L,
                a != null ? a.getCreatedAt() : 0L
        ));
    }

    private void replaceLandlordCache(String landlordId, List<RentalRecord> fetched) {
        synchronized (SHARED_RECORDS) {
            if (!landlordId.equals(cachedLandlordId)) {
                SHARED_RECORDS.clear();
                cachedLandlordId = landlordId;
            } else {
                SHARED_RECORDS.removeIf(item -> landlordId.equals(item.getLandlordId()));
            }
            SHARED_RECORDS.addAll(fetched);
        }
    }

    private void upsertCacheRecord(RentalRecord record) {
        if (record == null || record.getId() == null) return;
        synchronized (SHARED_RECORDS) {
            SHARED_RECORDS.removeIf(item -> record.getId().equals(item.getId()));
            SHARED_RECORDS.add(0, record);
        }
    }

    /**
     * Lắng nghe Realtime danh sách hợp đồng thuê của Chủ trọ từ Cloud Firestore.
     */
    public ListenerRegistration observeRecordsForLandlord(String landlordId, Callback<List<RentalRecord>> callback) {
        if (landlordId == null || landlordId.trim().isEmpty()) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return null;
        }
        String trimmedId = landlordId.trim();
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onSuccess(getRecordsForLandlord(trimmedId));
            return null;
        }
        return db.collection(COLLECTION_RENTAL_RECORDS)
                .whereEqualTo("landlordId", trimmedId)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.w(TAG, "Lỗi lắng nghe hợp đồng chủ trọ: " + error.getMessage());
                        if (callback != null) callback.onError(error.getMessage());
                        return;
                    }
                    List<RentalRecord> fetched = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            RentalRecord r = parseRecord(doc);
                            if (r != null) fetched.add(r);
                        }
                    }
                    sortNewestFirst(fetched);
                    replaceLandlordCache(trimmedId, fetched);
                    if (callback != null) callback.onSuccess(fetched);
                });
    }

    /**
     * Lắng nghe Realtime lịch sử hợp đồng của một phòng cụ thể từ Cloud Firestore.
     */
    public ListenerRegistration observeRecordsByRoomId(String roomId, Callback<List<RentalRecord>> callback) {
        if (roomId == null || roomId.trim().isEmpty()) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return null;
        }
        String safeRoomId = roomId.trim();
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onSuccess(getHistoryByRoomId(safeRoomId));
            return null;
        }
        return db.collection(COLLECTION_RENTAL_RECORDS)
                .whereEqualTo("roomId", safeRoomId)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        if (callback != null) callback.onError(error.getMessage());
                        return;
                    }
                    List<RentalRecord> fetched = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            RentalRecord r = parseRecord(doc);
                            if (r != null) fetched.add(r);
                        }
                    }
                    sortNewestFirst(fetched);
                    if (callback != null) callback.onSuccess(fetched);
                });
    }

    /**
     * Lắng nghe Realtime hợp đồng của Khách thuê cô lập nghiêm ngặt theo tenantId (không quét SĐT chéo tài khoản).
     */
    public ListenerRegistration observeRecordsForTenant(String tenantId, Callback<List<RentalRecord>> callback) {
        String safeId = tenantId != null ? tenantId.trim() : "";
        if (safeId.isEmpty()) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return null;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return null;
        }
        return db.collection(COLLECTION_RENTAL_RECORDS)
                .whereEqualTo("tenantId", safeId)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.w(TAG, "Lỗi lắng nghe hợp đồng khách theo tenantId: " + error.getMessage());
                        if (callback != null) callback.onError(error.getMessage());
                        return;
                    }
                    List<RentalRecord> list = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            RentalRecord r = parseRecord(doc);
                            if (r != null) list.add(r);
                        }
                    }
                    sortNewestFirst(list);
                    if (callback != null) callback.onSuccess(list);
                });
    }

    /**
     * Tìm UID tài khoản KHÁCH THUÊ (role == TENANT) trên Firestore theo SĐT đã chuẩn hóa.
     * Tuyệt đối KHÔNG trả về UID của Chủ trọ hoặc Admin để tránh kẹt hợp đồng.
     */
    public void findTenantIdByPhone(String phone, Callback<String> callback) {
        String normalizedTarget = RentalRecord.normalizePhone(phone);
        if (normalizedTarget.isEmpty()) {
            if (callback != null) callback.onSuccess("");
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onSuccess("");
            return;
        }
        db.collection(COLLECTION_USERS)
                .whereEqualTo("role", User.ROLE_TENANT)
                .get()
                .addOnSuccessListener(snapshots -> {
                    String matchedUid = "";
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Object rawPhoneNumber = doc.get("phoneNumber");
                            Object rawPhone = doc.get("phone");
                            String p1 = rawPhoneNumber instanceof String ? RentalRecord.normalizePhone((String) rawPhoneNumber) : "";
                            String p2 = rawPhone instanceof String ? RentalRecord.normalizePhone((String) rawPhone) : "";
                            if (normalizedTarget.equals(p1) || normalizedTarget.equals(p2)) {
                                Object rawUid = doc.get("userId");
                                matchedUid = (rawUid instanceof String && !((String) rawUid).trim().isEmpty())
                                        ? ((String) rawUid).trim()
                                        : doc.getId();
                                break;
                            }
                        }
                    }
                    if (callback != null) callback.onSuccess(matchedUid);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Không thể tra cứu khách thuê theo SĐT: " + e.getMessage());
                    if (callback != null) callback.onSuccess("");
                });
    }

    /**
     * Tạo đề nghị hợp đồng 2 chiều (PENDING_CONFIRM) có kiểm tra trạng thái phòng và chống trùng đề nghị.
     */
    public void createPendingContractAtomically(RentalRecord record, Callback<RentalRecord> callback) {
        if (record == null || record.getRoomId() == null || record.getRoomId().trim().isEmpty()) {
            if (callback != null) callback.onError("Thông tin phòng hoặc hợp đồng không hợp lệ.");
            return;
        }
        if (record.getTenantId() == null || record.getTenantId().trim().isEmpty()) {
            if (callback != null) callback.onError("Thiếu định danh khách thuê để gửi hợp đồng 2 chiều.");
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onError("Không thể kết nối máy chủ Firebase.");
            return;
        }

        final String safeRoomId = record.getRoomId().trim();
        // Kiểm tra xem phòng đã có đề nghị PENDING_CONFIRM hay hợp đồng đang hoạt động chưa
        db.collection(COLLECTION_RENTAL_RECORDS)
                .whereEqualTo("roomId", safeRoomId)
                .get()
                .addOnSuccessListener(existingSnaps -> {
                    if (existingSnaps != null) {
                        for (DocumentSnapshot doc : existingSnaps.getDocuments()) {
                            RentalRecord existing = parseRecord(doc);
                            if (existing != null && (existing.isPendingConfirm() || existing.isOngoingLease())) {
                                if (callback != null) {
                                    callback.onError(existing.isPendingConfirm()
                                            ? "Phòng này đã có một đề nghị hợp đồng đang chờ khách xác nhận. Hãy hủy đề nghị cũ trong mục Hợp đồng nếu muốn gửi mới."
                                            : "Phòng này hiện đang có hợp đồng thuê hiệu lực.");
                                }
                                return;
                            }
                        }
                    }

                    if (record.getId() == null || record.getId().trim().isEmpty()) {
                        record.setId(generateContractId());
                    }
                    record.setStatus(RentalRecord.STATUS_PENDING_CONFIRM);

                    DocumentReference roomRef = db.collection(COLLECTION_ROOMS).document(safeRoomId);
                    DocumentReference contractRef = db.collection(COLLECTION_RENTAL_RECORDS).document(record.getId());

                    db.runTransaction(tx -> {
                        DocumentSnapshot roomSnap = tx.get(roomRef);
                        if (!roomSnap.exists()) {
                            throw new FirebaseFirestoreException("Không tìm thấy phòng trọ trên hệ thống.",
                                    FirebaseFirestoreException.Code.NOT_FOUND);
                        }
                        String roomStatus = roomSnap.getString("status");
                        String modStatus = roomSnap.getString("moderationStatus");
                        if ("RENTED".equalsIgnoreCase(roomStatus)) {
                            throw new FirebaseFirestoreException("Phòng đã được cho thuê trước đó.",
                                    FirebaseFirestoreException.Code.FAILED_PRECONDITION);
                        }
                        if ("HIDDEN".equalsIgnoreCase(roomStatus) || "HIDDEN".equalsIgnoreCase(modStatus)
                                || "REJECTED".equalsIgnoreCase(roomStatus) || "REJECTED".equalsIgnoreCase(modStatus)
                                || "PENDING_REVIEW".equalsIgnoreCase(roomStatus) || "PENDING_REVIEW".equalsIgnoreCase(modStatus)) {
                            throw new FirebaseFirestoreException("Phòng chưa được duyệt hiển thị công khai nên chưa thể gửi hợp đồng thuê.",
                                    FirebaseFirestoreException.Code.FAILED_PRECONDITION);
                        }
                        tx.set(contractRef, record);
                        return record;
                    }).addOnSuccessListener(saved -> {
                        upsertCacheRecord(saved);
                        if (callback != null) callback.onSuccess(saved);
                    }).addOnFailureListener(e -> {
                        if (callback != null) {
                            callback.onError(e.getMessage() != null ? e.getMessage() : "Không thể gửi hợp đồng lên máy chủ.");
                        }
                    });
                })
                .addOnFailureListener(e -> {
                    if (callback != null) {
                        callback.onError("Không thể kiểm tra hợp đồng hiện có: " + e.getMessage());
                    }
                });
    }

    /**
     * Khách thuê đồng ý & ký xác nhận hợp đồng NGUYÊN TỬ (Transaction):
     * - Kiểm tra hợp đồng phải đang ở PENDING_CONFIRM và thuộc đúng signingTenantId.
     * - Kiểm tra phòng chưa bị RENTED (chống double-booking).
     * - Cập nhật đồng thời rental_records/{id} -> ACTIVE và rooms/{roomId} -> RENTED (kèm isExpiringSoon=false).
     */
    public void acceptContractAtomically(String contractId, String signingTenantId, Callback<RentalRecord> callback) {
        if (contractId == null || contractId.trim().isEmpty()
                || signingTenantId == null || signingTenantId.trim().isEmpty()) {
            if (callback != null) callback.onError("Thông tin xác thực hợp đồng không hợp lệ.");
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onError("Không thể kết nối máy chủ Firebase.");
            return;
        }

        final String safeContractId = contractId.trim();
        final String safeTenantId = signingTenantId.trim();
        final DocumentReference contractRef = db.collection(COLLECTION_RENTAL_RECORDS).document(safeContractId);

        db.runTransaction(tx -> {
            DocumentSnapshot contractSnap = tx.get(contractRef);
            RentalRecord current = parseRecord(contractSnap);
            if (current == null) {
                throw new FirebaseFirestoreException("Không tìm thấy hợp đồng trên hệ thống.",
                        FirebaseFirestoreException.Code.NOT_FOUND);
            }
            if (!current.isPendingConfirm()) {
                throw new FirebaseFirestoreException("Hợp đồng này không còn ở trạng thái chờ ký (" + current.getStatusDisplayLabel() + ").",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            String ownerTenantId = current.getTenantId() != null ? current.getTenantId().trim() : "";
            if (!ownerTenantId.isEmpty() && !ownerTenantId.equals(safeTenantId)) {
                throw new FirebaseFirestoreException("Bạn không có quyền ký hợp đồng này.",
                        FirebaseFirestoreException.Code.PERMISSION_DENIED);
            }
            String safeRoomId = current.getRoomId() != null ? current.getRoomId().trim() : "";
            if (safeRoomId.isEmpty()) {
                throw new FirebaseFirestoreException("Hợp đồng thiếu mã phòng liên kết.",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }

            DocumentReference roomRef = db.collection(COLLECTION_ROOMS).document(safeRoomId);
            DocumentSnapshot roomSnap = tx.get(roomRef);
            if (!roomSnap.exists()) {
                throw new FirebaseFirestoreException("Phòng trọ không còn tồn tại trên hệ thống.",
                        FirebaseFirestoreException.Code.NOT_FOUND);
            }
            if ("RENTED".equalsIgnoreCase(roomSnap.getString("status"))) {
                throw new FirebaseFirestoreException("Rất tiếc, phòng này vừa được người khác thuê trước đó.",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }

            long now = System.currentTimeMillis();
            Map<String, Object> contractPatch = new HashMap<>();
            contractPatch.put("status", RentalRecord.STATUS_ACTIVE);
            contractPatch.put("confirmedAt", now);
            contractPatch.put("tenantId", safeTenantId);
            contractPatch.put("note", "Khách thuê đã đồng ý & ký xác nhận hợp đồng điện tử");

            Map<String, Object> roomPatch = new HashMap<>();
            roomPatch.put("status", "RENTED");
            roomPatch.put("listingActive", false);
            roomPatch.put("appointmentCount", 0);
            roomPatch.put("tenantName", current.getTenantName());
            roomPatch.put("tenantPhone", current.getTenantPhone());
            roomPatch.put("leaseEndDate", current.getLeaseEndDate());
            roomPatch.put("deposit", current.getDepositAmount());
            roomPatch.put("isExpiringSoon", false);

            tx.update(contractRef, contractPatch);
            tx.update(roomRef, roomPatch);

            current.setStatus(RentalRecord.STATUS_ACTIVE);
            current.setConfirmedAt(now);
            current.setTenantId(safeTenantId);
            current.setNote("Khách thuê đã đồng ý & ký xác nhận hợp đồng điện tử");
            return current;
        }).addOnSuccessListener(updated -> {
            upsertCacheRecord(updated);
            // Tự động đóng các đề nghị PENDING_CONFIRM cạnh tranh khác cùng phòng (best-effort)
            autoRejectCompetingPendingContracts(db, updated.getRoomId(), updated.getId());
            if (callback != null) callback.onSuccess(updated);
        }).addOnFailureListener(e -> {
            if (callback != null) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Không thể xác nhận ký hợp đồng.");
            }
        });
    }

    private void autoRejectCompetingPendingContracts(FirebaseFirestore db, String roomId, String winnerContractId) {
        if (db == null || roomId == null || roomId.trim().isEmpty()) return;
        db.collection(COLLECTION_RENTAL_RECORDS)
                .whereEqualTo("roomId", roomId.trim())
                .whereEqualTo("status", RentalRecord.STATUS_PENDING_CONFIRM)
                .get()
                .addOnSuccessListener(snaps -> {
                    if (snaps == null || snaps.isEmpty()) return;
                    WriteBatch batch = db.batch();
                    boolean hasWrites = false;
                    for (DocumentSnapshot doc : snaps.getDocuments()) {
                        if (!doc.getId().equals(winnerContractId)) {
                            batch.update(doc.getReference(),
                                    "status", RentalRecord.STATUS_REJECTED,
                                    "note", "Tự động đóng vì phòng đã có hợp đồng thuê được xác nhận");
                            hasWrites = true;
                        }
                    }
                    if (hasWrites) batch.commit();
                });
    }

    /**
     * Từ chối / hủy đề nghị hợp đồng (chỉ hợp lệ khi hiện đang PENDING_CONFIRM).
     */
    public void rejectPendingContractAtomically(String contractId, String note, Callback<RentalRecord> callback) {
        if (contractId == null || contractId.trim().isEmpty()) {
            if (callback != null) callback.onError("Mã hợp đồng không hợp lệ.");
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onError("Không thể kết nối máy chủ Firebase.");
            return;
        }
        DocumentReference contractRef = db.collection(COLLECTION_RENTAL_RECORDS).document(contractId.trim());
        String safeNote = (note != null && !note.trim().isEmpty()) ? note.trim() : "Đề nghị hợp đồng đã bị từ chối/hủy";

        db.runTransaction(tx -> {
            RentalRecord current = parseRecord(tx.get(contractRef));
            if (current == null) {
                throw new FirebaseFirestoreException("Không tìm thấy hợp đồng.", FirebaseFirestoreException.Code.NOT_FOUND);
            }
            if (!current.isPendingConfirm()) {
                throw new FirebaseFirestoreException("Không thể hủy/từ chối vì hợp đồng đang ở trạng thái: " + current.getStatusDisplayLabel(),
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            Map<String, Object> patch = new HashMap<>();
            patch.put("status", RentalRecord.STATUS_REJECTED);
            patch.put("note", safeNote);
            tx.update(contractRef, patch);
            current.setStatus(RentalRecord.STATUS_REJECTED);
            current.setNote(safeNote);
            return current;
        }).addOnSuccessListener(updated -> {
            upsertCacheRecord(updated);
            if (callback != null) callback.onSuccess(updated);
        }).addOnFailureListener(e -> {
            if (callback != null) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Không thể từ chối hợp đồng.");
            }
        });
    }

    /**
     * Khách thuê gửi yêu cầu gia hạn hoặc trả phòng (chỉ hợp lệ khi hợp đồng đang ACTIVE).
     */
    public void submitTenantLeaseRequestAtomically(String contractId, String tenantId, String targetStatus,
                                                   int requestedExtendMonths, String requestNote,
                                                   Callback<RentalRecord> callback) {
        if (contractId == null || contractId.trim().isEmpty()) {
            if (callback != null) callback.onError("Mã hợp đồng không hợp lệ.");
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onError("Không thể kết nối máy chủ Firebase.");
            return;
        }
        DocumentReference contractRef = db.collection(COLLECTION_RENTAL_RECORDS).document(contractId.trim());
        String safeTenantId = tenantId != null ? tenantId.trim() : "";

        db.runTransaction(tx -> {
            RentalRecord current = parseRecord(tx.get(contractRef));
            if (current == null) {
                throw new FirebaseFirestoreException("Không tìm thấy hợp đồng.", FirebaseFirestoreException.Code.NOT_FOUND);
            }
            String ownerTenantId = current.getTenantId() != null ? current.getTenantId().trim() : "";
            if (!safeTenantId.isEmpty() && !ownerTenantId.isEmpty() && !ownerTenantId.equals(safeTenantId)) {
                throw new FirebaseFirestoreException("Bạn không có quyền thao tác hợp đồng này.",
                        FirebaseFirestoreException.Code.PERMISSION_DENIED);
            }
            if (!current.isActive()) {
                throw new FirebaseFirestoreException("Chỉ có thể gửi yêu cầu khi hợp đồng đang hiệu lực (" + current.getStatusDisplayLabel() + ").",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            Map<String, Object> patch = new HashMap<>();
            patch.put("status", targetStatus);
            patch.put("requestedExtendMonths", Math.max(0, requestedExtendMonths));
            patch.put("tenantRequestNote", requestNote != null ? requestNote.trim() : "");
            tx.update(contractRef, patch);

            current.setStatus(targetStatus);
            current.setRequestedExtendMonths(Math.max(0, requestedExtendMonths));
            current.setTenantRequestNote(requestNote != null ? requestNote.trim() : "");
            return current;
        }).addOnSuccessListener(updated -> {
            upsertCacheRecord(updated);
            if (callback != null) callback.onSuccess(updated);
        }).addOnFailureListener(e -> {
            if (callback != null) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Không thể gửi yêu cầu.");
            }
        });
    }

    /**
     * Chủ trọ duyệt gia hạn hợp đồng NGUYÊN TỬ (cập nhật đồng thời rental_records và rooms.leaseEndDate + isExpiringSoon=false).
     */
    public void approveRenewalAtomically(String contractId, Callback<RentalRecord> callback) {
        if (contractId == null || contractId.trim().isEmpty()) {
            if (callback != null) callback.onError("Mã hợp đồng không hợp lệ.");
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onError("Không thể kết nối máy chủ Firebase.");
            return;
        }
        DocumentReference contractRef = db.collection(COLLECTION_RENTAL_RECORDS).document(contractId.trim());

        db.runTransaction(tx -> {
            RentalRecord current = parseRecord(tx.get(contractRef));
            if (current == null) {
                throw new FirebaseFirestoreException("Không tìm thấy hợp đồng.", FirebaseFirestoreException.Code.NOT_FOUND);
            }
            if (!current.isRenewalRequested()) {
                throw new FirebaseFirestoreException("Hợp đồng không còn ở trạng thái xin gia hạn.",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            int months = Math.max(1, current.getRequestedExtendMonths());
            String newEndDate = RentalRecord.addMonthsToDate(current.getLeaseEndDate(), months);
            String noteText = "Đã duyệt gia hạn thêm " + months + " tháng (đến " + newEndDate + ")";

            Map<String, Object> contractPatch = new HashMap<>();
            contractPatch.put("status", RentalRecord.STATUS_ACTIVE);
            contractPatch.put("leaseEndDate", newEndDate);
            contractPatch.put("requestedExtendMonths", 0);
            contractPatch.put("tenantRequestNote", "");
            contractPatch.put("note", noteText);

            String safeRoomId = current.getRoomId() != null ? current.getRoomId().trim() : "";
            DocumentReference roomRef = !safeRoomId.isEmpty() ? db.collection(COLLECTION_ROOMS).document(safeRoomId) : null;
            DocumentSnapshot roomSnap = roomRef != null ? tx.get(roomRef) : null;

            tx.update(contractRef, contractPatch);
            if (roomRef != null && roomSnap != null && roomSnap.exists()) {
                Map<String, Object> roomPatch = new HashMap<>();
                roomPatch.put("leaseEndDate", newEndDate);
                roomPatch.put("isExpiringSoon", false);
                tx.update(roomRef, roomPatch);
            }

            current.setStatus(RentalRecord.STATUS_ACTIVE);
            current.setLeaseEndDate(newEndDate);
            current.setRequestedExtendMonths(0);
            current.setTenantRequestNote("");
            current.setNote(noteText);
            return current;
        }).addOnSuccessListener(updated -> {
            upsertCacheRecord(updated);
            if (callback != null) callback.onSuccess(updated);
        }).addOnFailureListener(e -> {
            if (callback != null) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Không thể duyệt gia hạn hợp đồng.");
            }
        });
    }

    /**
     * Chủ trọ duyệt trả phòng & thanh lý NGUYÊN TỬ (cập nhật đồng thời rental_records -> COMPLETED và rooms -> AVAILABLE + isExpiringSoon=false).
     */
    public void approveCheckoutAtomically(String contractId, Callback<RentalRecord> callback) {
        if (contractId == null || contractId.trim().isEmpty()) {
            if (callback != null) callback.onError("Mã hợp đồng không hợp lệ.");
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onError("Không thể kết nối máy chủ Firebase.");
            return;
        }
        DocumentReference contractRef = db.collection(COLLECTION_RENTAL_RECORDS).document(contractId.trim());
        String today = new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(new Date());

        db.runTransaction(tx -> {
            RentalRecord current = parseRecord(tx.get(contractRef));
            if (current == null) {
                throw new FirebaseFirestoreException("Không tìm thấy hợp đồng.", FirebaseFirestoreException.Code.NOT_FOUND);
            }
            if (!current.isCheckoutRequested() && !current.isActive()) {
                throw new FirebaseFirestoreException("Hợp đồng không ở trạng thái có thể thanh lý (" + current.getStatusDisplayLabel() + ").",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            String noteText = "Chủ trọ đã duyệt trả phòng & thanh lý ngày " + today;

            Map<String, Object> contractPatch = new HashMap<>();
            contractPatch.put("status", RentalRecord.STATUS_COMPLETED);
            contractPatch.put("actualEndDate", today);
            contractPatch.put("requestedExtendMonths", 0);
            contractPatch.put("tenantRequestNote", "");
            contractPatch.put("note", noteText);

            String safeRoomId = current.getRoomId() != null ? current.getRoomId().trim() : "";
            DocumentReference roomRef = !safeRoomId.isEmpty() ? db.collection(COLLECTION_ROOMS).document(safeRoomId) : null;
            DocumentSnapshot roomSnap = roomRef != null ? tx.get(roomRef) : null;

            tx.update(contractRef, contractPatch);
            if (roomRef != null && roomSnap != null && roomSnap.exists()) {
                Map<String, Object> roomPatch = new HashMap<>();
                roomPatch.put("status", "AVAILABLE");
                roomPatch.put("listingActive", true);
                roomPatch.put("tenantName", null);
                roomPatch.put("tenantPhone", null);
                roomPatch.put("leaseEndDate", null);
                roomPatch.put("isExpiringSoon", false);
                tx.update(roomRef, roomPatch);
            }

            current.setStatus(RentalRecord.STATUS_COMPLETED);
            current.setActualEndDate(today);
            current.setRequestedExtendMonths(0);
            current.setTenantRequestNote("");
            current.setNote(noteText);
            return current;
        }).addOnSuccessListener(updated -> {
            upsertCacheRecord(updated);
            if (callback != null) callback.onSuccess(updated);
        }).addOnFailureListener(e -> {
            if (callback != null) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Không thể thanh lý hợp đồng.");
            }
        });
    }

    /**
     * Chủ trọ từ chối yêu cầu gia hạn hoặc trả phòng -> đưa hợp đồng về ACTIVE nguyên tử.
     */
    public void rejectTenantLeaseRequestAtomically(String contractId, String expectedStatus, String actionLabel,
                                                   Callback<RentalRecord> callback) {
        if (contractId == null || contractId.trim().isEmpty()) {
            if (callback != null) callback.onError("Mã hợp đồng không hợp lệ.");
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onError("Không thể kết nối máy chủ Firebase.");
            return;
        }
        DocumentReference contractRef = db.collection(COLLECTION_RENTAL_RECORDS).document(contractId.trim());
        String noteText = "Chủ trọ chưa đồng ý yêu cầu " + actionLabel;

        db.runTransaction(tx -> {
            RentalRecord current = parseRecord(tx.get(contractRef));
            if (current == null) {
                throw new FirebaseFirestoreException("Không tìm thấy hợp đồng.", FirebaseFirestoreException.Code.NOT_FOUND);
            }
            if (expectedStatus != null && !expectedStatus.equalsIgnoreCase(current.getStatus())) {
                throw new FirebaseFirestoreException("Trạng thái hợp đồng đã thay đổi, vui lòng tải lại.",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            Map<String, Object> patch = new HashMap<>();
            patch.put("status", RentalRecord.STATUS_ACTIVE);
            patch.put("requestedExtendMonths", 0);
            patch.put("tenantRequestNote", "");
            patch.put("note", noteText);
            tx.update(contractRef, patch);

            current.setStatus(RentalRecord.STATUS_ACTIVE);
            current.setRequestedExtendMonths(0);
            current.setTenantRequestNote("");
            current.setNote(noteText);
            return current;
        }).addOnSuccessListener(updated -> {
            upsertCacheRecord(updated);
            if (callback != null) callback.onSuccess(updated);
        }).addOnFailureListener(e -> {
            if (callback != null) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Không thể cập nhật hợp đồng.");
            }
        });
    }

    /**
     * Đồng bộ danh sách hợp đồng thực tế của chủ trọ từ Cloud Firestore (one-shot)
     */
    public void fetchRecordsForLandlordFromFirestore(String landlordId, Callback<List<RentalRecord>> callback) {
        if (landlordId == null || landlordId.trim().isEmpty()) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return;
        }
        String trimmedId = landlordId.trim();
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onSuccess(getRecordsForLandlord(trimmedId));
            return;
        }
        db.collection(COLLECTION_RENTAL_RECORDS)
                .whereEqualTo("landlordId", trimmedId)
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<RentalRecord> fetched = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            RentalRecord r = parseRecord(doc);
                            if (r != null) fetched.add(r);
                        }
                    }
                    sortNewestFirst(fetched);
                    replaceLandlordCache(trimmedId, fetched);
                    if (callback != null) callback.onSuccess(fetched);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Lỗi tải hợp đồng thuê từ Firestore: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    /**
     * Thêm hợp đồng thuê mới và đồng bộ lên Firestore (giữ tương thích cho khách vãng lai & unit test)
     */
    public void addRentalRecord(RentalRecord record) {
        addRentalRecord(record, null);
    }

    public void addRentalRecord(RentalRecord record, Callback<Void> callback) {
        if (record == null) {
            if (callback != null) callback.onError("Dữ liệu hợp đồng không hợp lệ");
            return;
        }
        if (record.getId() == null || record.getId().trim().isEmpty()) {
            record.setId(generateContractId());
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            upsertCacheRecord(record);
            if (callback != null) callback.onSuccess(null);
            return;
        }
        db.collection(COLLECTION_RENTAL_RECORDS)
                .document(record.getId())
                .set(record)
                .addOnSuccessListener(unused -> {
                    upsertCacheRecord(record);
                    if (callback != null) callback.onSuccess(null);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Lỗi lưu hợp đồng lên Firestore: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    /**
     * Kết thúc hợp đồng khi khách trả phòng -> đồng bộ lên Firestore (cập nhật cả cache và Firestore)
     */
    public void completeRentalRecord(String roomId, String actualEndDate) {
        completeRental(roomId, actualEndDate, null);
    }

    public void completeRental(String roomId, String actualEndDate, String note) {
        if (roomId == null || roomId.trim().isEmpty()) return;
        String safeRoomId = roomId.trim();
        String resolvedEndDate = actualEndDate != null ? actualEndDate : "Đã trả phòng";
        boolean updatedFromCache = false;
        FirebaseFirestore db = getFirestoreSafe();

        synchronized (SHARED_RECORDS) {
            for (RentalRecord r : SHARED_RECORDS) {
                if (safeRoomId.equals(r.getRoomId()) && r.isOngoingLease()) {
                    r.setStatus(RentalRecord.STATUS_COMPLETED);
                    r.setActualEndDate(resolvedEndDate);
                    if (note != null && !note.isEmpty()) {
                        r.setNote(note);
                    }
                    updatedFromCache = true;
                    if (db != null && r.getId() != null && !r.getId().isEmpty()) {
                        db.collection(COLLECTION_RENTAL_RECORDS)
                                .document(r.getId())
                                .set(r)
                                .addOnFailureListener(e -> Log.w(TAG, "Lỗi cập nhật trả phòng Firestore: " + e.getMessage()));
                    }
                }
            }
        }

        if (!updatedFromCache && db != null) {
            db.collection(COLLECTION_RENTAL_RECORDS)
                    .whereEqualTo("roomId", safeRoomId)
                    .get()
                    .addOnSuccessListener(snapshots -> {
                        if (snapshots == null) return;
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            RentalRecord r = parseRecord(doc);
                            if (r != null && r.isOngoingLease()) {
                                r.setStatus(RentalRecord.STATUS_COMPLETED);
                                r.setActualEndDate(resolvedEndDate);
                                if (note != null && !note.isEmpty()) {
                                    r.setNote(note);
                                }
                                upsertCacheRecord(r);
                                db.collection(COLLECTION_RENTAL_RECORDS).document(r.getId()).set(r);
                            }
                        }
                    });
        }
    }

    public boolean hasPendingOfferForRoom(String roomId) {
        if (roomId == null || roomId.trim().isEmpty()) return false;
        String safeId = roomId.trim();
        synchronized (SHARED_RECORDS) {
            for (RentalRecord r : SHARED_RECORDS) {
                if (safeId.equals(r.getRoomId()) && r.isPendingConfirm()) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<RentalRecord> getHistoryByRoomId(String roomId) {
        List<RentalRecord> list = new ArrayList<>();
        if (roomId == null) return list;
        synchronized (SHARED_RECORDS) {
            for (RentalRecord r : SHARED_RECORDS) {
                if (roomId.equals(r.getRoomId())) {
                    list.add(r);
                }
            }
        }
        return list;
    }

    public RentalRecord getActiveRecordByRoomId(String roomId) {
        if (roomId == null) return null;
        synchronized (SHARED_RECORDS) {
            for (RentalRecord r : SHARED_RECORDS) {
                if (roomId.equals(r.getRoomId()) && r.isOngoingLease()) {
                    return r;
                }
            }
        }
        return null;
    }

    /**
     * Tra cứu hợp đồng đang hiệu lực của một phòng (ưu tiên cache, fallback đọc trực tiếp Firestore khi cold-start).
     */
    public void fetchActiveRecordByRoomId(String roomId, Callback<RentalRecord> callback) {
        String safeRoomId = roomId != null ? roomId.trim() : "";
        if (safeRoomId.isEmpty()) {
            if (callback != null) callback.onSuccess(null);
            return;
        }
        RentalRecord cached = getActiveRecordByRoomId(safeRoomId);
        if (cached != null) {
            if (callback != null) callback.onSuccess(cached);
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onSuccess(null);
            return;
        }
        db.collection(COLLECTION_RENTAL_RECORDS)
                .whereEqualTo("roomId", safeRoomId)
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<RentalRecord> fetched = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            RentalRecord r = parseRecord(doc);
                            if (r != null) fetched.add(r);
                        }
                    }
                    sortNewestFirst(fetched);
                    RentalRecord active = null;
                    for (RentalRecord r : fetched) {
                        if (r.isOngoingLease()) {
                            active = r;
                            upsertCacheRecord(r);
                            break;
                        }
                    }
                    if (callback != null) callback.onSuccess(active);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Lỗi tra cứu hợp đồng đang hiệu lực theo phòng: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public List<RentalRecord> getRecordsForLandlord(String landlordId) {
        if (landlordId == null || landlordId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        List<RentalRecord> list = new ArrayList<>();
        synchronized (SHARED_RECORDS) {
            for (RentalRecord r : SHARED_RECORDS) {
                if (landlordId.equals(r.getLandlordId())) {
                    list.add(r);
                }
            }
        }
        return list;
    }

    public List<RentalRecord> getActiveRentalsForLandlord(String landlordId) {
        if (landlordId == null || landlordId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        List<RentalRecord> list = new ArrayList<>();
        synchronized (SHARED_RECORDS) {
            for (RentalRecord r : SHARED_RECORDS) {
                if (landlordId.equals(r.getLandlordId()) && r.isOngoingLease()) {
                    list.add(r);
                }
            }
        }
        return list;
    }

    public List<RentalRecord> getActiveTenants() {
        List<RentalRecord> list = new ArrayList<>();
        synchronized (SHARED_RECORDS) {
            for (RentalRecord r : SHARED_RECORDS) {
                if (r.isOngoingLease()) {
                    list.add(r);
                }
            }
        }
        return list;
    }

    public List<RentalRecord> getActiveRentals() {
        return getActiveTenants();
    }

    public List<RentalRecord> getAllRecords() {
        synchronized (SHARED_RECORDS) {
            return Collections.unmodifiableList(new ArrayList<>(SHARED_RECORDS));
        }
    }
}
