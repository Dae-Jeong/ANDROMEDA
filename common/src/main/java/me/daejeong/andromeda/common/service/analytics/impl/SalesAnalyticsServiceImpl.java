package me.daejeong.andromeda.common.service.analytics.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.analytics.RevenueRecognitionInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesByCategoryInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesByCustomerInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesByProductInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesSummaryInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesTrendInfo;
import me.daejeong.andromeda.common.service.analytics.SalesAnalyticsService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 판매 분석 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesAnalyticsServiceImpl implements SalesAnalyticsService {

  @Override
  public SalesSummaryInfo getSalesSummary(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    // TODO: 실제 Repository 연동 후 매출 집계 쿼리 구현 필요
    return SalesSummaryInfo.builder()
        .startDate(startDate)
        .endDate(endDate)
        .totalOrderCount(0L)
        .totalRevenue(BigDecimal.ZERO)
        .totalShipmentCount(0L)
        .totalShippedAmount(BigDecimal.ZERO)
        .averageOrderAmount(BigDecimal.ZERO)
        .growthRate(BigDecimal.ZERO)
        .previousPeriodRevenue(BigDecimal.ZERO)
        .build();
  }

  @Override
  public SalesByCustomerInfo getSalesByCustomer(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public SalesByProductInfo getSalesByProduct(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    // TODO: 실제 Repository 연동 후 상품별 매출 집계 쿼리 구현 필요
    return SalesByProductInfo.builder()
        .productId(null)
        .productCode(null)
        .productName(null)
        .categoryName(null)
        .orderCount(0L)
        .soldQuantity(BigDecimal.ZERO)
        .revenue(BigDecimal.ZERO)
        .revenueRatio(BigDecimal.ZERO)
        .rank(null)
        .build();
  }

  @Override
  public SalesByCategoryInfo getSalesByCategory(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public SalesTrendInfo getSalesTrend(
      LocalDate startDate, LocalDate endDate, String granularity, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public RevenueRecognitionInfo getRevenueRecognition(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
