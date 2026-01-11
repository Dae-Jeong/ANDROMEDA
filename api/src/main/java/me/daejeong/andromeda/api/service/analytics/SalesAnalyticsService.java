package me.daejeong.andromeda.api.service.analytics;

import java.time.LocalDate;
import me.daejeong.andromeda.api.dto.response.analytics.RevenueRecognitionResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByCategoryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByCustomerResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByProductResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesSummaryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesTrendResponse;
import me.daejeong.andromeda.api.support.RequestContext;

/** 판매 분석 서비스 */
public interface SalesAnalyticsService {

  /** 판매 요약 조회 */
  SalesSummaryResponse getSalesSummary(
      LocalDate startDate, LocalDate endDate, RequestContext context);

  /** 고객별 판매 조회 */
  SalesByCustomerResponse getSalesByCustomer(
      LocalDate startDate, LocalDate endDate, RequestContext context);

  /** 상품별 판매 조회 */
  SalesByProductResponse getSalesByProduct(
      LocalDate startDate, LocalDate endDate, RequestContext context);

  /** 카테고리별 판매 조회 */
  SalesByCategoryResponse getSalesByCategory(
      LocalDate startDate, LocalDate endDate, RequestContext context);

  /** 판매 추세 조회 */
  SalesTrendResponse getSalesTrend(
      LocalDate startDate, LocalDate endDate, String granularity, RequestContext context);

  /** 매출 인식 조회 */
  RevenueRecognitionResponse getRevenueRecognition(
      LocalDate startDate, LocalDate endDate, RequestContext context);
}
