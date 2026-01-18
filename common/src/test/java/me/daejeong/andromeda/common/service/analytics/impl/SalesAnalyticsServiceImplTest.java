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

@DisplayName("SalesAnalyticsServiceImpl")
@ExtendWith(MockitoExtension.class)
class SalesAnalyticsServiceImplTest {

  @InjectMocks private SalesAnalyticsServiceImpl salesAnalyticsService;

  // ==================== getSalesSummary ====================

  @Nested
  @DisplayName("getSalesSummary 메서드는")
  class GetSalesSummary {

    /**
     * Given: 시작일, 종료일, 컨텍스트가 주어짐 When: getSalesSummary() 호출 Then: 복잡한 집계 로직이 필요하므로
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
      assertThatThrownBy(() -> salesAnalyticsService.getSalesSummary(startDate, endDate, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getSalesByCustomer ====================

  @Nested
  @DisplayName("getSalesByCustomer 메서드는")
  class GetSalesByCustomer {

    /**
     * Given: 시작일, 종료일, 컨텍스트가 주어짐 When: getSalesByCustomer() 호출 Then: 복잡한 집계 로직이 필요하므로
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
              () -> salesAnalyticsService.getSalesByCustomer(startDate, endDate, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getSalesByProduct ====================

  @Nested
  @DisplayName("getSalesByProduct 메서드는")
  class GetSalesByProduct {

    /**
     * Given: 시작일, 종료일, 컨텍스트가 주어짐 When: getSalesByProduct() 호출 Then: 복잡한 집계 로직이 필요하므로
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
      assertThatThrownBy(() -> salesAnalyticsService.getSalesByProduct(startDate, endDate, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getSalesByCategory ====================

  @Nested
  @DisplayName("getSalesByCategory 메서드는")
  class GetSalesByCategory {

    /**
     * Given: 시작일, 종료일, 컨텍스트가 주어짐 When: getSalesByCategory() 호출 Then: 복잡한 집계 로직이 필요하므로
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
              () -> salesAnalyticsService.getSalesByCategory(startDate, endDate, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getSalesTrend ====================

  @Nested
  @DisplayName("getSalesTrend 메서드는")
  class GetSalesTrend {

    /**
     * Given: 시작일, 종료일, 집계단위, 컨텍스트가 주어짐 When: getSalesTrend() 호출 Then: 복잡한 집계 로직이 필요하므로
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
      var granularity = "MONTHLY";
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> salesAnalyticsService.getSalesTrend(startDate, endDate, granularity, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getRevenueRecognition ====================

  @Nested
  @DisplayName("getRevenueRecognition 메서드는")
  class GetRevenueRecognition {

    /**
     * Given: 시작일, 종료일, 컨텍스트가 주어짐 When: getRevenueRecognition() 호출 Then: 복잡한 집계 로직이 필요하므로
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
              () -> salesAnalyticsService.getRevenueRecognition(startDate, endDate, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
