package me.daejeong.andromeda.api.controller.analytics;

import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.response.analytics.DashboardAlertsResponse;
import me.daejeong.andromeda.api.dto.response.analytics.DashboardKpiResponse;
import me.daejeong.andromeda.api.dto.response.analytics.RecentActivityResponse;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 대시보드 API
 *
 * <p>KPI, 알림, 최근 활동 등 대시보드 데이터를 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

  // private final DashboardService dashboardService;

  /** 대시보드 KPI 조회 */
  @GetMapping("/kpi")
  public ApiResponse<DashboardKpiResponse> getKpi(@Context RequestContext context) {
    throw new UnsupportedOperationException("DashboardService 구현 필요");
  }

  /** 대시보드 알림 조회 */
  @GetMapping("/alerts")
  public ApiResponse<DashboardAlertsResponse> getAlerts(@Context RequestContext context) {
    throw new UnsupportedOperationException("DashboardService 구현 필요");
  }

  /** 최근 활동 조회 */
  @GetMapping("/recent-activity")
  public ApiResponse<RecentActivityResponse> getRecentActivity(@Context RequestContext context) {
    throw new UnsupportedOperationException("DashboardService 구현 필요");
  }
}
