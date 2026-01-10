package me.daejeong.andromeda.api.dto.search;

import java.time.LocalDate;
import lombok.Builder;

/**
 * 발주서 검색 조건 DTO
 *
 * <p>사용: GET /api/v1/purchase-orders?supplierId=1&status=PENDING&createdDateFrom=2024-12-01
 */
@Builder
public record PurchaseOrderSearchCriteria(
    /* 발주 번호 (LIKE 검색) */
    String orderNumber,

    /* 공급사 ID */
    Long supplierId,

    /* 상태 (PENDING, APPROVED, REJECTED, RECEIVED, PARTIAL, COMPLETED, CANCELLED) */
    String status,

    /* 생성일 시작 */
    LocalDate createdDateFrom,

    /* 생성일 종료 */
    LocalDate createdDateTo,

    /* 예상 배송일 시작 */
    LocalDate expectedDeliveryDateFrom,

    /* 예상 배송일 종료 */
    LocalDate expectedDeliveryDateTo,

    /* 생성자 ID */
    Long createdBy) {}
