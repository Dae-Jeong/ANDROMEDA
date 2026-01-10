package me.daejeong.andromeda.api.dto.request.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import me.daejeong.andromeda.common.validation.annotation.ValidEmail;
import me.daejeong.andromeda.common.validation.annotation.ValidPassword;
import me.daejeong.andromeda.common.validation.annotation.ValidPhone;
import me.daejeong.andromeda.common.validation.annotation.ValidUsername;

/* 사용자 생성 요청 DTO */
@Builder
public record CreateUserRequest(
    /* 로그인 ID (영문, 숫자, 언더스코어만 허용, 4-50자) */
    @NotBlank(message = "로그인 ID는 필수입니다") @ValidUsername String loginId,

    /* 비밀번호 (최소 8자, 영문 대소문자, 숫자, 특수문자 중 3종 이상 조합) */
    @NotBlank(message = "비밀번호는 필수입니다") @ValidPassword String password,

    /* 사용자 이름 */
    @NotBlank(message = "사용자 이름은 필수입니다") @Size(max = 100, message = "사용자 이름은 100자를 초과할 수 없습니다")
        String name,

    /* 이메일 */
    @NotBlank(message = "이메일은 필수입니다")
        @ValidEmail
        @Size(max = 255, message = "이메일은 255자를 초과할 수 없습니다")
        String email,

    /* 전화번호 (선택) */
    @ValidPhone String phone,

    /* 부서 ID (선택) */
    Long departmentId,

    /* 역할 ID */
    @NotNull(message = "역할 ID는 필수입니다") Long roleId) {}
