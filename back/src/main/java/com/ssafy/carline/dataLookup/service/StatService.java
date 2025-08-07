package com.ssafy.carline.dataLookup.service;

import com.ssafy.carline.dataLookup.dto.request.*;
import com.ssafy.carline.dataLookup.dto.response.*;
import com.ssafy.carline.dataLookup.repository.*;
import com.ssafy.carline.global.exception.CustomException;
import com.ssafy.carline.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j(topic = "StatService")
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatService {

    private final DailyStatRepository dailyStatRepository;
    private final LocalStatRepository localStatRepository;
    private final PeriodStatRepository periodStatRepository;
    private final RegionalStatRepository regionalStatRepository;
    private final StatusStatRepository statusStatRepository;

    public List<DailyStatResponseDto> getDailyStat(DailyStatRequestDto dto) {
        List<DailyStatResponseDto> result = dailyStatRepository.findStat(
                dto.locType(), dto.location(), dto.startDate(), dto.endDate());
        if (result == null || result.isEmpty()) {
            log.warn("[DailyStat] 조회 실패");
            throw new CustomException(ErrorCode.NOT_FOUND_EXCEPTION,
                    "locType: " + dto.locType() +
                            ", location: " + dto.location() +
                            ", startDate: " + dto.startDate() +
                            ", endDate: " + dto.endDate());
        }
        return result;
    }

    public LocalStatResponseDto getLocalStat(LocalStatRequestDto dto) {
        LocalStatResponseDto result = localStatRepository.findStat(dto.locType(), dto.location());
        if (result == null) {
            log.warn("[LocalStat] 조회 실패");
            throw new CustomException(ErrorCode.NOT_FOUND_EXCEPTION,
                    "locType: " + dto.locType() +
                            ", location: " + dto.location());
        }
        return result;
    }

    public List<PeriodStatResponseDto> getPeriodStat(PeriodStatRequestDto dto) {
        List<PeriodStatResponseDto> result = periodStatRepository.findStat(
                dto.locType(), dto.location(), dto.startDate(), dto.endDate());
        if (result == null || result.isEmpty()) {
            log.warn("[PeriodStat] 조회 실패");
            throw new CustomException(ErrorCode.NOT_FOUND_EXCEPTION,
                    "locType: " + dto.locType() +
                            ", location: " + dto.location() +
                            ", startDate: " + dto.startDate() +
                            ", endDate: " + dto.endDate());
        }
        return result;
    }

    public List<RegionalStatResponseDto> getRegionalStat(RegionalStatRequestDto dto) {
        List<RegionalStatDto> result = regionalStatRepository.findStat(
                dto.locType(), dto.location(), dto.status(), dto.startDate(), dto.endDate());
        if (result == null || result.isEmpty()) {
            log.warn("[RegionalStat] 조회 실패");
            throw new CustomException(ErrorCode.NOT_FOUND_EXCEPTION,
                    "locType: " + dto.locType() +
                            ", location: " + dto.location() +
                            ", status: " + dto.status() +
                            ", startDate: " + dto.startDate() +
                            ", endDate: " + dto.endDate());
        }

        return result.stream()
                .collect(Collectors.groupingBy(RegionalStatDto::getLocation))
                .entrySet().stream()
                .map(entry -> new RegionalStatResponseDto(
                        entry.getKey(),
                        entry.getValue().stream()
                                .map(v -> new CategoryDto(v.getCategory(), v.getCount()))
                                .toList()
                ))
                .toList();
    }

    public List<StatusStatResponseDto> getStatusStat(StatusStatRequestDto dto) {
        List<StatusStatResponseDto> result = statusStatRepository.findStat(
                dto.locType(), dto.location(), dto.status(), dto.startDate(), dto.endDate());
        if (result == null || result.isEmpty()) {
            log.warn("[StatusStat] 조회 실패");
            throw new CustomException(ErrorCode.NOT_FOUND_EXCEPTION,
                    "locType: " + dto.locType() +
                            ", location: " + dto.location() +
                            ", status: " + dto.status() +
                            ", startDate: " + dto.startDate() +
                            ", endDate: " + dto.endDate());
        }
        return result;
    }
}