package me.daejeong.andromeda.api.dto.search;

import lombok.Builder;

/**
 * 제품 검색 조건 DTO
 *
 * <p>사용: GET /api/v1/products?name=노트북&code=PRD&categoryId=1&supplierId=1
 */
@Builder
public record ProductSearchCriteria(
    /* 제품명 (LIKE 검색) */
    String name,

    /* 제품 코드 (LIKE 검색) */
    String code,

    /* 바코드 (완전 일치) */
    String barcode,

    /* 카테고리 ID */
    Long categoryId,

    /* 공급사 ID */
    Long supplierId,

    /* 활성 여부 */
    Boolean active) {}
