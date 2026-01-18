package me.daejeong.andromeda.common.exception;

/**
 * 도메인별 에러 식별 코드.
 *
 * <p>각 에러의 발생 위치(도메인)를 식별하고 로그 추적에 사용됩니다. 형식: {DOMAIN}_{순번} (예: AUTH_001, USER_002)
 *
 * @see ErrorType 프론트엔드 분기 처리용 에러 타입
 */
public enum ErrorCode {

  // ===== 공통 (COMMON) =====
  COMMON_001(ErrorType.VALIDATION_ERROR, 400, "입력값 검증에 실패했습니다."),
  COMMON_002(ErrorType.INVALID_REQUEST, 400, "잘못된 요청 형식입니다."),
  COMMON_003(ErrorType.NOT_FOUND, 404, "리소스를 찾을 수 없습니다."),
  COMMON_004(ErrorType.METHOD_NOT_ALLOWED, 405, "허용되지 않은 HTTP 메서드입니다."),
  COMMON_005(ErrorType.DUPLICATE, 409, "리소스가 이미 존재합니다."),
  COMMON_006(ErrorType.RATE_LIMIT_EXCEEDED, 429, "요청 한도를 초과했습니다. 잠시 후 다시 시도해주세요."),

  // ===== 인증/인가 (AUTH) =====
  AUTH_001(ErrorType.INVALID_CREDENTIALS, 401, "아이디 또는 비밀번호가 올바르지 않습니다."),
  AUTH_002(ErrorType.TOKEN_EXPIRED, 401, "토큰이 만료되었습니다. 다시 로그인해주세요."),
  AUTH_003(ErrorType.TOKEN_INVALID, 401, "유효하지 않은 토큰입니다."),
  AUTH_004(ErrorType.SESSION_EXISTS, 409, "다른 기기에서 이미 로그인되어 있습니다."),
  AUTH_005(ErrorType.ACCOUNT_LOCKED, 401, "로그인 시도 횟수를 초과하여 계정이 잠겼습니다. 관리자에게 문의해주세요."),
  AUTH_006(ErrorType.ACCESS_DENIED, 403, "해당 기능에 대한 접근 권한이 없습니다."),
  AUTH_007(ErrorType.ACCESS_DENIED, 403, "해당 창고에 대한 접근 권한이 없습니다."),
  AUTH_008(ErrorType.INVALID_REQUEST, 400, "X-Warehouse-Id 헤더가 필요합니다."),

  // ===== 사용자 (USER) =====
  USER_001(ErrorType.NOT_FOUND, 404, "사용자를 찾을 수 없습니다."),
  USER_002(ErrorType.DUPLICATE, 409, "이미 사용 중인 아이디입니다."),
  USER_003(ErrorType.DUPLICATE, 409, "이미 등록된 이메일입니다."),
  USER_004(ErrorType.INVALID_REQUEST, 400, "현재 비밀번호가 일치하지 않습니다."),
  USER_005(ErrorType.INVALID_REQUEST, 400, "새 비밀번호가 기존 비밀번호와 동일합니다."),
  USER_006(ErrorType.NOT_FOUND, 404, "역할을 찾을 수 없습니다."),
  USER_007(ErrorType.DUPLICATE, 409, "이미 등록된 역할 코드입니다."),
  USER_008(ErrorType.INVALID_REQUEST, 400, "해당 역할을 사용하는 사용자가 존재합니다."),
  USER_009(ErrorType.NOT_FOUND, 404, "부서를 찾을 수 없습니다."),
  USER_010(ErrorType.DUPLICATE, 409, "이미 등록된 부서 코드입니다."),
  USER_011(ErrorType.INVALID_REQUEST, 400, "하위 부서가 존재하여 삭제할 수 없습니다."),
  USER_012(ErrorType.INVALID_REQUEST, 400, "해당 부서에 소속된 사용자가 존재합니다."),

  // ===== 제품 (PRODUCT) =====
  PRODUCT_001(ErrorType.NOT_FOUND, 404, "제품을 찾을 수 없습니다."),
  PRODUCT_002(ErrorType.DUPLICATE, 409, "이미 등록된 제품 코드입니다."),
  PRODUCT_003(ErrorType.DUPLICATE, 409, "이미 등록된 바코드입니다."),
  PRODUCT_004(ErrorType.NOT_FOUND, 404, "단위를 찾을 수 없습니다."),
  PRODUCT_005(ErrorType.NOT_FOUND, 404, "카테고리를 찾을 수 없습니다."),

