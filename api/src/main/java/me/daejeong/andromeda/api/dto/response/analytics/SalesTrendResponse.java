package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 매출 추이 응답 DTO
 *
 * <p>사용: GET /analytics/sales/trends
 *
 * <p>시계열 데이터로 차트 렌더링에 활용
 */
@Builder
public record SalesTrendResponse(
    /* 기간 시작일 */
    LocalDate startDate,

    /* 기간 종료일 */
    LocalDate endDate,

    /* 집계 단위 (DAILY, WEEKLY, MONTHLY) */
    String aggregationType,

    /* 총 매출액 */
    BigDecimal totalRevenue,

    /* 총 주문 건수 */
    Long totalOrderCount,

    /* 평균 일별 매출 */
    BigDecimal averageDailyRevenue,

    /* 전기 대비 증감률 (%) */
    BigDecimal growthRate,

    /* 추이 데이터 */
    List<TrendDataPoint> dataPoints) {

  /** 추이 데이터 포인트 */
  @Builder
  public record TrendDataPoint(
      /* 날짜 (집계 단위 시작일) */
      LocalDate date,

      /* 기간 라벨 (2024-W01, 2024-12 등) */
      String periodLabel,

      /* 주문 건수 */
      Long orderCount,

      /* 매출액 */
      BigDecimal revenue,

      /* 전기 대비 증감률 (%) */
      BigDecimal growthRate) {}
}
