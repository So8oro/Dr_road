package com.ssafy.carline.domain.address.controller;

import com.ssafy.carline.domain.address.entity.AddressDocument;
import com.ssafy.carline.domain.address.service.AddressElasticsearchService;
import com.ssafy.carline.global.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/search")
public class AddressController {

    private final AddressElasticsearchService addressElasticsearchService;

    @GetMapping
    public ApiResponse<List<AddressDocument>> search(@RequestParam String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            // 키워드 없으면 400 Bad Request 반환
        }
        List<AddressDocument> results = addressElasticsearchService.findByKeyword(keyword);
        return ApiResponse.success(HttpStatus.OK, "검색 성공", results);
    }
}
