package me.daejeong.andromeda.api.dto.response.sales;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 판매 주문 품목 응답 DTO
 *
 * <p>단위 변환:
 *
 * <ul>
 *   <li>unitSnapshot: 주문 확정 시점의 사용 단위
 *   <li>conversionRateSnapshot: 확정 시점의 변환 비율
 *   <li>baseQuantity: 기본 단위 환산 수량
 * </ul>
 */
@Builder
public record SalesOrderItemResponse(
    /* 품목 ID */
    Long id,

    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* 주문 수량 */
    BigDecimal quantity,

    /* 사용 단위 스냅샷 */
    String unitSnapshot,

    /* 변환 비율 스냅샷 */
    BigDecimal conversionRateSnapshot,

    /* 기본 단위 환산 수량 */
    BigDecimal baseQuantity,

    /* 단위당 가격 */
    BigDecimal unitPrice,

    /* 품목 총액 */
    BigDecimal amount,

    /* 출고된 수량 (기본 단위) */
    BigDecimal shippedQuantity,

    /* 미출고 수량 (기본 단위) */
    BigDecimal remainingQuantity,

    /* 비고 */
    String notes) {}
