package me.daejeong.andromeda.api.dto.request.inventory;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/* 재고 수준 설정 요청 DTO */
@Builder
public record CreateStockLevelRequest(
    /* 제품 ID */
    @NotNull(message = "제품 ID는 필수입니다") Long productId,

    /* 로케이션 ID */
    @NotNull(message = "로케이션 ID는 필수입니다") Long locationId,

    /* 최소 재고 수준 */
    @NotNull(message = "최소 재고 수준은 필수입니다") @PositiveOrZero(message = "최소 재고 수준은 0 이상이어야 합니다")
        BigDecimal minQuantity,

    /* 최대 재고 수준 */
    @PositiveOrZero(message = "최대 재고 수준은 0 이상이어야 합니다") BigDecimal maxQuantity,

    /* 발주점 (reorder point) */
    @NotNull(message = "발주점은 필수입니다") @PositiveOrZero(message = "발주점은 0 이상이어야 합니다")
        BigDecimal reorderPoint,

    /* 발주 수량 */
    @PositiveOrZero(message = "발주 수량은 0 이상이어야 합니다") BigDecimal reorderQuantity,

    /* 재고 보충 전략 (FIXED, DEMAND_BASED, SAFETY_STOCK) */
    @Size(max = 30, message = "전략은 30자를 초과할 수 없습니다") String replenishmentStrategy) {}
