package me.daejeong.andromeda.api.dto.search;

import java.time.LocalDate;
import lombok.Builder;

/** 출고 검색 조건 DTO */
@Builder
public record OutboundShipmentSearchCriteria(
    /* 출고 번호 (LIKE 검색) */
    String shipmentNumber,

    /* 판매 주문 ID */
    Long salesOrderId,

    /* 고객 ID */
    Long customerId,

    /* 상태 (PENDING, SHIPPED, DELIVERED, CANCELLED) */
    String status,

    /* 운송사 */
    String carrier,

    /* 출고일 시작 */
    LocalDate shippedDateFrom,

    /* 출고일 종료 */
    LocalDate shippedDateTo) {}
