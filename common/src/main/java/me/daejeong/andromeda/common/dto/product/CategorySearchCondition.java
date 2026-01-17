package me.daejeong.andromeda.common.dto.product;

import lombok.Builder;

/**
 * 카테고리 검색 조건
 *
 * @param code 카테고리 코드 (부분 일치)
 * @param name 카테고리 이름 (부분 일치)
 * @param parentId 상위 카테고리 ID
 * @param rootOnly 최상위 카테고리만 조회
 * @param active 활성 여부
 */
@Builder
public record CategorySearchCondition(
    String code, String name, Long parentId, Boolean rootOnly, Boolean active) {}
