package me.daejeong.andromeda.common.dto.inventory;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 재고 예약 해제 커맨드
 *
 * @param inventoryId 재고 ID
 * @param quantity 해제 수량
 * @param referenceType 참조 타입
 * @param referenceId 참조 ID
 */
@Builder
public record ReleaseReserveCommand(
    Long inventoryId, BigDecimal quantity, String referenceType, Long referenceId) {}
