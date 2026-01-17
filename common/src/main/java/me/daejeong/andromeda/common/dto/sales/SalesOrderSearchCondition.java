package me.daejeong.andromeda.common.dto.sales;

import java.time.LocalDate;
import lombok.Builder;

/**
 * 판매 주문 검색 조건
 *
 * @param orderNumber 주문 번호 (LIKE 검색)
 * @param customerId 고객 ID
 * @param status 상태 (PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED)
 * @param createdDateFrom 생성일 시작
 * @param createdDateTo 생성일 종료
 * @param requestedDeliveryDateFrom 요청 배송일 시작
 * @param requestedDeliveryDateTo 요청 배송일 종료
 * @param createdBy 생성자 ID
 */
@Builder
public record SalesOrderSearchCondition(
    String orderNumber,
    Long customerId,
    String status,
    LocalDate createdDateFrom,
    LocalDate createdDateTo,
    LocalDate requestedDeliveryDateFrom,
    LocalDate requestedDeliveryDateTo,
    Long createdBy) {}
