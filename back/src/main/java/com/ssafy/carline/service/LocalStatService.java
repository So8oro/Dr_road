package com.ssafy.carline.service;

import com.ssafy.carline.dto.request.LocalStatRequestDto;
import com.ssafy.carline.dto.response.LocalStatResponseDto;
import com.ssafy.carline.repository.LocalStatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LocalStatService {

    private final LocalStatRepository localStatRepository;
    public LocalStatResponseDto getLocalStat(LocalStatRequestDto localStatRequestDto) {
        return localStatRepository.findStat(
            localStatRequestDto.locType(),
            localStatRequestDto.location()
        );
    }
}
