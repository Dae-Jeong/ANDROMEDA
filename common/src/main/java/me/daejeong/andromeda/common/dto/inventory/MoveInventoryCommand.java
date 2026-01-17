package me.daejeong.andromeda.common.dto.inventory;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 재고 이동 커맨드
 *
 * @param inventoryId 이동 대상 재고 ID
 * @param quantity 이동 수량
 * @param toLocationId 이동 대상 로케이션 ID
 * @param reason 이동 사유
 */
@Builder
public record MoveInventoryCommand(
    Long inventoryId, BigDecimal quantity, Long toLocationId, String reason) {}
