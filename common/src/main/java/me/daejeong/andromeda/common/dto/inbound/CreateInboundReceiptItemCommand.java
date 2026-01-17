package me.daejeong.andromeda.common.dto.inbound;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 입고 품목 생성 커맨드
 *
 * @param purchaseOrderItemId 발주 품목 ID (선택, 발주 연결 시)
 * @param productId 제품 ID
 * @param receivedQuantity 수령 수량
 * @param unit 사용 단위 코드
 * @param notes 비고
 */
@Builder
public record CreateInboundReceiptItemCommand(
    Long purchaseOrderItemId,
    Long productId,
    BigDecimal receivedQuantity,
    String unit,
    String notes) {}
