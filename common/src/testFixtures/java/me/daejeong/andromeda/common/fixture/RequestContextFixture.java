package me.daejeong.andromeda.common.fixture;

import java.util.Set;
import me.daejeong.andromeda.api.support.RequestContext;

/** RequestContext 테스트 픽스처 */
public class RequestContextFixture {

  /** 관리자 컨텍스트 생성 */
  public static RequestContext adminContext() {
    return new RequestContext(1L, "admin", 1L, Set.of("*"));
  }

  /** 일반 사용자 컨텍스트 생성 */
  public static RequestContext userContext() {
    return userContext(2L, "user");
  }

  /** 일반 사용자 컨텍스트 생성 (커스텀 ID/이름) */
  public static RequestContext userContext(Long userId, String username) {
    return new RequestContext(userId, username, 1L, Set.of("USER_READ", "PRODUCT_READ"));
  }

  /** 특정 권한을 가진 사용자 컨텍스트 생성 */
  public static RequestContext userContextWithPermissions(Long userId, Set<String> permissions) {
    return new RequestContext(userId, "user", 1L, permissions);
  }
}
