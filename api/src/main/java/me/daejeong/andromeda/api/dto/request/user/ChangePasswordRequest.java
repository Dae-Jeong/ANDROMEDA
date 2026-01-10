package me.daejeong.andromeda.api.dto.request.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/* 비밀번호 변경 요청 DTO */
@Builder
public record ChangePasswordRequest(
    /* 현재 비밀번호 */
    @NotBlank(message = "현재 비밀번호는 필수입니다") String currentPassword,

    /* 새 비밀번호 (최소 8자, 영문 대소문자, 숫자, 특수문자 중 3종 이상 조합) */
    @NotBlank(message = "새 비밀번호는 필수입니다") @Size(min = 8, max = 100, message = "새 비밀번호는 8자 이상이어야 합니다")
        String newPassword) {}
