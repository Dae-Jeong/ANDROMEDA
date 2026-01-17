package me.daejeong.andromeda.common.dto.outbound;

import java.time.LocalDate;
import lombok.Builder;

/**
 * 출고 검색 조건
 *
 * @param shipmentNumber 출고 번호 (LIKE 검색)
 * @param salesOrderId 판매 주문 ID
 * @param customerId 고객 ID
 * @param status 상태 (PENDING, SHIPPED, DELIVERED, CANCELLED)
 * @param carrier 운송사
 * @param shippedDateFrom 출고일 시작
 * @param shippedDateTo 출고일 종료
 */
@Builder
public record OutboundShipmentSearchCondition(
    String shipmentNumber,
    Long salesOrderId,
    Long customerId,
    String status,
    String carrier,
    LocalDate shippedDateFrom,
    LocalDate shippedDateTo) {}
