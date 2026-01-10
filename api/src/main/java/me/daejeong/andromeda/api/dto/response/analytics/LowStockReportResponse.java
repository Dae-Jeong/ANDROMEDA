package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 재고 부족 보고서 응답 DTO
 *
 * <p>사용: GET /analytics/inventory/low-stock-report
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>재고 수준 정책 (stock_level) 기준 부족 판정
 *   <li>발주 필요 품목 파악
 *   <li>긴급도별 분류 (Critical, Warning, Notice)
 * </ul>
 */
@Builder
public record LowStockReportResponse(
    /* 기준일 */
    LocalDate asOfDate,

    /* 총 부족 품목 수 */
    Long totalLowStockCount,

    /* Critical (재고 0 또는 매우 부족) 품목 수 */
    Long criticalCount,

    /* Warning (재주문점 이하) 품목 수 */
    Long warningCount,

    /* Notice (안전재고 이하) 품목 수 */
    Long noticeCount,

    /* 부족 품목 상세 */
    List<LowStockItem> items) {

  /** 재고 부족 품목 */
  @Builder
  public record LowStockItem(
      /* 제품 ID */
      Long productId,

      /* 제품 코드 */
      String productCode,

      /* 제품 이름 */
      String productName,

      /* 카테고리 이름 */
      String categoryName,

      /* 로케이션 ID */
      Long locationId,

      /* 로케이션 코드 */
      String locationCode,

      /* 창고 이름 */
      String warehouseName,

      /* 긴급도 (CRITICAL, WARNING, NOTICE) */
      String severity,

      /* 현재 가용 재고 (기본 단위) */
      BigDecimal availableQuantity,

      /* 재주문점 */
      BigDecimal reorderPoint,

      /* 안전재고 */
      BigDecimal safetyStock,

      /* 부족 수량 (재주문점 - 가용재고) */
      BigDecimal shortageQuantity,

      /* 권장 발주 수량 */
      BigDecimal suggestedOrderQuantity,

      /* 예상 소진일 (현재 판매 속도 기준) */
      LocalDate estimatedStockoutDate,

      /* 진행 중인 발주 여부 */
      Boolean hasPendingOrder,

      /* 진행 중인 발주 수량 */
      BigDecimal pendingOrderQuantity,

      /* 예상 입고일 */
      LocalDate expectedInboundDate) {}
}
