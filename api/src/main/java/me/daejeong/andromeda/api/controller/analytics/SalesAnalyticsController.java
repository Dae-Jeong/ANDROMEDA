package me.daejeong.andromeda.api.controller.analytics;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.analytics.SalesAnalyticsDocs;
import me.daejeong.andromeda.api.dto.response.analytics.RevenueRecognitionResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByCategoryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByCustomerResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByProductResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesSummaryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesTrendResponse;
import me.daejeong.andromeda.api.mapper.analytics.AnalyticsMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.analytics.SalesAnalyticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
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

  private final SalesAnalyticsService salesAnalyticsService;
  private final AnalyticsMapper analyticsMapper;

  /** 매출 요약 */
  @ApiDocs(SalesAnalyticsDocs.GetSalesSummary.class)
  @GetMapping("/summary")
  public ResponseEntity<ApiBody<SalesSummaryResponse>> getSalesSummary(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    var serviceContext = analyticsMapper.toServiceContext(context);
    var info = salesAnalyticsService.getSalesSummary(startDate, endDate, serviceContext);
    return ApiResponse.ok(analyticsMapper.toResponse(info));
  }

  /** 고객별 매출 */
  @ApiDocs(SalesAnalyticsDocs.GetSalesByCustomer.class)
  @GetMapping("/by-customer")
  public ResponseEntity<ApiBody<SalesByCustomerResponse>> getSalesByCustomer(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    var serviceContext = analyticsMapper.toServiceContext(context);
    var info = salesAnalyticsService.getSalesByCustomer(startDate, endDate, serviceContext);
    return ApiResponse.ok(analyticsMapper.toResponse(info));
  }

  /** 제품별 매출 */
  @ApiDocs(SalesAnalyticsDocs.GetSalesByProduct.class)
  @GetMapping("/by-product")
  public ResponseEntity<ApiBody<SalesByProductResponse>> getSalesByProduct(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    var serviceContext = analyticsMapper.toServiceContext(context);
    var info = salesAnalyticsService.getSalesByProduct(startDate, endDate, serviceContext);
    return ApiResponse.ok(analyticsMapper.toResponse(info));
  }

  /** 카테고리별 매출 */
  @ApiDocs(SalesAnalyticsDocs.GetSalesByCategory.class)
  @GetMapping("/by-category")
  public ResponseEntity<ApiBody<SalesByCategoryResponse>> getSalesByCategory(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    var serviceContext = analyticsMapper.toServiceContext(context);
    var info = salesAnalyticsService.getSalesByCategory(startDate, endDate, serviceContext);
    return ApiResponse.ok(analyticsMapper.toResponse(info));
  }

  /** 매출 추이 */
  @ApiDocs(SalesAnalyticsDocs.GetSalesTrend.class)
  @GetMapping("/trend")
  public ResponseEntity<ApiBody<SalesTrendResponse>> getSalesTrend(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @RequestParam(defaultValue = "DAILY") String granularity,
      @Context RequestContext context) {
    var serviceContext = analyticsMapper.toServiceContext(context);
    var info = salesAnalyticsService.getSalesTrend(startDate, endDate, granularity, serviceContext);
    return ApiResponse.ok(analyticsMapper.toResponse(info));
  }

  /** 수익 인식 분석 */
  @ApiDocs(SalesAnalyticsDocs.GetRevenueRecognition.class)
  @GetMapping("/revenue-recognition")
  public ResponseEntity<ApiBody<RevenueRecognitionResponse>> getRevenueRecognition(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    var serviceContext = analyticsMapper.toServiceContext(context);
    var info = salesAnalyticsService.getRevenueRecognition(startDate, endDate, serviceContext);
    return ApiResponse.ok(analyticsMapper.toResponse(info));
  }
}
