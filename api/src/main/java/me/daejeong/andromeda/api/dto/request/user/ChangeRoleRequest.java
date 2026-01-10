package me.daejeong.andromeda.api.dto.request.user;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

/* 사용자 역할 변경 요청 DTO */
@Builder
public record ChangeRoleRequest(
    /* 새 역할 ID */
    @NotNull(message = "역할 ID는 필수입니다") Long roleId) {}
