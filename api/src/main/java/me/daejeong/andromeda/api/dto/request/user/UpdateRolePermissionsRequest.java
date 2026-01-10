package me.daejeong.andromeda.api.dto.request.user;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Builder;

/* 역할 권한 전체 교체 요청 DTO */
@Builder
public record UpdateRolePermissionsRequest(
    /* 권한 코드 목록 */
    @NotEmpty(message = "최소 1개 이상의 권한이 필요합니다") List<String> permissions) {}
