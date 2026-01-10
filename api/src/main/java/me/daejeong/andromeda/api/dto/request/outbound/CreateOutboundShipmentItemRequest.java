package me.daejeong.andromeda.api.dto.request.outbound;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/**
 * 출고 품목 생성 요청 DTO
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>salesOrderItemId: 주문 품목과 연결
 *   <li>lotId: 어떤 LOT에서 출고하는지 (FIFO 할당 기반)
 *   <li>복수 LOT 할당 시 품목이 분할되어 여러 개 생성됨
 *   <li>allow_decimal=false 단위(BOX 등)는 기본 단위(EA)로 분할 기록
 * </ul>
 */
@Builder
public record CreateOutboundShipmentItemRequest(
    /* 주문 품목 ID */
    @NotNull(message = "주문 품목 ID는 필수입니다") Long salesOrderItemId,

    /* LOT ID */
    @NotNull(message = "LOT ID는 필수입니다") Long lotId,

    /* 출고 수량 */
    @NotNull(message = "출고 수량은 필수입니다") @Positive(message = "출고 수량은 양수여야 합니다") BigDecimal quantity,

    /* 사용 단위 (EA로 분할된 경우 EA) */
    @NotBlank(message = "단위는 필수입니다") @Size(max = 20, message = "단위 코드는 20자를 초과할 수 없습니다")
        String unit,

    /* 비고 */
    @Size(max = 500, message = "비고는 500자를 초과할 수 없습니다") String notes) {}
