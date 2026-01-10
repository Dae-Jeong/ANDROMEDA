package me.daejeong.andromeda.api.dto.request.inventory;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/* 재고 수준 수정 요청 DTO (부분 수정) */
@Builder
public record UpdateStockLevelRequest(
    /* 최소 재고 수준 */
    @PositiveOrZero(message = "최소 재고 수준은 0 이상이어야 합니다") BigDecimal minQuantity,

    /* 최대 재고 수준 */
    @PositiveOrZero(message = "최대 재고 수준은 0 이상이어야 합니다") BigDecimal maxQuantity,

    /* 발주점 */
    @PositiveOrZero(message = "발주점은 0 이상이어야 합니다") BigDecimal reorderPoint,

    /* 발주 수량 */
    @PositiveOrZero(message = "발주 수량은 0 이상이어야 합니다") BigDecimal reorderQuantity,

    /* 재고 보충 전략 */
    @Size(max = 30, message = "전략은 30자를 초과할 수 없습니다") String replenishmentStrategy,

    /* 활성 여부 */
    Boolean active) {}
