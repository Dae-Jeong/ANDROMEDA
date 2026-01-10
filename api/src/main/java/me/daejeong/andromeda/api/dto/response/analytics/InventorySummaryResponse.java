package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import lombok.Builder;

/** 재고 현황 요약 응답 DTO */
@Builder
public record InventorySummaryResponse(
    /* 창고 ID (null이면 전체) */
    Long warehouseId,

    /* 창고 이름 */
    String warehouseName,

    /* 총 제품 종류 */
    Long totalProductCount,

    /* 총 LOT 수 */
    Long totalLotCount,

    /* 총 재고 수량 (기본 단위 합계) */
    BigDecimal totalQuantity,

    /* 총 예약 수량 */
    BigDecimal totalReservedQuantity,

    /* 총 가용 수량 */
    BigDecimal totalAvailableQuantity,

    /* 재고 부족 제품 수 (availableQuantity <= reorderPoint) */
    Long lowStockProductCount,

    /* 유통기한 임박 LOT 수 */
    Long expiringLotCount,

    /* 장기 재고 LOT 수 (Dead Stock) */
    Long deadStockLotCount) {}
