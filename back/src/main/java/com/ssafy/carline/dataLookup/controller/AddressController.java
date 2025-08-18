package com.ssafy.carline.dataLookup.controller;

import com.ssafy.carline.dataLookup.entity.AddressDocument;
import com.ssafy.carline.dataLookup.service.AddressElasticsearchService;
import com.ssafy.carline.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Address", description = "주소 검색 API 컨트롤러")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/address")
public class AddressController {

    private final AddressElasticsearchService addressElasticsearchService;

    @Operation(summary = "주소 키워드 검색", description = "키워드를 포함하는 주소 데이터를 검색합니다.")
    @GetMapping
    public ResponseEntity<ApiResponse<List<AddressDocument>>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK, "검색 성공", addressElasticsearchService.findByKeyword(keyword)));
    }
}
