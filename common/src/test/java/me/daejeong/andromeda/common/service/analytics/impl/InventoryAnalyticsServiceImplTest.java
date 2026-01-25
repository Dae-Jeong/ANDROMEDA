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

@DisplayName("InventoryAnalyticsServiceImpl")
@ExtendWith(MockitoExtension.class)
class InventoryAnalyticsServiceImplTest {

  @InjectMocks private InventoryAnalyticsServiceImpl inventoryAnalyticsService;

  // ==================== getInventorySummary ====================

  @Nested
  @DisplayName("getInventorySummary 메서드는")
  class GetInventorySummary {

    @Nested
    @DisplayName("재고 요약 조회 시")
    class WhenGetInventorySummary {

      /**
       * 재고 요약 조회 - 정상 데이터 반환
       *
       * <p>시나리오: 재고 요약 조회 시 재고 현황 정보를 반환한다
       *
       * <p>관점: 총 제품 수, LOT 수, 수량, 부족 재고 등 필드가 올바르게 반환되는지 검증
       *
       * <p>Given: 관리자 컨텍스트가 주어짐 When: getInventorySummary() 호출 Then: 재고 요약 정보가 반환됨
       */
      @Test
      @DisplayName("재고 요약 정보를 반환한다")
      void returnsInventorySummaryInfo() {
        // given
        ServiceContext context = adminContext();

        // when
        var result = inventoryAnalyticsService.getInventorySummary(context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.totalProductCount()).isZero();
        assertThat(result.totalLotCount()).isZero();
        assertThat(result.totalQuantity()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.totalReservedQuantity()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.totalAvailableQuantity()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.lowStockProductCount()).isZero();
        assertThat(result.expiringLotCount()).isZero();
        assertThat(result.deadStockLotCount()).isZero();
      }
    }

    @Nested
    @DisplayName("데이터가 없는 경우")
    class WhenNoData {

      /**
       * 재고 요약 조회 - 빈 데이터 처리
       *
       * <p>시나리오: 데이터가 없는 경우에도 기본값으로 재고 요약 정보를 반환한다
       *
       * <p>관점: 빈 데이터 상황에서 null이 아닌 기본값(0)으로 안전하게 반환되는지 검증
       *
       * <p>Given: 관리자 컨텍스트가 주어짐 (데이터 없음) When: getInventorySummary() 호출 Then: 기본값(0)으로 채워진 재고 요약 정보
       * 반환
       */
      @Test
      @DisplayName("기본값으로 채워진 재고 요약 정보를 반환한다")
      void returnsDefaultSummaryInfo() {
        // given
        ServiceContext context = adminContext();

        // when
        var result = inventoryAnalyticsService.getInventorySummary(context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.warehouseId()).isNull();
        assertThat(result.warehouseName()).isNull();
        assertThat(result.totalProductCount()).isZero();
      }
    }
  }

  // ==================== getInventoryTurnover ====================

  @Nested
  @DisplayName("getInventoryTurnover 메서드는")
  class GetInventoryTurnover {

    @Nested
    @DisplayName("재고 회전율 조회 시")
    class WhenGetInventoryTurnover {

      /**
       * 재고 회전율 조회 - 정상 데이터 반환
       *
       * <p>시나리오: 재고 회전율 조회 시 회전율 정보를 반환한다
       *
       * <p>관점: 출고 수량, 평균 재고, 회전율, 보유 일수 등 필드가 올바르게 반환되는지 검증
       *
       * <p>Given: 시작일(2024-01-01), 종료일(2024-12-31), 관리자 컨텍스트가 주어짐 When: getInventoryTurnover() 호출
       * Then: 재고 회전율 정보가 반환됨
       */
      @Test
      @DisplayName("재고 회전율 정보를 반환한다")
      void returnsInventoryTurnoverInfo() {
        // given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);
        ServiceContext context = adminContext();

        // when
        var result = inventoryAnalyticsService.getInventoryTurnover(startDate, endDate, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.soldQuantity()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.averageInventory()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.turnoverRate()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.daysOfInventory()).isEqualTo(BigDecimal.ZERO);
      }
    }

