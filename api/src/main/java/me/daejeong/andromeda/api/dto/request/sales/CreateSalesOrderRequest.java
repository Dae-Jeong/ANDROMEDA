package me.daejeong.andromeda.api.dto.request.sales;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 판매 주문 생성 요청 DTO
 *
 * <p>흐름: 주문 생성 (PENDING) → 확정 (CONFIRMED) → 출고 → 배송 완료
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>customerId: 고객별 주문 관리, 매출 분석에 활용
 *   <li>requestedDeliveryDate: 요청 배송일, 피킹 우선순위 결정에 사용
 *   <li>주문 생성 시 재고 예약 없음 (PENDING 상태)
 *   <li>확정 시점에 FIFO LOT 할당 및 재고 예약
 * </ul>
 */
@Builder
public record CreateSalesOrderRequest(
    /* 고객 ID */
    @NotNull(message = "고객 ID는 필수입니다") Long customerId,

    /* 요청 배송일 */
    LocalDate requestedDeliveryDate,

    /* 배송 주소 */
    @Size(max = 500, message = "배송 주소는 500자를 초과할 수 없습니다") String deliveryAddress,

    /* 주문 품목 목록 */
    @NotEmpty(message = "최소 1개 이상의 품목이 필요합니다") @Valid List<CreateSalesOrderItemRequest> items,

    /* 비고 */
    @Size(max = 1000, message = "비고는 1000자를 초과할 수 없습니다") String notes) {}
