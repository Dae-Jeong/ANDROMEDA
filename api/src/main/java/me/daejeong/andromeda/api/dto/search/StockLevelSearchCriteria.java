package me.daejeong.andromeda.api.dto.search;

import lombok.Builder;

/**
 * 재고 수준 검색 조건 DTO
 *
 * <p>사용: GET /stock-levels
 */
@Builder
public record StockLevelSearchCriteria(
    /* 제품 ID */
    Long productId,

    /* 로케이션 ID */
    Long locationId,

    /* 창고 ID */
    Long warehouseId,

    /* 발주 전략 (FIXED_QUANTITY, FIXED_PERIOD, EOQ, MIN_MAX) */
    String reorderStrategy,

    /* 발주 필요 여부 (available <= reorderPoint) */
    Boolean reorderNeeded,

    /* 활성 여부 */
    Boolean active) {}
