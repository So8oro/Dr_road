package com.ssafy.carline.embedded.controller;

import com.ssafy.carline.embedded.dto.request.EmbedRequestDto;
import com.ssafy.carline.embedded.service.CarlineService;
import com.ssafy.carline.global.exception.CustomException;
import com.ssafy.carline.global.exception.ErrorCode;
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

@Slf4j(topic = "EmbeddedController")
@RestController
@RequiredArgsConstructor
public class EmbeddedController {

    private final CarlineService carlineService;

    @GetMapping("/")
    public ResponseEntity<?> notFoundApi () {
        throw new CustomException(ErrorCode.NOT_FOUND_EXCEPTION);
    }

    @PostMapping(consumes = MediaType.ALL_VALUE, path = "/api/carline")
    public void receiveCarline(@RequestPart(name = "img") MultipartFile img,
                               @Valid @RequestPart(name = "request") EmbedRequestDto requestDto) throws IOException {
        log.info("carlineService called");
        carlineService.receiveCarline(img, requestDto);
    }

}
