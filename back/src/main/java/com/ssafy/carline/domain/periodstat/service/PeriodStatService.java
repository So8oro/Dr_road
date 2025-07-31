package com.ssafy.carline.domain.periodstat.service;

import com.ssafy.carline.domain.periodstat.dto.PeriodStatRequestDto;
import com.ssafy.carline.domain.periodstat.dto.PeriodStatResponseDto;
import com.ssafy.carline.domain.periodstat.repository.PeriodStatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PeriodStatService {

    private final PeriodStatRepository periodStatRepository;
    public List<PeriodStatResponseDto> getPeriodStat(PeriodStatRequestDto periodStatRequestDto) {
        return periodStatRepository.findStat(
                periodStatRequestDto.getLocType(),
                periodStatRequestDto.getLocation(),
                periodStatRequestDto.getStatus(),
                periodStatRequestDto.getStartDate(),
                periodStatRequestDto.getEndDate()
        );
    }
}
