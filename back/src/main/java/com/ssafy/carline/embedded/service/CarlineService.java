package com.ssafy.carline.embedded.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.carline.embedded.dto.request.AddressDto;
import com.ssafy.carline.embedded.dto.request.BoxDto;
import com.ssafy.carline.embedded.dto.request.CarlineSaveDto;
import com.ssafy.carline.embedded.dto.request.EmbedRequestDto;
import com.ssafy.carline.embedded.entity.LineImage;
import com.ssafy.carline.embedded.repository.LineImageRepository;
import com.ssafy.carline.global.exception.CustomException;
import com.ssafy.carline.global.exception.ErrorCode;
import com.ssafy.carline.global.util.CoordUtils;
import com.ssafy.carline.global.util.SectorUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Set;

@Slf4j(topic = "CarlineServiceImpl")
@Service
@RequiredArgsConstructor
public class CarlineService {

    private final RedisTemplate<String, String> redisTemplate;
    private final S3Service s3Service;
    private final ObjectMapper objectMapper;
    private final KakaoApi kakaoApi;
    private final LineImageRepository lineImageRepository;

    private static final double SECTOR_DEG = 0.005d; // 0.005 degrees ≈ 500m cell

    @Transactional
    public void receiveCarline(MultipartFile img, EmbedRequestDto requestDto) throws IOException {

//        // 이미지 유무
//        if (img == null || img.isEmpty()) {
//            throw new CustomException(ErrorCode.INVALID_IMAGE_EXCEPTION);
//        }
//        // 이미지 타입 체크 (jpg/png/gif 등)
//        String contentType = img.getContentType();
//        if (!contentType.equals("image/jpeg") && !contentType.equals("image/png")) {
//            throw new CustomException(ErrorCode.UNSUPPORTED_IMAGE_TYPE_EXCEPTION);
//        }
//        // 이미지 용량 체크 (예: 5MB 이하)
//        long maxSize = 5 * 1024 * 1024;
//        if (img.getSize() > maxSize) {
//            throw new CustomException(ErrorCode.IMAGE_TOO_LARGE_EXCEPTION);
//        }

        log.info("[차선 데이터 수신] 이미지 이름: {}, box 개수: {}", img.getOriginalFilename(), requestDto.box().size());
        BoxDto maxDmgPercBox = maxBox(requestDto.box());
        log.info("최대 훼손된 카테고리: {}, 정도 {}", maxDmgPercBox.category(), maxDmgPercBox.dmgPerc());

        double[] centerLatLon = CoordUtils.calcTargetLatLon(
                requestDto.azimuth(),
                requestDto.longitude(),
                requestDto.latitude(),
                maxDmgPercBox.x(),
                maxDmgPercBox.y()
        );

        double centerLat = centerLatLon[0];
        double centerLon = centerLatLon[1];
        log.info("BOX 픽셀좌표처리({},{}) → 위경도({},{})", maxDmgPercBox.x(), maxDmgPercBox.y(), centerLat, centerLon);

        // 현재 좌표가 속하는 대표 섹터 키
        String cacheKey = SectorUtils.getSectorKey(centerLat, centerLon);
        long sectorId = SectorUtils.sectorKeyToId(cacheKey);
        if (sectorId < 0) {
            throw new CustomException(ErrorCode.SECTOR_OUT_OF_RANGE, "sectorId: " + sectorId);
        }
        String newKey = cacheKey.replace("sector:", "sector:new:");

        // 1) 반경 100m 내 "모든" 섹터를 계산
        List<String> sectorKeysIn100m = getSectorKeysWithinRadius(centerLat, centerLon, 100);

        // 2) 각 섹터의 기존/신규 후보 좌표를 모두 모아 중복 검사 풀을 구성
        java.util.Set<String> allNearbyPoints = new java.util.HashSet<>();
        int loadedCacheSets = 0;
        int loadedNewSets = 0;
        for (String k : sectorKeysIn100m) {
            Set<String> s1 = redisTemplate.opsForSet().members(k);
            if (s1 != null && !s1.isEmpty()) {
                allNearbyPoints.addAll(s1);
                loadedCacheSets += s1.size();
            }
            String nk = k.replace("sector:", "sector:new:");
            Set<String> s2 = redisTemplate.opsForSet().members(nk);
            if (s2 != null && !s2.isEmpty()) {
                allNearbyPoints.addAll(s2);
                loadedNewSets += s2.size();
            }

            // (선택) 섹터 캐시가 비어있다면 DB에서 워밍업할 수 있음
            // warmUpSectorIfEmpty(k);
        }
        log.info("[중복 체크 준비] 반경100m 섹터수={}, cache 합계={}, new 합계={}, 총 비교대상={}",
                sectorKeysIn100m.size(), loadedCacheSets, loadedNewSets, allNearbyPoints.size());

        // 3) 수신 좌표가 반경 10m 내에 이미 존재하는지 검사 (미터 단위의 정확한 거리 계산)
        boolean duplicated = isDuplicatedWithinMeters(centerLat, centerLon, allNearbyPoints);

        // 신규일 경우만 두 키 모두에 저장
        if (!duplicated) {
            log.info("[신규 차선] 위경도: ({},{}), S3 업로드 시도", centerLat, centerLon);
            String imageUrl = s3Service.uploadImage(img);
            LineImage lineImage = LineImage.of(imageUrl);
            lineImageRepository.save(lineImage);
            log.info("[S3 업로드 성공] 이미지 URL: {}", imageUrl);

            redisTemplate.opsForSet().add(cacheKey, centerLat + "," + centerLon); // 중복체크 캐시용

            // 실제 차선 중심 좌표로 행정동 추출
            AddressDto addressDto = kakaoApi.getAddress(centerLat, centerLon);

            String json = objectMapper.writeValueAsString(
                    CarlineSaveDto.toDto(lineImage.getLineImageId(), sectorId, maxDmgPercBox.category(), centerLat, centerLon, maxDmgPercBox.dmgPerc(), addressDto)
            );

            redisTemplate.opsForSet().add(newKey, json);
            log.info("[Redis 저장 완료] cacheKey={}, newKey={}", cacheKey, newKey);
        }
    }

