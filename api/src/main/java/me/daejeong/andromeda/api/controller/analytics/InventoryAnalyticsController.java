package me.daejeong.andromeda.api.controller.analytics;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.analytics.InventoryAnalyticsDocs;
import me.daejeong.andromeda.api.dto.response.analytics.DeadStockResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventoryAgingResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventorySummaryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventoryTurnoverResponse;
import me.daejeong.andromeda.api.dto.response.analytics.LowStockReportResponse;
import me.daejeong.andromeda.api.service.analytics.InventoryAnalyticsService;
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
 * 재고 분석 API
 *
 * <p>재고 요약, 재고 회전율, 재고 노후화, 부족 재고, 불용 재고 분석을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/analytics/inventory")
@RequiredArgsConstructor
public class InventoryAnalyticsController {

  private final InventoryAnalyticsService inventoryAnalyticsService;

  /** 재고 요약 */
  @ApiDocs(InventoryAnalyticsDocs.GetInventorySummary.class)
  @GetMapping("/summary")
  public ResponseEntity<ApiBody<InventorySummaryResponse>> getInventorySummary(
      @Context RequestContext context) {
    return ApiResponse.ok(inventoryAnalyticsService.getInventorySummary(context));
  }

  /** 재고 회전율 */
  @ApiDocs(InventoryAnalyticsDocs.GetInventoryTurnover.class)
  @GetMapping("/turnover")
  public ResponseEntity<ApiBody<InventoryTurnoverResponse>> getInventoryTurnover(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    return ApiResponse.ok(
        inventoryAnalyticsService.getInventoryTurnover(startDate, endDate, context));
  }

  /** 재고 노후화 분석 */
  @ApiDocs(InventoryAnalyticsDocs.GetInventoryAging.class)
  @GetMapping("/aging")
  public ResponseEntity<ApiBody<InventoryAgingResponse>> getInventoryAging(
      @Context RequestContext context) {
    return ApiResponse.ok(inventoryAnalyticsService.getInventoryAging(context));
  }

  /** 부족 재고 리포트 */
  @ApiDocs(InventoryAnalyticsDocs.GetLowStockReport.class)
  @GetMapping("/low-stock-report")
  public ResponseEntity<ApiBody<LowStockReportResponse>> getLowStockReport(
      @Context RequestContext context) {
    return ApiResponse.ok(inventoryAnalyticsService.getLowStockReport(context));
  }

  /** 불용 재고 분석 */
  @ApiDocs(InventoryAnalyticsDocs.GetDeadStock.class)
  @GetMapping("/dead-stock")
  public ResponseEntity<ApiBody<DeadStockResponse>> getDeadStock(
      @RequestParam(defaultValue = "90") Integer thresholdDays, @Context RequestContext context) {
    return ApiResponse.ok(inventoryAnalyticsService.getDeadStock(thresholdDays, context));
  }
}
