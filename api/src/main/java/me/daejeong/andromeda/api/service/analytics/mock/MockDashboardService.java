package me.daejeong.andromeda.api.service.analytics.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import me.daejeong.andromeda.api.dto.response.analytics.DashboardAlertsResponse;
import me.daejeong.andromeda.api.dto.response.analytics.DashboardKpiResponse;
import me.daejeong.andromeda.api.dto.response.analytics.RecentActivityResponse;
import me.daejeong.andromeda.api.service.analytics.DashboardService;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockDashboardService implements DashboardService {

  @Override
  public DashboardKpiResponse getKpi(RequestContext context) {
    return DashboardKpiResponse.builder()
        .date(LocalDate.now())
        .todayRevenue(BigDecimal.valueOf(15000000))
        .monthlyRevenue(BigDecimal.valueOf(350000000))
        .monthlyGrowthRate(BigDecimal.valueOf(12.5))
        .todayOrderCount(25L)
        .totalInventoryValue(BigDecimal.valueOf(1500000000))
        .lowStockProductCount(5L)
        .expiringLotCount(3L)
        .pendingPurchaseOrderCount(8L)
        .pendingInboundCount(4L)
        .pendingPickingTaskCount(12L)
        .pendingShipmentCount(7L)
        .build();
  }

  @Override
  public DashboardAlertsResponse getAlerts(RequestContext context) {
    return DashboardAlertsResponse.builder()
        .totalCount(5)
        .highPriorityCount(2)
        .mediumPriorityCount(2)
        .lowPriorityCount(1)
        .alerts(
            List.of(
                DashboardAlertsResponse.DashboardAlert.builder()
                    .alertType(DashboardAlertsResponse.ALERT_LOW_STOCK)
                    .priority("HIGH")
                    .title("재고 부족 경고")
                    .message("5개 제품의 재고가 안전재고 수준 이하입니다")
                    .itemCount(5)
                    .referenceType("INVENTORY")
                    .actionUrl("/inventory/low-stock")
                    .createdAt(LocalDateTime.now().minusHours(1))
                    .build(),
                DashboardAlertsResponse.DashboardAlert.builder()
                    .alertType(DashboardAlertsResponse.ALERT_EXPIRING_LOT)
                    .priority("HIGH")
                    .title("유통기한 임박")
                    .message("3개 LOT의 유통기한이 30일 이내입니다")
                    .itemCount(3)
                    .referenceType("LOT")
                    .actionUrl("/inventory/expiring-lots")
                    .createdAt(LocalDateTime.now().minusHours(2))
                    .build(),
                DashboardAlertsResponse.DashboardAlert.builder()
                    .alertType(DashboardAlertsResponse.ALERT_PENDING_APPROVAL)
                    .priority("MEDIUM")
                    .title("승인 대기 발주")
                    .message("8건의 발주가 승인 대기 중입니다")
                    .itemCount(8)
                    .referenceType("PURCHASE_ORDER")
                    .actionUrl("/purchase/pending")
                    .createdAt(LocalDateTime.now().minusHours(3))
                    .build(),
                DashboardAlertsResponse.DashboardAlert.builder()
                    .alertType(DashboardAlertsResponse.ALERT_PENDING_PICKING)
                    .priority("MEDIUM")
                    .title("피킹 대기")
                    .message("12건의 피킹 작업이 대기 중입니다")
                    .itemCount(12)
                    .referenceType("PICKING_TASK")
                    .actionUrl("/outbound/picking")
                    .createdAt(LocalDateTime.now().minusHours(4))
                    .build(),
                DashboardAlertsResponse.DashboardAlert.builder()
                    .alertType(DashboardAlertsResponse.ALERT_DELAYED_DELIVERY)
                    .priority("LOW")
                    .title("배송 지연")
                    .message("1건의 배송이 예상 도착일을 초과했습니다")
                    .itemCount(1)
                    .referenceType("OUTBOUND_SHIPMENT")
                    .referenceId(5L)
                    .actionUrl("/outbound/shipments/5")
                    .createdAt(LocalDateTime.now().minusHours(5))
                    .build()))
        .build();
  }

  @Override
  public RecentActivityResponse getRecentActivity(RequestContext context) {
    return RecentActivityResponse.builder()
        .id(1L)
        .activityType("ORDER")
        .referenceId(101L)
        .referenceNumber("SO-2024-0101")
        .description("신규 주문 접수 - 고객A")
        .amount(BigDecimal.valueOf(3500000))
        .actorId(1L)
        .actorName("admin")
        .activityAt(LocalDateTime.now().minusMinutes(15))
        .build();
  }
}
