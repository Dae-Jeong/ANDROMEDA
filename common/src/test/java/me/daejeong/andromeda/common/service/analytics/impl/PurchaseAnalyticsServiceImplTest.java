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

@DisplayName("PurchaseAnalyticsServiceImpl")
@ExtendWith(MockitoExtension.class)
class PurchaseAnalyticsServiceImplTest {

  @InjectMocks private PurchaseAnalyticsServiceImpl purchaseAnalyticsService;

  // ==================== getPurchaseSummary ====================

  @Nested
  @DisplayName("getPurchaseSummary 메서드는")
  class GetPurchaseSummary {

    @Nested
    @DisplayName("구매 요약 조회 시")
    class WhenGetPurchaseSummary {

      /**
       * 구매 요약 조회 - 정상 데이터 반환
       *
       * <p>시나리오: 구매 요약 조회 시 구매 정보를 반환한다
       *
       * <p>관점: 기간, 발주 건수, 발주 금액, 평균 리드타임 등 필드가 올바르게 반환되는지 검증
       *
       * <p>Given: 시작일(2024-01-01), 종료일(2024-12-31), 관리자 컨텍스트가 주어짐 When: getPurchaseSummary() 호출
       * Then: 구매 요약 정보가 반환됨
       */
      @Test
      @DisplayName("구매 요약 정보를 반환한다")
      void returnsPurchaseSummaryInfo() {
        // given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);
        ServiceContext context = adminContext();

        // when
        var result = purchaseAnalyticsService.getPurchaseSummary(startDate, endDate, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.startDate()).isEqualTo(startDate);
        assertThat(result.endDate()).isEqualTo(endDate);
        assertThat(result.totalOrderCount()).isZero();
        assertThat(result.totalOrderAmount()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.approvedOrderCount()).isZero();
        assertThat(result.approvedOrderAmount()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.completedOrderCount()).isZero();
        assertThat(result.completedOrderAmount()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.averageOrderAmount()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.averageLeadTimeDays()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.supplierCount()).isZero();
        assertThat(result.growthRate()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.previousPeriodAmount()).isEqualTo(BigDecimal.ZERO);
      }
    }

    @Nested
    @DisplayName("데이터가 없는 경우")
    class WhenNoData {

      /**
       * 구매 요약 조회 - 빈 데이터 처리
       *
       * <p>시나리오: 데이터가 없는 경우에도 기본값으로 구매 요약 정보를 반환한다
       *
       * <p>관점: 빈 데이터 상황에서 null이 아닌 기본값(0)으로 안전하게 반환되는지 검증
       *
       * <p>Given: 시작일(2024-01-01), 종료일(2024-12-31), 관리자 컨텍스트가 주어짐 (데이터 없음) When:
       * getPurchaseSummary() 호출 Then: 기본값(0)으로 채워진 구매 요약 정보 반환
       */
      @Test
      @DisplayName("기본값으로 채워진 구매 요약 정보를 반환한다")
      void returnsDefaultSummaryInfo() {
        // given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);
        ServiceContext context = adminContext();

        // when
        var result = purchaseAnalyticsService.getPurchaseSummary(startDate, endDate, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.totalOrderCount()).isZero();
        assertThat(result.totalOrderAmount()).isEqualTo(BigDecimal.ZERO);
      }
    }
  }

  // ==================== getPurchaseBySupplier ====================

  @Nested
  @DisplayName("getPurchaseBySupplier 메서드는")
  class GetPurchaseBySupplier {

    @Nested
    @DisplayName("공급업체별 구매 조회 시")
    class WhenGetPurchaseBySupplier {

      /**
       * 공급업체별 구매 조회 - 정상 데이터 반환
       *
       * <p>시나리오: 공급업체별 구매 조회 시 공급업체별 구매 정보를 반환한다
       *
       * <p>관점: 발주 건수, 발주 금액, 리드타임, 정시 입고율 등 필드가 올바르게 반환되는지 검증
       *
       * <p>Given: 시작일(2024-01-01), 종료일(2024-12-31), 관리자 컨텍스트가 주어짐 When: getPurchaseBySupplier() 호출
       * Then: 공급업체별 구매 정보가 반환됨
       */
      @Test
      @DisplayName("공급업체별 구매 정보를 반환한다")
      void returnsPurchaseBySupplierInfo() {
        // given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);
        ServiceContext context = adminContext();

        // when
        var result = purchaseAnalyticsService.getPurchaseBySupplier(startDate, endDate, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.orderCount()).isZero();
        assertThat(result.orderAmount()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.orderRatio()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.completedCount()).isZero();
        assertThat(result.completedAmount()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.averageLeadTimeDays()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.onTimeDeliveryRate()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.acceptanceRate()).isEqualTo(BigDecimal.ZERO);
      }
    }

