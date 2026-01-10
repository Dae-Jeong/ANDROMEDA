package me.daejeong.andromeda.api.dto.request.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import me.daejeong.andromeda.common.validation.annotation.ValidPassword;
import me.daejeong.andromeda.common.validation.annotation.ValidUsername;

/* 로그인 요청 DTO */
@Builder
public record LoginRequest(
    /* 사용자 로그인 ID */
    @NotBlank(message = "로그인 ID는 필수입니다") @ValidUsername String loginId,

    /* 비밀번호 */
    @NotBlank(message = "비밀번호는 필수입니다") @ValidPassword String password) {}
