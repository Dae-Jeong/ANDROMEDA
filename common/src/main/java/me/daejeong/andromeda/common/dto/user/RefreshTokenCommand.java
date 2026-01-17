package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 토큰 갱신 커맨드
 *
 * @param refreshToken Refresh Token
 */
@Builder
public record RefreshTokenCommand(String refreshToken) {}
