package me.daejeong.andromeda.common.service.analytics;

import java.time.LocalDate;
import me.daejeong.andromeda.common.dto.analytics.RevenueRecognitionInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesByCategoryInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesByCustomerInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesByProductInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesSummaryInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesTrendInfo;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 판매 분석 서비스 */
public interface SalesAnalyticsService {

  /** 판매 요약 조회 */
  SalesSummaryInfo getSalesSummary(LocalDate startDate, LocalDate endDate, ServiceContext context);

  /** 고객별 판매 조회 */
  SalesByCustomerInfo getSalesByCustomer(
      LocalDate startDate, LocalDate endDate, ServiceContext context);

  /** 상품별 판매 조회 */
  SalesByProductInfo getSalesByProduct(
      LocalDate startDate, LocalDate endDate, ServiceContext context);

  /** 카테고리별 판매 조회 */
  SalesByCategoryInfo getSalesByCategory(
      LocalDate startDate, LocalDate endDate, ServiceContext context);

  /** 판매 추세 조회 */
  SalesTrendInfo getSalesTrend(
      LocalDate startDate, LocalDate endDate, String granularity, ServiceContext context);

  /** 매출 인식 조회 */
  RevenueRecognitionInfo getRevenueRecognition(
      LocalDate startDate, LocalDate endDate, ServiceContext context);
}
