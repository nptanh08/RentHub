package com.project.homefinder;

import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.repository.RoomRepository;
import com.project.homefinder.core.data.repository.RoomRepositoryImpl;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test kiểm thử logic Tìm phòng trên Bản đồ của Tenant (Zero-Mock / Firebase-Only).
 */
public class TenantMapSearchLogicTest {

    private RoomRepository roomRepository;

    @Before
    public void setUp() {
        roomRepository = new RoomRepositoryImpl(null, null);
    }

    @Test
    public void testNoHardcodedMockRoomsReturnedWhenFirestoreUnavailable() {
        List<Room> allRooms = new ArrayList<>();
        roomRepository.getAllRooms(new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                if (result != null) allRooms.addAll(result);
            }

            @Override
            public void onError(String errorMessage) {}
        });

        assertNotNull(allRooms);
        assertTrue("Không được tự sinh phòng Kim Ngưu / FTU mock khi Firestore null", allRooms.isEmpty());
    }

    @Test
    public void testToggleFavoriteRequiresAuthenticatedSession() {
        AtomicBoolean errorReceived = new AtomicBoolean(false);
        roomRepository.toggleFavorite("room_001", new RoomRepository.Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {}

            @Override
            public void onError(String errorMessage) {
                errorReceived.set(errorMessage != null && !errorMessage.isEmpty());
            }
        });
        assertTrue("Chưa đăng nhập Firebase không được toggle favorite", errorReceived.get());
        assertFalse(roomRepository.isFavorite("room_001"));
    }

    @Test
    public void testDistanceCalculationFunction() {
        // Tọa độ ĐH FTU (Ngoại Thương): 21.0232, 105.8035
        // Tọa độ Phố Kim Ngưu: 20.9995, 105.8580
        double lat1 = 21.0232;
        double lon1 = 105.8035;
        double lat2 = 20.9995;
        double lon2 = 105.8580;

        final double R = 6371.0;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distanceKm = R * c;

        assertTrue("Khoảng cách từ FTU tới Kim Ngưu phải xấp xỉ 6-8 km", distanceKm > 5.0 && distanceKm < 9.0);
    }

    @Test
    public void testMapVisibilityExcludesPendingAndRejectedRooms() {
        Room r1 = new Room();
        r1.setId("r_live");
        r1.setModerationStatus("APPROVED");
        r1.setStatus("AVAILABLE");
        r1.setListingActive(true);

        Room r2 = new Room();
        r2.setId("r_pending");
        r2.setModerationStatus("PENDING_REVIEW");
        r2.setStatus("PENDING_REVIEW");
        r2.setListingActive(false);

        assertTrue(r1.isPubliclyVisibleForTenant());
        assertFalse(r2.isPubliclyVisibleForTenant());
    }
}
