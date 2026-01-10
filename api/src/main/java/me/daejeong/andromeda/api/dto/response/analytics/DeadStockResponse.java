package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 장기 재고 (Dead Stock) 분석 응답 DTO
 *
 * <p>사용: GET /analytics/inventory/dead-stock
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>일정 기간 이상 출고 없는 재고 파악
 *   <li>재고 회전율 개선 및 폐기 대상 파악
 *   <li>자본 동결 현황 분석
 * </ul>
 */
@Builder
public record DeadStockResponse(
    /* 기준일 */
    LocalDate asOfDate,

    /* 장기 재고 기준 일수 (예: 90일) */
    Integer deadStockThresholdDays,

    /* 장기 재고 총 가치 */
    BigDecimal totalDeadStockValue,

    /* 장기 재고 제품 수 */
    Long deadStockProductCount,

    /* 전체 재고 대비 장기 재고 비율 (%) */
    BigDecimal deadStockRatio,

    /* 장기 재고 상세 */
    List<DeadStockItem> items) {

  /** 장기 재고 품목 */
  @Builder
  public record DeadStockItem(
      /* 제품 ID */
      Long productId,

      /* 제품 코드 */
      String productCode,

      /* 제품 이름 */
      String productName,

      /* 카테고리 이름 */
      String categoryName,

      /* 로케이션 코드 */
      String locationCode,

      /* 창고 이름 */
      String warehouseName,

      /* 재고 수량 (기본 단위) */
      BigDecimal quantity,

      /* 재고 가치 */
      BigDecimal inventoryValue,

      /* 마지막 출고일 */
      LocalDate lastOutboundDate,

      /* 마지막 입고일 */
      LocalDate lastInboundDate,

      /* 출고 없는 일수 */
      Integer daysWithoutOutbound,

      /* 연간 회전율 */
      BigDecimal annualTurnoverRate,

      /* 권장 조치 (DISCOUNT, RETURN, DISPOSE) */
      String recommendedAction) {}
}
