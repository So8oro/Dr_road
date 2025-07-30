package com.ssafy.carline.domain.embedded.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.carline.domain.embedded.dto.request.CarlineSaveDto;
import com.ssafy.carline.domain.embedded.entity.Carline;
import com.ssafy.carline.domain.embedded.entity.LineImage;
import com.ssafy.carline.domain.embedded.repository.CarlineRepository;
import com.ssafy.carline.domain.embedded.repository.LineImageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        log.info("[Scheduling] 신규 차선 데이터 DB 적재 배치 시작");
        Set<String> newKeys = redisTemplate.keys("sector:new:*");
        if (newKeys == null || newKeys.isEmpty()) {
            log.info("[Scheduling] 신규 데이터 없음, 작업 종료");
            return;
        }

        int total = 0, success = 0, fail = 0;

        for (String newKey : newKeys) {
            Set<String> newPoints = redisTemplate.opsForSet().members(newKey);
            if (newPoints == null || newPoints.isEmpty()) continue;

            for (String json : newPoints) {
                total++;
                try {
                    // JSON → DTO 역직렬화
                    CarlineSaveDto dto = objectMapper.readValue(json, CarlineSaveDto.class);

                    Optional<LineImage> lineImage = lineImageRepository.findById(dto.lineImageId());
                    if (lineImage.isEmpty()) {
                        throw new IllegalArgumentException("에러");
                    }

                    Carline carline = Carline.of(lineImage.get(), dto.sectionId(), dto.category(), dto.latitude(), dto.longitude(), dto.dmgPerc(), dto.province(), dto.city(), dto.district());
                    carlineRepository.save(carline);

                    // 저장 성공한 데이터는 set에서 삭제
                    redisTemplate.opsForSet().remove(newKey, json);
                    success++;
                } catch (Exception e) {
                    log.error("[Scheduling] DB 저장 실패 json={}, error={}", json, e.getMessage(), e);
                    fail++;
                }
            }

            // set이 비었으면 key도 삭제
            if (redisTemplate.opsForSet().size(newKey) == 0) {
                redisTemplate.delete(newKey);
            }
        }
        log.info("[Scheduling] 총:{}건, 성공:{}건, 실패:{}건", total, success, fail);
    }
}
