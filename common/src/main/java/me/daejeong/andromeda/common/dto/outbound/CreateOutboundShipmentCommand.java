package me.daejeong.andromeda.common.dto.outbound;

import java.util.List;
import lombok.Builder;

/**
 * 출고 생성 커맨드
 *
 * @param salesOrderId 판매 주문 ID
 * @param carrier 운송사
 * @param deliveryAddress 배송 주소
 * @param items 출고 품목 목록
 * @param notes 비고
 */
@Builder
public record CreateOutboundShipmentCommand(
    Long salesOrderId,
    String carrier,
    String deliveryAddress,
    List<CreateOutboundShipmentItemCommand> items,
    String notes) {}
