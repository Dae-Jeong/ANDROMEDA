package me.daejeong.andromeda.common.dto.outbound;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 출고 품목 수정 커맨드
 *
 * @param quantity 출고 수량
 * @param notes 비고
 */
@Builder
public record UpdateOutboundShipmentItemCommand(BigDecimal quantity, String notes) {}
