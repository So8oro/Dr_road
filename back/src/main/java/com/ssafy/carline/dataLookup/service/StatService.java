package com.ssafy.carline.dataLookup.service;

import com.ssafy.carline.dataLookup.dto.request.*;
import com.ssafy.carline.dataLookup.dto.response.*;
import com.ssafy.carline.dataLookup.repository.*;
import com.ssafy.carline.embedded.entity.CategoryType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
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

    List<CategoryType> allCategories = List.of(CategoryType.values());

    public List<DailyStatResponseDto> getDailyStat(DailyStatRequestDto dto) {
        List<DailyStatResponseDto> result = dailyStatRepository.findStat(
                dto.locType(), dto.location(), dto.startDate(), dto.endDate());
        log.debug("[getDailyStat] locType={}, location={}, startDate={}, endDate={} -> 결과 건수: {}",
                dto.locType(), dto.location(), dto.startDate(), dto.endDate(), result.size());
        return result;
    }

    public LocalStatResponseDto getLocalStat(LocalStatRequestDto dto) {
        LocalStatResponseDto result = localStatRepository.findStat(dto.locType(), dto.location());
        log.debug("[getRegionalStat] locType={}, location={}",
                dto.locType(), dto.location());
        return result;
    }

    public List<PeriodStatResponseDto> getPeriodStat(PeriodStatRequestDto dto) {
        List<PeriodStatResponseDto> result = periodStatRepository.findStat(
                dto.locType(), dto.location(), dto.startDate(), dto.endDate());
        log.debug("[getPeriodStat] locType={}, location={}, startDate={}, endDate={} -> 결과 건수: {}",
                dto.locType(), dto.location(), dto.startDate(), dto.endDate(), result.size());
        return result;
    }

    public List<RegionalStatResponseDto> getRegionalStat(RegionalStatRequestDto dto) {
        List<RegionalStatDto> result = regionalStatRepository.findStat(
                dto.locType(), dto.location(), dto.status(), dto.startDate(), dto.endDate());

        Map<String, List<RegionalStatDto>> groupedByRegion = result.stream()
                .collect(Collectors.groupingBy(RegionalStatDto::getRegion));

        return groupedByRegion.entrySet().stream()
                .map(entry -> {
                    String region = entry.getKey();
                    List<RegionalStatDto> stats = entry.getValue();

                    Map<String, Integer> categoryCountMap = stats.stream()
                            .collect(Collectors.toMap(
                                    RegionalStatDto::getCategory,
                                    RegionalStatDto::getCount
                            ));

                    List<CategoryDto> categoriesWithCount = allCategories.stream()
                            .map(categoryType -> new CategoryDto(
                                    categoryType.name(),
                                    categoryCountMap.getOrDefault(categoryType.name(), 0)
                            ))
                            .toList();

                    return new RegionalStatResponseDto(region, categoriesWithCount);
                })
                .toList();
    }

    public List<StatusStatResponseDto> getStatusStat(StatusStatRequestDto dto) {
        List<StatusStatDto> result = statusStatRepository.findStat(
                dto.locType(), dto.location(), dto.status(), dto.startDate(), dto.endDate());
        log.debug("[getStatusStat] locType={}, location={}, status={}, startDate={}, endDate={} -> 결과 건수: {}",
                dto.locType(), dto.location(), dto.status(), dto.startDate(), dto.endDate(), result.size());

        Map<String, Double> portionMap = result.stream()
                .collect(Collectors.toMap(
                        StatusStatDto::getCategory,
                        StatusStatDto::getPortion
                ));

        return allCategories.stream()
                .map(cat -> new StatusStatResponseDto(
                        cat.name(),
                        portionMap.getOrDefault(cat.name(), 0.0)
                ))
                .toList();
    }
}