package me.daejeong.andromeda.api.dto.response.purchase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 발주서 응답 DTO
 *
 * <p>상태 흐름: PENDING → APPROVED → RECEIVED/PARTIAL → COMPLETED
 */
@Builder
public record PurchaseOrderResponse(
    /* 발주서 ID */
    Long id,

    /* 발주 번호 (자동 생성, 예: PO-2024-00001) */
    String orderNumber,

    /* 공급사 ID */
    Long supplierId,

    /* 공급사 코드 */
    String supplierCode,

    /* 공급사 이름 */
    String supplierName,

    /* 발주 상태 (PENDING, APPROVED, REJECTED, RECEIVED, PARTIAL, COMPLETED, CANCELLED) */
    String status,

    /* 예상 배송일 */
    LocalDate expectedDeliveryDate,

    /* 실제 입고일 */
    LocalDate actualDeliveryDate,

    /* 발주 총액 */
    BigDecimal totalAmount,

    /* 비고 */
    String notes,

    /* 품목 목록 */
    List<PurchaseOrderItemResponse> items,

    /* 승인자 ID */
    Long approvedBy,

    /* 승인자 이름 */
    String approvedByName,

    /* 승인일시 */
    LocalDateTime approvedAt,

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
