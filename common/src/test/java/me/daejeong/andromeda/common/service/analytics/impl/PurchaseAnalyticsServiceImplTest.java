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

@DisplayName("PurchaseAnalyticsServiceImpl")
@ExtendWith(MockitoExtension.class)
class PurchaseAnalyticsServiceImplTest {

  @InjectMocks private PurchaseAnalyticsServiceImpl purchaseAnalyticsService;

  // ==================== getPurchaseSummary ====================

  @Nested
  @DisplayName("getPurchaseSummary 메서드는")
  class GetPurchaseSummary {

    /**
     * Given: 시작일, 종료일, 컨텍스트가 주어짐 When: getPurchaseSummary() 호출 Then: 복잡한 집계 로직이 필요하므로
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
              () -> purchaseAnalyticsService.getPurchaseSummary(startDate, endDate, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getPurchaseBySupplier ====================

  @Nested
  @DisplayName("getPurchaseBySupplier 메서드는")
  class GetPurchaseBySupplier {

    /**
     * Given: 시작일, 종료일, 컨텍스트가 주어짐 When: getPurchaseBySupplier() 호출 Then: 복잡한 집계 로직이 필요하므로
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
              () -> purchaseAnalyticsService.getPurchaseBySupplier(startDate, endDate, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getLeadTimeAnalysis ====================

  @Nested
  @DisplayName("getLeadTimeAnalysis 메서드는")
  class GetLeadTimeAnalysis {

    /**
     * Given: 시작일, 종료일, 컨텍스트가 주어짐 When: getLeadTimeAnalysis() 호출 Then: 복잡한 집계 로직이 필요하므로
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
              () -> purchaseAnalyticsService.getLeadTimeAnalysis(startDate, endDate, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
