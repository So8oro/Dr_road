package com.ssafy.carline.global.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    ERROR_EXPLANATION(HttpStatus.BAD_REQUEST, "에러에 대한 메시지 입력"),
    INVALID_IMAGE_EXCEPTION(HttpStatus.BAD_REQUEST, "이미지 파일이 누락되었습니다."),
    UNSUPPORTED_IMAGE_TYPE_EXCEPTION(HttpStatus.BAD_REQUEST, "지원하지 않는 이미지 파일 형식입니다."),
    IMAGE_TOO_LARGE_EXCEPTION(HttpStatus.BAD_REQUEST, "이미지 파일 크기가 너무 큽니다."),
    SECTOR_OUT_OF_RANGE(HttpStatus.BAD_REQUEST, "위경도 범위가 벗어났습니다."),
    KAKAO_API_ERROR(HttpStatus.BAD_REQUEST, "카카오 API 호출에 오류"),
    NOT_FOUND_EXCEPTION(HttpStatus.NOT_FOUND, "존재하지 않는 API 입니다.");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
}
