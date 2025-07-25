package com.ssafy.carline.domain.controller;

import com.ssafy.carline.domain.dto.request.EmbedRequestDto;
import com.ssafy.carline.domain.service.CarlineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j(topic = "EmbeddedController")
@RestController
@RequestMapping("/api/carline")
@RequiredArgsConstructor
public class EmbeddedController {

    private final CarlineService carlineService;

    @PostMapping(consumes = MediaType.ALL_VALUE)
    public void receiveCarline(@RequestPart(name = "img") MultipartFile img,
                               @RequestPart(name = "request") EmbedRequestDto requestDto) throws IOException {
        log.info("carlineService called");
        carlineService.receiveCarline(img, requestDto);
    }

}
