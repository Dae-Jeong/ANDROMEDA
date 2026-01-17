package me.daejeong.andromeda.common.dto.inventory;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 재고 수준 생성 커맨드
 *
 * @param productId 제품 ID
 * @param locationId 로케이션 ID
 * @param minQuantity 최소 재고 수준
 * @param maxQuantity 최대 재고 수준
 * @param reorderPoint 발주점
 * @param reorderQuantity 발주 수량
 * @param replenishmentStrategy 재고 보충 전략
 */
@Builder
public record CreateStockLevelCommand(
    Long productId,
    Long locationId,
    BigDecimal minQuantity,
    BigDecimal maxQuantity,
    BigDecimal reorderPoint,
    BigDecimal reorderQuantity,
    String replenishmentStrategy) {}
