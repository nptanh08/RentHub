package com.project.homefinder;

import com.project.homefinder.core.data.model.MarketInsights;
import com.project.homefinder.core.data.model.MarketRoomItem;
import com.project.homefinder.core.data.repository.MarketRepository;
import com.project.homefinder.core.data.repository.MarketRepositoryImpl;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test kiểm thử logic Khảo sát thị trường (Zero-Mock / Firebase-Only).
 */
public class LandlordMarketBenchmarkingTest {

    private MarketRepository repository;

    @Before
    public void setUp() {
        repository = new MarketRepositoryImpl(null);
    }

    @Test
    public void testMarketInsightsNoHardcodedMockDataWhenOffline() {
        final MarketInsights[] resultHolder = new MarketInsights[1];

        repository.getMarketInsights("HUBT", new MarketRepository.Callback<MarketInsights>() {
            @Override
            public void onSuccess(MarketInsights result) {
                resultHolder[0] = result;
            }

            @Override
            public void onError(String errorMessage) {}
        });

        assertNotNull(resultHolder[0]);
        MarketInsights insights = resultHolder[0];
        assertEquals("Không được hardcode khoảng giá 3.2 - 4.5 khi chưa có dữ liệu Firebase",
                "--", insights.getAveragePriceRange());
        assertEquals(0.0, insights.getAiSuggestedPrice(), 0.001);
        assertEquals("--", insights.getLowestPrice());
        assertEquals("--", insights.getHighestPrice());
        assertTrue(insights.getComparativeVerdict().contains("CHƯA CÓ DỮ LIỆU"));
    }

    @Test
    public void testNoHardcodedCompetitorRoomsInjectedWhenOffline() {
        final List<MarketRoomItem> roomsHolder = new ArrayList<>();

        repository.getMarketCompetitorRooms("all", new MarketRepository.Callback<List<MarketRoomItem>>() {
            @Override
            public void onSuccess(List<MarketRoomItem> result) {
                if (result != null) roomsHolder.addAll(result);
            }

            @Override
            public void onError(String errorMessage) {}
        });

        assertTrue("Không được tự sinh phòng P.201 hoặc phòng đối thủ mock khi không có Firestore", roomsHolder.isEmpty());
    }

    @Test
    public void testMarketRoomItemDefaultsAreClean() {
        MarketRoomItem item = new MarketRoomItem();
        assertEquals("", item.getRoomCode());
        assertEquals(0.0, item.getPrice(), 0.001);
        assertEquals("", item.getArea());
        assertFalse(item.isLandlordOwnRoom());
    }

    @Test
    public void testSortCompetitorRoomsByPriceKeepsOwnerFirst() {
        List<MarketRoomItem> list = new ArrayList<>();
        MarketRoomItem compHigh = new MarketRoomItem();
        compHigh.setOwnRoomCode("C1");
        compHigh.setPrice(4500000);
        compHigh.setLandlordOwnRoom(false);

        MarketRoomItem owner = new MarketRoomItem();
        owner.setOwnRoomCode("P.305");
        owner.setPrice(3400000);
        owner.setLandlordOwnRoom(true);

        MarketRoomItem compLow = new MarketRoomItem();
        compLow.setOwnRoomCode("C2");
        compLow.setPrice(2800000);
        compLow.setLandlordOwnRoom(false);

        list.add(compHigh);
        list.add(owner);
        list.add(compLow);

        Collections.sort(list, new Comparator<MarketRoomItem>() {
            @Override
            public int compare(MarketRoomItem o1, MarketRoomItem o2) {
                if (o1.isLandlordOwnRoom()) return -1;
                if (o2.isLandlordOwnRoom()) return 1;
                return Double.compare(o1.getPrice(), o2.getPrice());
            }
        });

        assertTrue(list.get(0).isLandlordOwnRoom());
        assertEquals("P.305", list.get(0).getRoomCode());
        assertEquals(2800000.0, list.get(1).getPrice(), 0.001);
        assertEquals(4500000.0, list.get(2).getPrice(), 0.001);
    }

    @Test
    public void testMarketInsightsCampusLabelsAreDynamic() {
        final MarketInsights[] holder = new MarketInsights[1];

        repository.getMarketInsights("HUST", "1km", new MarketRepository.Callback<MarketInsights>() {
            @Override
            public void onSuccess(MarketInsights result) { holder[0] = result; }
            @Override
            public void onError(String errorMessage) {}
        });

        assertNotNull(holder[0]);
        assertTrue(holder[0].getSurveyLocation().contains("Bách Khoa"));
        assertEquals("1km", holder[0].getRadiusText());

        repository.getMarketInsights("FTU", "500m", new MarketRepository.Callback<MarketInsights>() {
            @Override
            public void onSuccess(MarketInsights result) { holder[0] = result; }
            @Override
            public void onError(String errorMessage) {}
        });

        assertNotNull(holder[0]);
        assertTrue(holder[0].getSurveyLocation().contains("Ngoại Thương"));
        assertEquals("500m", holder[0].getRadiusText());
    }

    @Test
    public void testUpdateRoomPriceRejectsWithoutOwnerRoom() {
        AtomicBoolean errorReceived = new AtomicBoolean(false);
        repository.updateRoomPrice("P.201", 3450000.0, new MarketRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {}
            @Override
            public void onError(String errorMessage) {
                errorReceived.set(errorMessage != null && !errorMessage.isEmpty());
            }
        });

        assertTrue("Không được phép cập nhật giá khi không tìm thấy đúng phòng chính chủ của tài khoản hiện tại", errorReceived.get());
    }

    @Test
    public void testNullCallbackSafetyInMarketRepository() {
        repository.getMarketInsights("HUBT", null);
        repository.getMarketInsights("HUST", "1km", null);
        repository.getMarketCompetitorRooms("all", null);
        repository.getMarketCompetitorRooms("FTU", "studio", null);
        repository.applySuggestedPrice("P.201", 3200000.0, null);
        repository.updateRoomPrice("P.201", 3300000.0, null);
        repository.clearSessionCache();

        assertTrue(true);
    }
}
