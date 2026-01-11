package me.daejeong.andromeda.api.service.user;

import me.daejeong.andromeda.api.dto.request.user.LoginRequest;
import me.daejeong.andromeda.api.dto.request.user.RefreshTokenRequest;
import me.daejeong.andromeda.api.dto.response.user.LoginResponse;
import me.daejeong.andromeda.api.dto.response.user.TokenResponse;
import me.daejeong.andromeda.api.dto.response.user.UserResponse;
import me.daejeong.andromeda.api.support.RequestContext;

/** 인증 서비스 */
public interface AuthService {

  /** 로그인 */
  LoginResponse login(LoginRequest request);

  /** 로그아웃 */
  void logout(RequestContext context);

  /** 토큰 갱신 */
  TokenResponse refresh(RefreshTokenRequest request);

  /** 현재 사용자 정보 조회 */
  UserResponse getCurrentUser(RequestContext context);
}
