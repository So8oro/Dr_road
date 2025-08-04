package com.ssafy.carline.global.util;

public class SectorUtils {

    private static final double SECTOR_SIZE = 0.005;
    private static final double MIN_LATITUDE = 37.43;
    private static final double MAX_LATITUDE = 37.83;
    private static final double MIN_LONGITUDE = 126.83;
    private static final double MAX_LONGITUDE = 127.33;

    private static final int ROW_COUNT = (int) Math.ceil((MAX_LATITUDE - MIN_LATITUDE) / SECTOR_SIZE);
    private static final int COL_COUNT = (int) Math.ceil((MAX_LONGITUDE - MIN_LONGITUDE) / SECTOR_SIZE);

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

    public static long sectorKeyToId(String sectorKey) {
        if (sectorKey == null || !sectorKey.startsWith("sector:")) {
            throw new IllegalArgumentException("Invalid sectorKey: " + sectorKey);
        }
        String[] split = sectorKey.split(":");
        if (split.length != 3) throw new IllegalArgumentException("Invalid sectorKey: " + sectorKey);

        double lat = Double.parseDouble(split[1]);
        double lon = Double.parseDouble(split[2]);
        int row = (int) ((lat - MIN_LATITUDE) / SECTOR_SIZE);
        int col = (int) ((lon - MIN_LONGITUDE) / SECTOR_SIZE);
        return (long) row * COL_COUNT + col;
    }

}
