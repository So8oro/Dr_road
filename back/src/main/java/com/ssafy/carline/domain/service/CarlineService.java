package com.ssafy.carline.domain.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.carline.domain.dto.request.AddressDto;
import com.ssafy.carline.domain.dto.request.BoxDto;
import com.ssafy.carline.domain.dto.request.CarlineSaveDto;
import com.ssafy.carline.domain.dto.request.EmbedRequestDto;
import com.ssafy.carline.global.util.CoordUtils;
import com.ssafy.carline.global.util.SectorUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;

@Slf4j(topic = "CarlineServiceImpl")
@Service
@RequiredArgsConstructor
public class CarlineService {

    private final RedisTemplate<String, String> redisTemplate;
    private final S3Service s3Service;
    private final ObjectMapper objectMapper;
    private final KakaoApi kakaoApi;

    public void receiveCarline(MultipartFile img, EmbedRequestDto requestDto) throws IOException {

        log.info("[차선 데이터 수신] 이미지: {}, box 개수: {}", img.getOriginalFilename(), requestDto.box().size());

        for (BoxDto box : requestDto.box()) {
            double[] centerLatLon = CoordUtils.calcTargetLatLon(
                    requestDto.azimuth(),
                    requestDto.longitude(),
                    requestDto.latitude(),
                    box.x(),
                    box.y()
            );

            double centerLat = centerLatLon[0];
            double centerLon = centerLatLon[1];
            log.info("[BOX 처리] box({},{}) → 위경도({},{})", box.x(), box.y(), centerLat, centerLon);

            // 캐시 키 (DB + 신규 포함 전체 차선 조회/중복 검증용)
            String cacheKey = SectorUtils.getSectorKey(centerLat, centerLon);
            Long sectorId = SectorUtils.sectorKeyToId(cacheKey);

            // 신규 데이터 적재 후보 키
            String newKey = cacheKey.replace("sector:", "sector:new:");

            // 중복 검증 (캐시+신규 적재 후보 전체 set 검사)
            Set<String> cachePoints = redisTemplate.opsForSet().members(cacheKey);
            Set<String> newPoints = redisTemplate.opsForSet().members(newKey);
            log.info("[중복 체크] sectorKey: {}, cachePoints: {}, newPoints: {}", cacheKey, cachePoints.size(), newPoints.size());

            boolean duplicated = false;
            duplicated = isDuplicated(centerLat, centerLon, cachePoints, duplicated);

            // 신규일 경우만 두 키 모두에 저장
            if (!duplicated) {
                log.info("[신규 차선] 위경도: ({},{}), S3 업로드 시도", centerLat, centerLon);
                String imageUrl = s3Service.uploadImage(img);
                log.info("[S3 업로드 성공] 이미지 URL: {}", imageUrl);

                redisTemplate.opsForSet().add(cacheKey, centerLat + "," + centerLon); // 캐시용

                // 실제 차선 중심 좌표로 행정동 추출!
                AddressDto addressDto = kakaoApi.getAddress(centerLat, centerLon);

                String json = objectMapper.writeValueAsString(
                        CarlineSaveDto.toDto(sectorId, box.category(), centerLat, centerLon, requestDto.dmgPerc(), addressDto)
                );

                redisTemplate.opsForSet().add(newKey, json);
                log.info("[Redis 저장 완료] cacheKey={}, newKey={}", cacheKey, newKey);
            }
        }
    }

    private boolean isDuplicated(double centerLat, double centerLon, Set<String> cachePoints, boolean duplicated) {
        for (String latlon : cachePoints) {
            String[] split = latlon.split(",");
            double lat = Double.parseDouble(split[0]);
            double lon = Double.parseDouble(split[1]);
            if (isWithinRange(centerLat, centerLon, lat, lon, 0.001)) {
                log.debug("[중복] 기존 좌표와 100m 이내: ({},{} <-> {},{})", centerLat, centerLon, lat, lon);
                duplicated = true;
                break;
            }
        }
        return duplicated;
    }

    private boolean isWithinRange(double lat1, double lon1, double lat2, double lon2, double range) {
        double dLat = lat1 - lat2;
        double dLon = lon1 - lon2;
        return (dLat * dLat + dLon * dLon) <= (range * range);
    }
}
