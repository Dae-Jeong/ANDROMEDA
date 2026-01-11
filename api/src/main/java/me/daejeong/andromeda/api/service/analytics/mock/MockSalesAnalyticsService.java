package me.daejeong.andromeda.api.service.analytics.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import me.daejeong.andromeda.api.dto.response.analytics.RevenueRecognitionResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByCategoryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByCustomerResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByProductResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesSummaryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesTrendResponse;
import me.daejeong.andromeda.api.service.analytics.SalesAnalyticsService;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockSalesAnalyticsService implements SalesAnalyticsService {

  @Override
  public SalesSummaryResponse getSalesSummary(
      LocalDate startDate, LocalDate endDate, RequestContext context) {
    return SalesSummaryResponse.builder()
        .startDate(startDate)
        .endDate(endDate)
        .totalOrderCount(150L)
        .totalRevenue(BigDecimal.valueOf(350000000))
        .totalShipmentCount(145L)
        .totalShippedAmount(BigDecimal.valueOf(340000000))
        .averageOrderAmount(BigDecimal.valueOf(2333333))
        .growthRate(BigDecimal.valueOf(12.5))
        .previousPeriodRevenue(BigDecimal.valueOf(311111111))
        .build();
  }

  @Override
  public SalesByCustomerResponse getSalesByCustomer(
      LocalDate startDate, LocalDate endDate, RequestContext context) {
    return SalesByCustomerResponse.builder()
        .customerId(1L)
        .customerCode("CUST001")
        .customerName("고객A")
        .customerGrade("VIP")
        .orderCount(50L)
        .revenue(BigDecimal.valueOf(120000000))
        .revenueRatio(BigDecimal.valueOf(34.3))
        .averageOrderAmount(BigDecimal.valueOf(2400000))
        .growthRate(BigDecimal.valueOf(15.2))
        .rank(1)
        .build();
  }

  @Override
  public SalesByProductResponse getSalesByProduct(
      LocalDate startDate, LocalDate endDate, RequestContext context) {
    return SalesByProductResponse.builder()
        .productId(1L)
        .productCode("PRD001")
        .productName("노트북 A")
        .categoryName("전자제품")
        .orderCount(80L)
        .soldQuantity(BigDecimal.valueOf(200))
        .revenue(BigDecimal.valueOf(300000000))
        .revenueRatio(BigDecimal.valueOf(85.7))
        .rank(1)
        .build();
  }

  @Override
  public SalesByCategoryResponse getSalesByCategory(
      LocalDate startDate, LocalDate endDate, RequestContext context) {
    return SalesByCategoryResponse.builder()
        .categoryId(1L)
        .categoryCode("CAT001")
        .categoryName("전자제품")
        .parentCategoryName(null)
        .productCount(10L)
        .orderCount(120L)
        .soldQuantity(BigDecimal.valueOf(500))
        .revenue(BigDecimal.valueOf(320000000))
        .revenueRatio(BigDecimal.valueOf(91.4))
        .growthRate(BigDecimal.valueOf(18.5))
        .rank(1)
        .build();
  }

  @Override
  public SalesTrendResponse getSalesTrend(
      LocalDate startDate, LocalDate endDate, String granularity, RequestContext context) {
    return SalesTrendResponse.builder()
        .startDate(startDate)
        .endDate(endDate)
        .aggregationType(granularity)
        .totalRevenue(BigDecimal.valueOf(350000000))
        .totalOrderCount(150L)
        .averageDailyRevenue(BigDecimal.valueOf(11666667))
        .growthRate(BigDecimal.valueOf(12.5))
        .dataPoints(
            List.of(
                SalesTrendResponse.TrendDataPoint.builder()
                    .date(startDate)
                    .periodLabel(startDate.toString())
                    .orderCount(50L)
                    .revenue(BigDecimal.valueOf(115000000))
                    .growthRate(BigDecimal.valueOf(10.0))
                    .build(),
                SalesTrendResponse.TrendDataPoint.builder()
                    .date(startDate.plusDays(10))
                    .periodLabel(startDate.plusDays(10).toString())
                    .orderCount(48L)
                    .revenue(BigDecimal.valueOf(110000000))
                    .growthRate(BigDecimal.valueOf(8.5))
                    .build(),
                SalesTrendResponse.TrendDataPoint.builder()
                    .date(startDate.plusDays(20))
                    .periodLabel(startDate.plusDays(20).toString())
                    .orderCount(52L)
                    .revenue(BigDecimal.valueOf(125000000))
                    .growthRate(BigDecimal.valueOf(19.2))
                    .build()))
        .build();
  }

  @Override
  public RevenueRecognitionResponse getRevenueRecognition(
      LocalDate startDate, LocalDate endDate, RequestContext context) {
    return RevenueRecognitionResponse.builder()
        .startDate(startDate)
        .endDate(endDate)
        .recognizedRevenue(BigDecimal.valueOf(340000000))
        .deliveredOrderCount(145L)
        .deferredRevenue(BigDecimal.valueOf(10000000))
        .pendingDeliveryCount(5L)
        .orderedRevenue(BigDecimal.valueOf(350000000))
        .recognitionRate(BigDecimal.valueOf(97.1))
        .details(
            List.of(
                RevenueRecognitionResponse.RevenueRecognitionDetail.builder()
                    .salesOrderId(1L)
                    .orderNumber("SO-2024-0001")
                    .customerName("고객A")
                    .orderDate(startDate.plusDays(5))
                    .deliveredDate(startDate.plusDays(8))
                    .orderAmount(BigDecimal.valueOf(3500000))
                    .recognitionStatus("RECOGNIZED")
                    .build()))
        .build();
  }
}
