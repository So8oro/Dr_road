package com.ssafy.carline.domain.localstat.service;

import com.ssafy.carline.domain.localstat.dto.LocalStatRequestDto;
import com.ssafy.carline.domain.localstat.dto.LocalStatResponseDto;
import com.ssafy.carline.domain.localstat.repository.LocalStatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LocalStatService {

    private final LocalStatRepository localStatRepository;
    public LocalStatResponseDto getLocalStat(LocalStatRequestDto localStatRequestDto) {
        return localStatRepository.findStat(
            localStatRequestDto.getLocType(),
            localStatRequestDto.getLocation()
        );
    }
}
