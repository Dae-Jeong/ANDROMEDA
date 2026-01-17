package me.daejeong.andromeda.common.dto.inventory;

import lombok.Builder;

/**
 * 재고 검색 조건
 *
 * @param productId 제품 ID
 * @param productName 제품명 (LIKE 검색)
 * @param locationId 로케이션 ID
 * @param lotId LOT ID
 * @param lowStock 재고 부족만
 * @param availableOnly 가용 재고만
 */
@Builder
public record InventorySearchCondition(
    Long productId,
    String productName,
    Long locationId,
    Long lotId,
    Boolean lowStock,
    Boolean availableOnly) {}
