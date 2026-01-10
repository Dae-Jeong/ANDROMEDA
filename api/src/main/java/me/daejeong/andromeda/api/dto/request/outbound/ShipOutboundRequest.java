package me.daejeong.andromeda.api.dto.request.outbound;

import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
 * 출고 처리 요청 DTO
 *
 * <p>흐름: PENDING → SHIPPED
 *
 * <p>처리 내용:
 *
 * <ul>
 *   <li>실제 재고 차감: Inventory.quantity -= 출고 수량
 *   <li>예약 해제: Inventory.reservedQuantity -= 출고 수량
 *   <li>InventoryTransaction 기록 (OUTBOUND)
 *   <li>배송 추적 시작
 * </ul>
 *
 * <p>영향 범위: Inventory (quantity, reservedQuantity), InventoryTransaction
 */
@Builder
public record ShipOutboundRequest(
    /* 송장 번호 */
    @Size(max = 100, message = "송장 번호는 100자를 초과할 수 없습니다") String trackingNumber,

    /* 출고 메모 */
    @Size(max = 500, message = "출고 메모는 500자를 초과할 수 없습니다") String shipmentNotes) {}
