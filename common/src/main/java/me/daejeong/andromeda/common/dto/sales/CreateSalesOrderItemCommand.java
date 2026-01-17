package me.daejeong.andromeda.common.dto.sales;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 판매 주문 품목 생성 커맨드
 *
 * @param productId 제품 ID
 * @param quantity 주문 수량
 * @param unit 사용 단위 코드
 * @param unitPrice 단위당 가격
 * @param notes 비고
 */
@Builder
public record CreateSalesOrderItemCommand(
    Long productId, BigDecimal quantity, String unit, BigDecimal unitPrice, String notes) {}
