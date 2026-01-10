package me.daejeong.andromeda.common.exception;

/**
 * 프론트엔드 분기 처리를 위한 에러 타입.
 *
 * <p>에러 발생 시 프론트엔드가 어떻게 처리할지 결정하는 기준으로 사용됩니다. 도메인 간 재사용이 가능하며, 같은 type이라도 다른 도메인에서 발생할 수 있습니다.
 *
 * @see ErrorCode 도메인별 에러 식별 코드
 */
public enum ErrorType {

  // ===== 공통 타입 (토스트 표시) =====
  NOT_FOUND("리소스를 찾을 수 없습니다."),
  DUPLICATE("이미 존재하는 리소스입니다."),
  INVALID_TRANSITION("상태 변경이 불가능합니다."),
  INSUFFICIENT("리소스가 부족합니다."),
  EXPIRED("만료되었습니다."),
  INVALID_REQUEST("잘못된 요청입니다."),

  // ===== 특수 처리 타입 (프론트엔드 필수 분기) =====
  VALIDATION_ERROR("입력값이 올바르지 않습니다."),
  TOKEN_EXPIRED("토큰이 만료되었습니다."),
  TOKEN_INVALID("유효하지 않은 토큰입니다."),
  SESSION_EXISTS("기존 세션이 존재합니다."),
  ACCESS_DENIED("접근 권한이 없습니다."),
  ACCOUNT_LOCKED("계정이 잠겼습니다."),

  // ===== 인증 관련 =====
  INVALID_CREDENTIALS("인증 정보가 올바르지 않습니다."),

  // ===== 시스템 =====
  INTERNAL_ERROR("서버 내부 오류가 발생했습니다."),
  SERVICE_UNAVAILABLE("서비스를 이용할 수 없습니다."),
  RATE_LIMIT_EXCEEDED("요청 한도를 초과했습니다."),
  METHOD_NOT_ALLOWED("허용되지 않은 HTTP 메서드입니다.");

  private final String defaultMessage;

  ErrorType(String defaultMessage) {
    this.defaultMessage = defaultMessage;
  }

  public String getDefaultMessage() {
    return defaultMessage;
  }
}
