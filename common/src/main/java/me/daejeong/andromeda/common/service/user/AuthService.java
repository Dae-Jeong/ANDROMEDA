package me.daejeong.andromeda.common.service.user;

import me.daejeong.andromeda.common.dto.user.LoginCommand;
import me.daejeong.andromeda.common.dto.user.LoginInfo;
import me.daejeong.andromeda.common.dto.user.RefreshTokenCommand;
import me.daejeong.andromeda.common.dto.user.TokenInfo;
import me.daejeong.andromeda.common.dto.user.UserInfo;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 인증 서비스 */
public interface AuthService {

  /** 로그인 */
  LoginInfo login(LoginCommand command);

  /** 로그아웃 */
  void logout(ServiceContext context);

  /** 토큰 갱신 */
  TokenInfo refresh(RefreshTokenCommand command);

  /** 현재 사용자 정보 조회 */
  UserInfo getCurrentUser(ServiceContext context);
}
