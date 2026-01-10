package me.daejeong.andromeda.api.dto.request.sales;

import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
 * 판매 주문 확정 요청 DTO
 *
 * <p>흐름: PENDING → CONFIRMED
 *
 * <p>처리 내용:
 *
 * <ul>
 *   <li>가용 재고 확인 (availableQuantity >= 주문 수량)
 *   <li>FIFO 순서로 LOT 할당 (manufactureDate ASC, id ASC)
 *   <li>SalesOrderAllocation 생성 (품목별 LOT 할당 내역)
 *   <li>할당된 LOT별 Inventory.reservedQuantity 증가
 * </ul>
 *
 * <p>실패 조건:
 *
 * <ul>
 *   <li>가용 재고 부족: 422 INSUFFICIENT
 *   <li>LOT 할당 불가 (유통기한 만료 등): 422 EXPIRED
 * </ul>
 *
 * <p>영향 범위: SalesOrderAllocation, Inventory.reservedQuantity
 */
@Builder
public record ConfirmSalesOrderRequest(
    /* 확정 메모 */
    @Size(max = 500, message = "확정 메모는 500자를 초과할 수 없습니다") String confirmNotes) {}
