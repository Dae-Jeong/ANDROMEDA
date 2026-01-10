package me.daejeong.andromeda.api.dto.request.outbound;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/**
 * 출고 품목 수정 요청 DTO
 *
 * <p>사용: PATCH /outbound-shipments/{shipmentId}/items/{itemId}
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>출고 전 (PENDING 상태)에만 수정 가능
 *   <li>수량 변경 시 LOT 재할당 필요할 수 있음
 *   <li>partial update: null 필드는 변경하지 않음
 * </ul>
 *
 * <p>제약사항:
 *
 * <ul>
 *   <li>SHIPPED 이후 상태에서는 수정 불가
 *   <li>수량은 할당된 LOT의 가용 수량 범위 내에서만 변경 가능
 * </ul>
 */
@Builder
public record UpdateOutboundShipmentItemRequest(
    /* 출고 수량 (변경 시) */
    @Positive(message = "출고 수량은 양수여야 합니다") BigDecimal quantity,

    /* 비고 */
    @Size(max = 500, message = "비고는 500자를 초과할 수 없습니다") String notes) {}
