package me.daejeong.andromeda.api.dto.request.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

/* Access Token 갱신 요청 DTO */
@Builder
public record RefreshTokenRequest(
    /* Refresh Token */
    @NotBlank(message = "Refresh Token은 필수입니다") String refreshToken) {}
