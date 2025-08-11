package com.ssafy.carline.embedded.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.carline.dataLookup.dto.response.LocationDto;
import com.ssafy.carline.embedded.dto.request.AddressDto;
import com.ssafy.carline.global.exception.CustomException;
import com.ssafy.carline.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Optional;

@Slf4j(topic = "KakaoApi")
@Service
@RequiredArgsConstructor
public class KakaoApi {

    @Value("${KAKAOMAP_API_KEY}")
    private String KAKAO_API_KEY;
    private final ObjectMapper objectMapper;

    public AddressDto getAddress(Double latitude, Double longitude) {
        if (longitude == null || latitude == null) {
            log.warn("[KakaoApi] 좌표값이 null입니다. latitude={}, longitude={}", latitude, longitude);
            throw new IllegalArgumentException("좌표값이 null입니다.");
        }
        WebClient webClient = WebClient.builder()
                .baseUrl("https://dapi.kakao.com")
                .defaultHeader("Authorization", "KakaoAK " + KAKAO_API_KEY)
                .build();

        String response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v2/local/geo/coord2regioncode.json")
                        .queryParam("x", longitude)
                        .queryParam("y", latitude)
                        .build())
                .retrieve()
                .bodyToMono(String.class)
                .block();

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode documents = root.path("documents");

            if (documents.isEmpty() || documents.get(0) == null) {
                log.warn("[KakaoApi] documents 응답이 비어있습니다. 위도: {}, 경도: {}", latitude, longitude);
                throw new CustomException(ErrorCode.KAKAO_API_ERROR, "카카오 API 응답이 비어있음");
            }

            JsonNode firstDoc = documents.get(0);

            String province = firstDoc.path("region_1depth_name").asText();
            String city = firstDoc.path("region_2depth_name").asText();
            String district = firstDoc.path("region_3depth_name").asText();

            log.info("[KakaoApi] 카카오 API 호출 성공 (province: {}, city: {}, district: {})", province, city, district);
            return AddressDto.of(province, city, district);
        } catch (Exception e) {
            log.error("[KakaoApi] 응답 파싱 실패: {}", e.getMessage(), e);
            throw new CustomException(ErrorCode.KAKAO_API_ERROR, "카카오 주소 응답 파싱 실패: " + e.getMessage());
        }
    }

    public LocationDto getCoordinatesByCity(String cityName) {
        if (cityName == null || cityName.isBlank()) {
            log.warn("[KakaoApi] cityName이 비어있거나 null입니다.");
            throw new IllegalArgumentException("cityName이 비어있거나 null입니다.");
        }

        WebClient webClient = WebClient.builder()
                .baseUrl("https://dapi.kakao.com")
                .defaultHeader("Authorization", "KakaoAK " + KAKAO_API_KEY)
                .build();

        String response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v2/local/search/address.json")
                        .queryParam("query", cityName)
                        .build())
                .retrieve()
                .bodyToMono(String.class)
                .block();

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode documents = root.path("documents");

            if (documents.isEmpty() || documents.get(0) == null) {
                log.warn("[KakaoApi] documents 응답이 비어있습니다. cityName: {}", cityName);
                throw new CustomException(ErrorCode.KAKAO_API_ERROR, "카카오 API 응답이 비어있음");
            }

            JsonNode firstDoc = documents.get(0);
            JsonNode address = firstDoc.path("address");

            if (address.isMissingNode()) {
                log.warn("[KakaoApi] address 노드가 존재하지 않습니다. cityName: {}", cityName);
                throw new CustomException(ErrorCode.KAKAO_API_ERROR, "카카오 API address 정보 누락");
            }

            double latitude = Double.parseDouble(address.path("y").asText());
            double longitude = Double.parseDouble(address.path("x").asText());

            log.info("[KakaoApi] 카카오 API 호출 성공 (cityName: {}, latitude: {}, longitude: {})",
                    cityName, latitude, longitude);

            return new LocationDto(latitude, longitude);

        } catch (Exception e) {
            log.error("[KakaoApi] 응답 파싱 실패: {}", e.getMessage(), e);
            throw new CustomException(ErrorCode.KAKAO_API_ERROR, "카카오 좌표 응답 파싱 실패: " + e.getMessage());
        }
    }

}
