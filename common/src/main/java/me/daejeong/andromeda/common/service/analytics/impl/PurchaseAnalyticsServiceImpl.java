package me.daejeong.andromeda.common.service.analytics.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.analytics.LeadTimeAnalysisInfo;
import me.daejeong.andromeda.common.dto.analytics.PurchaseBySupplierInfo;
import me.daejeong.andromeda.common.dto.analytics.PurchaseSummaryInfo;
import me.daejeong.andromeda.common.service.analytics.PurchaseAnalyticsService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 구매 분석 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseAnalyticsServiceImpl implements PurchaseAnalyticsService {

  @Override
  public PurchaseSummaryInfo getPurchaseSummary(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    // TODO: 실제 Repository 연동 후 구매 집계 쿼리 구현 필요
    return PurchaseSummaryInfo.builder()
        .startDate(startDate)
        .endDate(endDate)
        .totalOrderCount(0L)
        .totalOrderAmount(BigDecimal.ZERO)
        .approvedOrderCount(0L)
        .approvedOrderAmount(BigDecimal.ZERO)
        .completedOrderCount(0L)
        .completedOrderAmount(BigDecimal.ZERO)
        .averageOrderAmount(BigDecimal.ZERO)
        .averageLeadTimeDays(BigDecimal.ZERO)
        .supplierCount(0L)
        .growthRate(BigDecimal.ZERO)
        .previousPeriodAmount(BigDecimal.ZERO)
        .build();
  }

  @Override
  public PurchaseBySupplierInfo getPurchaseBySupplier(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    // TODO: 실제 Repository 연동 후 공급사별 구매 집계 쿼리 구현 필요
    return PurchaseBySupplierInfo.builder()
        .supplierId(null)
        .supplierCode(null)
        .supplierName(null)
        .orderCount(0L)
        .orderAmount(BigDecimal.ZERO)
        .orderRatio(BigDecimal.ZERO)
        .completedCount(0L)
        .completedAmount(BigDecimal.ZERO)
        .averageLeadTimeDays(BigDecimal.ZERO)
        .onTimeDeliveryRate(BigDecimal.ZERO)
        .acceptanceRate(BigDecimal.ZERO)
        .growthRate(BigDecimal.ZERO)
        .rank(null)
        .build();
  }

  @Override
  public LeadTimeAnalysisInfo getLeadTimeAnalysis(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    // TODO: 실제 Repository 연동 후 리드타임 분석 쿼리 구현 필요
    return LeadTimeAnalysisInfo.builder()
        .startDate(startDate)
        .endDate(endDate)
        .analyzedOrderCount(0L)
        .overallAverageLeadTime(BigDecimal.ZERO)
        .minLeadTime(null)
        .maxLeadTime(null)
        .onTimeDeliveryRate(BigDecimal.ZERO)
        .delayedDeliveryCount(0L)
        .averageDelayDays(BigDecimal.ZERO)
        .supplierLeadTimes(List.of())
        .productLeadTimes(List.of())
        .build();
  }
}
