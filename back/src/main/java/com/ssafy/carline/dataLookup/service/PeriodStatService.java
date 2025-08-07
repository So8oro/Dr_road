package com.ssafy.carline.dataLookup.service;

import com.ssafy.carline.dataLookup.dto.request.PeriodStatRequestDto;
import com.ssafy.carline.dataLookup.dto.response.PeriodStatResponseDto;
import com.ssafy.carline.dataLookup.repository.PeriodStatRepository;
import com.ssafy.carline.global.exception.CustomException;
import com.ssafy.carline.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j(topic = "PeriodStatService")
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PeriodStatService {

    private final PeriodStatRepository periodStatRepository;
    public List<PeriodStatResponseDto> getPeriodStat(PeriodStatRequestDto periodStatRequestDto) {
        List<PeriodStatResponseDto> result = periodStatRepository.findStat(
                periodStatRequestDto.locType(),
                periodStatRequestDto.location(),
                periodStatRequestDto.startDate(),
                periodStatRequestDto.endDate()
        );
        if (result == null || result.isEmpty()) {
            log.warn("[PeriodStat] 조회 실패");
            throw new CustomException(ErrorCode.NOT_FOUND_EXCEPTION,
                    "locType : " + periodStatRequestDto.locType() +
                    "location : " + periodStatRequestDto.location() +
                    "startDate : " + periodStatRequestDto.startDate() +
                    "endDate : " + periodStatRequestDto.endDate()
            );
        }
        return result;
    }
}
