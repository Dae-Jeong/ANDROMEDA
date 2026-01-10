package me.daejeong.andromeda.api.dto.search;

import lombok.Builder;

/**
 * 역할 검색 조건 DTO
 *
 * <p>사용: GET /roles
 */
@Builder
public record RoleSearchCriteria(
    /* 역할 코드 (부분 일치) */
    String code,

    /* 역할 이름 (부분 일치) */
    String name,

    /* 활성 여부 */
    Boolean active) {}
