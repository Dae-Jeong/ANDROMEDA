package me.daejeong.andromeda.api.service.analytics.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import me.daejeong.andromeda.api.dto.response.analytics.DeadStockResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventoryAgingResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventorySummaryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventoryTurnoverResponse;
import me.daejeong.andromeda.api.dto.response.analytics.LowStockReportResponse;
import me.daejeong.andromeda.api.service.analytics.InventoryAnalyticsService;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockInventoryAnalyticsService implements InventoryAnalyticsService {

  @Override
  public InventorySummaryResponse getInventorySummary(RequestContext context) {
    return InventorySummaryResponse.builder()
        .warehouseId(null)
        .warehouseName("전체")
        .totalProductCount(200L)
        .totalLotCount(500L)
        .totalQuantity(BigDecimal.valueOf(50000))
        .totalReservedQuantity(BigDecimal.valueOf(5000))
        .totalAvailableQuantity(BigDecimal.valueOf(45000))
        .lowStockProductCount(5L)
        .expiringLotCount(3L)
        .deadStockLotCount(8L)
        .build();
  }

  @Override
  public InventoryTurnoverResponse getInventoryTurnover(
      LocalDate startDate, LocalDate endDate, RequestContext context) {
    return InventoryTurnoverResponse.builder()
        .productId(1L)
        .productCode("PRD001")
        .productName("노트북 A")
        .soldQuantity(BigDecimal.valueOf(200))
        .averageInventory(BigDecimal.valueOf(50))
        .turnoverRate(BigDecimal.valueOf(4.0))
        .daysOfInventory(BigDecimal.valueOf(91.25))
        .grade("NORMAL")
        .build();
  }

  @Override
  public InventoryAgingResponse getInventoryAging(RequestContext context) {
    return InventoryAgingResponse.builder()
        .asOfDate(LocalDate.now())
        .totalInventoryValue(BigDecimal.valueOf(1500000000))
        .totalLotCount(500L)
        .agingBuckets(
            List.of(
                InventoryAgingResponse.AgingBucket.builder()
                    .bucketLabel("0-30일")
                    .minDays(0)
                    .maxDays(30)
                    .lotCount(200L)
                    .quantity(BigDecimal.valueOf(20000))
                    .inventoryValue(BigDecimal.valueOf(600000000))
                    .valueRatio(BigDecimal.valueOf(40.0))
                    .build(),
                InventoryAgingResponse.AgingBucket.builder()
                    .bucketLabel("31-60일")
                    .minDays(31)
                    .maxDays(60)
                    .lotCount(150L)
                    .quantity(BigDecimal.valueOf(15000))
                    .inventoryValue(BigDecimal.valueOf(450000000))
                    .valueRatio(BigDecimal.valueOf(30.0))
                    .build(),
                InventoryAgingResponse.AgingBucket.builder()
                    .bucketLabel("61-90일")
                    .minDays(61)
                    .maxDays(90)
                    .lotCount(100L)
                    .quantity(BigDecimal.valueOf(10000))
                    .inventoryValue(BigDecimal.valueOf(300000000))
                    .valueRatio(BigDecimal.valueOf(20.0))
                    .build(),
                InventoryAgingResponse.AgingBucket.builder()
                    .bucketLabel("90일+")
                    .minDays(91)
                    .maxDays(null)
                    .lotCount(50L)
                    .quantity(BigDecimal.valueOf(5000))
                    .inventoryValue(BigDecimal.valueOf(150000000))
                    .valueRatio(BigDecimal.valueOf(10.0))
                    .build()))
        .lotDetails(
            List.of(
                InventoryAgingResponse.AgingLotDetail.builder()
                    .lotId(1L)
                    .lotNumber("LOT001")
                    .productId(1L)
                    .productCode("PRD001")
                    .productName("노트북 A")
                    .locationCode("A-01-01")
                    .inboundDate(LocalDate.now().minusDays(100))
                    .manufactureDate(LocalDate.now().minusDays(120))
                    .expirationDate(LocalDate.now().plusYears(1))
                    .agingDays(100)
                    .daysUntilExpiration(365)
                    .quantity(BigDecimal.valueOf(10))
                    .inventoryValue(BigDecimal.valueOf(10000000))
                    .build()))
        .build();
  }

  @Override
  public LowStockReportResponse getLowStockReport(RequestContext context) {
    return LowStockReportResponse.builder()
        .asOfDate(LocalDate.now())
        .totalLowStockCount(5L)
        .criticalCount(1L)
        .warningCount(2L)
        .noticeCount(2L)
        .items(
            List.of(
                LowStockReportResponse.LowStockItem.builder()
                    .productId(5L)
                    .productCode("PRD005")
                    .productName("키보드 E")
                    .categoryName("주변기기")
                    .locationId(1L)
                    .locationCode("A-01-01")
                    .warehouseName("본사 창고")
                    .severity("CRITICAL")
                    .availableQuantity(BigDecimal.ZERO)
                    .reorderPoint(BigDecimal.valueOf(20))
                    .safetyStock(BigDecimal.valueOf(10))
                    .shortageQuantity(BigDecimal.valueOf(20))
                    .suggestedOrderQuantity(BigDecimal.valueOf(50))
                    .estimatedStockoutDate(LocalDate.now())
                    .hasPendingOrder(false)
                    .pendingOrderQuantity(BigDecimal.ZERO)
                    .expectedInboundDate(null)
                    .build(),
                LowStockReportResponse.LowStockItem.builder()
                    .productId(3L)
                    .productCode("PRD003")
                    .productName("모니터 C")
                    .categoryName("전자제품")
                    .locationId(2L)
                    .locationCode("A-01-02")
                    .warehouseName("본사 창고")
                    .severity("WARNING")
                    .availableQuantity(BigDecimal.valueOf(5))
                    .reorderPoint(BigDecimal.valueOf(15))
                    .safetyStock(BigDecimal.valueOf(8))
                    .shortageQuantity(BigDecimal.valueOf(10))
                    .suggestedOrderQuantity(BigDecimal.valueOf(30))
                    .estimatedStockoutDate(LocalDate.now().plusDays(5))
                    .hasPendingOrder(true)
                    .pendingOrderQuantity(BigDecimal.valueOf(20))
                    .expectedInboundDate(LocalDate.now().plusDays(3))
                    .build()))
        .build();
  }

  @Override
  public DeadStockResponse getDeadStock(Integer thresholdDays, RequestContext context) {
    int threshold = thresholdDays != null ? thresholdDays : 90;
    return DeadStockResponse.builder()
        .asOfDate(LocalDate.now())
        .deadStockThresholdDays(threshold)
        .totalDeadStockValue(BigDecimal.valueOf(50000000))
        .deadStockProductCount(8L)
        .deadStockRatio(BigDecimal.valueOf(3.3))
        .items(
            List.of(
                DeadStockResponse.DeadStockItem.builder()
                    .productId(10L)
                    .productCode("PRD010")
                    .productName("구형 USB 허브")
                    .categoryName("주변기기")
                    .locationCode("B-02-01")
                    .warehouseName("본사 창고")
                    .quantity(BigDecimal.valueOf(50))
                    .inventoryValue(BigDecimal.valueOf(2500000))
                    .lastOutboundDate(LocalDate.now().minusDays(180))
                    .lastInboundDate(LocalDate.now().minusDays(200))
                    .daysWithoutOutbound(180)
                    .annualTurnoverRate(BigDecimal.valueOf(0.5))
                    .recommendedAction("DISCOUNT")
                    .build()))
        .build();
  }
}
