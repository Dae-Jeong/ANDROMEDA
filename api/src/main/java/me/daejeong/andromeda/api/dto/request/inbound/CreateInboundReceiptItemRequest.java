package me.daejeong.andromeda.api.dto.request.inbound;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/**
 * 입고 품목 생성 요청 DTO
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>purchaseOrderItemId: 발주 품목과 연결, 입고 수량 비교에 사용
 *   <li>receivedQuantity: 도착한 수량 (검수 전)
 *   <li>unit: 사용 단위, product_unit에서 conversion_rate 조회
 * </ul>
 */
@Builder
public record CreateInboundReceiptItemRequest(
    /* 발주 품목 ID (선택, 발주 연결 시) */
    Long purchaseOrderItemId,

    /* 제품 ID */
    @NotNull(message = "제품 ID는 필수입니다") Long productId,

    /* 수령 수량 */
    @NotNull(message = "수령 수량은 필수입니다") @Positive(message = "수령 수량은 양수여야 합니다")
        BigDecimal receivedQuantity,

    /* 사용 단위 코드 */
    @NotBlank(message = "단위는 필수입니다") @Size(max = 20, message = "단위 코드는 20자를 초과할 수 없습니다")
        String unit,

    /* 비고 */
    @Size(max = 500, message = "비고는 500자를 초과할 수 없습니다") String notes) {}
