package me.daejeong.andromeda.common.service.analytics.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.analytics.DashboardAlertsInfo;
import me.daejeong.andromeda.common.dto.analytics.DashboardAlertsInfo.DashboardAlert;
import me.daejeong.andromeda.common.dto.analytics.DashboardKpiInfo;
import me.daejeong.andromeda.common.dto.analytics.RecentActivityInfo;
import me.daejeong.andromeda.common.service.analytics.DashboardService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 대시보드 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

  @Override
  public DashboardKpiInfo getKpi(ServiceContext context) {
    // TODO: 실제 Repository 연동 후 집계 쿼리 구현 필요
    return DashboardKpiInfo.builder()
        .date(LocalDate.now())
        .todayRevenue(BigDecimal.ZERO)
        .monthlyRevenue(BigDecimal.ZERO)
        .monthlyGrowthRate(BigDecimal.ZERO)
        .todayOrderCount(0L)
        .totalInventoryValue(BigDecimal.ZERO)
        .lowStockProductCount(0L)
        .expiringLotCount(0L)
        .pendingPurchaseOrderCount(0L)
        .pendingInboundCount(0L)
        .pendingPickingTaskCount(0L)
        .pendingShipmentCount(0L)
        .build();
  }

  @Override
  public DashboardAlertsInfo getAlerts(ServiceContext context) {
    // TODO: 실제 Repository 연동 후 알림 집계 로직 구현 필요
    List<DashboardAlert> emptyAlerts = List.of();
    return DashboardAlertsInfo.builder()
        .totalCount(0)
        .highPriorityCount(0)
        .mediumPriorityCount(0)
        .lowPriorityCount(0)
        .alerts(emptyAlerts)
        .build();
  }

  @Override
  public RecentActivityInfo getRecentActivity(ServiceContext context) {
    // TODO: 실제 Repository 연동 후 최근 활동 조회 로직 구현 필요
    return RecentActivityInfo.builder()
        .id(null)
        .activityType(null)
        .referenceId(null)
        .referenceNumber(null)
        .description(null)
        .amount(null)
        .actorId(null)
        .actorName(null)
        .activityAt(null)
        .build();
  }
}
