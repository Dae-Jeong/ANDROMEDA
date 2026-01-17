package me.daejeong.andromeda.api.mock.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import me.daejeong.andromeda.common.dto.analytics.LeadTimeAnalysisInfo;
import me.daejeong.andromeda.common.dto.analytics.PurchaseBySupplierInfo;
import me.daejeong.andromeda.common.dto.analytics.PurchaseSummaryInfo;
import me.daejeong.andromeda.common.service.analytics.PurchaseAnalyticsService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockPurchaseAnalyticsService implements PurchaseAnalyticsService {

  @Override
  public PurchaseSummaryInfo getPurchaseSummary(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    return PurchaseSummaryInfo.builder()
        .startDate(startDate)
        .endDate(endDate)
        .totalOrderCount(80L)
        .totalOrderAmount(BigDecimal.valueOf(200000000))
        .approvedOrderCount(75L)
        .approvedOrderAmount(BigDecimal.valueOf(190000000))
        .completedOrderCount(70L)
        .completedOrderAmount(BigDecimal.valueOf(175000000))
        .averageOrderAmount(BigDecimal.valueOf(2500000))
        .averageLeadTimeDays(BigDecimal.valueOf(5.5))
        .supplierCount(15L)
        .growthRate(BigDecimal.valueOf(8.2))
        .previousPeriodAmount(BigDecimal.valueOf(184843750))
        .build();
  }

  @Override
  public PurchaseBySupplierInfo getPurchaseBySupplier(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    return PurchaseBySupplierInfo.builder()
        .supplierId(1L)
        .supplierCode("SUP001")
        .supplierName("삼성전자")
        .orderCount(30L)
        .orderAmount(BigDecimal.valueOf(80000000))
        .orderRatio(BigDecimal.valueOf(40.0))
        .completedCount(28L)
        .completedAmount(BigDecimal.valueOf(75000000))
        .averageLeadTimeDays(BigDecimal.valueOf(4.5))
        .onTimeDeliveryRate(BigDecimal.valueOf(95.0))
        .acceptanceRate(BigDecimal.valueOf(99.2))
        .growthRate(BigDecimal.valueOf(12.5))
        .rank(1)
        .build();
  }

  @Override
  public LeadTimeAnalysisInfo getLeadTimeAnalysis(
      LocalDate startDate, LocalDate endDate, ServiceContext context) {
    return LeadTimeAnalysisInfo.builder()
        .startDate(startDate)
        .endDate(endDate)
        .analyzedOrderCount(70L)
        .overallAverageLeadTime(BigDecimal.valueOf(5.5))
        .minLeadTime(2)
        .maxLeadTime(14)
        .onTimeDeliveryRate(BigDecimal.valueOf(92.0))
        .delayedDeliveryCount(6L)
        .averageDelayDays(BigDecimal.valueOf(2.3))
        .supplierLeadTimes(
            List.of(
                LeadTimeAnalysisInfo.SupplierLeadTime.builder()
                    .supplierId(1L)
                    .supplierCode("SUP001")
                    .supplierName("삼성전자")
                    .orderCount(28L)
                    .averageLeadTime(BigDecimal.valueOf(4.5))
                    .minLeadTime(2)
                    .maxLeadTime(7)
                    .onTimeDeliveryRate(BigDecimal.valueOf(95.0))
                    .averageDelayDays(BigDecimal.valueOf(1.5))
                    .build(),
                LeadTimeAnalysisInfo.SupplierLeadTime.builder()
                    .supplierId(2L)
                    .supplierCode("SUP002")
                    .supplierName("LG전자")
                    .orderCount(22L)
                    .averageLeadTime(BigDecimal.valueOf(5.0))
                    .minLeadTime(3)
                    .maxLeadTime(10)
                    .onTimeDeliveryRate(BigDecimal.valueOf(90.0))
                    .averageDelayDays(BigDecimal.valueOf(2.0))
                    .build()))
        .productLeadTimes(
            List.of(
                LeadTimeAnalysisInfo.ProductLeadTime.builder()
                    .productId(1L)
                    .productCode("PRD001")
                    .productName("노트북 A")
                    .primarySupplierName("삼성전자")
                    .orderCount(15L)
                    .averageLeadTime(BigDecimal.valueOf(5.0))
                    .recommendedLeadTime(7)
                    .build()))
        .build();
  }
}
