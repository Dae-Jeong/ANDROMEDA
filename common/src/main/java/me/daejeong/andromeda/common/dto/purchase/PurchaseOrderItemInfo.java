package me.daejeong.andromeda.common.dto.purchase;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 발주 품목 정보
 *
 * @param id 품목 ID
 * @param productId 제품 ID
 * @param productCode 제품 코드
 * @param productName 제품 이름
 * @param quantity 발주 수량
 * @param unitSnapshot 사용 단위 스냅샷
 * @param conversionRateSnapshot 변환 비율 스냅샷
 * @param baseQuantity 기본 단위 환산 수량
 * @param unitPrice 단위당 가격
 * @param amount 품목 총액 (quantity x unitPrice)
 * @param receivedQuantity 입고된 수량 (기본 단위)
 * @param remainingQuantity 미입고 수량 (기본 단위)
 * @param notes 비고
 */
@Builder
public record PurchaseOrderItemInfo(
    Long id,
    Long productId,
    String productCode,
    String productName,
    BigDecimal quantity,
    String unitSnapshot,
    BigDecimal conversionRateSnapshot,
    BigDecimal baseQuantity,
    BigDecimal unitPrice,
    BigDecimal amount,
    BigDecimal receivedQuantity,
    BigDecimal remainingQuantity,
    String notes) {}
