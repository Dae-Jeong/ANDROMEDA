package me.daejeong.andromeda.common.service.analytics;

import me.daejeong.andromeda.common.dto.analytics.DashboardAlertsInfo;
import me.daejeong.andromeda.common.dto.analytics.DashboardKpiInfo;
import me.daejeong.andromeda.common.dto.analytics.RecentActivityInfo;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 대시보드 서비스 */
public interface DashboardService {

  /** KPI 조회 */
  DashboardKpiInfo getKpi(ServiceContext context);

  /** 알림 조회 */
  DashboardAlertsInfo getAlerts(ServiceContext context);

  /** 최근 활동 조회 */
  RecentActivityInfo getRecentActivity(ServiceContext context);
}
