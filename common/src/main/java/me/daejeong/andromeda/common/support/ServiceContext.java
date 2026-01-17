package me.daejeong.andromeda.common.support;

/**
 * 서비스 레이어 실행 컨텍스트
 *
 * <p>HTTP 요청 컨텍스트(RequestContext)에서 비즈니스 로직에 필요한 정보만 추출한 객체
 *
 * @param userId 현재 사용자 ID
 * @param warehouseId 현재 선택된 창고 ID (null 가능)
 */
public record ServiceContext(Long userId, Long warehouseId) {

  public static ServiceContext of(Long userId, Long warehouseId) {
    return new ServiceContext(userId, warehouseId);
  }

  public static ServiceContext ofUser(Long userId) {
    return new ServiceContext(userId, null);
  }
}
