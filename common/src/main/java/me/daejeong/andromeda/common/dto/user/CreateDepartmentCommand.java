package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 부서 생성 커맨드
 *
 * @param code 부서 코드
 * @param name 부서 이름
 * @param parentDepartmentId 상위 부서 ID
 * @param description 설명
 */
@Builder
public record CreateDepartmentCommand(
    String code, String name, Long parentDepartmentId, String description) {}
