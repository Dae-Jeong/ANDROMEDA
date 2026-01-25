package me.daejeong.andromeda.common.service.analytics.impl;

import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("DashboardServiceImpl")
@ExtendWith(MockitoExtension.class)
class DashboardServiceImplTest {

  @InjectMocks private DashboardServiceImpl dashboardService;

  // ==================== getKpi ====================

  @Nested
  @DisplayName("getKpi 메서드는")
  class GetKpi {

    @Nested
    @DisplayName("KPI 조회 시")
    class WhenGetKpi {

      /**
       * KPI 조회 - 정상 데이터 반환
       *
       * <p>시나리오: KPI 조회 시 대시보드 KPI 정보를 반환한다
       *
       * <p>관점: 기준일, 매출 KPI, 재고 KPI, 작업 KPI 필드가 올바르게 반환되는지 검증
       *
       * <p>Given: 관리자 컨텍스트가 주어짐 When: getKpi() 호출 Then: KPI 정보가 반환됨
       */
      @Test
      @DisplayName("대시보드 KPI 정보를 반환한다")
      void returnsDashboardKpiInfo() {
        // given
        ServiceContext context = adminContext();

        // when
        var result = dashboardService.getKpi(context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.date()).isEqualTo(LocalDate.now());
        assertThat(result.todayRevenue()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.monthlyRevenue()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.monthlyGrowthRate()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.todayOrderCount()).isZero();
        assertThat(result.totalInventoryValue()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.lowStockProductCount()).isZero();
        assertThat(result.expiringLotCount()).isZero();
        assertThat(result.pendingPurchaseOrderCount()).isZero();
        assertThat(result.pendingInboundCount()).isZero();
        assertThat(result.pendingPickingTaskCount()).isZero();
        assertThat(result.pendingShipmentCount()).isZero();
      }
    }

    @Nested
    @DisplayName("데이터가 없는 경우")
    class WhenNoData {

      /**
       * KPI 조회 - 빈 데이터 처리
       *
       * <p>시나리오: 데이터가 없는 경우에도 기본값으로 KPI 정보를 반환한다
       *
       * <p>관점: 빈 데이터 상황에서 null이 아닌 기본값(0)으로 안전하게 반환되는지 검증
       *
       * <p>Given: 관리자 컨텍스트가 주어짐 (데이터 없음) When: getKpi() 호출 Then: 기본값(0)으로 채워진 KPI 정보 반환
       */
      @Test
      @DisplayName("기본값으로 채워진 KPI 정보를 반환한다")
      void returnsDefaultKpiInfo() {
        // given
        ServiceContext context = adminContext();

        // when
        var result = dashboardService.getKpi(context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.todayOrderCount()).isZero();
        assertThat(result.lowStockProductCount()).isZero();
        assertThat(result.pendingShipmentCount()).isZero();
      }
    }
  }

  // ==================== getAlerts ====================

  @Nested
  @DisplayName("getAlerts 메서드는")
  class GetAlerts {

    @Nested
    @DisplayName("알림 조회 시")
    class WhenGetAlerts {

      /**
       * 알림 조회 - 정상 데이터 반환
       *
       * <p>시나리오: 알림 조회 시 대시보드 알림 정보를 반환한다
       *
       * <p>관점: 알림 카운트 및 알림 목록이 올바르게 반환되는지 검증
       *
       * <p>Given: 관리자 컨텍스트가 주어짐 When: getAlerts() 호출 Then: 알림 정보가 반환됨
       */
      @Test
      @DisplayName("대시보드 알림 정보를 반환한다")
      void returnsDashboardAlertsInfo() {
        // given
        ServiceContext context = adminContext();

        // when
        var result = dashboardService.getAlerts(context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.totalCount()).isZero();
        assertThat(result.highPriorityCount()).isZero();
        assertThat(result.mediumPriorityCount()).isZero();
        assertThat(result.lowPriorityCount()).isZero();
        assertThat(result.alerts()).isNotNull();
      }
    }

    @Nested
    @DisplayName("알림이 없는 경우")
    class WhenNoAlerts {

      /**
       * 알림 조회 - 빈 데이터 처리
       *
       * <p>시나리오: 알림이 없는 경우 빈 목록을 반환한다
       *
       * <p>관점: 알림이 없을 때 빈 리스트가 반환되고 카운트가 0인지 검증
       *
       * <p>Given: 관리자 컨텍스트가 주어짐 (알림 없음) When: getAlerts() 호출 Then: 빈 알림 목록 반환
       */
      @Test
      @DisplayName("빈 알림 목록을 반환한다")
      void returnsEmptyAlertsList() {
        // given
        ServiceContext context = adminContext();

        // when
        var result = dashboardService.getAlerts(context);

        // then
        assertThat(result.alerts()).isEmpty();
        assertThat(result.totalCount()).isZero();
      }
    }
  }

  // ==================== getRecentActivity ====================

  @Nested
  @DisplayName("getRecentActivity 메서드는")
  class GetRecentActivity {

    @Nested
    @DisplayName("최근 활동 조회 시")
    class WhenGetRecentActivity {

      /**
       * 최근 활동 조회 - 정상 데이터 반환
       *
       * <p>시나리오: 최근 활동 조회 시 활동 정보를 반환한다
       *
       * <p>관점: 최근 활동 정보 객체가 반환되는지 검증
       *
       * <p>Given: 관리자 컨텍스트가 주어짐 When: getRecentActivity() 호출 Then: 활동 정보가 반환됨
       */
      @Test
      @DisplayName("최근 활동 정보를 반환한다")
      void returnsRecentActivityInfo() {
        // given
        ServiceContext context = adminContext();

        // when
        var result = dashboardService.getRecentActivity(context);

        // then
        assertThat(result).isNotNull();
      }
    }

    @Nested
    @DisplayName("활동 내역이 없는 경우")
    class WhenNoActivity {

      /**
       * 최근 활동 조회 - 빈 데이터 처리
       *
       * <p>시나리오: 활동 내역이 없는 경우 빈 활동 정보를 반환한다
       *
       * <p>관점: 활동 내역이 없을 때 null이 아닌 빈 객체가 반환되는지 검증
       *
       * <p>Given: 관리자 컨텍스트가 주어짐 (활동 내역 없음) When: getRecentActivity() 호출 Then: 빈 활동 정보 반환 (필드 값이
       * null)
       */
      @Test
      @DisplayName("빈 활동 정보를 반환한다")
      void returnsEmptyActivityInfo() {
        // given
        ServiceContext context = adminContext();

        // when
        var result = dashboardService.getRecentActivity(context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isNull();
        assertThat(result.activityType()).isNull();
        assertThat(result.referenceId()).isNull();
      }
    }
  }
}
