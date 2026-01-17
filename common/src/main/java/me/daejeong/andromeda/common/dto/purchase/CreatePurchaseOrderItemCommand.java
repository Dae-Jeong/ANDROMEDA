package me.daejeong.andromeda.common.dto.purchase;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 발주 품목 생성 커맨드
 *
 * @param productId 제품 ID
 * @param quantity 발주 수량
 * @param unit 사용 단위 코드 (BOX, EA 등)
 * @param unitPrice 단위당 가격
 * @param notes 비고
 */
@Builder
public record CreatePurchaseOrderItemCommand(
    Long productId, BigDecimal quantity, String unit, BigDecimal unitPrice, String notes) {}
