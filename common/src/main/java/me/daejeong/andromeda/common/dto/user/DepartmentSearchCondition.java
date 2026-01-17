package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 부서 검색 조건
 *
 * @param code 부서 코드 (부분 일치)
 * @param name 부서 이름 (부분 일치)
 * @param parentId 상위 부서 ID
 * @param rootOnly 최상위 부서만 (parentId IS NULL)
 * @param active 활성 여부
 */
@Builder
public record DepartmentSearchCondition(
    String code, String name, Long parentId, Boolean rootOnly, Boolean active) {}
