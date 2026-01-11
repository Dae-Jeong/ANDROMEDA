package me.daejeong.andromeda.api.controller.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.user.LoginRequest;
import me.daejeong.andromeda.api.dto.request.user.RefreshTokenRequest;
import me.daejeong.andromeda.api.dto.response.user.LoginResponse;
import me.daejeong.andromeda.api.dto.response.user.TokenResponse;
import me.daejeong.andromeda.api.dto.response.user.UserResponse;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 인증 관련 API
 *
 * <p>로그인, 로그아웃, 토큰 갱신 등 인증 관련 기능을 제공합니다.
 *
 * <p>인증 API는 X-Warehouse-Id 헤더가 필요하지 않습니다.
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

  // private final AuthService authService;

  /**
   * 로그인
   *
   * <p>사용자 인증 후 Access Token과 Refresh Token을 발급합니다.
   *
   * @param request 로그인 요청 (loginId, password, forceLogout)
   * @return 로그인 응답 (accessToken, refreshToken, expiresIn, user)
   */
  @PostMapping("/login")
  public ApiResponse<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
    // TODO: AuthService 구현 후 연결
    // return ApiResponse.of(authService.login(request));
    throw new UnsupportedOperationException("AuthService 구현 필요");
  }

  /**
   * 로그아웃
   *
   * <p>현재 세션의 토큰을 무효화합니다.
   *
   * @param context 요청 컨텍스트
   * @return 성공 응답
   */
  @PostMapping("/logout")
  public ApiResponse<Void> logout(@Context RequestContext context) {
    // TODO: AuthService 구현 후 연결
    // authService.logout(context);
    // return ApiResponse.ok();
    throw new UnsupportedOperationException("AuthService 구현 필요");
  }

  /**
   * 토큰 갱신
   *
   * <p>Refresh Token을 사용하여 새로운 Access Token을 발급합니다.
   *
   * @param request Refresh Token 요청
   * @return 새로운 Access Token
   */
  @PostMapping("/refresh")
  public ApiResponse<TokenResponse> refresh(@RequestBody @Valid RefreshTokenRequest request) {
    // TODO: AuthService 구현 후 연결
    // return ApiResponse.of(authService.refresh(request));
    throw new UnsupportedOperationException("AuthService 구현 필요");
  }

  /**
   * 현재 로그인 사용자 정보 조회
   *
   * <p>Access Token에서 추출한 사용자 정보를 반환합니다.
   *
   * @param context 요청 컨텍스트
   * @return 현재 로그인 사용자 정보
   */
  @GetMapping("/me")
  public ApiResponse<UserResponse> me(@Context RequestContext context) {
    // TODO: AuthService 구현 후 연결
    // return ApiResponse.of(authService.getCurrentUser(context));
    throw new UnsupportedOperationException("AuthService 구현 필요");
  }
}
