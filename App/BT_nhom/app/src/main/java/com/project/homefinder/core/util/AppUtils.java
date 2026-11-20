package com.project.homefinder.core.util;

import java.util.Locale;

public class AppUtils {

    public static class UniversityInfo {
        private final String code;
        private final String name;
        private final double distanceKm;
        private final String distanceFormatted;

        public UniversityInfo(String code, String name, double distanceKm, String distanceFormatted) {
            this.code = code;
            this.name = name;
            this.distanceKm = distanceKm;
            this.distanceFormatted = distanceFormatted;
        }

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        public double getDistanceKm() {
            return distanceKm;
        }

        public String getDistanceFormatted() {
            return distanceFormatted;
        }
    }

    /**
     * Tính khoảng cách đường chim bay giữa 2 tọa độ (Haversine formula) tính theo km.
     */
    public static double calculateDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Bán kính Trái Đất (km)
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    /**
     * Tự động quét và tìm trường Đại học gần nhất với tọa độ cho trước.
     */
    public static UniversityInfo getNearestUniversity(double lat, double lon) {
        // Tọa độ các trường ĐH trọng điểm quanh khu vực Hà Nội
        Object[][] universities = {
                {"HUBT", "ĐH Kinh doanh & Công nghệ (HUBT)", 20.9984, 105.8698},
                {"HUST", "ĐH Bách Khoa Hà Nội (HUST)", 21.0050, 105.8430},
                {"NEU", "ĐH Kinh tế Quốc dân (NEU)", 20.9970, 105.8420},
                {"HOU", "Viện ĐH Mở Hà Nội (HOU)", 21.0035, 105.8580}
        };

        String bestCode = "HUBT";
        String bestName = "ĐH Kinh doanh & Công nghệ (HUBT)";
        double minDistance = Double.MAX_VALUE;

        for (Object[] uni : universities) {
            String code = (String) uni[0];
            String name = (String) uni[1];
            double uLat = (double) uni[2];
            double uLon = (double) uni[3];

            double dist = calculateDistanceKm(lat, lon, uLat, uLon);
            if (dist < minDistance) {
                minDistance = dist;
                bestCode = code;
                bestName = name;
            }
        }

        String formatted;
        if (minDistance < 0.8) {
            int meters = Math.max(100, (int) (minDistance * 1000));
            int walkMinutes = Math.max(2, (int) Math.round(meters / 80.0));
            formatted = String.format(Locale.getDefault(), "Khoảng cách ~%dm (%d phút đi bộ)", meters, walkMinutes);
        } else {
            int rideMinutes = Math.max(3, (int) Math.round(minDistance * 3.5));
            formatted = String.format(Locale.getDefault(), "Khoảng cách ~%.1fkm (%d phút xe máy)", minDistance, rideMinutes);
        }

        return new UniversityInfo(bestCode, bestName, minDistance, formatted);
    }
}

