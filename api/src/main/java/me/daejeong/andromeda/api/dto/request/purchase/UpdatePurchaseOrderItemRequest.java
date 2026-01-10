package me.daejeong.andromeda.api.dto.request.purchase;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/**
 * 발주 품목 수정 요청 DTO (부분 수정)
 *
 * <p>제약: 발주서가 PENDING 상태일 때만 수정 가능
 */
@Builder
public record UpdatePurchaseOrderItemRequest(
    /* 발주 수량 */
    @Positive(message = "발주 수량은 양수여야 합니다") BigDecimal quantity,

    /* 사용 단위 코드 */
    @Size(max = 20, message = "단위 코드는 20자를 초과할 수 없습니다") String unit,

    /* 단위당 가격 */
    @Positive(message = "단가는 양수여야 합니다") BigDecimal unitPrice,

    /* 비고 */
    @Size(max = 500, message = "비고는 500자를 초과할 수 없습니다") String notes) {}
