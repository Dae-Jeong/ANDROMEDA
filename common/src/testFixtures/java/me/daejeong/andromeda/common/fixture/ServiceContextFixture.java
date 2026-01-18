package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.support.ServiceContext;

/** ServiceContext 테스트 픽스처 */
public class ServiceContextFixture {

  /** 관리자 컨텍스트 생성 */
  public static ServiceContext adminContext() {
    return ServiceContext.of(1L, 1L);
  }

  /** 일반 사용자 컨텍스트 생성 */
  public static ServiceContext userContext() {
    return userContext(2L);
  }

  /** 일반 사용자 컨텍스트 생성 (커스텀 ID) */
  public static ServiceContext userContext(Long userId) {
    return ServiceContext.of(userId, 1L);
  }

  /** 특정 창고의 사용자 컨텍스트 생성 */
  public static ServiceContext userContextWithWarehouse(Long userId, Long warehouseId) {
    return ServiceContext.of(userId, warehouseId);
  }
}
