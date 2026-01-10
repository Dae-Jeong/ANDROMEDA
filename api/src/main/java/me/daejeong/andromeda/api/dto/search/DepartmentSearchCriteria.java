package me.daejeong.andromeda.api.dto.search;

import lombok.Builder;

/**
 * 부서 검색 조건 DTO
 *
 * <p>사용: GET /departments
 */
@Builder
public record DepartmentSearchCriteria(
    /* 부서 코드 (부분 일치) */
    String code,

    /* 부서 이름 (부분 일치) */
    String name,

    /* 상위 부서 ID */
    Long parentId,

    /* 최상위 부서만 (parentId IS NULL) */
    Boolean rootOnly,

    /* 활성 여부 */
    Boolean active) {}
