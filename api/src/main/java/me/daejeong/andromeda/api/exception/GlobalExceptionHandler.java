package me.daejeong.andromeda.api.exception;

import java.util.List;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.response.ApiErrorResponse;
import me.daejeong.andromeda.common.response.ApiErrorResponse.FieldError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 전역 예외 처리기.
 *
 * <p>모든 API 예외를 일관된 형식(ApiErrorResponse)으로 변환합니다.
 *
 * <p>로그 레벨 기준:
 *
 * <ul>
 *   <li>WARN: 클라이언트 잘못 (4xx) - 비즈니스 예외
 *   <li>ERROR: 서버 잘못 (5xx) - 시스템 예외, 알림 필요
 * </ul>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  /** 비즈니스 예외 */
  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<ApiErrorResponse> handleBusinessException(BusinessException e) {
    ErrorCode errorCode = e.getErrorCode();
    log.warn(
        "Business exception: code={}, type={}, message={}",
        errorCode.name(),
        errorCode.getType().name(),
        e.getMessage());

    return ResponseEntity.status(errorCode.getHttpStatus())
        .body(ApiErrorResponse.of(errorCode, e.getMessage()));
  }

  /** Validation 예외 (@Valid 검증 실패) */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiErrorResponse> handleValidationException(
      MethodArgumentNotValidException e) {
    List<FieldError> fieldErrors =
        e.getBindingResult().getFieldErrors().stream()
            .map(error -> FieldError.of(error.getField(), error.getDefaultMessage()))
            .toList();

    log.warn("Validation failed: errors={}", fieldErrors);

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ApiErrorResponse.of(ErrorCode.COMMON_001, fieldErrors));
  }

  /** 잘못된 요청 형식 (JSON 파싱 실패 등) */
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiErrorResponse> handleHttpMessageNotReadable(
      HttpMessageNotReadableException e) {
    log.warn("Message not readable: {}", e.getMessage());

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ApiErrorResponse.of(ErrorCode.COMMON_002));
  }

  /** 타입 변환 실패 */
  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ApiErrorResponse> handleTypeMismatch(
      MethodArgumentTypeMismatchException e) {
    log.warn("Type mismatch: parameter={}, value={}", e.getName(), e.getValue());

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ApiErrorResponse.of(ErrorCode.COMMON_002));
  }

  /** 리소스 없음 (404) */
  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<ApiErrorResponse> handleNoResourceFound(NoResourceFoundException e) {
    log.warn("Resource not found: {}", e.getResourcePath());

    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(ApiErrorResponse.of(ErrorCode.COMMON_003));
  }

  /** HTTP 메서드 미지원 */
  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<ApiErrorResponse> handleMethodNotSupported(
      HttpRequestMethodNotSupportedException e) {
    log.warn("Method not supported: {}", e.getMethod());

    return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
        .body(ApiErrorResponse.of(ErrorCode.COMMON_004));
  }

  /** 필수 헤더 누락 (X-Warehouse-Id 등) */
  @ExceptionHandler(MissingRequestHeaderException.class)
  public ResponseEntity<ApiErrorResponse> handleMissingHeader(MissingRequestHeaderException e) {
    log.warn("Missing header: {}", e.getHeaderName());

    if ("X-Warehouse-Id".equals(e.getHeaderName())) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(ApiErrorResponse.of(ErrorCode.AUTH_008));
    }

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ApiErrorResponse.of(ErrorCode.COMMON_002, "필수 헤더가 누락되었습니다: " + e.getHeaderName()));
  }

  /** 기타 예외 (500) */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiErrorResponse> handleException(Exception e) {
    log.error("Unexpected exception", e);

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(ApiErrorResponse.of(ErrorCode.SYSTEM_003));
  }
}
