package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 재고 회전율 분석 응답 DTO
 *
 * <p>계산: 재고 회전율 = 출고 수량 / 평균 재고 수량
 */
@Builder
public record InventoryTurnoverResponse(
    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* 기간 내 출고 수량 */
    BigDecimal soldQuantity,

    /* 평균 재고 수량 */
    BigDecimal averageInventory,

    /* 재고 회전율 */
    BigDecimal turnoverRate,

    /* 평균 재고 보유 일수 */
    BigDecimal daysOfInventory,

    /* 회전율 등급 (FAST, NORMAL, SLOW, DEAD) */
    String grade) {}
