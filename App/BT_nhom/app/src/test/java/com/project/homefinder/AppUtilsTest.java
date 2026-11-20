package com.project.homefinder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.project.homefinder.core.util.AppUtils;

import org.junit.Test;

public class AppUtilsTest {

    @Test
    public void testCalculateDistanceKm_SamePoint_ReturnsZero() {
        double dist = AppUtils.calculateDistanceKm(20.9984, 105.8698, 20.9984, 105.8698);
        assertEquals(0.0, dist, 0.001);
    }

    @Test
    public void testGetNearestUniversity_NearHUBT_ReturnsHUBT() {
        // Tọa độ ngõ 124 Vĩnh Tuy (gần HUBT)
        AppUtils.UniversityInfo info = AppUtils.getNearestUniversity(20.9980, 105.8690);
        assertNotNull(info);
        assertEquals("HUBT", info.getCode());
        assertTrue(info.getDistanceKm() < 0.5);
    }

    @Test
    public void testGetNearestUniversity_NearHUST_ReturnsHUST() {
        // Tọa độ Đại Cồ Việt (gần HUST)
        AppUtils.UniversityInfo info = AppUtils.getNearestUniversity(21.0048, 105.8425);
        assertNotNull(info);
        assertEquals("HUST", info.getCode());
        assertTrue(info.getDistanceKm() < 0.5);
    }
}

