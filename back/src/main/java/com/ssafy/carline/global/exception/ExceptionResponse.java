package com.ssafy.carline.global.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ExceptionResponse {
    private String type;
    private String title;
    private int status;
    private String detail;
    private String instance;

    public static ExceptionResponse failureResponse(String type, String title, int status, String detail, String instance) {
        return ExceptionResponse.builder()
                .type(type)
                .title(title)
                .status(status)
                .detail(detail)
                .instance(instance)
                .build();
    }}