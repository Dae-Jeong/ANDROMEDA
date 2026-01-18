package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.domain.user.Department;
import me.daejeong.andromeda.common.domain.user.Role;
import me.daejeong.andromeda.common.domain.user.User;
import me.daejeong.andromeda.common.dto.user.CreateUserCommand;
import me.daejeong.andromeda.common.dto.user.UpdateUserCommand;

/** 사용자 테스트 픽스처 */
public class UserFixture {

  // ========== Entity ==========

  /** 기본 사용자 엔티티 생성 */
  public static User user() {
    return User.builder()
        .loginId("testuser")
        .password("encodedPassword123")
        .name("테스트 사용자")
        .email("testuser@test.com")
        .phone("010-1234-5678")
        .createdBy(1L)
        .build();
  }

  /** 역할과 부서가 있는 사용자 엔티티 생성 */
  public static User user(Role role, Department department) {
    return User.builder()
        .loginId("testuser")
        .password("encodedPassword123")
        .name("테스트 사용자")
        .email("testuser@test.com")
        .phone("010-1234-5678")
        .role(role)
        .department(department)
        .createdBy(1L)
        .build();
  }

  /** 커스텀 사용자 생성 */
  public static User user(String loginId, String name) {
    return User.builder()
        .loginId(loginId)
        .password("encodedPassword123")
        .name(name)
        .email(loginId + "@test.com")
        .phone("010-0000-0000")
        .createdBy(1L)
        .build();
  }

  /** 두 번째 사용자 */
  public static User secondUser() {
    return User.builder()
        .loginId("seconduser")
        .password("encodedPassword456")
        .name("두 번째 사용자")
        .email("seconduser@test.com")
        .phone("010-2222-2222")
        .createdBy(1L)
        .build();
  }

  // ========== Command ==========

  /** 사용자 생성 커맨드 */
  public static CreateUserCommand createUserCommand() {
    return CreateUserCommand.builder()
        .loginId("newuser")
        .password("password123")
        .name("신규 사용자")
        .email("newuser@test.com")
        .phone("010-9999-9999")
        .departmentId(1L)
        .roleId(1L)
        .build();
  }

  /** 커스텀 사용자 생성 커맨드 */
  public static CreateUserCommand createUserCommand(String loginId, String name) {
    return CreateUserCommand.builder()
        .loginId(loginId)
        .password("password123")
        .name(name)
        .email(loginId + "@test.com")
        .phone("010-0000-0000")
        .build();
  }

  /** 부서/역할 포함 사용자 생성 커맨드 */
  public static CreateUserCommand createUserCommand(Long departmentId, Long roleId) {
    return CreateUserCommand.builder()
        .loginId("newuser")
        .password("password123")
        .name("신규 사용자")
        .email("newuser@test.com")
        .phone("010-9999-9999")
        .departmentId(departmentId)
        .roleId(roleId)
        .build();
  }

  /** 사용자 수정 커맨드 */
  public static UpdateUserCommand updateUserCommand() {
    return UpdateUserCommand.builder()
        .name("수정된 사용자")
        .email("updated@test.com")
        .phone("010-8888-8888")
        .departmentId(2L)
        .active(true)
        .build();
  }
}
