package me.daejeong.andromeda.common.dto.purchase;

import java.time.LocalDate;
import lombok.Builder;

/**
 * 발주서 검색 조건
 *
 * @param orderNumber 발주 번호 (LIKE 검색)
 * @param supplierId 공급사 ID
 * @param status 상태 (PENDING, APPROVED, REJECTED, RECEIVED, PARTIAL, COMPLETED, CANCELLED)
 * @param createdDateFrom 생성일 시작
 * @param createdDateTo 생성일 종료
 * @param expectedDeliveryDateFrom 예상 배송일 시작
 * @param expectedDeliveryDateTo 예상 배송일 종료
 * @param createdBy 생성자 ID
 */
@Builder
public record PurchaseOrderSearchCondition(
    String orderNumber,
    Long supplierId,
    String status,
    LocalDate createdDateFrom,
    LocalDate createdDateTo,
    LocalDate expectedDeliveryDateFrom,
    LocalDate expectedDeliveryDateTo,
    Long createdBy) {}
