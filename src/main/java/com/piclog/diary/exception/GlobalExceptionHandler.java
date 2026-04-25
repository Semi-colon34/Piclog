package com.piclog.diary.exception;

import com.piclog.diary.domain.dto.common.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  // 인증 실패 (401)
  @ExceptionHandler(UnauthorizedException.class)
  public ResponseEntity<ErrorResponse> handleUnauthorized(UnauthorizedException e) {
    return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(new ErrorResponse(e.getCode(), e.getMessage()));
  }

  // 데이터 없음 (404)
  @ExceptionHandler(DiaryNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(DiaryNotFoundException e) {
    return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse("NOT_FOUND", e.getMessage()));
  }

  // 중복 에러 (409)
  @ExceptionHandler(DuplicateResourceException.class)
  public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateResourceException e) {
    return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(new ErrorResponse("DUPLICATE_RESOURCE", e.getMessage()));
  }

  // 기타 에러 (500)
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleException(Exception e) {
    return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("INTERNAL_ERROR", "서버 오류 발생"));
  }
}