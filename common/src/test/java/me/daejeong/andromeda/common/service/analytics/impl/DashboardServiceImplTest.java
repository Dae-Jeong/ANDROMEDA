package me.daejeong.andromeda.common.service.analytics.impl;

import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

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

    /**
     * Given: 컨텍스트가 주어짐 When: getKpi() 호출 Then: 복잡한 집계 로직이 필요하므로 UnsupportedOperationException 발생
     *
     * <p>Note: 향후 구현 시 테스트 수정 필요
     */
    @Test
    @DisplayName("아직 구현되지 않아 UnsupportedOperationException을 던진다")
    void throwsUnsupportedOperationException() {
      // given
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> dashboardService.getKpi(context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getAlerts ====================

  @Nested
  @DisplayName("getAlerts 메서드는")
  class GetAlerts {

    /**
     * Given: 컨텍스트가 주어짐 When: getAlerts() 호출 Then: 복잡한 집계 로직이 필요하므로 UnsupportedOperationException 발생
     *
     * <p>Note: 향후 구현 시 테스트 수정 필요
     */
    @Test
    @DisplayName("아직 구현되지 않아 UnsupportedOperationException을 던진다")
    void throwsUnsupportedOperationException() {
      // given
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> dashboardService.getAlerts(context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getRecentActivity ====================

  @Nested
  @DisplayName("getRecentActivity 메서드는")
  class GetRecentActivity {

    /**
     * Given: 컨텍스트가 주어짐 When: getRecentActivity() 호출 Then: 복잡한 집계 로직이 필요하므로
     * UnsupportedOperationException 발생
     *
     * <p>Note: 향후 구현 시 테스트 수정 필요
     */
    @Test
    @DisplayName("아직 구현되지 않아 UnsupportedOperationException을 던진다")
    void throwsUnsupportedOperationException() {
      // given
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> dashboardService.getRecentActivity(context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
