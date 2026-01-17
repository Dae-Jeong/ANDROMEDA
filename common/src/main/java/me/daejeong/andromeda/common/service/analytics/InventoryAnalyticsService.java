package me.daejeong.andromeda.common.service.analytics;

import java.time.LocalDate;
import me.daejeong.andromeda.common.dto.analytics.DeadStockInfo;
import me.daejeong.andromeda.common.dto.analytics.InventoryAgingInfo;
import me.daejeong.andromeda.common.dto.analytics.InventorySummaryInfo;
import me.daejeong.andromeda.common.dto.analytics.InventoryTurnoverInfo;
import me.daejeong.andromeda.common.dto.analytics.LowStockReportInfo;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 재고 분석 서비스 */
public interface InventoryAnalyticsService {

  /** 재고 요약 조회 */
  InventorySummaryInfo getInventorySummary(ServiceContext context);

  /** 재고 회전율 조회 */
  InventoryTurnoverInfo getInventoryTurnover(
      LocalDate startDate, LocalDate endDate, ServiceContext context);

  /** 재고 노후화 분석 */
  InventoryAgingInfo getInventoryAging(ServiceContext context);

  /** 부족 재고 리포트 */
  LowStockReportInfo getLowStockReport(ServiceContext context);

  /** 불용 재고 분석 */
  DeadStockInfo getDeadStock(Integer thresholdDays, ServiceContext context);
}