    @Nested
    @DisplayName("데이터가 없는 경우")
    class WhenNoData {

      /**
       * 공급업체별 구매 조회 - 빈 데이터 처리
       *
       * <p>시나리오: 데이터가 없는 경우에도 기본값으로 공급업체별 구매 정보를 반환한다
       *
       * <p>관점: 빈 데이터 상황에서 null이 아닌 기본값(0)으로 안전하게 반환되는지 검증
       *
       * <p>Given: 시작일(2024-01-01), 종료일(2024-12-31), 관리자 컨텍스트가 주어짐 (데이터 없음) When:
       * getPurchaseBySupplier() 호출 Then: 기본값(0)으로 채워진 공급업체별 구매 정보 반환
       */
      @Test
      @DisplayName("기본값으로 채워진 공급업체별 구매 정보를 반환한다")
      void returnsDefaultSupplierInfo() {
        // given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);
        ServiceContext context = adminContext();

        // when
        var result = purchaseAnalyticsService.getPurchaseBySupplier(startDate, endDate, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.supplierId()).isNull();
        assertThat(result.supplierCode()).isNull();
        assertThat(result.rank()).isNull();
      }
    }
  }

  // ==================== getLeadTimeAnalysis ====================

  @Nested
  @DisplayName("getLeadTimeAnalysis 메서드는")
  class GetLeadTimeAnalysis {

    @Nested
    @DisplayName("리드타임 분석 조회 시")
    class WhenGetLeadTimeAnalysis {

      /**
       * 리드타임 분석 조회 - 정상 데이터 반환
       *
       * <p>시나리오: 리드타임 분석 조회 시 리드타임 분석 정보를 반환한다
       *
       * <p>관점: 기간, 분석 건수, 평균/최소/최대 리드타임, 정시 입고율 등 필드가 올바르게 반환되는지 검증
       *
       * <p>Given: 시작일(2024-01-01), 종료일(2024-12-31), 관리자 컨텍스트가 주어짐 When: getLeadTimeAnalysis() 호출
       * Then: 리드타임 분석 정보가 반환됨
       */
      @Test
      @DisplayName("리드타임 분석 정보를 반환한다")
      void returnsLeadTimeAnalysisInfo() {
        // given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);
        ServiceContext context = adminContext();

        // when
        var result = purchaseAnalyticsService.getLeadTimeAnalysis(startDate, endDate, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.startDate()).isEqualTo(startDate);
        assertThat(result.endDate()).isEqualTo(endDate);
        assertThat(result.analyzedOrderCount()).isZero();
        assertThat(result.overallAverageLeadTime()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.onTimeDeliveryRate()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.delayedDeliveryCount()).isZero();
        assertThat(result.averageDelayDays()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.supplierLeadTimes()).isNotNull();
        assertThat(result.productLeadTimes()).isNotNull();
      }
    }

    @Nested
    @DisplayName("데이터가 없는 경우")
    class WhenNoData {

      /**
       * 리드타임 분석 조회 - 빈 데이터 처리
       *
       * <p>시나리오: 데이터가 없는 경우 빈 목록을 반환한다
       *
       * <p>관점: 리드타임 데이터가 없을 때 빈 리스트가 반환되는지 검증
       *
       * <p>Given: 시작일(2024-01-01), 종료일(2024-12-31), 관리자 컨텍스트가 주어짐 (데이터 없음) When:
       * getLeadTimeAnalysis() 호출 Then: 빈 공급사별/제품별 리드타임 목록 반환
       */
      @Test
      @DisplayName("빈 리드타임 목록을 반환한다")
      void returnsEmptyLeadTimeLists() {
        // given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);
        ServiceContext context = adminContext();

        // when
        var result = purchaseAnalyticsService.getLeadTimeAnalysis(startDate, endDate, context);

        // then
        assertThat(result.supplierLeadTimes()).isEmpty();
        assertThat(result.productLeadTimes()).isEmpty();
        assertThat(result.minLeadTime()).isNull();
        assertThat(result.maxLeadTime()).isNull();
      }
    }
  }
}