    private BoxDto maxBox(List<BoxDto> box) {
        int idx = -1;
        double maxDmgPerc = Integer.MIN_VALUE;
        for (int i = 0; i < box.size(); i++) {
            if (box.get(i).dmgPerc() > maxDmgPerc) {
                idx = i;
                maxDmgPerc = box.get(i).dmgPerc();
            }
        }
        log.info("최대 훼손도!!!!!!: {}", maxDmgPerc);
        return box.get(idx);
    }

    /**
     * 반경 radiusMeters 내에 걸치는 모든 섹터 키를 계산한다.
     * 셀 크기는 0.005도(약 500m)로 가정한다.
     */
    private List<String> getSectorKeysWithinRadius(double centerLat, double centerLon, double radiusMeters) {
        double dLat = radiusMeters / 111_000d;
        double dLon = radiusMeters / (111_000d * Math.cos(Math.toRadians(centerLat)));

        double minLat = centerLat - dLat;
        double maxLat = centerLat + dLat;
        double minLon = centerLon - dLon;
        double maxLon = centerLon + dLon;

        int latIdxMin = (int) Math.floor(minLat / SECTOR_DEG);
        int latIdxMax = (int) Math.floor(maxLat / SECTOR_DEG);
        int lonIdxMin = (int) Math.floor(minLon / SECTOR_DEG);
        int lonIdxMax = (int) Math.floor(maxLon / SECTOR_DEG);

        java.util.Set<String> keys = new java.util.HashSet<>();
        for (int i = latIdxMin; i <= latIdxMax; i++) {
            for (int j = lonIdxMin; j <= lonIdxMax; j++) {
                double latSample = i * SECTOR_DEG + 1e-9; // 경계 이슈 방지용 미소 오프셋
                double lonSample = j * SECTOR_DEG + 1e-9;
                String key = SectorUtils.getSectorKey(latSample, lonSample);
                keys.add(key);
            }
        }
        return new java.util.ArrayList<>(keys);
    }

    private boolean isDuplicatedWithinMeters(double centerLat, double centerLon, Set<String> points) {
        if (points == null || points.isEmpty()) return false;
        for (String latlon : points) {
            // 신규 적재 후보(JSON)와 캐시 좌표("lat,lon")가 섞여 있으므로 유형 분기
            if (latlon.indexOf('{') == 0) {
                // newKey에 저장된 JSON일 가능성: "..., \"latitude\": 37.x, \"longitude\": 127.x ..."
                try {
                    com.fasterxml.jackson.databind.JsonNode node = objectMapper.readTree(latlon);
                    double lat = node.path("latitude").asDouble(Double.NaN);
                    double lon = node.path("longitude").asDouble(Double.NaN);
                    if (!Double.isNaN(lat) && !Double.isNaN(lon)) {
                        if (haversineDistanceMeters(centerLat, centerLon, lat, lon) <= 10.0) {
                            log.debug("[중복] 기존 좌표와 {}m 이내(JSON): ({},{}) <-> ({},{})", 10.0, centerLat, centerLon, lat, lon);
                            return true;
                        }
                    }
                } catch (Exception ignore) {
                    // 파싱 실패 시 무시하고 다음 항목 검사
                }
            } else {
                // 캐시 좌표 "lat,lon"
                String[] split = latlon.split(",");
                if (split.length != 2) continue;
                double lat = Double.parseDouble(split[0]);
                double lon = Double.parseDouble(split[1]);
                if (haversineDistanceMeters(centerLat, centerLon, lat, lon) <= 10.0) {
                    log.debug("[중복] 기존 좌표와 {}m 이내: ({},{}) <-> ({},{})", 10.0, centerLat, centerLon, lat, lon);
                    return true;
                }
            }
        }
        return false;
    }

    private double haversineDistanceMeters(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371000.0; // meters
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
