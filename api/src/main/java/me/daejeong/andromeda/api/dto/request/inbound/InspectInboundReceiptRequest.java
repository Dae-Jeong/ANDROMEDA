package me.daejeong.andromeda.api.dto.request.inbound;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Builder;

/**
 * 입고 검수 요청 DTO
 *
 * <p>흐름: PENDING → INSPECTED
 *
 * <p>처리 내용:
 *
 * <ul>
 *   <li>각 품목별 양품/불량 수량 확인
 *   <li>양품에 대해 LOT 자동 생성
 *   <li>Inventory.quantity 증가 (양품 수량만)
 *   <li>InventoryTransaction 기록 (INBOUND)
 * </ul>
 *
 * <p>영향 범위: LOT, Inventory, InventoryTransaction
 */
@Builder
public record InspectInboundReceiptRequest(
    /* 검수 품목 목록 */
    @NotEmpty(message = "최소 1개 이상의 검수 항목이 필요합니다") @Valid
        List<InspectInboundReceiptItemRequest> items,

    /* 검수 메모 */
    @Size(max = 1000, message = "검수 메모는 1000자를 초과할 수 없습니다") String inspectionNotes) {}
