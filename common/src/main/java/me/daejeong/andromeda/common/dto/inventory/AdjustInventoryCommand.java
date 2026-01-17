package me.daejeong.andromeda.common.dto.inventory;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 재고 조정 커맨드
 *
 * @param inventoryId 재고 ID
 * @param adjustmentQuantity 조정 수량 (양수: 증가, 음수: 감소)
 * @param reason 조정 사유
 * @param notes 조정 상세 설명
 */
@Builder
public record AdjustInventoryCommand(
    Long inventoryId, BigDecimal adjustmentQuantity, String reason, String notes) {}
