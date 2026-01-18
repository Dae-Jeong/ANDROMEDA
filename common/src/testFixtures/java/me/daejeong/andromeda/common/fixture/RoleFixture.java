package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.domain.user.Role;
import me.daejeong.andromeda.common.dto.user.CreateRoleCommand;
import me.daejeong.andromeda.common.dto.user.UpdateRoleCommand;

/** 역할 테스트 픽스처 */
public class RoleFixture {

  // ========== Entity ==========

  /** 기본 역할 엔티티 생성 */
  public static Role role() {
    return Role.builder()
        .code("ROLE_ADMIN")
        .name("관리자")
        .description("시스템 전체 관리 권한")
        .createdBy(1L)
        .build();
  }

  /** 커스텀 역할 생성 */
  public static Role role(String code, String name) {
    return Role.builder().code(code).name(name).description(name + " 역할입니다").createdBy(1L).build();
  }

  /** 일반 사용자 역할 */
  public static Role userRole() {
    return Role.builder()
        .code("ROLE_USER")
        .name("일반 사용자")
        .description("기본 조회 권한")
        .createdBy(1L)
        .build();
  }

  /** 매니저 역할 */
  public static Role managerRole() {
    return Role.builder()
        .code("ROLE_MANAGER")
        .name("매니저")
        .description("부서 관리 권한")
        .createdBy(1L)
        .build();
  }

  // ========== Command ==========

  /** 역할 생성 커맨드 */
  public static CreateRoleCommand createRoleCommand() {
    return CreateRoleCommand.builder()
        .code("ROLE_NEW")
        .name("신규 역할")
        .description("새로 생성된 역할입니다")
        .build();
  }

  /** 커스텀 역할 생성 커맨드 */
  public static CreateRoleCommand createRoleCommand(String code, String name) {
    return CreateRoleCommand.builder().code(code).name(name).description(name + " 역할입니다").build();
  }

  /** 역할 수정 커맨드 */
  public static UpdateRoleCommand updateRoleCommand() {
    return UpdateRoleCommand.builder()
        .name("수정된 역할")
        .description("역할이 수정되었습니다")
        .active(true)
        .build();
  }
}
