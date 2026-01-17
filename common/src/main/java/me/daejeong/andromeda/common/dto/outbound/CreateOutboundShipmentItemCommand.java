package me.daejeong.andromeda.common.dto.outbound;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 출고 품목 생성 커맨드
 *
 * @param salesOrderItemId 주문 품목 ID
 * @param lotId LOT ID
 * @param quantity 출고 수량
 * @param unit 사용 단위
 * @param notes 비고
 */
@Builder
public record CreateOutboundShipmentItemCommand(
    Long salesOrderItemId, Long lotId, BigDecimal quantity, String unit, String notes) {}
