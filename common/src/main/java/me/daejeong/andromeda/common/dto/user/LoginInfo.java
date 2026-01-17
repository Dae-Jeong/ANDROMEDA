package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 로그인 정보
 *
 * @param accessToken Access Token
 * @param refreshToken Refresh Token
 * @param tokenType 토큰 타입 (Bearer)
 * @param expiresIn Access Token 만료 시간 (초 단위)
 * @param user 사용자 정보
 */
@Builder
public record LoginInfo(
    String accessToken, String refreshToken, String tokenType, Long expiresIn, UserInfo user) {}
