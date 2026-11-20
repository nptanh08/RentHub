package com.project.homefinder;

import com.project.homefinder.core.data.model.RentalRecord;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AppointmentRepository;
import com.project.homefinder.core.data.repository.AppointmentRepositoryImpl;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.data.repository.AuthRepositoryImpl;
import com.project.homefinder.core.data.repository.MarketRepository;
import com.project.homefinder.core.data.repository.MarketRepositoryImpl;
import com.project.homefinder.core.data.repository.RentalRecordRepository;
import com.project.homefinder.core.data.repository.RoomRepository;
import com.project.homefinder.core.data.repository.RoomRepositoryImpl;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Kiểm thử tính toàn vẹn dữ liệu, cơ chế chống rò rỉ giữa các tài khoản (Zero-Mock / Firebase-Only).
 */
public class UnifiedDataConsistencyTest {

    private AuthRepository authRepository;
    private RoomRepository roomRepository;
    private AppointmentRepository appointmentRepository;
    private MarketRepository marketRepository;
    private RentalRecordRepository rentalRecordRepository;

    @Before
    public void setUp() {
        roomRepository = new RoomRepositoryImpl(null, null);
        appointmentRepository = new AppointmentRepositoryImpl(null, null);
        marketRepository = new MarketRepositoryImpl(null);
        rentalRecordRepository = new RentalRecordRepository();
        authRepository = new AuthRepositoryImpl(
                null,
                null,
                new FakeSharedPreferences(),
                roomRepository,
                appointmentRepository,
                marketRepository,
                rentalRecordRepository
        );
    }

    @Test
    public void testLoginRejectsWhenFirebaseAuthUnavailable() {
        AtomicReference<String> errRef = new AtomicReference<>();
        authRepository.login("chutro@renthub.vn", "123456", new AuthRepository.Callback<User>() {
            @Override
            public void onSuccess(User result) {}

            @Override
            public void onError(String errorMessage) {
                errRef.set(errorMessage);
            }
        });

        assertNotNull("Không được đăng nhập demo offline khi FirebaseAuth = null", errRef.get());
        assertNull("Phiên đăng nhập phải null", authRepository.getCurrentUserSession());
    }

