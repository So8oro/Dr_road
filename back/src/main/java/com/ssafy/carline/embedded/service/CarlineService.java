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

        // 캐시 키 (DB + 신규 포함 전체 차선 조회/중복 검증용)
        String cacheKey = SectorUtils.getSectorKey(centerLat, centerLon);
        Long sectorId = SectorUtils.sectorKeyToId(cacheKey);
        if (sectorId < 0) {
            throw new CustomException(ErrorCode.SECTOR_OUT_OF_RANGE, "sectorId: " + sectorId);
        }

        // 신규 데이터 적재 후보 키
        String newKey = cacheKey.replace("sector:", "sector:new:");

        // 중복 검증 (캐시+신규 적재 후보 전체 set 검사)
        Set<String> cachePoints = redisTemplate.opsForSet().members(cacheKey);
        Set<String> newPoints = redisTemplate.opsForSet().members(newKey);
        log.info("[중복 체크] sectorKey: {}, cachePoints: {}, newPoints: {}", cacheKey, cachePoints.size(), newPoints.size());

        boolean duplicated = false;
        duplicated = isDuplicated(centerLat, centerLon, cachePoints, duplicated);

        // 신규일 경우만 두 키 모두에 저장
//        if (!duplicated) {
//            log.info("[신규 차선] 위경도: ({},{}), S3 업로드 시도", centerLat, centerLon);
//            String imageUrl = s3Service.uploadImage(img);
//            LineImage lineImage = LineImage.of(imageUrl);
//            lineImageRepository.save(lineImage);
//            log.info("[S3 업로드 성공] 이미지 URL: {}", imageUrl);
//
//            redisTemplate.opsForSet().add(cacheKey, centerLat + "," + centerLon); // 중복체크 캐시용
//
//            // 실제 차선 중심 좌표로 행정동 추출
//            AddressDto addressDto = kakaoApi.getAddress(centerLat, centerLon);
//
//            String json = objectMapper.writeValueAsString(
//                    CarlineSaveDto.toDto(lineImage.getLineImageId(), sectorId, maxDmgPercBox.category(), centerLat, centerLon, maxDmgPercBox.dmgPerc(), addressDto)
//            );
//
//            redisTemplate.opsForSet().add(newKey, json);
//            log.info("[Redis 저장 완료] cacheKey={}, newKey={}", cacheKey, newKey);
//        }

        // 시연 용 코드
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

    private BoxDto maxBox(List<BoxDto> box) {
        int idx = -1;
        double maxDmgPerc = Integer.MIN_VALUE;
        for (int i = 0; i < box.size(); i++) {
            if (box.get(i).dmgPerc() > maxDmgPerc) {
                idx = i;
                maxDmgPerc = box.get(i).dmgPerc();
            }
        }
        return box.get(idx);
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
