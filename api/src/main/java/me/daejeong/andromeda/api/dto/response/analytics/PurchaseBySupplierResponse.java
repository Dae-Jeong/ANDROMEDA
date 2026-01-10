package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 공급사별 발주 분석 응답 DTO
 *
 * <p>사용: GET /analytics/purchase/by-supplier
 */
@Builder
public record PurchaseBySupplierResponse(
    /* 공급사 ID */
    Long supplierId,

    /* 공급사 코드 */
    String supplierCode,

    /* 공급사 이름 */
    String supplierName,

    /* 발주 건수 */
    Long orderCount,

    /* 발주 금액 */
    BigDecimal orderAmount,

    /* 전체 발주 대비 비율 (%) */
    BigDecimal orderRatio,

    /* 입고 완료 건수 */
    Long completedCount,

    /* 입고 완료 금액 */
    BigDecimal completedAmount,

    /* 평균 리드타임 (일) */
    BigDecimal averageLeadTimeDays,

    /* 정시 입고율 (%) */
    BigDecimal onTimeDeliveryRate,

    /* 양품율 (%) */
    BigDecimal acceptanceRate,

    /* 전기 대비 증감률 (%) */
    BigDecimal growthRate,

    /* 순위 */
    Integer rank) {}
