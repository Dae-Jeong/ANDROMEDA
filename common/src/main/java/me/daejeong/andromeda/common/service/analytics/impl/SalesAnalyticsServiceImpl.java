package me.daejeong.andromeda.common.service.analytics.impl;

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
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public SalesByCustomerInfo getSalesByCustomer(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public SalesByProductInfo getSalesByProduct(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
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
