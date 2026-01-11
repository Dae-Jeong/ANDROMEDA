package me.daejeong.andromeda.api.controller.analytics;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.response.analytics.LeadTimeAnalysisResponse;
import me.daejeong.andromeda.api.dto.response.analytics.PurchaseBySupplierResponse;
import me.daejeong.andromeda.api.dto.response.analytics.PurchaseSummaryResponse;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.format.annotation.DateTimeFormat;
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

  // private final PurchaseAnalyticsService purchaseAnalyticsService;

  /** 구매 요약 */
  @GetMapping("/summary")
  public ApiResponse<PurchaseSummaryResponse> getPurchaseSummary(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseAnalyticsService 구현 필요");
  }

  /** 공급업체별 구매 */
  @GetMapping("/by-supplier")
  public ApiResponse<PurchaseBySupplierResponse> getPurchaseBySupplier(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseAnalyticsService 구현 필요");
  }

  /** 리드타임 분석 */
  @GetMapping("/lead-time")
  public ApiResponse<LeadTimeAnalysisResponse> getLeadTimeAnalysis(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseAnalyticsService 구현 필요");
  }
}
