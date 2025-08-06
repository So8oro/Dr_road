package com.ssafy.carline.dataLookup.service;

import com.ssafy.carline.dataLookup.dto.request.PeriodStatRequestDto;
import com.ssafy.carline.dataLookup.dto.response.PeriodStatResponseDto;
import com.ssafy.carline.dataLookup.repository.PeriodStatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PeriodStatService {

    private final PeriodStatRepository periodStatRepository;
    public List<PeriodStatResponseDto> getPeriodStat(PeriodStatRequestDto periodStatRequestDto) {
        return periodStatRepository.findStat(
                periodStatRequestDto.locType(),
                periodStatRequestDto.location(),
                periodStatRequestDto.startDate(),
                periodStatRequestDto.endDate()
        );
    }
}
