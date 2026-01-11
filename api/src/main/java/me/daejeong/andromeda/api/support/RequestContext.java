package me.daejeong.andromeda.api.support;

import io.swagger.v3.oas.annotations.Hidden;
import java.util.Set;

/**
 * 요청 컨텍스트 - 인증 정보와 창고 컨텍스트 통합
 *
 * <p>ArgumentResolver를 통해 Controller 파라미터로 자동 주입됩니다.
 */
@Hidden
public record RequestContext(
    Long userId, String username, Long warehouseId, Set<String> permissions) {

  /** 특정 권한 보유 여부 확인 */
  public boolean hasPermission(String permission) {
    return permissions.contains("*") || permissions.contains(permission);
  }

  /** 관리자 권한 보유 여부 */
  public boolean isAdmin() {
    return permissions.contains("*");
  }
}
