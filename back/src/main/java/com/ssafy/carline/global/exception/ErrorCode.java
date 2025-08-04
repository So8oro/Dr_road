package com.ssafy.carline.global.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    ERROR_EXPLANATION(HttpStatus.BAD_REQUEST, "에러에 대한 메시지 입력"),
    NOT_FOUND_EXCEPTION(HttpStatus.NOT_FOUND,"존재하지 않는 API입니다.");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
}
