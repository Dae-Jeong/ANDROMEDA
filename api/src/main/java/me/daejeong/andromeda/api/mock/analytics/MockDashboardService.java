package me.daejeong.andromeda.api.mock.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import me.daejeong.andromeda.common.dto.analytics.DashboardAlertsInfo;
import me.daejeong.andromeda.common.dto.analytics.DashboardKpiInfo;
import me.daejeong.andromeda.common.dto.analytics.RecentActivityInfo;
import me.daejeong.andromeda.common.service.analytics.DashboardService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockDashboardService implements DashboardService {

  @Override
  public DashboardKpiInfo getKpi(ServiceContext context) {
    return DashboardKpiInfo.builder()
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
  public DashboardAlertsInfo getAlerts(ServiceContext context) {
    return DashboardAlertsInfo.builder()
        .totalCount(5)
        .highPriorityCount(2)
        .mediumPriorityCount(2)
        .lowPriorityCount(1)
        .alerts(
            List.of(
                DashboardAlertsInfo.DashboardAlert.builder()
                    .alertType(DashboardAlertsInfo.ALERT_LOW_STOCK)
                    .priority("HIGH")
                    .title("재고 부족 경고")
                    .message("5개 제품의 재고가 안전재고 수준 이하입니다")
                    .itemCount(5)
                    .referenceType("INVENTORY")
                    .actionUrl("/inventory/low-stock")
                    .createdAt(LocalDateTime.now().minusHours(1))
                    .build(),
                DashboardAlertsInfo.DashboardAlert.builder()
                    .alertType(DashboardAlertsInfo.ALERT_EXPIRING_LOT)
                    .priority("HIGH")
                    .title("유통기한 임박")
                    .message("3개 LOT의 유통기한이 30일 이내입니다")
                    .itemCount(3)
                    .referenceType("LOT")
                    .actionUrl("/inventory/expiring-lots")
                    .createdAt(LocalDateTime.now().minusHours(2))
                    .build(),
                DashboardAlertsInfo.DashboardAlert.builder()
                    .alertType(DashboardAlertsInfo.ALERT_PENDING_APPROVAL)
                    .priority("MEDIUM")
                    .title("승인 대기 발주")
                    .message("8건의 발주가 승인 대기 중입니다")
                    .itemCount(8)
                    .referenceType("PURCHASE_ORDER")
                    .actionUrl("/purchase/pending")
                    .createdAt(LocalDateTime.now().minusHours(3))
                    .build(),
                DashboardAlertsInfo.DashboardAlert.builder()
                    .alertType(DashboardAlertsInfo.ALERT_PENDING_PICKING)
                    .priority("MEDIUM")
                    .title("피킹 대기")
                    .message("12건의 피킹 작업이 대기 중입니다")
                    .itemCount(12)
                    .referenceType("PICKING_TASK")
                    .actionUrl("/outbound/picking")
                    .createdAt(LocalDateTime.now().minusHours(4))
                    .build(),
                DashboardAlertsInfo.DashboardAlert.builder()
                    .alertType(DashboardAlertsInfo.ALERT_DELAYED_DELIVERY)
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
  public RecentActivityInfo getRecentActivity(ServiceContext context) {
    return RecentActivityInfo.builder()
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
