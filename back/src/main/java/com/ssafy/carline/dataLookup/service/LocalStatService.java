package com.ssafy.carline.dataLookup.service;

import com.ssafy.carline.dataLookup.dto.request.LocalStatRequestDto;
import com.ssafy.carline.dataLookup.dto.response.LocalStatResponseDto;
import com.ssafy.carline.dataLookup.repository.LocalStatRepository;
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
