package me.daejeong.andromeda.api.dto.response.inbound;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 입고 응답 DTO
 *
 * <p>상태 흐름: PENDING → INSPECTED → COMPLETED
 */
@Builder
public record InboundReceiptResponse(
    /* 입고 ID */
    Long id,

    /* 입고 번호 (자동 생성, 예: IR-2024-00001) */
    String receiptNumber,

    /* 발주서 ID */
    Long purchaseOrderId,

    /* 발주 번호 */
    String purchaseOrderNumber,

    /* 공급사 ID */
    Long supplierId,

    /* 공급사 코드 */
    String supplierCode,

    /* 공급사 이름 */
    String supplierName,

    /* 입고 상태 (PENDING, INSPECTED, COMPLETED, CANCELLED) */
    String status,

    /* 입고일 */
    LocalDate receivedDate,

    /* 비고 */
    String notes,

    /* 품목 목록 */
    List<InboundReceiptItemResponse> items,

    /* 검수자 ID */
    Long inspectedBy,

    /* 검수자 이름 */
    String inspectedByName,

    /* 검수일시 */
    LocalDateTime inspectedAt,

    /* 생성일시 */
    LocalDateTime createdAt,

    /* 생성자 ID */
    Long createdBy,

    /* 생성자 이름 */
    String createdByName,

    /* 수정일시 */
    LocalDateTime updatedAt,

    /* 수정자 ID */
    Long updatedBy) {}
