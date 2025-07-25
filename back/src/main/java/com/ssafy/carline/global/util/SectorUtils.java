package com.ssafy.carline.global.util;

public class SectorUtils {

    private static final double SECTOR_SIZE = 0.005;
    private static final double MIN_LATITUDE = 37.43;
    private static final double MIN_LONGITUDE = 126.83;

    public static String getSectorKey(double latitude, double longitude) {
        double sectorLat = getSectorLat(latitude);
        double sectorLon = getSectorLon(longitude);
        return String.format("sector:%.3f:%.3f", sectorLat, sectorLon);
    }

    private static double getSectorLat(double latitude) {
        return Math.floor((latitude - MIN_LATITUDE) / SECTOR_SIZE) * SECTOR_SIZE + MIN_LATITUDE;
    }

    private static double getSectorLon(double longitude) {
        return Math.floor((longitude - MIN_LONGITUDE) / SECTOR_SIZE) * SECTOR_SIZE + MIN_LONGITUDE;
    }

}
