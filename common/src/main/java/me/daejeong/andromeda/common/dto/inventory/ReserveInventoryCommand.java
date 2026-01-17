package me.daejeong.andromeda.common.dto.inventory;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 재고 예약 커맨드
 *
 * @param inventoryId 재고 ID
 * @param quantity 예약 수량
 * @param referenceType 참조 타입 (SALES_ORDER, PICKING_TASK 등)
 * @param referenceId 참조 ID
 */
@Builder
public record ReserveInventoryCommand(
    Long inventoryId, BigDecimal quantity, String referenceType, Long referenceId) {}
