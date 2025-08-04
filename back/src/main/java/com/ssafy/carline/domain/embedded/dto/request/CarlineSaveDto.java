package com.ssafy.carline.domain.embedded.dto.request;

import java.time.LocalDateTime;

public record CarlineSaveDto(
        Long lineImageId,
        Long sectionId,
        String category,
        Double latitude,
        Double longitude,
        Double dmgPerc,
        LocalDateTime foundAt,
        String province,
        String city,
        String district
) {
    public static CarlineSaveDto toDto(Long lineImageId, Long sectionId, String category, Double latitude, Double longitude, Double dmgPerc, AddressDto dto) {
        return new CarlineSaveDto(
                lineImageId,
                sectionId,
                category,
                latitude,
                longitude,
                dmgPerc,
                LocalDateTime.now(),
                dto.province(),
                dto.city(),
                dto.district()
        );
    }
}