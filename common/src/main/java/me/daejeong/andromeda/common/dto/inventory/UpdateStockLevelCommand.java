package me.daejeong.andromeda.common.dto.inventory;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 재고 수준 수정 커맨드
 *
 * @param minQuantity 최소 재고 수준
 * @param maxQuantity 최대 재고 수준
 * @param reorderPoint 발주점
 * @param reorderQuantity 발주 수량
 * @param replenishmentStrategy 재고 보충 전략
 * @param active 활성 여부
 */
@Builder
public record UpdateStockLevelCommand(
    BigDecimal minQuantity,
    BigDecimal maxQuantity,
    BigDecimal reorderPoint,
    BigDecimal reorderQuantity,
    String replenishmentStrategy,
    Boolean active) {}
