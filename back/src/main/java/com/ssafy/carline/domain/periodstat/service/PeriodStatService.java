package com.ssafy.carline.domain.periodstat.service;

import com.ssafy.carline.domain.periodstat.dto.PeriodStatRequestDto;
import com.ssafy.carline.domain.periodstat.dto.PeriodStatResponseDto;
import org.springframework.stereotype.Service;

@Service
public class PeriodStatService {
    public PeriodStatResponseDto getPeriodStat(PeriodStatRequestDto periodStatRequestDto) {
        PeriodStatResponseDto periodStatResponseDto = new PeriodStatResponseDto();
        return periodStatResponseDto;
    }
}
