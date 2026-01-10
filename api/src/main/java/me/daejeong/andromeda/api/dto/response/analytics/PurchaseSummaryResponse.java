package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

/**
 * 발주 요약 응답 DTO
 *
 * <p>사용: GET /analytics/purchase/summary
 */
@Builder
public record PurchaseSummaryResponse(
    /* 기간 시작일 */
    LocalDate startDate,

    /* 기간 종료일 */
    LocalDate endDate,

    /* 총 발주 건수 */
    Long totalOrderCount,

    /* 총 발주 금액 */
    BigDecimal totalOrderAmount,

    /* 승인된 발주 건수 */
    Long approvedOrderCount,

    /* 승인된 발주 금액 */
    BigDecimal approvedOrderAmount,

    /* 입고 완료 건수 */
    Long completedOrderCount,

    /* 입고 완료 금액 */
    BigDecimal completedOrderAmount,

    /* 평균 발주 금액 */
    BigDecimal averageOrderAmount,

    /* 평균 리드타임 (일) */
    BigDecimal averageLeadTimeDays,

    /* 공급사 수 */
    Long supplierCount,

    /* 전기 대비 발주금액 증감률 (%) */
    BigDecimal growthRate,

    /* 전기 발주 금액 */
    BigDecimal previousPeriodAmount) {}
