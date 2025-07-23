package com.ssafy.carline.global.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;


@Slf4j(topic = "GlobalExceptionHandler")
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ExceptionResponse> handleCustomException(CustomException ex, HttpServletRequest request) {
        ExceptionResponse response = ExceptionResponse.failureResponse(
                "https://carline.com/probs/" + ex.getErrorCode(),
                ex.getErrorCode().toString(),
                ex.getErrorCode().getStatus().value(),
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(ex.getErrorCode().getStatus())
                .body(response);
    }

    // @Valid 실패 (DTO 필드)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionResponse> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .reduce((m1, m2) -> m1 + ", " + m2)
                .orElse("입력값이 유효하지 않습니다.");

        ExceptionResponse response = ExceptionResponse.failureResponse(
                "https://carline.com/probs/validation-error",
                "Validation Failed",
                HttpStatus.BAD_REQUEST.value(),
                detail,
                request.getRequestURI()
        );

        return ResponseEntity.badRequest().body(response);
    }

    // @RequestParam, @PathVariable 등 validation 실패
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ExceptionResponse> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        ExceptionResponse response = ExceptionResponse.failureResponse(
                "https://carline.com/probs/constraint-error",
                "Constraint Violation",
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.badRequest().body(response);
    }

    // JSON 파싱 실패 (요청 본문이 잘못됨)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ExceptionResponse> handleMessageNotReadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        ExceptionResponse response = ExceptionResponse.failureResponse(
                "https://carline.com/probs/message-not-readable",
                "Invalid JSON Format",
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.badRequest().body(response);
    }

    // 필수 파라미터 누락
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ExceptionResponse> handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest request) {
        ExceptionResponse response = ExceptionResponse.failureResponse(
                "https://carline.com/probs/missing-param",
                "Missing Request Parameter",
                HttpStatus.BAD_REQUEST.value(),
                ex.getParameterName() + " 파라미터가 필요합니다.",
                request.getRequestURI()
        );
        return ResponseEntity.badRequest().body(response);
    }

    // 잘못된 HTTP Method
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ExceptionResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        ExceptionResponse response = ExceptionResponse.failureResponse(
                "https://carline.com/probs/method-not-allowed",
                "Method Not Allowed",
                HttpStatus.METHOD_NOT_ALLOWED.value(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(response);
    }

    // 잘못된 URL 요청
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ExceptionResponse> handleNotFound(NoHandlerFoundException ex, HttpServletRequest request) {
        ExceptionResponse response = ExceptionResponse.failureResponse(
                "https://carline.com/probs/not-found",
                "Not Found",
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    // 그 외 모든 예외
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionResponse> handleGeneralException(Exception ex, HttpServletRequest request) {
        log.error("Unhandled Exception", ex);

        ExceptionResponse response = ExceptionResponse.failureResponse(
                "https://carline.com/probs/internal-error",
                "Internal Server Error",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}