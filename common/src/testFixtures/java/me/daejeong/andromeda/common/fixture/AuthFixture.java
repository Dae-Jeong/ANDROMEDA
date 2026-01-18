package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.dto.user.LoginCommand;

/** 인증 테스트 픽스처 */
public class AuthFixture {

  // ========== Command ==========

  /** 로그인 커맨드 */
  public static LoginCommand loginCommand() {
    return LoginCommand.builder()
        .loginId("testuser")
        .password("password123")
        .forceLogout(false)
        .build();
  }

  /** 로그인 커맨드 (강제 로그아웃) */
  public static LoginCommand loginCommandWithForceLogout() {
    return LoginCommand.builder()
        .loginId("testuser")
        .password("password123")
        .forceLogout(true)
        .build();
  }

  /** 커스텀 로그인 커맨드 */
  public static LoginCommand loginCommand(String loginId, String password) {
    return LoginCommand.builder().loginId(loginId).password(password).forceLogout(false).build();
  }
}
