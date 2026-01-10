package me.daejeong.andromeda.api.dto.request.inventory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/* 재고 조정 요청 DTO */
@Builder
public record AdjustInventoryRequest(
    /* 재고 ID */
    @NotNull(message = "재고 ID는 필수입니다") Long inventoryId,

    /* 조정 수량 (양수: 증가, 음수: 감소) */
    @NotNull(message = "조정 수량은 필수입니다") BigDecimal adjustmentQuantity,

    /* 조정 사유 (DAMAGE, LOSS, FOUND, CORRECTION, OTHER) */
    @NotBlank(message = "조정 사유는 필수입니다") @Size(max = 50, message = "조정 사유는 50자를 초과할 수 없습니다")
        String reason,

    /* 조정 상세 설명 */
    @Size(max = 1000, message = "상세 설명은 1000자를 초과할 수 없습니다") String notes) {}
