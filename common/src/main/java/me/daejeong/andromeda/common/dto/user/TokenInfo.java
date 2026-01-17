package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 토큰 정보
 *
 * @param accessToken Access Token
 * @param refreshToken Refresh Token
 * @param tokenType 토큰 타입 (Bearer)
 * @param expiresIn Access Token 만료 시간 (초 단위)
 */
@Builder
public record TokenInfo(
    String accessToken, String refreshToken, String tokenType, Long expiresIn) {}
