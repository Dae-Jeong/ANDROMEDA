package me.daejeong.andromeda.api.dto.request.sales;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
 * 판매 주문 취소 요청 DTO
 *
 * <p>흐름: PENDING/CONFIRMED → CANCELLED
 *
 * <p>처리 내용:
 *
 * <ul>
 *   <li>PENDING: 단순 상태 변경
 *   <li>CONFIRMED: LOT 할당 해제, reservedQuantity 원복
 *   <li>이미 출고 시작된 경우: 422 INVALID_TRANSITION
 * </ul>
 *
 * <p>영향 범위 (CONFIRMED 상태 취소 시):
 *
 * <ul>
 *   <li>SalesOrderAllocation 삭제
 *   <li>Inventory.reservedQuantity 감소 (예약 해제)
 * </ul>
 */
@Builder
public record CancelSalesOrderRequest(
    /* 취소 사유 (필수) */
    @NotBlank(message = "취소 사유는 필수입니다") @Size(max = 1000, message = "취소 사유는 1000자를 초과할 수 없습니다")
        String cancellationReason) {}
