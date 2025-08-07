package com.ssafy.carline.embedded.controller;

import com.ssafy.carline.embedded.dto.request.EmbedRequestDto;
import com.ssafy.carline.embedded.service.CarlineService;
import com.ssafy.carline.global.exception.CustomException;
import com.ssafy.carline.global.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Tag(name = "Embedded", description = "임베디드 API 컨트롤러")
@Slf4j(topic = "EmbeddedController")
@RestController
@RequiredArgsConstructor
public class EmbeddedController {

    private final CarlineService carlineService;

    @Operation(summary = "메인 브라우저 API", description = "사용하지 않는 API 호출입니다.")
    @GetMapping("/")
    public ResponseEntity<?> notFoundApi () {
        throw new CustomException(ErrorCode.NOT_FOUND_EXCEPTION);
    }

    @Operation(summary = "훼손 감지 API", description = "Jetson nano에서 훼손 탐지시 호출되는 API입니다.")
    @PostMapping(consumes = MediaType.ALL_VALUE, path = "/api/carline")
    public void receiveCarline(@RequestPart(name = "img", required = false) MultipartFile img,
                               @Valid @RequestPart(name = "request") EmbedRequestDto requestDto) throws IOException {
        log.info("carlineController called");
        carlineService.receiveCarline(img, requestDto);
    }

}
