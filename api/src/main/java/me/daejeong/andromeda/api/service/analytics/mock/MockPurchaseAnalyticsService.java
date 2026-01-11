package me.daejeong.andromeda.api.service.analytics.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import me.daejeong.andromeda.api.dto.response.analytics.LeadTimeAnalysisResponse;
import me.daejeong.andromeda.api.dto.response.analytics.PurchaseBySupplierResponse;
import me.daejeong.andromeda.api.dto.response.analytics.PurchaseSummaryResponse;
import me.daejeong.andromeda.api.service.analytics.PurchaseAnalyticsService;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockPurchaseAnalyticsService implements PurchaseAnalyticsService {

  @Override
  public PurchaseSummaryResponse getPurchaseSummary(
      LocalDate startDate, LocalDate endDate, RequestContext context) {
    return PurchaseSummaryResponse.builder()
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
  public PurchaseBySupplierResponse getPurchaseBySupplier(
      LocalDate startDate, LocalDate endDate, RequestContext context) {
    return PurchaseBySupplierResponse.builder()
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
  public LeadTimeAnalysisResponse getLeadTimeAnalysis(
      LocalDate startDate, LocalDate endDate, RequestContext context) {
    return LeadTimeAnalysisResponse.builder()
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
                LeadTimeAnalysisResponse.SupplierLeadTime.builder()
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
                LeadTimeAnalysisResponse.SupplierLeadTime.builder()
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
                LeadTimeAnalysisResponse.ProductLeadTime.builder()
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
