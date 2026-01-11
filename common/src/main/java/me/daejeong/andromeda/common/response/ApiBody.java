package me.daejeong.andromeda.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.exception.ErrorType;

/**
 * API 응답 본문 구조 (성공/에러 통합).
 *
 * <p>성공 응답:
 *
 * <pre>{@code
 * {
 *   "success": true,
 *   "data": { ... },
 *   "pagination": { ... }  // 목록 조회 시에만
 * }
 * }</pre>
 *
 * <p>에러 응답:
 *
 * <pre>{@code
 * {
 *   "success": false,
 *   "error": {
 *     "code": "AUTH_001",
 *     "type": "INVALID_CREDENTIALS",
 *     "message": "아이디 또는 비밀번호가 올바르지 않습니다.",
 *     "details": [...]  // Validation 에러 시에만
 *   }
 * }
 * }</pre>
 *
 * @param <T> 응답 데이터 타입
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiBody<T>(boolean success, T data, ErrorDetail error, Pagination pagination) {

  // === 성공 응답 ===

  /** 단건 조회/생성/수정 응답 */
  public static <T> ApiBody<T> success(T data) {
    return new ApiBody<>(true, data, null, null);
  }

  /** 목록 조회 응답 (페이지네이션 포함) */
  public static <T> ApiBody<T> success(T data, Pagination pagination) {
    return new ApiBody<>(true, data, null, pagination);
  }

  // === 에러 응답 ===

  /** 에러 응답 (ErrorDetail 직접 전달) */
  public static <T> ApiBody<T> error(ErrorDetail error) {
    return new ApiBody<>(false, null, error, null);
  }

  /** 에러 응답 (ErrorCode 사용) */
  public static <T> ApiBody<T> error(ErrorCode errorCode) {
    return new ApiBody<>(
        false,
        null,
        new ErrorDetail(
            errorCode.name(), errorCode.getType().name(), errorCode.getDefaultMessage(), null),
        null);
  }

  /** 에러 응답 (ErrorCode + 커스텀 메시지) */
  public static <T> ApiBody<T> error(ErrorCode errorCode, String message) {
    return new ApiBody<>(
        false,
        null,
        new ErrorDetail(errorCode.name(), errorCode.getType().name(), message, null),
        null);
  }

  /** 에러 응답 (ErrorCode + Validation 상세) */
  public static <T> ApiBody<T> error(ErrorCode errorCode, List<FieldError> details) {
    return new ApiBody<>(
        false,
        null,
        new ErrorDetail(
            errorCode.name(), errorCode.getType().name(), errorCode.getDefaultMessage(), details),
        null);
  }

  /** 에러 응답 (ErrorCode + 커스텀 메시지 + Validation 상세) */
  public static <T> ApiBody<T> error(
      ErrorCode errorCode, String message, List<FieldError> details) {
    return new ApiBody<>(
        false,
        null,
        new ErrorDetail(errorCode.name(), errorCode.getType().name(), message, details),
        null);
  }

  /** 에러 응답 (코드, 타입, 메시지 직접 지정) */
  public static <T> ApiBody<T> error(String code, ErrorType type, String message) {
    return new ApiBody<>(false, null, new ErrorDetail(code, type.name(), message, null), null);
  }

  /**
   * 에러 상세 정보.
   *
   * @param code 에러 식별 코드 (로그 추적용, 예: AUTH_001)
   * @param type 에러 유형 (프론트엔드 분기용, 예: INVALID_CREDENTIALS)
   * @param message 사용자 표시 메시지
   * @param details Validation 에러 상세 (선택)
   */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public record ErrorDetail(String code, String type, String message, List<FieldError> details) {}

  /**
   * Validation 에러 필드 정보.
   *
   * @param field 에러 발생 필드명
   * @param message 필드별 에러 메시지
   */
  public record FieldError(String field, String message) {
    public static FieldError of(String field, String message) {
      return new FieldError(field, message);
    }
  }

  /**
   * Cursor 기반 페이지네이션 정보.
   *
   * @param nextCursor 다음 페이지 커서 (마지막 페이지면 null)
   * @param hasMore 다음 페이지 존재 여부
   * @param limit 페이지당 항목 수
   */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public record Pagination(String nextCursor, boolean hasMore, int limit) {

    public static Pagination of(String nextCursor, boolean hasMore, int limit) {
      return new Pagination(nextCursor, hasMore, limit);
    }
  }
}
