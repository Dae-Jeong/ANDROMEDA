package me.daejeong.andromeda.common.dto.purchase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 발주서 정보
 *
 * @param id 발주서 ID
 * @param orderNumber 발주 번호
 * @param supplierId 공급사 ID
 * @param supplierCode 공급사 코드
 * @param supplierName 공급사 이름
 * @param status 발주 상태 (PENDING, APPROVED, REJECTED, RECEIVED, PARTIAL, COMPLETED, CANCELLED)
 * @param expectedDeliveryDate 예상 배송일
 * @param actualDeliveryDate 실제 입고일
 * @param totalAmount 발주 총액
 * @param notes 비고
 * @param items 품목 목록
 * @param approvedBy 승인자 ID
 * @param approvedByName 승인자 이름
 * @param approvedAt 승인일시
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param createdByName 생성자 이름
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record PurchaseOrderInfo(
    Long id,
    String orderNumber,
    Long supplierId,
    String supplierCode,
    String supplierName,
    String status,
    LocalDate expectedDeliveryDate,
    LocalDate actualDeliveryDate,
    BigDecimal totalAmount,
    String notes,
    List<PurchaseOrderItemInfo> items,
    Long approvedBy,
    String approvedByName,
    LocalDateTime approvedAt,
    LocalDateTime createdAt,
    Long createdBy,
    String createdByName,
    LocalDateTime updatedAt,
    Long updatedBy) {}
