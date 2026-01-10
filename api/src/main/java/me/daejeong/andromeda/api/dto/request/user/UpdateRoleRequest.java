package me.daejeong.andromeda.api.dto.request.user;

import jakarta.validation.constraints.Size;
import lombok.Builder;

/* 역할 수정 요청 DTO (부분 수정) */
@Builder
public record UpdateRoleRequest(
    /* 역할 이름 */
    @Size(max = 100, message = "역할 이름은 100자를 초과할 수 없습니다") String name,

    /* 설명 */
    @Size(max = 500, message = "설명은 500자를 초과할 수 없습니다") String description,

    /* 활성 여부 */
    Boolean active) {}
