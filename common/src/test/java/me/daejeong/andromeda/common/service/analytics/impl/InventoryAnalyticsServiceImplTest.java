package me.daejeong.andromeda.common.service.analytics.impl;

import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("InventoryAnalyticsServiceImpl")
@ExtendWith(MockitoExtension.class)
class InventoryAnalyticsServiceImplTest {

  @InjectMocks private InventoryAnalyticsServiceImpl inventoryAnalyticsService;

  // ==================== getInventorySummary ====================

  @Nested
  @DisplayName("getInventorySummary 메서드는")
  class GetInventorySummary {

    /**
     * Given: 컨텍스트가 주어짐 When: getInventorySummary() 호출 Then: 복잡한 집계 로직이 필요하므로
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
      assertThatThrownBy(() -> inventoryAnalyticsService.getInventorySummary(context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getInventoryTurnover ====================

  @Nested
  @DisplayName("getInventoryTurnover 메서드는")
  class GetInventoryTurnover {

    /**
     * Given: 시작일, 종료일, 컨텍스트가 주어짐 When: getInventoryTurnover() 호출 Then: 복잡한 집계 로직이 필요하므로
     * UnsupportedOperationException 발생
     *
     * <p>Note: 향후 구현 시 테스트 수정 필요
     */
    @Test
    @DisplayName("아직 구현되지 않아 UnsupportedOperationException을 던진다")
    void throwsUnsupportedOperationException() {
      // given
      var startDate = LocalDate.of(2024, 1, 1);
      var endDate = LocalDate.of(2024, 12, 31);
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> inventoryAnalyticsService.getInventoryTurnover(startDate, endDate, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getInventoryAging ====================

  @Nested
  @DisplayName("getInventoryAging 메서드는")
  class GetInventoryAging {

    /**
     * Given: 컨텍스트가 주어짐 When: getInventoryAging() 호출 Then: 복잡한 집계 로직이 필요하므로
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
      assertThatThrownBy(() -> inventoryAnalyticsService.getInventoryAging(context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getLowStockReport ====================

  @Nested
  @DisplayName("getLowStockReport 메서드는")
  class GetLowStockReport {

    /**
     * Given: 컨텍스트가 주어짐 When: getLowStockReport() 호출 Then: 복잡한 집계 로직이 필요하므로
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
      assertThatThrownBy(() -> inventoryAnalyticsService.getLowStockReport(context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getDeadStock ====================

  @Nested
  @DisplayName("getDeadStock 메서드는")
  class GetDeadStock {

    /**
     * Given: 기준 일수와 컨텍스트가 주어짐 When: getDeadStock() 호출 Then: 복잡한 집계 로직이 필요하므로
     * UnsupportedOperationException 발생
     *
     * <p>Note: 향후 구현 시 테스트 수정 필요
     */
    @Test
    @DisplayName("아직 구현되지 않아 UnsupportedOperationException을 던진다")
    void throwsUnsupportedOperationException() {
      // given
      var thresholdDays = 90;
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> inventoryAnalyticsService.getDeadStock(thresholdDays, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
