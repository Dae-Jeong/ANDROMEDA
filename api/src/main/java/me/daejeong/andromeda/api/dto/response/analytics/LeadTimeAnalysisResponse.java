package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 발주 리드타임 분석 응답 DTO
 *
 * <p>사용: GET /analytics/purchase/lead-time
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>공급사별/제품별 리드타임 분석
 *   <li>발주 계획 수립에 활용
 *   <li>공급사 평가에 활용
 * </ul>
 */
@Builder
public record LeadTimeAnalysisResponse(
    /* 기간 시작일 */
    LocalDate startDate,

    /* 기간 종료일 */
    LocalDate endDate,

    /* 분석 대상 발주 건수 */
    Long analyzedOrderCount,

    /* 전체 평균 리드타임 (일) */
    BigDecimal overallAverageLeadTime,

    /* 전체 최소 리드타임 (일) */
    Integer minLeadTime,

    /* 전체 최대 리드타임 (일) */
    Integer maxLeadTime,

    /* 정시 입고율 (%) */
    BigDecimal onTimeDeliveryRate,

    /* 지연 입고 건수 */
    Long delayedDeliveryCount,

    /* 평균 지연 일수 */
    BigDecimal averageDelayDays,

    /* 공급사별 리드타임 */
    List<SupplierLeadTime> supplierLeadTimes,

    /* 제품별 리드타임 (상위 항목) */
    List<ProductLeadTime> productLeadTimes) {

  /** 공급사별 리드타임 */
  @Builder
  public record SupplierLeadTime(
      /* 공급사 ID */
      Long supplierId,

      /* 공급사 코드 */
      String supplierCode,

      /* 공급사 이름 */
      String supplierName,

      /* 발주 건수 */
      Long orderCount,

      /* 평균 리드타임 (일) */
      BigDecimal averageLeadTime,

      /* 최소 리드타임 (일) */
      Integer minLeadTime,

      /* 최대 리드타임 (일) */
      Integer maxLeadTime,

      /* 정시 입고율 (%) */
      BigDecimal onTimeDeliveryRate,

      /* 평균 지연 일수 */
      BigDecimal averageDelayDays) {}

  /** 제품별 리드타임 */
  @Builder
  public record ProductLeadTime(
      /* 제품 ID */
      Long productId,

      /* 제품 코드 */
      String productCode,

      /* 제품 이름 */
      String productName,

      /* 주요 공급사 이름 */
      String primarySupplierName,

      /* 발주 건수 */
      Long orderCount,

      /* 평균 리드타임 (일) */
      BigDecimal averageLeadTime,

      /* 권장 리드타임 (일) - 안전 버퍼 포함 */
      Integer recommendedLeadTime) {}
}
