package com.ssafy.carline.embedded.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.carline.embedded.dto.request.CarlineSaveDto;
import com.ssafy.carline.embedded.entity.Carline;
import com.ssafy.carline.embedded.entity.LineImage;
import com.ssafy.carline.embedded.repository.CarlineRepository;
import com.ssafy.carline.embedded.repository.LineImageRepository;
import com.ssafy.carline.global.exception.CustomException;
import com.ssafy.carline.global.exception.ErrorCode;
import com.ssafy.carline.global.util.SectorUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Slf4j(topic = "SchedulingService")
@Service
@RequiredArgsConstructor
public class SchedulingService {

    private final RedisTemplate<String, String> redisTemplate;
    private final CarlineRepository carlineRepository;
    private final LineImageRepository lineImageRepository;
    private final ObjectMapper objectMapper;

    // 5분마다 실행
//    @Scheduled(cron = "0 */1 * * * *")
    @Scheduled(fixedRate = 10000) // 10초마다 실행
    @Transactional
    public void saveNewCarlineToDBBatch() {
        log.info("[Batch] 시작");
        Set<String> newKeys = redisTemplate.keys("sector:new:*");
        if (newKeys.isEmpty()) {
            log.info("[Batch] 신규 데이터 없음 → 종료");
            return;
        }

        int total = 0, success = 0, fail = 0;

        for (String newKey : newKeys) {
            Set<String> newPoints = redisTemplate.opsForSet().members(newKey);
            if (newPoints.isEmpty()) {
                continue;
            }

            for (String json : newPoints) {
                total++;
                try {
                    persistOne(json);

                    // 저장 성공한 데이터는 set에서 삭제
                    redisTemplate.opsForSet().remove(newKey, json);
                    success++;
                } catch (Exception e) {
                    log.error("[Batch] 저장 실패 key={} json={}", newKey, json, e);
                    fail++;
                }
            }

            // set이 비었으면 key도 삭제
            if (redisTemplate.opsForSet().size(newKey) == 0) {
                redisTemplate.delete(newKey);
            }
        }
        log.info("[Batch] 종료 | total:{} success:{} fail:{}", total, success, fail);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected void persistOne(String json) throws IOException {
        // JSON → DTO
        CarlineSaveDto dto = objectMapper.readValue(json, CarlineSaveDto.class);

        // LineImage 존재 여부
        Optional<LineImage> lineImage = lineImageRepository.findById(dto.lineImageId());
        if (lineImage.isEmpty()) {
            log.warn("[Batch] LineImage 찾을 수 없음 id={}", dto.lineImageId());
            throw new CustomException(ErrorCode.NOT_FOUND_EXCEPTION,
                    "lineImageId : " + dto.lineImageId() +
                            "sectionId : " + dto.sectionId() +
                            "sectorKey : " + SectorUtils.getSectorKey(dto.latitude(), dto.longitude()));
        }

        Carline carline = Carline.of(lineImage.get()
                , dto.sectionId()
                , dto.category()
                , dto.latitude()
                , dto.longitude()
                , dto.dmgPerc()
                , dto.province()
                , dto.city()
                , dto.district());

        carlineRepository.save(carline);
        log.debug("[Batch] 저장 완료 id={}", carline.getCarlineId());
    }
}


