package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

/**
 * 매출 요약 응답 DTO
 *
 * <p>사용 예:
 *
 * <ul>
 *   <li>일별 매출: GET /analytics/sales/summary?period=DAILY&date=2024-12-21
 *   <li>월별 매출: GET /analytics/sales/summary?period=MONTHLY&year=2024&month=12
 *   <li>기간별: GET /analytics/sales/summary?startDate=2024-12-01&endDate=2024-12-21
 * </ul>
 */
@Builder
public record SalesSummaryResponse(
    /* 기간 시작일 */
    LocalDate startDate,

    /* 기간 종료일 */
    LocalDate endDate,

    /* 총 주문 건수 */
    Long totalOrderCount,

    /* 총 매출액 */
    BigDecimal totalRevenue,

    /* 총 출고 건수 */
    Long totalShipmentCount,

    /* 총 출고 금액 */
    BigDecimal totalShippedAmount,

    /* 평균 주문 금액 */
    BigDecimal averageOrderAmount,

    /* 전기 대비 증감률 (%) */
    BigDecimal growthRate,

    /* 전기 매출액 */
    BigDecimal previousPeriodRevenue) {}
