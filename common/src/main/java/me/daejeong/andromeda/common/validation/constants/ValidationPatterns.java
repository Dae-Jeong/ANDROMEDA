package me.daejeong.andromeda.common.validation.constants;

/** Validation 정규식 패턴 상수 */
public final class ValidationPatterns {

  private ValidationPatterns() {
    throw new AssertionError("상수 클래스는 인스턴스화할 수 없습니다");
  }

  /** 전화번호: 010-1234-5678 */
  public static final String PHONE = "^010-\\d{4}-\\d{4}$";

  /** 이메일: 기본 이메일 형식 */
  public static final String EMAIL =
      "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";

  /** 사업자등록번호: 123-45-67890 */
  public static final String BUSINESS_NUMBER = "^\\d{3}-\\d{2}-\\d{5}$";

  /** 사용자 아이디: 4-50자, 영문/숫자/언더스코어 */
  public static final String USERNAME = "^[a-zA-Z0-9_]{4,50}$";

  /**
   * 비밀번호: 최소 8자, 영문 대소문자, 숫자, 특수문자 중 3종 이상 - 최소 8자 이상 - 영문 대문자, 소문자, 숫자,
   * 특수문자(!@#$%^&*()_+-=[]{}|;:,.<>?) 중 3종 이상 포함
   */
  public static final String PASSWORD =
      "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)|(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()_+\\-=\\[\\]{}|;:,.<>?])|(?=.*[a-z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{}|;:,.<>?])|(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{}|;:,.<>?]).{8,}$";

  /** 제품 코드: 최대 50자, 영문 대문자/숫자/하이픈 */
  public static final String PRODUCT_CODE = "^[A-Z0-9-]{1,50}$";

  /** 단위 코드: 2-10자, 영문 대문자 */
  public static final String UNIT_CODE = "^[A-Z]{2,10}$";
}
