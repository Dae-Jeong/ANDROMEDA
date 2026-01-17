package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 부서 수정 커맨드
 *
 * @param name 부서 이름
 * @param parentDepartmentId 상위 부서 ID
 * @param description 설명
 * @param active 활성 여부
 */
@Builder
public record UpdateDepartmentCommand(
    String name, Long parentDepartmentId, String description, Boolean active) {}