    @Nested
    @DisplayName("데이터가 없는 경우")
    class WhenNoData {

      /**
       * 재고 회전율 조회 - 빈 데이터 처리
       *
       * <p>시나리오: 데이터가 없는 경우에도 기본값으로 회전율 정보를 반환한다
       *
       * <p>관점: 빈 데이터 상황에서 null이 아닌 기본값(0)으로 안전하게 반환되는지 검증
       *
       * <p>Given: 시작일(2024-01-01), 종료일(2024-12-31), 관리자 컨텍스트가 주어짐 (데이터 없음) When:
       * getInventoryTurnover() 호출 Then: 기본값(0)으로 채워진 회전율 정보 반환
       */
      @Test
      @DisplayName("기본값으로 채워진 회전율 정보를 반환한다")
      void returnsDefaultTurnoverInfo() {
        // given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);
        ServiceContext context = adminContext();

        // when
        var result = inventoryAnalyticsService.getInventoryTurnover(startDate, endDate, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.productId()).isNull();
        assertThat(result.productCode()).isNull();
        assertThat(result.grade()).isNull();
      }
    }
  }

  // ==================== getInventoryAging ====================

  @Nested
  @DisplayName("getInventoryAging 메서드는")
  class GetInventoryAging {

    @Nested
    @DisplayName("재고 노후화 분석 조회 시")
    class WhenGetInventoryAging {

      /**
       * 재고 노후화 분석 조회 - 정상 데이터 반환
       *
       * <p>시나리오: 재고 노후화 분석 조회 시 aging 정보를 반환한다
       *
       * <p>관점: 기준일, 총 재고 가치, LOT 수, aging 구간별 요약 등 필드가 올바르게 반환되는지 검증
       *
       * <p>Given: 관리자 컨텍스트가 주어짐 When: getInventoryAging() 호출 Then: 재고 노후화 분석 정보가 반환됨
       */
      @Test
      @DisplayName("재고 노후화 분석 정보를 반환한다")
      void returnsInventoryAgingInfo() {
        // given
        ServiceContext context = adminContext();

        // when
        var result = inventoryAnalyticsService.getInventoryAging(context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.asOfDate()).isEqualTo(LocalDate.now());
        assertThat(result.totalInventoryValue()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.totalLotCount()).isZero();
        assertThat(result.agingBuckets()).isNotNull();
        assertThat(result.lotDetails()).isNotNull();
      }
    }

    @Nested
    @DisplayName("데이터가 없는 경우")
    class WhenNoData {

      /**
       * 재고 노후화 분석 조회 - 빈 데이터 처리
       *
       * <p>시나리오: 데이터가 없는 경우 빈 목록을 반환한다
       *
       * <p>관점: 노후화 데이터가 없을 때 빈 리스트가 반환되는지 검증
       *
       * <p>Given: 관리자 컨텍스트가 주어짐 (데이터 없음) When: getInventoryAging() 호출 Then: 빈 aging 구간 및 LOT 상세 목록
       * 반환
       */
      @Test
      @DisplayName("빈 aging 목록을 반환한다")
      void returnsEmptyAgingLists() {
        // given
        ServiceContext context = adminContext();

        // when
        var result = inventoryAnalyticsService.getInventoryAging(context);

        // then
        assertThat(result.agingBuckets()).isEmpty();
        assertThat(result.lotDetails()).isEmpty();
      }
    }
  }

  // ==================== getLowStockReport ====================

  @Nested
  @DisplayName("getLowStockReport 메서드는")
  class GetLowStockReport {

    @Nested
    @DisplayName("부족 재고 리포트 조회 시")
    class WhenGetLowStockReport {

