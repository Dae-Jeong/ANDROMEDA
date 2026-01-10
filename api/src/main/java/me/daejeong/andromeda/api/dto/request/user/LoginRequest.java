package me.daejeong.andromeda.api.dto.request.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import me.daejeong.andromeda.common.validation.annotation.ValidPassword;
import me.daejeong.andromeda.common.validation.annotation.ValidUsername;

/**
 * 로그인 요청 DTO
 *
 * <p>흐름:
 *
 * <ul>
 *   <li>1. 사용자 인증 (loginId + password)
 *   <li>2. 기존 세션 확인
 *   <li>3-a. 기존 세션 없음 → 로그인 성공, 토큰 발급
 *   <li>3-b. 기존 세션 있음 + forceLogout=false → 409 SESSION_EXISTS
 *   <li>3-c. 기존 세션 있음 + forceLogout=true → 기존 세션 종료, 로그인 성공
 * </ul>
 */
@Builder
public record LoginRequest(
    /* 사용자 로그인 ID */
    @NotBlank(message = "로그인 ID는 필수입니다") @ValidUsername String loginId,

    /* 비밀번호 */
    @NotBlank(message = "비밀번호는 필수입니다") @ValidPassword String password,

    /* 기존 세션 강제 종료 여부 (기본값: false) */
    Boolean forceLogout) {

  /** forceLogout 기본값 처리 */
  public LoginRequest {
    if (forceLogout == null) {
      forceLogout = false;
    }
  }
}
