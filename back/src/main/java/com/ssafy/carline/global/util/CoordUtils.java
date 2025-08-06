package com.ssafy.carline.global.util;

public class CoordUtils {
    final static double CAMERA_ANGLE = Math.toRadians(45); // tilt
    final static double CAMERA_HEIGHT = 2.0; // meter
    final static double IMAGE_X = 720;
    final static double IMAGE_Y = 480;
    final static double FOV_H = Math.toRadians(90); // 수평 FOV

    /**
     * 내가 힘들게 만들어줬다
     * 픽셀 좌표 (x, y) → 목표 위도/경도 계산 (azimuth 반영)
     *
     * @param azimuth   카메라 방위각 (degrees, 북=0→시계방향 증가)
     * @param longitude 현재 카메라 경도 (degrees)
     * @param latitude  현재 카메라 위도 (degrees)
     * @param x         이미지 내 x 좌표 (0 ~ IMAGE_X-1)
     * @param y         이미지 내 y 좌표 (0 ~ IMAGE_Y-1)
     * @return double[]{목표 위도, 목표 경도}
     */
    public static double[] calcTargetLatLon(int azimuth, double longitude, double latitude, int x, int y) {
        // 방위각 검증
        azimuth = azimuth % 360;

        // 1) 초점거리 계산
        double focal = (IMAGE_X / 2.0) / Math.tan(FOV_H / 2.0);

        // 2) 이미지 중심
        double cx = IMAGE_X / 2.0;
        double cy = IMAGE_Y / 2.0;

        // 3) 센서 오프셋 각도
        double alpha = Math.atan((x - cx) / focal);
        double beta = Math.atan((cy - y) / focal);

        // 4) 지면과 만나는 수직각 φ
        double phi = beta + CAMERA_ANGLE;

        // 5) 카메라-지점 수평거리 D
        double D = CAMERA_HEIGHT / Math.tan(phi);

        // 6) 카메라 yaw (rad) = azimuth + alpha
        double yaw = Math.toRadians(azimuth) + alpha;

        // 7) 북쪽·동쪽 오프셋 (m)
        double northOffset = D * Math.cos(yaw);
        double eastOffset = D * Math.sin(yaw);

        // 8) 위도·경도 오프셋 계산
        double deltaLat = northOffset / 111_320.0;
        double deltaLon = eastOffset / (111_320.0 * Math.cos(Math.toRadians(latitude)));

        // 9) 최종 좌표
        double targetLat = latitude + deltaLat;
        double targetLon = longitude + deltaLon;

        return new double[] { targetLat, targetLon };
    }
}