package me.daejeong.andromeda.api.dto.request.inventory;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/* 재고 이동 요청 DTO */
@Builder
public record MoveInventoryRequest(
    /* 이동 대상 재고 ID */
    @NotNull(message = "재고 ID는 필수입니다") Long inventoryId,

    /* 이동 수량 */
    @NotNull(message = "이동 수량은 필수입니다") @Positive(message = "이동 수량은 양수여야 합니다") BigDecimal quantity,

    /* 이동 대상 로케이션 ID */
    @NotNull(message = "대상 로케이션 ID는 필수입니다") Long toLocationId,

    /* 이동 사유 */
    @Size(max = 500, message = "이동 사유는 500자를 초과할 수 없습니다") String reason) {}
