package me.daejeong.andromeda.api.dto.request.user;

import jakarta.validation.constraints.Size;
import lombok.Builder;
import me.daejeong.andromeda.common.validation.annotation.ValidEmail;
import me.daejeong.andromeda.common.validation.annotation.ValidPhone;

/* 사용자 수정 요청 DTO (부분 수정) */
@Builder
public record UpdateUserRequest(
    /* 사용자 이름 */
    @Size(max = 100, message = "사용자 이름은 100자를 초과할 수 없습니다") String name,

    /* 이메일 */
    @ValidEmail @Size(max = 255, message = "이메일은 255자를 초과할 수 없습니다") String email,

    /* 전화번호 */
    @ValidPhone String phone,

    /* 부서 ID */
    Long departmentId,

    /* 활성 여부 */
    Boolean active) {}
