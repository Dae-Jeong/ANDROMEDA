package me.daejeong.andromeda.api.dto.request.user;

import jakarta.validation.constraints.Size;
import lombok.Builder;

/* 부서 수정 요청 DTO (부분 수정) */
@Builder
public record UpdateDepartmentRequest(
    /* 부서 이름 */
    @Size(max = 100, message = "부서 이름은 100자를 초과할 수 없습니다") String name,

    /* 상위 부서 ID */
    Long parentDepartmentId,

    /* 설명 */
    @Size(max = 500, message = "설명은 500자를 초과할 수 없습니다") String description,

    /* 활성 여부 */
    Boolean active) {}
