package com.ssafy.carline.global.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    ERROR_EXPLANATION(HttpStatus.BAD_REQUEST, "에러에 대한 메시지 입력");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
}