    @Test
    public void testNoMockRoomsLeakedToLandlord() {
        List<Room> landlordRooms = new ArrayList<>();
        roomRepository.getRoomsByLandlord("landlord_new_001", new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                if (result != null) landlordRooms.addAll(result);
            }

            @Override
            public void onError(String errorMessage) {}
        });

        assertTrue("Tài khoản chủ trọ mới không được thấy phòng mock", landlordRooms.isEmpty());
    }

    @Test
    public void testNoMockRentalRecordsLeakedToLandlord() {
        List<RentalRecord> activeContracts = rentalRecordRepository.getRecordsForLandlord("landlord_new_001");
        assertTrue("Chủ trọ mới không được có hợp đồng thuê giả lập", activeContracts.isEmpty());

        List<RentalRecord> allContracts = rentalRecordRepository.getAllRecords();
        assertTrue("Kho hợp đồng ban đầu phải rỗng hoàn toàn trước khi đồng bộ Firebase", allContracts.isEmpty());
    }

    @Test
    public void testRoomPublicVisibilityForTenantEnforcesApproval() {
        Room pendingRoom = new Room();
        pendingRoom.setId("r_pending");
        pendingRoom.setModerationStatus("PENDING_REVIEW");
        pendingRoom.setListingActive(true);
        assertFalse("Phòng chờ duyệt không được hiển thị công khai cho Khách thuê", pendingRoom.isPubliclyVisibleForTenant());

        Room rejectedRoom = new Room();
        rejectedRoom.setId("r_rejected");
        rejectedRoom.setModerationStatus("REJECTED");
        rejectedRoom.setListingActive(true);
        assertFalse("Phòng bị từ chối không được hiển thị công khai", rejectedRoom.isPubliclyVisibleForTenant());

        Room approvedHidden = new Room();
        approvedHidden.setId("r_hidden");
        approvedHidden.setModerationStatus("APPROVED");
        approvedHidden.setListingActive(false);
        assertFalse("Phòng đã ẩn tin không được hiển thị công khai", approvedHidden.isPubliclyVisibleForTenant());

        Room approvedVisible = new Room();
        approvedVisible.setId("r_ok");
        approvedVisible.setModerationStatus("APPROVED");
        approvedVisible.setListingActive(true);
        assertTrue("Phòng đã duyệt và đang bật tin phải hiển thị cho Khách thuê", approvedVisible.isPubliclyVisibleForTenant());
    }

    @Test
    public void testLogoutClearsAllInMemoryCaches() {
        RentalRecord rec = new RentalRecord("rec_1", "room_1", "P.101", "Nhà A", "Khách A", "0900000001", "01/01/2026", "01/01/2027", 3000000, 3000000);
        rec.setLandlordId("landlord_A");
        rentalRecordRepository.addRentalRecord(rec);
        assertEquals(1, rentalRecordRepository.getRecordsForLandlord("landlord_A").size());

        authRepository.logout();

        assertTrue("Logout phải xóa sạch cache hợp đồng trong RAM", rentalRecordRepository.getAllRecords().isEmpty());
        assertNull("Logout phải xóa sạch session hiện tại", authRepository.getCurrentUserSession());
    }

    @Test
    public void testToggleFavoriteRequiresAuthenticatedUser() {
        AtomicBoolean errorReceived = new AtomicBoolean(false);
        roomRepository.toggleFavorite("room_001", new RoomRepository.Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {}

            @Override
            public void onError(String errorMessage) {
                errorReceived.set(errorMessage != null && !errorMessage.isEmpty());
            }
        });
        assertTrue("Chưa đăng nhập không được lưu yêu thích toàn cục", errorReceived.get());
        assertFalse("Phòng chưa lưu không được mặc định là favorite", roomRepository.isFavorite("room_001"));
    }

    @Test
    public void testNullCallbackSafetyInRoomRepository() {
        Room sampleRoom = new Room("room_test_null", "Phòng test null callback", 3000000, 20.0, "Hà Nội", "", Room.CAT_PHONG_TRO, "", "", false, 0.0, 0, "walk", new ArrayList<>());

        roomRepository.getAllRooms(null);
        roomRepository.getFeaturedRooms(null);
        roomRepository.getRecommendedRooms(null);
        roomRepository.getRoomsByCategory("all", null);
        roomRepository.getRoomsByCategory(Room.CAT_PHONG_TRO, null);
        roomRepository.searchAndFilterRooms(null, null);
        roomRepository.getRoomsByLandlord("landlord_001", null);
        roomRepository.updateRoom(sampleRoom, null);
        roomRepository.addRoom(sampleRoom, null);
        roomRepository.deleteRoom("room_test_null", null);
        roomRepository.getRoomById("room_001", null);
        roomRepository.getFavoriteRooms(null);
        roomRepository.toggleFavorite("room_001", null);
        roomRepository.getRoomReviews("room_001", null);

        assertTrue(true);
    }

    private static class FakeSharedPreferences implements android.content.SharedPreferences {
        private final java.util.Map<String, Object> map = new java.util.HashMap<>();

        @Override public java.util.Map<String, ?> getAll() { return map; }
        @Override public String getString(String key, String defValue) { Object v = map.get(key); return v instanceof String ? (String) v : defValue; }
        @Override public Set<String> getStringSet(String key, Set<String> defValues) { return defValues; }
        @Override public int getInt(String key, int defValue) { Object v = map.get(key); return v instanceof Integer ? (Integer) v : defValue; }
        @Override public long getLong(String key, long defValue) { return defValue; }
        @Override public float getFloat(String key, float defValue) { return defValue; }
        @Override public boolean getBoolean(String key, boolean defValue) { return defValue; }
        @Override public boolean contains(String key) { return map.containsKey(key); }
        @Override public Editor edit() { return new FakeEditor(map); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {}

        private static class FakeEditor implements Editor {
            private final java.util.Map<String, Object> map;
            FakeEditor(java.util.Map<String, Object> map) { this.map = map; }
            @Override public Editor putString(String key, String value) { map.put(key, value); return this; }
            @Override public Editor putStringSet(String key, Set<String> values) { return this; }
            @Override public Editor putInt(String key, int value) { map.put(key, value); return this; }
            @Override public Editor putLong(String key, long value) { return this; }
            @Override public Editor putFloat(String key, float value) { return this; }
            @Override public Editor putBoolean(String key, boolean value) { return this; }
            @Override public Editor remove(String key) { map.remove(key); return this; }
            @Override public Editor clear() { map.clear(); return this; }
            @Override public boolean commit() { return true; }
            @Override public void apply() {}
        }
    }
}
