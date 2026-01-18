package me.daejeong.andromeda.common.service.analytics.impl;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.analytics.DeadStockInfo;
import me.daejeong.andromeda.common.dto.analytics.InventoryAgingInfo;
import me.daejeong.andromeda.common.dto.analytics.InventorySummaryInfo;
import me.daejeong.andromeda.common.dto.analytics.InventoryTurnoverInfo;
import me.daejeong.andromeda.common.dto.analytics.LowStockReportInfo;
import me.daejeong.andromeda.common.service.analytics.InventoryAnalyticsService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 재고 분석 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryAnalyticsServiceImpl implements InventoryAnalyticsService {

  @Override
  public InventorySummaryInfo getInventorySummary(ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public InventoryTurnoverInfo getInventoryTurnover(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public InventoryAgingInfo getInventoryAging(ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public LowStockReportInfo getLowStockReport(ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public DeadStockInfo getDeadStock(Integer thresholdDays, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
