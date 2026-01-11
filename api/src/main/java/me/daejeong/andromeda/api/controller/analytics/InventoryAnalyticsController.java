package me.daejeong.andromeda.api.controller.analytics;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.response.analytics.DeadStockResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventoryAgingResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventorySummaryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventoryTurnoverResponse;
import me.daejeong.andromeda.api.dto.response.analytics.LowStockReportResponse;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.format.annotation.DateTimeFormat;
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

  // private final InventoryAnalyticsService inventoryAnalyticsService;

  /** 재고 요약 */
  @GetMapping("/summary")
  public ApiResponse<InventorySummaryResponse> getInventorySummary(
      @Context RequestContext context) {
    throw new UnsupportedOperationException("InventoryAnalyticsService 구현 필요");
  }

  /** 재고 회전율 */
  @GetMapping("/turnover")
  public ApiResponse<InventoryTurnoverResponse> getInventoryTurnover(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("InventoryAnalyticsService 구현 필요");
  }

  /** 재고 노후화 분석 */
  @GetMapping("/aging")
  public ApiResponse<InventoryAgingResponse> getInventoryAging(@Context RequestContext context) {
    throw new UnsupportedOperationException("InventoryAnalyticsService 구현 필요");
  }

  /** 부족 재고 리포트 */
  @GetMapping("/low-stock")
  public ApiResponse<LowStockReportResponse> getLowStockReport(@Context RequestContext context) {
    throw new UnsupportedOperationException("InventoryAnalyticsService 구현 필요");
  }

  /** 불용 재고 분석 */
  @GetMapping("/dead-stock")
  public ApiResponse<DeadStockResponse> getDeadStock(
      @RequestParam(defaultValue = "90") Integer thresholdDays, @Context RequestContext context) {
    throw new UnsupportedOperationException("InventoryAnalyticsService 구현 필요");
  }
}
