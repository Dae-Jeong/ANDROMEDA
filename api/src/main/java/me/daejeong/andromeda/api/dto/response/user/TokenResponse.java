package me.daejeong.andromeda.api.dto.response.user;

import lombok.Builder;

/* Token 갱신 응답 DTO */
@Builder
public record TokenResponse(
    /* Access Token */
    String accessToken,

    /* Refresh Token */
    String refreshToken,

    /* 토큰 타입 (Bearer) */
    String tokenType,

    /* Access Token 만료 시간 (초 단위) */
    Long expiresIn) {}
