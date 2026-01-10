package me.daejeong.andromeda.common.exception;

/**
 * 비즈니스 로직 예외.
 *
 * <p>비즈니스 규칙 위반 시 발생하는 예외입니다. ErrorCode를 통해 에러 종류와 HTTP 상태 코드가 결정됩니다.
 *
 * <p>사용 예:
 *
 * <pre>{@code
 * // 기본 메시지 사용
 * throw new BusinessException(ErrorCode.USER_001);
 *
 * // 커스텀 메시지 사용
 * throw new BusinessException(ErrorCode.USER_001, "ID가 " + userId + "인 사용자를 찾을 수 없습니다.");
 * }</pre>
 */
public class BusinessException extends RuntimeException {

  private final ErrorCode errorCode;

  public BusinessException(ErrorCode errorCode) {
    super(errorCode.getDefaultMessage());
    this.errorCode = errorCode;
  }

  public BusinessException(ErrorCode errorCode, String message) {
    super(message);
    this.errorCode = errorCode;
  }

  public BusinessException(ErrorCode errorCode, Throwable cause) {
    super(errorCode.getDefaultMessage(), cause);
    this.errorCode = errorCode;
  }

  public BusinessException(ErrorCode errorCode, String message, Throwable cause) {
    super(message, cause);
    this.errorCode = errorCode;
  }

  public ErrorCode getErrorCode() {
    return errorCode;
  }

  public ErrorType getErrorType() {
    return errorCode.getType();
  }
}
