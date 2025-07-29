package com.ssafy.carline.domain.localstat.service;

import com.ssafy.carline.domain.localstat.dto.LocalStatRequestDto;
import com.ssafy.carline.domain.localstat.dto.LocalStatResponseDto;
import org.springframework.stereotype.Service;

@Service
public class LocalStatService {
    public LocalStatResponseDto getLocalStat(LocalStatRequestDto localStatRequestDto) {
        LocalStatResponseDto localStatResponseDto = new LocalStatResponseDto();
        return localStatResponseDto;
    }
}
