package me.daejeong.andromeda.api.service.analytics;

import java.time.LocalDate;
import me.daejeong.andromeda.api.dto.response.analytics.DeadStockResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventoryAgingResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventorySummaryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventoryTurnoverResponse;
import me.daejeong.andromeda.api.dto.response.analytics.LowStockReportResponse;
import me.daejeong.andromeda.api.support.RequestContext;

/** 재고 분석 서비스 */
public interface InventoryAnalyticsService {

  /** 재고 요약 조회 */
  InventorySummaryResponse getInventorySummary(RequestContext context);

  /** 재고 회전율 조회 */
  InventoryTurnoverResponse getInventoryTurnover(
      LocalDate startDate, LocalDate endDate, RequestContext context);

  /** 재고 노후화 분석 */
  InventoryAgingResponse getInventoryAging(RequestContext context);

  /** 부족 재고 리포트 */
  LowStockReportResponse getLowStockReport(RequestContext context);

  /** 불용 재고 분석 */
  DeadStockResponse getDeadStock(Integer thresholdDays, RequestContext context);
}
