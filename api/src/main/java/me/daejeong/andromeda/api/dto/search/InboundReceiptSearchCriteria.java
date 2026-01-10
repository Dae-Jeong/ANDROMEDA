package me.daejeong.andromeda.api.dto.search;

import java.time.LocalDate;
import lombok.Builder;

/** 입고 검색 조건 DTO */
@Builder
public record InboundReceiptSearchCriteria(
    /* 입고 번호 (LIKE 검색) */
    String receiptNumber,

    /* 발주서 ID */
    Long purchaseOrderId,

    /* 공급사 ID */
    Long supplierId,

    /* 상태 (PENDING, INSPECTED, COMPLETED, CANCELLED) */
    String status,

    /* 입고일 시작 */
    LocalDate receivedDateFrom,

    /* 입고일 종료 */
    LocalDate receivedDateTo,

    /* 검수 대기만 */
    Boolean pendingInspection) {}
