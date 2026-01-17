package me.daejeong.andromeda.common.dto.inbound;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 입고 접수 정보
 *
 * @param id 입고 ID
 * @param receiptNumber 입고 번호
 * @param purchaseOrderId 발주서 ID
 * @param purchaseOrderNumber 발주 번호
 * @param supplierId 공급사 ID
 * @param supplierCode 공급사 코드
 * @param supplierName 공급사 이름
 * @param status 입고 상태 (PENDING, INSPECTED, COMPLETED, CANCELLED)
 * @param receivedDate 입고일
 * @param notes 비고
 * @param items 품목 목록
 * @param inspectedBy 검수자 ID
 * @param inspectedByName 검수자 이름
 * @param inspectedAt 검수일시
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param createdByName 생성자 이름
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record InboundReceiptInfo(
    Long id,
    String receiptNumber,
    Long purchaseOrderId,
    String purchaseOrderNumber,
    Long supplierId,
    String supplierCode,
    String supplierName,
    String status,
    LocalDate receivedDate,
    String notes,
    List<InboundReceiptItemInfo> items,
    Long inspectedBy,
    String inspectedByName,
    LocalDateTime inspectedAt,
    LocalDateTime createdAt,
    Long createdBy,
    String createdByName,
    LocalDateTime updatedAt,
    Long updatedBy) {}
