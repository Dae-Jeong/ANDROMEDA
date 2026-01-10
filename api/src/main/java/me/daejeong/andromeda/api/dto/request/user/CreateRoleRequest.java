package me.daejeong.andromeda.api.dto.request.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/* 역할 생성 요청 DTO */
@Builder
public record CreateRoleRequest(
    /* 역할 코드 (유일값) */
    @NotBlank(message = "역할 코드는 필수입니다") @Size(max = 50, message = "역할 코드는 50자를 초과할 수 없습니다")
        String code,

    /* 역할 이름 */
    @NotBlank(message = "역할 이름은 필수입니다") @Size(max = 100, message = "역할 이름은 100자를 초과할 수 없습니다")
        String name,

    /* 설명 (선택) */
    @Size(max = 500, message = "설명은 500자를 초과할 수 없습니다") String description) {}
