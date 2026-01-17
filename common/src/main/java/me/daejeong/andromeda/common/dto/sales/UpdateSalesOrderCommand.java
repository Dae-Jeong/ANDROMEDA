package me.daejeong.andromeda.common.dto.sales;

import java.time.LocalDate;
import lombok.Builder;

/**
 * 판매 주문 수정 커맨드
 *
 * @param customerId 고객 ID
 * @param requestedDeliveryDate 요청 배송일
 * @param deliveryAddress 배송 주소
 * @param notes 비고
 */
@Builder
public record UpdateSalesOrderCommand(
    Long customerId, LocalDate requestedDeliveryDate, String deliveryAddress, String notes) {}
