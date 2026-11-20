package com.project.homefinder;

import com.google.firebase.firestore.util.CustomClassMapper;
import com.project.homefinder.core.data.model.Room;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test kiểm tra tính toán khoảng cách thực tế và logic gợi ý phòng theo trường ĐH & tọa độ bản đồ.
 */
public class DistanceCalculationTest {

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        if (lat1 == 0 || lon1 == 0 || lat2 == 0 || lon2 == 0) return 999999;
        final int R = 6371000;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double haversineMeters = R * c;
        return haversineMeters * 1.18;
    }

    @Test
    public void testDistance_fromDav_toChuaLang_isWalkingDistance() {
        // Học viện Ngoại Giao (DAV): 69 Chùa Láng (21.0238, 105.8042)
        double davLat = 21.0238, davLng = 105.8042;

        // Phòng ngõ 69 Chùa Láng (21.0242, 105.8038)
        double roomLat = 21.0242, roomLng = 105.8038;

        double dist = calculateDistance(davLat, davLng, roomLat, roomLng);

        // Khoảng cách phải rất gần (dưới 200m, đi bộ)
        assertTrue("Phòng ngõ 69 Chùa Láng phải cách DAV dưới 200m", dist < 200);
        assertTrue("Phòng phải nằm trong cự ly đi bộ (< 1000m)", dist < 1000);
    }

    @Test
    public void testDistance_fromDav_toMinhKhai_matchesGoogleMaps() {
        // Học viện Ngoại Giao (DAV): 69 Chùa Láng (21.0238, 105.8042)
        double davLat = 21.0238, davLng = 105.8042;

        // Phòng ngõ 254 Minh Khai (20.9980, 105.8655)
        double roomLat = 20.9980, roomLng = 105.8655;

        double dist = calculateDistance(davLat, davLng, roomLat, roomLng);
        double distKm = dist / 1000.0;

        // Khoảng cách thực tế đo trên Google Maps là ~8.1 km
        assertTrue("Minh Khai cách DAV phải từ 7.5km đến 8.5km", distKm >= 7.5 && distKm <= 8.5);
    }

    @Test
    public void testDistance_fromCustomMapPoint_inVinhTuy_toRoomInVinhTuy() {
        // Điểm chấm trên bản đồ tại Vĩnh Tuy (20.9981, 105.8695)
        double customLat = 20.9981, customLng = 105.8695;

        // Phòng ngõ 124 Vĩnh Tuy (20.9982, 105.8695)
        double roomLat = 20.9982, roomLng = 105.8695;

        double dist = calculateDistance(customLat, customLng, roomLat, roomLng);

        // Khoảng cách thực tế phải chỉ tầm 10m - 50m, TUYỆT ĐỐI không phải 10.0 km
        assertTrue("Phòng cùng ngõ phải cách điểm chọn dưới 100m", dist < 100);
    }

    @Test
    public void testSorting_closestRoomsAppearFirst() {
        double davLat = 21.0238, davLng = 105.8042;

        Room rFar = new Room();
        rFar.setId("room_far");
        rFar.setTitle("Phòng Minh Khai");
        rFar.setLatitude(20.9980);
        rFar.setLongitude(105.8655);

        Room rClose = new Room();
        rClose.setId("room_close");
        rClose.setTitle("Phòng Chùa Láng");
        rClose.setLatitude(21.0242);
        rClose.setLongitude(105.8038);

        List<Room> list = new ArrayList<>(Arrays.asList(rFar, rClose));

        for (Room r : list) {
            r.setDistanceMeters(calculateDistance(davLat, davLng, r.getLatitude(), r.getLongitude()));
        }

        Collections.sort(list, (a, b) -> Double.compare(a.getDistanceMeters(), b.getDistanceMeters()));

        assertEquals("Phòng Chùa Láng (gần DAV) phải đứng đầu danh sách", "room_close", list.get(0).getId());
        assertEquals("Phòng Minh Khai (xa DAV) phải đứng sau", "room_far", list.get(1).getId());
    }

    @Test
    public void testRoom_firestorePropertyCompatibility() {
        Map<String, Object> firestoreData = new HashMap<>();
        firestoreData.put("id", "room_001");
        firestoreData.put("title", "Phòng khép kín ban công ngõ 124 Vĩnh Tuy");
        firestoreData.put("price", 3200000.0);
        firestoreData.put("isVerified", true);
        firestoreData.put("isFavorite", true);
        firestoreData.put("distanceFromHubt", "Cách HUBT 350m");
        firestoreData.put("latitude", 20.99951);
        firestoreData.put("longitude", 105.87654);

        Room room = CustomClassMapper.convertToCustomClass(firestoreData, Room.class, null);
        assertTrue("Firestore isVerified phải được ánh xạ chuẩn", room.isVerified());
        assertFalse("isFavorite phải được @Exclude khỏi document phòng dùng chung để chống rò rỉ giữa các user", room.isFavorite());
        assertEquals("Cách HUBT 350m", room.getDistanceInfo());
        assertEquals("Cách HUBT 350m", room.getDistanceFromHubt());
    }

    @Test
    public void testResolveAreaFromCoordinates_returnsCleanAreaName() {
        String[] resolved = com.project.homefinder.feature.tenant.home.HomeViewModel.resolveAreaFromCoordinates(21.0020, 105.8708);
        assertTrue("Tên khu vực không được chứa chữ Điểm đã chọn", !resolved[0].contains("Điểm đã chọn"));
        assertTrue("Địa chỉ phụ không được chứa chữ Tọa độ", !resolved[1].contains("Tọa độ"));
        assertTrue("Tọa độ 21.0020, 105.8708 phải thuộc Minh Khai / Vĩnh Tuy",
                resolved[0].contains("Minh Khai") || resolved[0].contains("Vĩnh Tuy"));
    }
}
