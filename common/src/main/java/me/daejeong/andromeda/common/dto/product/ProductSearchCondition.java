package me.daejeong.andromeda.common.dto.product;

import lombok.Builder;

/**
 * 제품 검색 조건
 *
 * @param name 제품명 (LIKE 검색)
 * @param code 제품 코드 (LIKE 검색)
 * @param barcode 바코드 (완전 일치)
 * @param categoryId 카테고리 ID
 * @param supplierId 공급사 ID
 * @param active 활성 여부
 */
@Builder
public record ProductSearchCondition(
    String name, String code, String barcode, Long categoryId, Long supplierId, Boolean active) {}
