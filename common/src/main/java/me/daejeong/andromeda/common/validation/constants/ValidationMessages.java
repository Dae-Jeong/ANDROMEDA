package me.daejeong.andromeda.common.validation.constants;

/** Validation 메시지 상수 */
public final class ValidationMessages {

  private ValidationMessages() {
    throw new AssertionError("상수 클래스는 인스턴스화할 수 없습니다");
  }

  // 공통
  public static final String PHONE = "전화번호 형식이 올바르지 않습니다 (010-XXXX-XXXX)";
  public static final String EMAIL = "이메일 형식이 올바르지 않습니다";
  public static final String BUSINESS_NUMBER = "사업자등록번호 형식이 올바르지 않습니다 (XXX-XX-XXXXX)";

  // User & Auth
  public static final String USERNAME = "사용자명은 4-50자의 영문, 숫자, 언더스코어만 가능합니다";
  public static final String PASSWORD = "비밀번호는 최소 8자 이상이며, 영문 대소문자, 숫자, 특수문자 중 3종 이상 포함해야 합니다";

  // Product
  public static final String PRODUCT_CODE = "제품 코드는 최대 50자의 영문 대문자, 숫자, 하이픈만 가능합니다";
  public static final String UNIT_CODE = "단위 코드는 2-10자의 영문 대문자만 가능합니다";
}
