package me.daejeong.andromeda.common.dto.outbound;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 피킹 품목 확인 커맨드
 *
 * @param lotId LOT ID
 * @param locationId 로케이션 ID
 * @param pickedQuantity 실제 피킹 수량
 * @param notes 비고
 */
@Builder
public record PickingItemConfirmCommand(
    Long lotId, Long locationId, BigDecimal pickedQuantity, String notes) {}
