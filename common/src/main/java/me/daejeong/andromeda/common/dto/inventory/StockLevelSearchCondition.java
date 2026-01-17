package me.daejeong.andromeda.common.dto.inventory;

import lombok.Builder;

/**
 * 재고 수준 검색 조건
 *
 * @param productId 제품 ID
 * @param locationId 로케이션 ID
 * @param warehouseId 창고 ID
 * @param reorderStrategy 발주 전략
 * @param reorderNeeded 발주 필요 여부
 * @param active 활성 여부
 */
@Builder
public record StockLevelSearchCondition(
    Long productId,
    Long locationId,
    Long warehouseId,
    String reorderStrategy,
    Boolean reorderNeeded,
    Boolean active) {}
