package me.daejeong.andromeda.api.service.analytics;

import me.daejeong.andromeda.api.dto.response.analytics.DashboardAlertsResponse;
import me.daejeong.andromeda.api.dto.response.analytics.DashboardKpiResponse;
import me.daejeong.andromeda.api.dto.response.analytics.RecentActivityResponse;
import me.daejeong.andromeda.api.support.RequestContext;

/** 대시보드 서비스 */
public interface DashboardService {

  /** KPI 조회 */
  DashboardKpiResponse getKpi(RequestContext context);

  /** 알림 조회 */
  DashboardAlertsResponse getAlerts(RequestContext context);

  /** 최근 활동 조회 */
  RecentActivityResponse getRecentActivity(RequestContext context);
}
