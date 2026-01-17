package me.daejeong.andromeda.common.dto.inbound;

import java.time.LocalDate;
import lombok.Builder;

/**
 * 입고 검색 조건
 *
 * @param receiptNumber 입고 번호 (LIKE 검색)
 * @param purchaseOrderId 발주서 ID
 * @param supplierId 공급사 ID
 * @param status 상태 (PENDING, INSPECTED, COMPLETED, CANCELLED)
 * @param receivedDateFrom 입고일 시작
 * @param receivedDateTo 입고일 종료
 * @param pendingInspection 검수 대기만
 */
@Builder
public record InboundReceiptSearchCondition(
    String receiptNumber,
    Long purchaseOrderId,
    Long supplierId,
    String status,
    LocalDate receivedDateFrom,
    LocalDate receivedDateTo,
    Boolean pendingInspection) {}
