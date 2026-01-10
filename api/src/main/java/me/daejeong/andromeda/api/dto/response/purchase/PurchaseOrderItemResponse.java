package me.daejeong.andromeda.api.dto.response.purchase;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 발주 품목 응답 DTO
 *
 * <p>단위 변환:
 *
 * <ul>
 *   <li>unitSnapshot: 발주 시점의 사용 단위 (BOX, EA 등)
 *   <li>conversionRateSnapshot: 발주 시점의 변환 비율
 *   <li>baseQuantity: 기본 단위 환산 수량 (quantity × conversionRate)
 * </ul>
 */
@Builder
public record PurchaseOrderItemResponse(
    /* 품목 ID */
    Long id,

    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* 발주 수량 */
    BigDecimal quantity,

    /* 사용 단위 스냅샷 */
    String unitSnapshot,

    /* 변환 비율 스냅샷 */
    BigDecimal conversionRateSnapshot,

    /* 기본 단위 환산 수량 */
    BigDecimal baseQuantity,

    /* 단위당 가격 */
    BigDecimal unitPrice,

    /* 품목 총액 (quantity × unitPrice) */
    BigDecimal amount,

    /* 입고된 수량 (기본 단위) */
    BigDecimal receivedQuantity,

    /* 미입고 수량 (기본 단위) */
    BigDecimal remainingQuantity,

    /* 비고 */
    String notes) {}
