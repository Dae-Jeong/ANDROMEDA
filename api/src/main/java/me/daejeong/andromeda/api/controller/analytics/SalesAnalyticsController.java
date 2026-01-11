package me.daejeong.andromeda.api.controller.analytics;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.response.analytics.RevenueRecognitionResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByCategoryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByCustomerResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByProductResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesSummaryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesTrendResponse;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 매출 분석 API
 *
 * <p>매출 요약, 고객별/제품별/카테고리별 매출, 매출 추이, 수익 인식 분석을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/analytics/sales")
@RequiredArgsConstructor
public class SalesAnalyticsController {

  // private final SalesAnalyticsService salesAnalyticsService;

  /** 매출 요약 */
  @GetMapping("/summary")
  public ApiResponse<SalesSummaryResponse> getSalesSummary(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("SalesAnalyticsService 구현 필요");
  }

  /** 고객별 매출 */
  @GetMapping("/by-customer")
  public ApiResponse<SalesByCustomerResponse> getSalesByCustomer(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("SalesAnalyticsService 구현 필요");
  }

  /** 제품별 매출 */
  @GetMapping("/by-product")
  public ApiResponse<SalesByProductResponse> getSalesByProduct(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("SalesAnalyticsService 구현 필요");
  }

  /** 카테고리별 매출 */
  @GetMapping("/by-category")
  public ApiResponse<SalesByCategoryResponse> getSalesByCategory(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("SalesAnalyticsService 구현 필요");
  }

  /** 매출 추이 */
  @GetMapping("/trend")
  public ApiResponse<SalesTrendResponse> getSalesTrend(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @RequestParam(defaultValue = "DAILY") String granularity,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("SalesAnalyticsService 구현 필요");
  }

  /** 수익 인식 분석 */
  @GetMapping("/revenue-recognition")
  public ApiResponse<RevenueRecognitionResponse> getRevenueRecognition(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("SalesAnalyticsService 구현 필요");
  }
}
