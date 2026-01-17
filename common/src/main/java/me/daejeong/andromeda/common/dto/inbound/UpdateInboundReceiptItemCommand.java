package me.daejeong.andromeda.common.dto.inbound;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 입고 품목 수정 커맨드
 *
 * @param receivedQuantity 수령 수량
 * @param unit 사용 단위 코드
 * @param notes 비고
 */
@Builder
public record UpdateInboundReceiptItemCommand(
    BigDecimal receivedQuantity, String unit, String notes) {}
