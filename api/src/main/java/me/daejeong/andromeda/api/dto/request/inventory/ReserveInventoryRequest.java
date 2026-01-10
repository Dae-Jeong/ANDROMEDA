package me.daejeong.andromeda.api.dto.request.inventory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/* 재고 예약 요청 DTO */
@Builder
public record ReserveInventoryRequest(
    /* 재고 ID */
    @NotNull(message = "재고 ID는 필수입니다") Long inventoryId,

    /* 예약 수량 */
    @NotNull(message = "예약 수량은 필수입니다") @Positive(message = "예약 수량은 양수여야 합니다") BigDecimal quantity,

    /* 참조 타입 (SALES_ORDER, PICKING_TASK 등) */
    @NotBlank(message = "참조 타입은 필수입니다") @Size(max = 50, message = "참조 타입은 50자를 초과할 수 없습니다")
        String referenceType,

    /* 참조 ID */
    @NotNull(message = "참조 ID는 필수입니다") Long referenceId) {}
