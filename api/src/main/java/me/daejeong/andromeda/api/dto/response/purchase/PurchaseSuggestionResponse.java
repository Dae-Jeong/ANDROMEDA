package me.daejeong.andromeda.api.dto.response.purchase;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 발주 제안 응답 DTO
 *
 * <p>생성 배경:
 *
 * <ul>
 *   <li>배치 Job이 StockLevel.reorderPoint 이하 재고 감지
 *   <li>replenishmentStrategy에 따라 발주 수량 계산
 *   <li>기본 공급사(supplier_product 매핑) 자동 선정
 * </ul>
 */
@Builder
public record PurchaseSuggestionResponse(
    /* 제안 ID */
    Long id,

    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* 공급사 ID */
    Long supplierId,

    /* 공급사 이름 */
    String supplierName,

    /* 현재 재고 수량 */
    BigDecimal currentQuantity,

    /* 발주점 */
    BigDecimal reorderPoint,

    /* 제안 발주 수량 */
    BigDecimal suggestedQuantity,

    /* 제안 사용 단위 */
    String suggestedUnit,

    /* 예상 단가 */
    BigDecimal estimatedUnitPrice,

    /* 예상 총액 */
    BigDecimal estimatedTotalAmount,

    /* 보충 전략 */
    String replenishmentStrategy,

    /* 상태 (PENDING, APPROVED, REJECTED) */
    String status,

    /* 승인/거부 사유 */
    String decisionReason,

    /* 생성된 발주서 ID (승인 시) */
    Long purchaseOrderId,

    /* 제안 생성일시 */
    LocalDateTime suggestedAt,

    /* 처리일시 */
    LocalDateTime processedAt,

    /* 처리자 ID */
    Long processedBy,

    /* 처리자 이름 */
    String processedByName) {}
