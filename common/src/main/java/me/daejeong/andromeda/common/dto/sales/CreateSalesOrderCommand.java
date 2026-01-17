package me.daejeong.andromeda.common.dto.sales;

import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 판매 주문 생성 커맨드
 *
 * @param customerId 고객 ID
 * @param requestedDeliveryDate 요청 배송일
 * @param deliveryAddress 배송 주소
 * @param items 주문 품목 목록
 * @param notes 비고
 */
@Builder
public record CreateSalesOrderCommand(
    Long customerId,
    LocalDate requestedDeliveryDate,
    String deliveryAddress,
    List<CreateSalesOrderItemCommand> items,
    String notes) {}
