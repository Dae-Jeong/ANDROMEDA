package me.daejeong.andromeda.api.dto.response.user;

import lombok.Builder;

/* 로그인 응답 DTO */
@Builder
public record LoginResponse(
    /* Access Token (유효 기간 30분) */
    String accessToken,

    /* Refresh Token (유효 기간 1일) */
    String refreshToken,

    /* 토큰 타입 (Bearer) */
    String tokenType,

    /* Access Token 만료 시간 (초 단위) */
    Long expiresIn,

    /* 사용자 정보 */
    UserResponse user) {}
