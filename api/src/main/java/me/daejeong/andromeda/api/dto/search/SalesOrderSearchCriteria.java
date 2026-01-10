package me.daejeong.andromeda.api.dto.search;

import java.time.LocalDate;
import lombok.Builder;

/** 판매 주문 검색 조건 DTO */
@Builder
public record SalesOrderSearchCriteria(
    /* 주문 번호 (LIKE 검색) */
    String orderNumber,

    /* 고객 ID */
    Long customerId,

    /* 상태 (PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED) */
    String status,

    /* 생성일 시작 */
    LocalDate createdDateFrom,

    /* 생성일 종료 */
    LocalDate createdDateTo,

    /* 요청 배송일 시작 */
    LocalDate requestedDeliveryDateFrom,

    /* 요청 배송일 종료 */
    LocalDate requestedDeliveryDateTo,

    /* 생성자 ID */
    Long createdBy) {}