  // ===== 재고 (INVENTORY) =====
  INVENTORY_001(ErrorType.INSUFFICIENT, 422, "재고가 부족합니다."),
  INVENTORY_002(ErrorType.INSUFFICIENT, 422, "가용 재고가 부족합니다."),
  INVENTORY_003(ErrorType.NOT_FOUND, 404, "LOT를 찾을 수 없습니다."),
  INVENTORY_004(ErrorType.EXPIRED, 422, "유통기한이 만료된 LOT입니다."),
  INVENTORY_005(ErrorType.NOT_FOUND, 404, "로케이션을 찾을 수 없습니다."),
  INVENTORY_006(ErrorType.NOT_FOUND, 404, "창고를 찾을 수 없습니다."),
  INVENTORY_007(ErrorType.DUPLICATE, 409, "이미 등록된 창고 코드입니다."),
  INVENTORY_008(ErrorType.INVALID_REQUEST, 422, "활성 로케이션이 있는 창고는 삭제할 수 없습니다."),
  INVENTORY_009(ErrorType.INVALID_REQUEST, 422, "재고가 있는 창고는 삭제할 수 없습니다."),
  INVENTORY_010(ErrorType.DUPLICATE, 409, "이미 등록된 로케이션 코드입니다."),
  INVENTORY_011(ErrorType.INVALID_REQUEST, 422, "재고가 있는 로케이션은 삭제할 수 없습니다."),
  INVENTORY_012(ErrorType.DUPLICATE, 409, "이미 등록된 LOT 번호입니다."),
  INVENTORY_013(ErrorType.INVALID_REQUEST, 422, "재고가 있는 LOT는 삭제할 수 없습니다."),
  INVENTORY_014(ErrorType.NOT_FOUND, 404, "재고를 찾을 수 없습니다."),
  INVENTORY_015(ErrorType.NOT_FOUND, 404, "재고 거래 이력을 찾을 수 없습니다."),
  INVENTORY_016(ErrorType.NOT_FOUND, 404, "재고 수준을 찾을 수 없습니다."),
  INVENTORY_017(ErrorType.DUPLICATE, 409, "이미 등록된 재고 수준입니다."),

  // ===== 발주 (PURCHASE) =====
  PURCHASE_001(ErrorType.NOT_FOUND, 404, "발주서를 찾을 수 없습니다."),
  PURCHASE_002(ErrorType.INVALID_TRANSITION, 422, "현재 상태에서는 상태 변경이 불가능합니다."),
  PURCHASE_003(ErrorType.DUPLICATE, 409, "이미 승인된 발주서입니다."),
  PURCHASE_004(ErrorType.INVALID_REQUEST, 422, "발주서 승인이 필요합니다."),
  PURCHASE_005(ErrorType.NOT_FOUND, 404, "발주 품목을 찾을 수 없습니다."),
  PURCHASE_006(ErrorType.NOT_FOUND, 404, "발주 제안을 찾을 수 없습니다."),
  PURCHASE_007(ErrorType.NOT_FOUND, 404, "제품 단위를 찾을 수 없습니다."),

  // ===== 입고 (INBOUND) =====
  INBOUND_001(ErrorType.NOT_FOUND, 404, "입고 정보를 찾을 수 없습니다."),
  INBOUND_002(ErrorType.INVALID_REQUEST, 422, "검수가 완료되지 않았습니다."),

  // ===== 판매 (SALES) =====
  SALES_001(ErrorType.NOT_FOUND, 404, "판매 주문을 찾을 수 없습니다."),
  SALES_002(ErrorType.INVALID_TRANSITION, 422, "현재 상태에서는 상태 변경이 불가능합니다."),
  SALES_003(ErrorType.DUPLICATE, 409, "이미 확정된 주문입니다."),
  SALES_004(ErrorType.INVALID_TRANSITION, 422, "현재 상태에서는 취소할 수 없습니다."),
  SALES_005(ErrorType.NOT_FOUND, 404, "판매 주문 품목을 찾을 수 없습니다."),

  // ===== 출고 (OUTBOUND) =====
  OUTBOUND_001(ErrorType.NOT_FOUND, 404, "출고 정보를 찾을 수 없습니다."),
  OUTBOUND_002(ErrorType.INVALID_REQUEST, 422, "피킹이 완료되지 않았습니다."),

  // ===== 파트너 (PARTNER) =====
  PARTNER_001(ErrorType.NOT_FOUND, 404, "고객을 찾을 수 없습니다."),
  PARTNER_002(ErrorType.DUPLICATE, 409, "이미 등록된 고객 코드입니다."),
  PARTNER_003(ErrorType.NOT_FOUND, 404, "공급사를 찾을 수 없습니다."),
  PARTNER_004(ErrorType.DUPLICATE, 409, "이미 등록된 공급사 코드입니다."),

  // ===== 알림 (NOTIFICATION) =====
  NOTIFICATION_001(ErrorType.NOT_FOUND, 404, "알림을 찾을 수 없습니다."),
  NOTIFICATION_002(ErrorType.ACCESS_DENIED, 403, "알림에 대한 접근 권한이 없습니다."),
  NOTIFICATION_003(ErrorType.NOT_FOUND, 404, "알림 설정을 찾을 수 없습니다."),
  NOTIFICATION_004(ErrorType.NOT_FOUND, 404, "알림 템플릿을 찾을 수 없습니다."),
  NOTIFICATION_005(ErrorType.DUPLICATE, 409, "이미 등록된 알림 템플릿 유형입니다."),

  // ===== 시스템 (SYSTEM) =====
  SYSTEM_001(ErrorType.INTERNAL_ERROR, 500, "데이터베이스 오류가 발생했습니다."),
  SYSTEM_002(ErrorType.INTERNAL_ERROR, 502, "외부 서비스 연동 중 오류가 발생했습니다."),
  SYSTEM_003(ErrorType.INTERNAL_ERROR, 500, "서버 내부 오류가 발생했습니다."),
  SYSTEM_004(ErrorType.SERVICE_UNAVAILABLE, 503, "서비스를 일시적으로 이용할 수 없습니다.");

  private final ErrorType type;
  private final int httpStatus;
  private final String defaultMessage;

  ErrorCode(ErrorType type, int httpStatus, String defaultMessage) {
    this.type = type;
    this.httpStatus = httpStatus;
    this.defaultMessage = defaultMessage;
  }

  public ErrorType getType() {
    return type;
  }

  public int getHttpStatus() {
    return httpStatus;
  }

  public String getDefaultMessage() {
    return defaultMessage;
  }
}
