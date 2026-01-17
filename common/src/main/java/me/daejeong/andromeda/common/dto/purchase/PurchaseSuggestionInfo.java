package me.daejeong.andromeda.common.dto.purchase;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 발주 제안 정보
 *
 * @param id 제안 ID
 * @param productId 제품 ID
 * @param productCode 제품 코드
 * @param productName 제품 이름
 * @param supplierId 공급사 ID
 * @param supplierName 공급사 이름
 * @param currentQuantity 현재 재고 수량
 * @param reorderPoint 발주점
 * @param suggestedQuantity 제안 발주 수량
 * @param suggestedUnit 제안 사용 단위
 * @param estimatedUnitPrice 예상 단가
 * @param estimatedTotalAmount 예상 총액
 * @param replenishmentStrategy 보충 전략
 * @param status 상태 (PENDING, APPROVED, REJECTED)
 * @param decisionReason 승인/거부 사유
 * @param purchaseOrderId 생성된 발주서 ID (승인 시)
 * @param suggestedAt 제안 생성일시
 * @param processedAt 처리일시
 * @param processedBy 처리자 ID
 * @param processedByName 처리자 이름
 */
@Builder
public record PurchaseSuggestionInfo(
    Long id,
    Long productId,
    String productCode,
    String productName,
    Long supplierId,
    String supplierName,
    BigDecimal currentQuantity,
    BigDecimal reorderPoint,
    BigDecimal suggestedQuantity,
    String suggestedUnit,
    BigDecimal estimatedUnitPrice,
    BigDecimal estimatedTotalAmount,
    String replenishmentStrategy,
    String status,
    String decisionReason,
    Long purchaseOrderId,
    LocalDateTime suggestedAt,
    LocalDateTime processedAt,
    Long processedBy,
    String processedByName) {}
