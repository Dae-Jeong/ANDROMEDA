package me.daejeong.andromeda.api.controller.analytics;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.analytics.PurchaseAnalyticsDocs;
import me.daejeong.andromeda.api.dto.response.analytics.LeadTimeAnalysisResponse;
import me.daejeong.andromeda.api.dto.response.analytics.PurchaseBySupplierResponse;
import me.daejeong.andromeda.api.dto.response.analytics.PurchaseSummaryResponse;
import me.daejeong.andromeda.api.service.analytics.PurchaseAnalyticsService;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 구매 분석 API
 *
 * <p>구매 요약, 공급업체별 구매, 리드타임 분석을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/analytics/purchase")
@RequiredArgsConstructor
public class PurchaseAnalyticsController {

  private final PurchaseAnalyticsService purchaseAnalyticsService;

  /** 구매 요약 */
  @ApiDocs(PurchaseAnalyticsDocs.GetPurchaseSummary.class)
  @GetMapping("/summary")
  public ResponseEntity<ApiBody<PurchaseSummaryResponse>> getPurchaseSummary(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    return ApiResponse.ok(purchaseAnalyticsService.getPurchaseSummary(startDate, endDate, context));
  }

  /** 공급업체별 구매 */
  @ApiDocs(PurchaseAnalyticsDocs.GetPurchaseBySupplier.class)
  @GetMapping("/by-supplier")
  public ResponseEntity<ApiBody<PurchaseBySupplierResponse>> getPurchaseBySupplier(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    return ApiResponse.ok(
        purchaseAnalyticsService.getPurchaseBySupplier(startDate, endDate, context));
  }

  /** 리드타임 분석 */
  @ApiDocs(PurchaseAnalyticsDocs.GetLeadTimeAnalysis.class)
  @GetMapping("/lead-time")
  public ResponseEntity<ApiBody<LeadTimeAnalysisResponse>> getLeadTimeAnalysis(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    return ApiResponse.ok(
        purchaseAnalyticsService.getLeadTimeAnalysis(startDate, endDate, context));
  }
}
