package com.project.homefinder.core.data.repository;

import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.project.homefinder.core.data.model.RentalRecord;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Repository quản lý hợp đồng thuê và lịch sử khách thuê đồng bộ trực tiếp với Firebase Cloud Firestore.
 */
@Singleton
public class RentalRecordRepository {

    private static final String TAG = "RentalRecordRepo";
    private static final String COLLECTION_RENTAL_RECORDS = "rental_records";

    public interface Callback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    private static volatile RentalRecordRepository instance;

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

    private final List<RentalRecord> records = new ArrayList<>();
    private volatile String cachedLandlordId = "";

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

    public synchronized void clearSessionCache() {
        records.clear();
        cachedLandlordId = "";
    }

    /**
     * Đồng bộ danh sách hợp đồng thực tế của chủ trọ từ Cloud Firestore
     */
    public void fetchRecordsForLandlordFromFirestore(String landlordId, Callback<List<RentalRecord>> callback) {
        if (landlordId == null || landlordId.trim().isEmpty()) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onSuccess(getRecordsForLandlord(landlordId));
            return;
        }
        db.collection(COLLECTION_RENTAL_RECORDS)
                .whereEqualTo("landlordId", landlordId.trim())
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<RentalRecord> fetched = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            try {
                                RentalRecord r = doc.toObject(RentalRecord.class);
                                if (r != null) {
                                    if (r.getId() == null || r.getId().isEmpty()) {
                                        r.setId(doc.getId());
                                    }
                                    fetched.add(r);
                                }
                            } catch (Exception ex) {
                                Log.e(TAG, "Lỗi parse rental record: " + doc.getId(), ex);
                            }
                        }
                    }
                    synchronized (this) {
                        if (!landlordId.equals(cachedLandlordId)) {
                            records.clear();
                            cachedLandlordId = landlordId;
                        } else {
                            records.removeIf(item -> landlordId.equals(item.getLandlordId()));
                        }
                        records.addAll(fetched);
                    }
                    if (callback != null) callback.onSuccess(fetched);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Lỗi tải hợp đồng thuê từ Firestore: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    /**
     * Tải danh sách hợp đồng thực tế của khách thuê (theo SĐT) từ Cloud Firestore
     */
    public void fetchRecordsForTenantPhoneFromFirestore(String tenantPhone, Callback<List<RentalRecord>> callback) {
        if (tenantPhone == null || tenantPhone.trim().isEmpty()) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return;
        }
        FirebaseFirestore db = getFirestoreSafe();
        if (db == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return;
        }
        db.collection(COLLECTION_RENTAL_RECORDS)
                .whereEqualTo("tenantPhone", tenantPhone.trim())
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<RentalRecord> fetched = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            try {
                                RentalRecord r = doc.toObject(RentalRecord.class);
                                if (r != null) {
                                    if (r.getId() == null || r.getId().isEmpty()) {
                                        r.setId(doc.getId());
                                    }
                                    fetched.add(r);
                                }
                            } catch (Exception ex) {
                                Log.e(TAG, "Lỗi parse tenant rental record: " + doc.getId(), ex);
                            }
                        }
                    }
                    if (callback != null) callback.onSuccess(fetched);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    /**
     * Thêm hợp đồng thuê mới và đồng bộ lên Firestore
     */
    public synchronized void addRentalRecord(RentalRecord record) {
        if (record == null) return;
        if (record.getId() == null || record.getId().isEmpty()) {
            record.setId("HD_" + System.currentTimeMillis());
        }
        records.add(0, record);
        FirebaseFirestore db = getFirestoreSafe();
        if (db != null) {
            db.collection(COLLECTION_RENTAL_RECORDS)
                    .document(record.getId())
                    .set(record)
                    .addOnFailureListener(e -> Log.w(TAG, "Lỗi lưu hợp đồng lên Firestore: " + e.getMessage()));
        }
    }

    /**
     * Kết thúc hợp đồng khi khách trả phòng -> đồng bộ lên Firestore
     */
    public synchronized void completeRentalRecord(String roomId, String actualEndDate) {
        completeRental(roomId, actualEndDate, null);
    }

    public synchronized void completeRental(String roomId, String actualEndDate, String note) {
        if (roomId == null) return;
        String resolvedEndDate = actualEndDate != null ? actualEndDate : "Đã trả phòng";
        for (RentalRecord r : records) {
            if (roomId.equals(r.getRoomId()) && RentalRecord.STATUS_ACTIVE.equalsIgnoreCase(r.getStatus())) {
                r.setStatus(RentalRecord.STATUS_COMPLETED);
                r.setActualEndDate(resolvedEndDate);
                if (note != null && !note.isEmpty()) {
                    r.setNote(note);
                }
                FirebaseFirestore db = getFirestoreSafe();
                if (db != null && r.getId() != null && !r.getId().isEmpty()) {
                    db.collection(COLLECTION_RENTAL_RECORDS)
                            .document(r.getId())
                            .set(r)
                            .addOnFailureListener(e -> Log.w(TAG, "Lỗi cập nhật trả phòng Firestore: " + e.getMessage()));
                }
                break;
            }
        }
    }

    public synchronized List<RentalRecord> getHistoryByRoomId(String roomId) {
        List<RentalRecord> list = new ArrayList<>();
        if (roomId == null) return list;
        for (RentalRecord r : records) {
            if (roomId.equals(r.getRoomId())) {
                list.add(r);
            }
        }
        return list;
    }

    public synchronized RentalRecord getActiveRecordByRoomId(String roomId) {
        if (roomId == null) return null;
        for (RentalRecord r : records) {
            if (roomId.equals(r.getRoomId()) && RentalRecord.STATUS_ACTIVE.equalsIgnoreCase(r.getStatus())) {
                return r;
            }
        }
        return null;
    }

    public synchronized List<RentalRecord> getRecordsForLandlord(String landlordId) {
        if (landlordId == null || landlordId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        List<RentalRecord> list = new ArrayList<>();
        for (RentalRecord r : records) {
            if (landlordId.equals(r.getLandlordId())) {
                list.add(r);
            }
        }
        return list;
    }

    public synchronized List<RentalRecord> getActiveRentalsForLandlord(String landlordId) {
        if (landlordId == null || landlordId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        List<RentalRecord> list = new ArrayList<>();
        for (RentalRecord r : records) {
            if (landlordId.equals(r.getLandlordId()) && RentalRecord.STATUS_ACTIVE.equalsIgnoreCase(r.getStatus())) {
                list.add(r);
            }
        }
        return list;
    }

    public synchronized List<RentalRecord> getActiveTenants() {
        List<RentalRecord> list = new ArrayList<>();
        for (RentalRecord r : records) {
            if (RentalRecord.STATUS_ACTIVE.equalsIgnoreCase(r.getStatus())) {
                list.add(r);
            }
        }
        return list;
    }

    public synchronized List<RentalRecord> getActiveRentals() {
        return getActiveTenants();
    }

    public synchronized List<RentalRecord> getAllRecords() {
        return Collections.unmodifiableList(new ArrayList<>(records));
    }
}
