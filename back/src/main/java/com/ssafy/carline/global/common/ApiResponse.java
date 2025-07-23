package com.ssafy.carline.global.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponse<T> {

    private Boolean success;
    private Integer code;
    private String message;
    private T data;

    public static <T> ApiResponse<T> success(HttpStatus httpStatus, String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .code(httpStatus.value())
                .message(message)
                .data(data)
                .build();
    }
    public static <T> ApiResponse<T> success(HttpStatus httpStatus, String message) {
        return success(httpStatus, message, null);
    }

}