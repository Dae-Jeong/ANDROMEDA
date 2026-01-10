package me.daejeong.andromeda.api.dto.search;

import lombok.Builder;

/**
 * 카테고리 검색 조건 DTO
 *
 * <p>사용: GET /categories
 */
@Builder
public record CategorySearchCriteria(
    /* 카테고리 코드 (부분 일치) */
    String code,

    /* 카테고리 이름 (부분 일치) */
    String name,

    /* 상위 카테고리 ID */
    Long parentId,

    /* 최상위 카테고리만 (parentId IS NULL) */
    Boolean rootOnly,

    /* 활성 여부 */
    Boolean active) {}
