package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 고객별 매출 분석 응답 DTO
 *
 * <p>사용: GET /analytics/sales/by-customer
 */
@Builder
public record SalesByCustomerResponse(
    /* 고객 ID */
    Long customerId,

    /* 고객 코드 */
    String customerCode,

    /* 고객 이름 */
    String customerName,

    /* 고객 등급 (VIP, REGULAR 등) */
    String customerGrade,

    /* 주문 건수 */
    Long orderCount,

    /* 매출액 */
    BigDecimal revenue,

    /* 전체 매출 대비 비율 (%) */
    BigDecimal revenueRatio,

    /* 평균 주문 금액 */
    BigDecimal averageOrderAmount,

    /* 전기 대비 증감률 (%) */
    BigDecimal growthRate,

    /* 순위 */
    Integer rank) {}
