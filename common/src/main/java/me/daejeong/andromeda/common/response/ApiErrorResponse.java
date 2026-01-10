package me.daejeong.andromeda.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.exception.ErrorType;

/**
 * API 에러 응답 래퍼.
 *
 * <p>모든 API 에러 응답은 이 형식을 따릅니다:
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
 */
public record ApiErrorResponse(boolean success, ErrorDetail error) {

  public static ApiErrorResponse of(ErrorCode errorCode) {
    return new ApiErrorResponse(
        false,
        new ErrorDetail(
            errorCode.name(), errorCode.getType().name(), errorCode.getDefaultMessage(), null));
  }

  public static ApiErrorResponse of(ErrorCode errorCode, String message) {
    return new ApiErrorResponse(
        false, new ErrorDetail(errorCode.name(), errorCode.getType().name(), message, null));
  }

  public static ApiErrorResponse of(ErrorCode errorCode, List<FieldError> details) {
    return new ApiErrorResponse(
        false,
        new ErrorDetail(
            errorCode.name(), errorCode.getType().name(), errorCode.getDefaultMessage(), details));
  }

  public static ApiErrorResponse of(ErrorCode errorCode, String message, List<FieldError> details) {
    return new ApiErrorResponse(
        false, new ErrorDetail(errorCode.name(), errorCode.getType().name(), message, details));
  }

  /** ErrorType만으로 직접 생성 (COMMON 에러 등) */
  public static ApiErrorResponse of(String code, ErrorType type, String message) {
    return new ApiErrorResponse(false, new ErrorDetail(code, type.name(), message, null));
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
}
