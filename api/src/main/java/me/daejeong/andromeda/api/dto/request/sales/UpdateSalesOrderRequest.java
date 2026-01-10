package me.daejeong.andromeda.api.dto.request.sales;

import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Builder;

/**
 * 판매 주문 수정 요청 DTO (부분 수정)
 *
 * <p>제약: PENDING 상태에서만 수정 가능
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>CONFIRMED 이후에는 이미 재고가 예약되어 수정 불가
 *   <li>수정 필요 시 취소 후 재주문
 * </ul>
 */
@Builder
public record UpdateSalesOrderRequest(
    /* 고객 ID */
    Long customerId,

    /* 요청 배송일 */
    LocalDate requestedDeliveryDate,

    /* 배송 주소 */
    @Size(max = 500, message = "배송 주소는 500자를 초과할 수 없습니다") String deliveryAddress,

    /* 비고 */
    @Size(max = 1000, message = "비고는 1000자를 초과할 수 없습니다") String notes) {}
