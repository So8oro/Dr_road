package com.ssafy.carline.dataLookup.service;

import com.ssafy.carline.dataLookup.dto.request.LocalStatRequestDto;
import com.ssafy.carline.dataLookup.dto.response.LocalStatResponseDto;
import com.ssafy.carline.dataLookup.repository.LocalStatRepository;
import com.ssafy.carline.global.exception.CustomException;
import com.ssafy.carline.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j(topic = "LocalStatService")
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LocalStatService {

    private final LocalStatRepository localStatRepository;
    public LocalStatResponseDto getLocalStat(LocalStatRequestDto localStatRequestDto) {
        LocalStatResponseDto result = localStatRepository.findStat(
            localStatRequestDto.locType(),
            localStatRequestDto.location()
        );
        if (result == null) {
            log.warn("[LocalStat] 조회 실패");
            throw new CustomException(ErrorCode.NOT_FOUND_EXCEPTION,
                    "locType : " + localStatRequestDto.locType() +
                    "location : " + localStatRequestDto.location()
            );
        }
        return result;
    }
}
