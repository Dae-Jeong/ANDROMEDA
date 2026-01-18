package me.daejeong.andromeda.common.service.analytics.impl;

import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.analytics.DashboardAlertsInfo;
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
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public DashboardAlertsInfo getAlerts(ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public RecentActivityInfo getRecentActivity(ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