      /**
       * 부족 재고 리포트 조회 - 정상 데이터 반환
       *
       * <p>시나리오: 부족 재고 리포트 조회 시 부족 재고 정보를 반환한다
       *
       * <p>관점: 기준일, 부족 품목 수, 긴급도별 카운트 등 필드가 올바르게 반환되는지 검증
       *
       * <p>Given: 관리자 컨텍스트가 주어짐 When: getLowStockReport() 호출 Then: 부족 재고 리포트 정보가 반환됨
       */
      @Test
      @DisplayName("부족 재고 리포트 정보를 반환한다")
      void returnsLowStockReportInfo() {
        // given
        ServiceContext context = adminContext();

        // when
        var result = inventoryAnalyticsService.getLowStockReport(context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.asOfDate()).isEqualTo(LocalDate.now());
        assertThat(result.totalLowStockCount()).isZero();
        assertThat(result.criticalCount()).isZero();
        assertThat(result.warningCount()).isZero();
        assertThat(result.noticeCount()).isZero();
        assertThat(result.items()).isNotNull();
      }
    }

    @Nested
    @DisplayName("부족 재고가 없는 경우")
    class WhenNoLowStock {

      /**
       * 부족 재고 리포트 조회 - 빈 데이터 처리
       *
       * <p>시나리오: 부족 재고가 없는 경우 빈 목록을 반환한다
       *
       * <p>관점: 부족 재고가 없을 때 빈 리스트가 반환되고 카운트가 0인지 검증
       *
       * <p>Given: 관리자 컨텍스트가 주어짐 (부족 재고 없음) When: getLowStockReport() 호출 Then: 빈 부족 재고 목록 반환
       */
      @Test
      @DisplayName("빈 부족 재고 목록을 반환한다")
      void returnsEmptyLowStockList() {
        // given
        ServiceContext context = adminContext();

        // when
        var result = inventoryAnalyticsService.getLowStockReport(context);

        // then
        assertThat(result.items()).isEmpty();
        assertThat(result.totalLowStockCount()).isZero();
      }
    }
  }

  // ==================== getDeadStock ====================

  @Nested
  @DisplayName("getDeadStock 메서드는")
  class GetDeadStock {

    @Nested
    @DisplayName("불용 재고 조회 시")
    class WhenGetDeadStock {

      /**
       * 불용 재고 조회 - 정상 데이터 반환
       *
       * <p>시나리오: 불용 재고 조회 시 장기 재고 정보를 반환한다
       *
       * <p>관점: 기준일, 임계 일수, 총 불용 재고 가치 등 필드가 올바르게 반환되는지 검증
       *
       * <p>Given: 기준 일수(90일), 관리자 컨텍스트가 주어짐 When: getDeadStock() 호출 Then: 불용 재고 정보가 반환됨
       */
      @Test
      @DisplayName("불용 재고 정보를 반환한다")
      void returnsDeadStockInfo() {
        // given
        Integer thresholdDays = 90;
        ServiceContext context = adminContext();

        // when
        var result = inventoryAnalyticsService.getDeadStock(thresholdDays, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.asOfDate()).isEqualTo(LocalDate.now());
        assertThat(result.deadStockThresholdDays()).isEqualTo(90);
        assertThat(result.totalDeadStockValue()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.deadStockProductCount()).isZero();
        assertThat(result.deadStockRatio()).isEqualTo(BigDecimal.ZERO);
        assertThat(result.items()).isNotNull();
      }
    }

    @Nested
    @DisplayName("불용 재고가 없는 경우")
    class WhenNoDeadStock {

      /**
       * 불용 재고 조회 - 빈 데이터 처리
       *
       * <p>시나리오: 불용 재고가 없는 경우 빈 목록을 반환한다
       *
       * <p>관점: 불용 재고가 없을 때 빈 리스트가 반환되고 카운트가 0인지 검증
       *
       * <p>Given: 기준 일수(90일), 관리자 컨텍스트가 주어짐 (불용 재고 없음) When: getDeadStock() 호출 Then: 빈 불용 재고 목록 반환
       */
      @Test
      @DisplayName("빈 불용 재고 목록을 반환한다")
      void returnsEmptyDeadStockList() {
        // given
        Integer thresholdDays = 90;
        ServiceContext context = adminContext();

        // when
        var result = inventoryAnalyticsService.getDeadStock(thresholdDays, context);

        // then
        assertThat(result.items()).isEmpty();
        assertThat(result.deadStockProductCount()).isZero();
      }
    }
  }
}
