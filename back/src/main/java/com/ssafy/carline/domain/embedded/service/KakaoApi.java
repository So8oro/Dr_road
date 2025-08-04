package com.ssafy.carline.domain.embedded.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.carline.domain.embedded.dto.request.AddressDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j(topic = "KakaoApi")
@Service
@RequiredArgsConstructor
public class KakaoApi {

    @Value("${KAKAOMAP_API_KEY}")
    private String KAKAO_API_KEY;
    private final ObjectMapper objectMapper;

    public AddressDto getAddress(Double latitude, Double longitude) throws JsonProcessingException {
        if (longitude == null || latitude == null) {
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
                return null;
            }

            JsonNode firstDoc = documents.get(0);

            String province = firstDoc.path("region_1depth_name").asText();
            String city = firstDoc.path("region_2depth_name").asText();
            String district = firstDoc.path("region_3depth_name").asText();

            log.info("카카오 API 호출 성공");
            return AddressDto.of(province, city, district);
        } catch (Exception e) {
            log.error("[KakaoApi] 응답 파싱 중 예외 발생: {}", e.getMessage(), e);
            throw new RuntimeException("카카오 주소 응답 파싱 실패", e);
        }
    }

}
