package com.ssafy.carline.domain.embedded.dto.request;

public record AddressDto(
        String province,
        String city,
        String district
) {
    public static AddressDto of(String province, String city, String district) {
        return new AddressDto(province, city, district);
    }
}
