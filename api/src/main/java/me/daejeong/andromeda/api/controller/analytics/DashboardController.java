package me.daejeong.andromeda.api.controller.analytics;

import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.analytics.DashboardDocs;
import me.daejeong.andromeda.api.dto.response.analytics.DashboardAlertsResponse;
import me.daejeong.andromeda.api.dto.response.analytics.DashboardKpiResponse;
import me.daejeong.andromeda.api.dto.response.analytics.RecentActivityResponse;
import me.daejeong.andromeda.api.service.analytics.DashboardService;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import org.springframework.http.ResponseEntity;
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

  private final DashboardService dashboardService;

  /** 대시보드 KPI 조회 */
  @ApiDocs(DashboardDocs.GetKpi.class)
  @GetMapping("/kpi")
  public ResponseEntity<ApiBody<DashboardKpiResponse>> getKpi(@Context RequestContext context) {
    return ApiResponse.ok(dashboardService.getKpi(context));
  }

  /** 대시보드 알림 조회 */
  @ApiDocs(DashboardDocs.GetAlerts.class)
  @GetMapping("/alerts")
  public ResponseEntity<ApiBody<DashboardAlertsResponse>> getAlerts(
      @Context RequestContext context) {
    return ApiResponse.ok(dashboardService.getAlerts(context));
  }

  /** 최근 활동 조회 */
  @ApiDocs(DashboardDocs.GetRecentActivities.class)
  @GetMapping("/recent-activities")
  public ResponseEntity<ApiBody<RecentActivityResponse>> getRecentActivities(
      @Context RequestContext context) {
    return ApiResponse.ok(dashboardService.getRecentActivity(context));
  }
}
