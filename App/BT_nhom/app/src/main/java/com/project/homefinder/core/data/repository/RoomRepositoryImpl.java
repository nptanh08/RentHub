package com.project.homefinder.core.data.repository;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.project.homefinder.core.data.model.FilterCriteria;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.RoomReview;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

@Singleton
public class RoomRepositoryImpl implements RoomRepository {

    private static final String TAG = "RoomRepositoryImpl";
    private static final String COLLECTION_ROOMS = "rooms";
    private static final String COLLECTION_USERS = "users";
    private static final String SUBCOLLECTION_FAVORITES = "favorites";
    private static final String SUBCOLLECTION_REVIEWS = "reviews";

    private final FirebaseFirestore firestore;
    private final Context context;

    // Cache danh sách phòng yêu thích theo từng userId (được xóa khi đổi tài khoản / logout)
    private final Set<String> localFavoriteIds = Collections.synchronizedSet(new HashSet<>());
    private volatile String cachedFavoriteUserId = "";
    private volatile boolean favoritesLoadedFromCloud = false;

    @Inject
    public RoomRepositoryImpl(FirebaseFirestore firestore, @ApplicationContext Context context) {
        this.firestore = firestore;
        this.context = context;
    }

    private String getCurrentUserId() {
        try {
            if (context != null) {
                SharedPreferences prefs = context.getSharedPreferences("renthub_prefs", Context.MODE_PRIVATE);
                String uid = prefs.getString("user_id", "");
                if (uid != null && !uid.trim().isEmpty()) {
                    return uid.trim();
                }
            }
        } catch (Exception ignored) {}
        try {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null && user.getUid() != null) {
                return user.getUid();
            }
        } catch (Exception ignored) {}
        return "";
    }

    private void ensureFavoriteScope() {
        String uid = getCurrentUserId();
        if (!uid.equals(cachedFavoriteUserId)) {
            localFavoriteIds.clear();
            cachedFavoriteUserId = uid;
            favoritesLoadedFromCloud = false;
        }
    }

    private void loadUserFavoritesFromFirestore(Runnable onComplete) {
        ensureFavoriteScope();
        String uid = cachedFavoriteUserId;
        if (firestore == null || uid.isEmpty()) {
            if (onComplete != null) onComplete.run();
            return;
        }
        firestore.collection(COLLECTION_USERS)
                .document(uid)
                .collection(SUBCOLLECTION_FAVORITES)
                .get()
                .addOnSuccessListener(snapshots -> {
                    localFavoriteIds.clear();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            localFavoriteIds.add(doc.getId());
                        }
                    }
                    favoritesLoadedFromCloud = true;
                    if (onComplete != null) onComplete.run();
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Không thể tải danh sách yêu thích từ Firestore: " + e.getMessage());
                    if (onComplete != null) onComplete.run();
                });
    }

    @Override
    public void clearSessionCache() {
        localFavoriteIds.clear();
        cachedFavoriteUserId = "";
        favoritesLoadedFromCloud = false;
    }

    @Override
    public void getAllRooms(Callback<List<Room>> callback) {
        if (firestore == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return;
        }

        ensureFavoriteScope();
        Runnable fetchRoomsTask = () -> firestore.collection(COLLECTION_ROOMS)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Room> rooms = new ArrayList<>();
                    if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            try {
                                Room room = doc.toObject(Room.class);
                                if (room != null) {
                                    room.setId(doc.getId());
                                    room.setFavorite(localFavoriteIds.contains(room.getId()));
                                    rooms.add(room);
                                }
                            } catch (Exception ex) {
                                Log.e(TAG, "Lỗi parse phòng: " + doc.getId(), ex);
                            }
                        }
                    }
                    if (callback != null) callback.onSuccess(rooms);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Lỗi lấy danh sách phòng từ Firestore: " + e.getMessage());
                    if (callback != null) callback.onError("Không thể tải dữ liệu phòng từ máy chủ: " + e.getMessage());
                });

        if (!favoritesLoadedFromCloud && !cachedFavoriteUserId.isEmpty()) {
            loadUserFavoritesFromFirestore(fetchRoomsTask);
        } else {
            fetchRoomsTask.run();
        }
    }

    @Override
    public void getFeaturedRooms(Callback<List<Room>> callback) {
        getAllRooms(new Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                List<Room> featured = new ArrayList<>();
                for (Room r : result) {
                    if (r.isPubliclyVisibleForTenant() && (r.isVerified() || r.getRating() >= 4.5)) {
                        featured.add(r);
                    }
                }
                if (featured.isEmpty()) {
                    for (Room r : result) {
                        if (r.isPubliclyVisibleForTenant()) {
                            featured.add(r);
                            if (featured.size() >= 3) break;
                        }
                    }
                }
                if (callback != null) callback.onSuccess(featured);
            }

            @Override
            public void onError(String errorMessage) {
                if (callback != null) callback.onError(errorMessage);
            }
        });
    }

    @Override
    public void getRecommendedRooms(Callback<List<Room>> callback) {
        getAllRooms(new Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                List<Room> recommended = new ArrayList<>();
                for (Room r : result) {
                    if (r.isPubliclyVisibleForTenant()) {
                        recommended.add(r);
                    }
                }
                if (callback != null) callback.onSuccess(recommended);
            }

            @Override
            public void onError(String errorMessage) {
                if (callback != null) callback.onError(errorMessage);
            }
        });
    }

    @Override
    public void getRoomsByCategory(String category, Callback<List<Room>> callback) {
        getAllRooms(new Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> allRooms) {
                List<Room> filtered = new ArrayList<>();
                boolean isAll = category == null || "all".equalsIgnoreCase(category);
                for (Room r : allRooms) {
                    if (!r.isPubliclyVisibleForTenant()) {
                        continue;
                    }
                    if (isAll || category.equalsIgnoreCase(r.getCategory())) {
                        filtered.add(r);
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
    public void searchAndFilterRooms(FilterCriteria criteria, Callback<List<Room>> callback) {
        getAllRooms(new Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> allRooms) {
                if (criteria == null) {
                    List<Room> activeList = new ArrayList<>();
                    for (Room r : allRooms) {
                        if (r.isPubliclyVisibleForTenant()) {
                            activeList.add(r);
                        }
                    }
                    if (callback != null) callback.onSuccess(activeList);
                    return;
                }

                List<Room> filtered = new ArrayList<>();
                String keyword = criteria.getKeyword() != null ? criteria.getKeyword().trim().toLowerCase() : "";
                String district = criteria.getDistrict() != null ? criteria.getDistrict().trim().toLowerCase() : "";
                String category = criteria.getCategory() != null ? criteria.getCategory().trim() : Room.CAT_ALL;
                List<String> requiredAmenities = criteria.getSelectedAmenities();

                for (Room r : allRooms) {
                    if (!r.isPubliclyVisibleForTenant()) {
                        continue;
                    }

                    if (!keyword.isEmpty()) {
                        boolean matchTitle = com.project.homefinder.core.util.VietnameseTextUtils.containsIgnoreAccent(r.getTitle(), keyword);
                        boolean matchAddress = com.project.homefinder.core.util.VietnameseTextUtils.containsIgnoreAccent(r.getAddress(), keyword);
                        boolean matchDistance = com.project.homefinder.core.util.VietnameseTextUtils.containsIgnoreAccent(r.getDistanceInfo(), keyword);
                        boolean matchDesc = com.project.homefinder.core.util.VietnameseTextUtils.containsIgnoreAccent(r.getDescription(), keyword);
                        boolean matchBuilding = com.project.homefinder.core.util.VietnameseTextUtils.containsIgnoreAccent(r.getBuildingName(), keyword);
                        if (!matchTitle && !matchAddress && !matchDistance && !matchDesc && !matchBuilding) {
                            continue;
                        }
                    }

                    if (r.getPrice() < criteria.getMinPrice() || r.getPrice() > criteria.getMaxPrice()) {
                        continue;
                    }

                    if (!district.isEmpty() && !"all".equalsIgnoreCase(district)) {
                        if (!com.project.homefinder.core.util.VietnameseTextUtils.containsIgnoreAccent(r.getAddress(), district)) {
                            continue;
                        }
                    }

                    if (!category.isEmpty() && !Room.CAT_ALL.equalsIgnoreCase(category)) {
                        if (!category.equalsIgnoreCase(r.getCategory())) {
                            continue;
                        }
                    }

                    if (requiredAmenities != null && !requiredAmenities.isEmpty()) {
                        List<String> roomAmenities = r.getAmenities() != null ? r.getAmenities() : new ArrayList<>();
                        boolean hasAllAmenities = true;
                        for (String req : requiredAmenities) {
                            boolean found = false;
                            for (String am : roomAmenities) {
                                if (am.toLowerCase().contains(req.toLowerCase())) {
                                    found = true;
                                    break;
                                }
                            }
                            if (!found) {
                                hasAllAmenities = false;
                                break;
                            }
                        }
                        if (!hasAllAmenities) {
                            continue;
                        }
                    }

                    filtered.add(r);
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
    public void getRoomById(String roomId, Callback<Room> callback) {
        if (roomId == null || roomId.trim().isEmpty()) {
            if (callback != null) callback.onError("RoomId không hợp lệ");
            return;
        }
        if (firestore == null) {
            if (callback != null) callback.onError("Chưa kết nối tới cơ sở dữ liệu");
            return;
        }
        ensureFavoriteScope();
        firestore.collection(COLLECTION_ROOMS).document(roomId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Room room = doc.toObject(Room.class);
                        if (room != null) {
                            room.setId(doc.getId());
                            room.setFavorite(localFavoriteIds.contains(room.getId()));
                            if (callback != null) callback.onSuccess(room);
                            return;
                        }
                    }
                    if (callback != null) callback.onError("Không tìm thấy thông tin phòng trọ");
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    @Override
    public void getRoomsByLandlord(String landlordId, Callback<List<Room>> callback) {
        if (landlordId == null || landlordId.trim().isEmpty() || firestore == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return;
        }

        firestore.collection(COLLECTION_ROOMS)
                .whereEqualTo("landlordId", landlordId)
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<Room> rooms = new ArrayList<>();
                    if (snapshots != null && !snapshots.isEmpty()) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            try {
                                Room r = doc.toObject(Room.class);
                                if (r != null) {
                                    r.setId(doc.getId());
                                    rooms.add(r);
                                }
                            } catch (Exception ex) {
                                Log.e(TAG, "Lỗi parse phòng chủ trọ: " + doc.getId(), ex);
                            }
                        }
                    }
                    if (callback != null) callback.onSuccess(rooms);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Lấy danh sách phòng của chủ nhà thất bại: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    @Override
    public void addRoom(Room room, Callback<String> callback) {
        if (room == null) {
            if (callback != null) callback.onError("Dữ liệu phòng không hợp lệ");
            return;
        }
        if (firestore == null) {
            if (callback != null) callback.onError("Chưa kết nối Firebase Firestore");
            return;
        }
        if (room.getId() == null || room.getId().isEmpty()) {
            firestore.collection(COLLECTION_ROOMS)
                    .add(room)
                    .addOnSuccessListener(docRef -> {
                        room.setId(docRef.getId());
                        docRef.update("id", docRef.getId());
                        if (callback != null) callback.onSuccess(docRef.getId());
                    })
                    .addOnFailureListener(e -> {
                        if (callback != null) callback.onError(e.getMessage());
                    });
        } else {
            firestore.collection(COLLECTION_ROOMS).document(room.getId())
                    .set(room)
                    .addOnSuccessListener(unused -> {
                        if (callback != null) callback.onSuccess(room.getId());
                    })
                    .addOnFailureListener(e -> {
                        if (callback != null) callback.onError(e.getMessage());
                    });
        }
    }

    @Override
    public void updateRoom(Room room, Callback<Void> callback) {
        if (room == null || room.getId() == null || room.getId().isEmpty()) {
            if (callback != null) callback.onError("Mã phòng không hợp lệ");
            return;
        }
        if (firestore == null) {
            if (callback != null) callback.onError("Chưa kết nối Firebase Firestore");
            return;
        }
        firestore.collection(COLLECTION_ROOMS).document(room.getId())
                .set(room)
                .addOnSuccessListener(unused -> {
                    if (callback != null) callback.onSuccess(null);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    @Override
    public void deleteRoom(String roomId, Callback<Void> callback) {
        if (roomId == null || roomId.isEmpty()) {
            if (callback != null) callback.onError("Mã phòng không hợp lệ");
            return;
        }
        if (firestore == null) {
            if (callback != null) callback.onError("Chưa kết nối Firebase Firestore");
            return;
        }
        firestore.collection(COLLECTION_ROOMS).document(roomId)
                .delete()
                .addOnSuccessListener(unused -> {
                    if (callback != null) callback.onSuccess(null);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    @Override
    public void getFavoriteRooms(Callback<List<Room>> callback) {
        ensureFavoriteScope();
        String uid = cachedFavoriteUserId;
        if (uid.isEmpty()) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return;
        }

        loadUserFavoritesFromFirestore(() -> getAllRooms(new Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> allRooms) {
                List<Room> favList = new ArrayList<>();
                for (Room r : allRooms) {
                    if (r.isPubliclyVisibleForTenant() && localFavoriteIds.contains(r.getId())) {
                        r.setFavorite(true);
                        favList.add(r);
                    }
                }
                if (callback != null) callback.onSuccess(favList);
            }

            @Override
            public void onError(String errorMessage) {
                if (callback != null) callback.onError(errorMessage);
            }
        }));
    }

    @Override
    public boolean isFavorite(String roomId) {
        ensureFavoriteScope();
        return roomId != null && localFavoriteIds.contains(roomId);
    }

    @Override
    public void toggleFavorite(String roomId, Callback<Boolean> callback) {
        if (roomId == null || roomId.trim().isEmpty()) {
            if (callback != null) callback.onError("RoomId không hợp lệ");
            return;
        }
        ensureFavoriteScope();
        String uid = cachedFavoriteUserId;
        if (uid.isEmpty()) {
            if (callback != null) callback.onError("Vui lòng đăng nhập để lưu phòng yêu thích");
            return;
        }

        boolean newState;
        if (localFavoriteIds.contains(roomId)) {
            localFavoriteIds.remove(roomId);
            newState = false;
        } else {
            localFavoriteIds.add(roomId);
            newState = true;
        }

        if (firestore != null) {
            if (newState) {
                Map<String, Object> favData = new HashMap<>();
                favData.put("roomId", roomId);
                favData.put("createdAt", System.currentTimeMillis());
                firestore.collection(COLLECTION_USERS).document(uid)
                        .collection(SUBCOLLECTION_FAVORITES).document(roomId)
                        .set(favData)
                        .addOnSuccessListener(u -> {
                            if (callback != null) callback.onSuccess(true);
                        })
                        .addOnFailureListener(e -> {
                            localFavoriteIds.remove(roomId);
                            if (callback != null) callback.onError(e.getMessage());
                        });
            } else {
                firestore.collection(COLLECTION_USERS).document(uid)
                        .collection(SUBCOLLECTION_FAVORITES).document(roomId)
                        .delete()
                        .addOnSuccessListener(u -> {
                            if (callback != null) callback.onSuccess(false);
                        })
                        .addOnFailureListener(e -> {
                            localFavoriteIds.add(roomId);
                            if (callback != null) callback.onError(e.getMessage());
                        });
            }
        } else {
            if (callback != null) callback.onSuccess(newState);
        }
    }

    @Override
    public ListenerRegistration observeRoomById(String roomId, Callback<Room> callback) {
        if (roomId == null || firestore == null) return null;
        ensureFavoriteScope();
        return firestore.collection(COLLECTION_ROOMS).document(roomId)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Lỗi lắng nghe thay đổi phòng realtime: " + roomId, error);
                        if (callback != null) callback.onError(error.getMessage());
                        return;
                    }
                    if (snapshot != null && snapshot.exists()) {
                        try {
                            Room r = snapshot.toObject(Room.class);
                            if (r != null) {
                                r.setId(snapshot.getId());
                                r.setFavorite(localFavoriteIds.contains(r.getId()));
                                if (callback != null) callback.onSuccess(r);
                            }
                        } catch (Exception ex) {
                            Log.e(TAG, "Lỗi parse phòng realtime: " + roomId, ex);
                        }
                    }
                });
    }

    @Override
    public ListenerRegistration observeAllRooms(Callback<List<Room>> callback) {
        if (firestore == null) return null;
        ensureFavoriteScope();
        if (!favoritesLoadedFromCloud && !cachedFavoriteUserId.isEmpty()) {
            loadUserFavoritesFromFirestore(null);
        }
        return firestore.collection(COLLECTION_ROOMS)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Lỗi lắng nghe danh sách phòng realtime", error);
                        if (callback != null) callback.onError(error.getMessage());
                        return;
                    }
                    if (snapshots != null) {
                        List<Room> rooms = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            try {
                                Room r = doc.toObject(Room.class);
                                if (r != null) {
                                    r.setId(doc.getId());
                                    r.setFavorite(localFavoriteIds.contains(r.getId()));
                                    rooms.add(r);
                                }
                            } catch (Exception ex) {
                                Log.e(TAG, "Lỗi parse doc phòng: " + doc.getId(), ex);
                            }
                        }
                        if (callback != null) callback.onSuccess(rooms);
                    }
                });
    }

    @Override
    public ListenerRegistration observeRoomsByLandlord(String landlordId, Callback<List<Room>> callback) {
        if (landlordId == null || landlordId.trim().isEmpty()) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return null;
        }
        if (firestore == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return null;
        }

        return firestore.collection(COLLECTION_ROOMS)
                .whereEqualTo("landlordId", landlordId)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.w(TAG, "Lỗi observeRoomsByLandlord realtime: " + error.getMessage());
                        if (callback != null) callback.onError(error.getMessage());
                        return;
                    }
                    List<Room> rooms = new ArrayList<>();
                    if (snapshots != null && !snapshots.isEmpty()) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            try {
                                Room r = doc.toObject(Room.class);
                                if (r != null) {
                                    r.setId(doc.getId());
                                    rooms.add(r);
                                }
                            } catch (Exception ex) {
                                Log.e(TAG, "Lỗi parse phòng chủ trọ: " + doc.getId(), ex);
                            }
                        }
                    }
                    if (callback != null) callback.onSuccess(rooms);
                });
    }

    @Override
    public void getRoomReviews(String roomId, Callback<List<RoomReview>> callback) {
        if (roomId == null || roomId.trim().isEmpty() || firestore == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return;
        }
        firestore.collection(COLLECTION_ROOMS)
                .document(roomId)
                .collection(SUBCOLLECTION_REVIEWS)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<RoomReview> reviews = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            try {
                                RoomReview review = doc.toObject(RoomReview.class);
                                if (review != null) {
                                    review.setId(doc.getId());
                                    reviews.add(review);
                                }
                            } catch (Exception ex) {
                                Log.e(TAG, "Lỗi parse review: " + doc.getId(), ex);
                            }
                        }
                    }
                    if (callback != null) callback.onSuccess(reviews);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Lỗi lấy danh sách đánh giá: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    @Override
    public void addRoomReview(String roomId, RoomReview review, Callback<Room> callback) {
        if (roomId == null || roomId.trim().isEmpty() || review == null || firestore == null) {
            if (callback != null) callback.onError("Dữ liệu đánh giá không hợp lệ");
            return;
        }
        review.setRoomId(roomId);
        if (review.getCreatedAt() <= 0) {
            review.setCreatedAt(System.currentTimeMillis());
        }

        firestore.collection(COLLECTION_ROOMS)
                .document(roomId)
                .collection(SUBCOLLECTION_REVIEWS)
                .add(review)
                .addOnSuccessListener(docRef -> {
                    review.setId(docRef.getId());
                    // Tính toán lại trung bình rating và tổng số đánh giá thực tế từ subcollection reviews
                    firestore.collection(COLLECTION_ROOMS)
                            .document(roomId)
                            .collection(SUBCOLLECTION_REVIEWS)
                            .get()
                            .addOnSuccessListener(allReviewsSnap -> {
                                int count = 0;
                                double sum = 0;
                                if (allReviewsSnap != null) {
                                    for (DocumentSnapshot d : allReviewsSnap.getDocuments()) {
                                        Long rVal = d.getLong("rating");
                                        if (rVal != null && rVal > 0) {
                                            sum += rVal;
                                            count++;
                                        }
                                    }
                                }
                                double avg = count > 0 ? Math.round((sum / count) * 10.0) / 10.0 : 0.0;
                                Map<String, Object> updates = new HashMap<>();
                                updates.put("rating", avg);
                                updates.put("reviewCount", count);
                                firestore.collection(COLLECTION_ROOMS)
                                        .document(roomId)
                                        .update(updates)
                                        .addOnSuccessListener(unused -> getRoomById(roomId, callback))
                                        .addOnFailureListener(e -> {
                                            if (callback != null) callback.onError(e.getMessage());
                                        });
                            })
                            .addOnFailureListener(e -> {
                                if (callback != null) callback.onError(e.getMessage());
                            });
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e.getMessage());
                });
    }
}
