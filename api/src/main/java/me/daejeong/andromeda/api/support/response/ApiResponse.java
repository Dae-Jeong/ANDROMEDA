package me.daejeong.andromeda.api.support.response;

import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.response.ApiBody;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * API 응답 생성 유틸리티.
 *
 * <p>ResponseEntity + ApiBody 조합을 간편하게 생성합니다.
 *
 * <pre>{@code
 * // 성공 응답
 * return ApiResponse.ok(userService.getUser(id));
 * return ApiResponse.created(userService.createUser(request));
 * return ApiResponse.noContent();
 *
 * // 에러 응답 (GlobalExceptionHandler에서 주로 사용)
 * return ApiResponse.badRequest(errorCode);
 * return ApiResponse.notFound(errorCode);
 * }</pre>
 */
public final class ApiResponse {

  private ApiResponse() {}

  // === 성공 응답 ===

  /** 200 OK - 단건 조회/수정 */
  public static <T> ResponseEntity<ApiBody<T>> ok(T data) {
    return ResponseEntity.ok(ApiBody.success(data));
  }

  /** 200 OK - 목록 조회 (페이지네이션 포함) */
  public static <T> ResponseEntity<ApiBody<T>> ok(T data, ApiBody.Pagination pagination) {
    return ResponseEntity.ok(ApiBody.success(data, pagination));
  }

  /** 201 Created - 생성 (데이터 반환) */
  public static <T> ResponseEntity<ApiBody<T>> created(T data) {
    return ResponseEntity.status(HttpStatus.CREATED).body(ApiBody.success(data));
  }

  /** 201 Created - 생성 (데이터 없음) */
  public static ResponseEntity<ApiBody<Void>> created() {
    return ResponseEntity.status(HttpStatus.CREATED).body(ApiBody.success(null));
  }

  /** 204 No Content - 삭제 */
  public static ResponseEntity<Void> noContent() {
    return ResponseEntity.noContent().build();
  }

  // === 에러 응답 ===

  /** 400 Bad Request */
  public static ResponseEntity<ApiBody<Void>> badRequest(ErrorCode errorCode) {
    return ResponseEntity.badRequest().body(ApiBody.error(errorCode));
  }

  /** 400 Bad Request - 커스텀 메시지 */
  public static ResponseEntity<ApiBody<Void>> badRequest(ErrorCode errorCode, String message) {
    return ResponseEntity.badRequest().body(ApiBody.error(errorCode, message));
  }

  /** 400 Bad Request - ApiBody 직접 전달 */
  public static ResponseEntity<ApiBody<Void>> badRequest(ApiBody<Void> body) {
    return ResponseEntity.badRequest().body(body);
  }

  /** 401 Unauthorized */
  public static ResponseEntity<ApiBody<Void>> unauthorized(ErrorCode errorCode) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiBody.error(errorCode));
  }

  /** 403 Forbidden */
  public static ResponseEntity<ApiBody<Void>> forbidden(ErrorCode errorCode) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiBody.error(errorCode));
  }

  /** 404 Not Found */
  public static ResponseEntity<ApiBody<Void>> notFound(ErrorCode errorCode) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiBody.error(errorCode));
  }

  /** 404 Not Found - 커스텀 메시지 */
  public static ResponseEntity<ApiBody<Void>> notFound(ErrorCode errorCode, String message) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiBody.error(errorCode, message));
  }

  /** 409 Conflict */
  public static ResponseEntity<ApiBody<Void>> conflict(ErrorCode errorCode) {
    return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiBody.error(errorCode));
  }

  /** 500 Internal Server Error */
  public static ResponseEntity<ApiBody<Void>> internalError(ErrorCode errorCode) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiBody.error(errorCode));
  }

  /** 커스텀 상태 코드 에러 */
  public static ResponseEntity<ApiBody<Void>> error(HttpStatus status, ErrorCode errorCode) {
    return ResponseEntity.status(status).body(ApiBody.error(errorCode));
  }

  /** 커스텀 상태 코드 에러 - ApiBody 직접 전달 */
  public static ResponseEntity<ApiBody<Void>> error(HttpStatus status, ApiBody<Void> body) {
    return ResponseEntity.status(status).body(body);
  }

  /** 커스텀 상태 코드 에러 (int) - ApiBody 직접 전달 */
  public static ResponseEntity<ApiBody<Void>> error(int statusCode, ApiBody<Void> body) {
    return ResponseEntity.status(statusCode).body(body);
  }
}
