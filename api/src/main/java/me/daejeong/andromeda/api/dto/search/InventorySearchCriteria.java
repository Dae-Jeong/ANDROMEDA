package me.daejeong.andromeda.api.dto.search;

import lombok.Builder;

/**
 * 재고 검색 조건 DTO
 *
 * <p>사용: GET /api/v1/inventory?productId=1&locationId=2&lotId=3&lowStock=true
 */
@Builder
public record InventorySearchCriteria(
    /* 제품 ID */
    Long productId,

    /* 제품명 (LIKE 검색) */
    String productName,

    /* 로케이션 ID */
    Long locationId,

    /* LOT ID */
    Long lotId,

    /* 재고 부족만 (availableQuantity <= reorderPoint) */
    Boolean lowStock,

    /* 가용 재고만 (availableQuantity > 0) */
    Boolean availableOnly) {}
