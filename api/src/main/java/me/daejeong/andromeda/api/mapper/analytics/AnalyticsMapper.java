package me.daejeong.andromeda.api.mapper.analytics;

import me.daejeong.andromeda.api.dto.response.analytics.DashboardAlertsResponse;
import me.daejeong.andromeda.api.dto.response.analytics.DashboardKpiResponse;
import me.daejeong.andromeda.api.dto.response.analytics.DeadStockResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventoryAgingResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventorySummaryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.InventoryTurnoverResponse;
import me.daejeong.andromeda.api.dto.response.analytics.LeadTimeAnalysisResponse;
import me.daejeong.andromeda.api.dto.response.analytics.LowStockReportResponse;
import me.daejeong.andromeda.api.dto.response.analytics.PurchaseBySupplierResponse;
import me.daejeong.andromeda.api.dto.response.analytics.PurchaseSummaryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.RecentActivityResponse;
import me.daejeong.andromeda.api.dto.response.analytics.RevenueRecognitionResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByCategoryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByCustomerResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesByProductResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesSummaryResponse;
import me.daejeong.andromeda.api.dto.response.analytics.SalesTrendResponse;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.dto.analytics.DashboardAlertsInfo;
import me.daejeong.andromeda.common.dto.analytics.DashboardKpiInfo;
import me.daejeong.andromeda.common.dto.analytics.DeadStockInfo;
import me.daejeong.andromeda.common.dto.analytics.InventoryAgingInfo;
import me.daejeong.andromeda.common.dto.analytics.InventorySummaryInfo;
import me.daejeong.andromeda.common.dto.analytics.InventoryTurnoverInfo;
import me.daejeong.andromeda.common.dto.analytics.LeadTimeAnalysisInfo;
import me.daejeong.andromeda.common.dto.analytics.LowStockReportInfo;
import me.daejeong.andromeda.common.dto.analytics.PurchaseBySupplierInfo;
import me.daejeong.andromeda.common.dto.analytics.PurchaseSummaryInfo;
import me.daejeong.andromeda.common.dto.analytics.RecentActivityInfo;
import me.daejeong.andromeda.common.dto.analytics.RevenueRecognitionInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesByCategoryInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesByCustomerInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesByProductInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesSummaryInfo;
import me.daejeong.andromeda.common.dto.analytics.SalesTrendInfo;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Component;

/** Analytics API DTO ↔ Service DTO 변환 매퍼 */
@Component
public class AnalyticsMapper {

  // ===== Common Conversions =====

  public ServiceContext toServiceContext(RequestContext context) {
    return ServiceContext.of(context.userId(), context.warehouseId());
  }

  // ===== Dashboard Info → Response =====

  public DashboardKpiResponse toResponse(DashboardKpiInfo info) {
    return DashboardKpiResponse.builder()
        .date(info.date())
        .todayRevenue(info.todayRevenue())
        .monthlyRevenue(info.monthlyRevenue())
        .monthlyGrowthRate(info.monthlyGrowthRate())
        .todayOrderCount(info.todayOrderCount())
        .totalInventoryValue(info.totalInventoryValue())
        .lowStockProductCount(info.lowStockProductCount())
        .expiringLotCount(info.expiringLotCount())
        .pendingPurchaseOrderCount(info.pendingPurchaseOrderCount())
        .pendingInboundCount(info.pendingInboundCount())
        .pendingPickingTaskCount(info.pendingPickingTaskCount())
        .pendingShipmentCount(info.pendingShipmentCount())
        .build();
  }

  public DashboardAlertsResponse toResponse(DashboardAlertsInfo info) {
    return DashboardAlertsResponse.builder()
        .totalCount(info.totalCount())
        .highPriorityCount(info.highPriorityCount())
        .mediumPriorityCount(info.mediumPriorityCount())
        .lowPriorityCount(info.lowPriorityCount())
        .alerts(
            info.alerts() != null ? info.alerts().stream().map(this::toResponse).toList() : null)
        .build();
  }

  private DashboardAlertsResponse.DashboardAlert toResponse(
      DashboardAlertsInfo.DashboardAlert info) {
    return DashboardAlertsResponse.DashboardAlert.builder()
        .alertType(info.alertType())
        .priority(info.priority())
        .title(info.title())
        .message(info.message())
        .itemCount(info.itemCount())
        .referenceType(info.referenceType())
        .referenceId(info.referenceId())
        .actionUrl(info.actionUrl())
        .createdAt(info.createdAt())
        .build();
  }

  public RecentActivityResponse toResponse(RecentActivityInfo info) {
    return RecentActivityResponse.builder()
        .id(info.id())
        .activityType(info.activityType())
        .referenceId(info.referenceId())
        .referenceNumber(info.referenceNumber())
        .description(info.description())
        .amount(info.amount())
        .actorId(info.actorId())
        .actorName(info.actorName())
        .activityAt(info.activityAt())
        .build();
  }

  // ===== Inventory Analytics Info → Response =====

  public InventorySummaryResponse toResponse(InventorySummaryInfo info) {
    return InventorySummaryResponse.builder()
        .warehouseId(info.warehouseId())
        .warehouseName(info.warehouseName())
        .totalProductCount(info.totalProductCount())
        .totalLotCount(info.totalLotCount())
        .totalQuantity(info.totalQuantity())
        .totalReservedQuantity(info.totalReservedQuantity())
        .totalAvailableQuantity(info.totalAvailableQuantity())
        .lowStockProductCount(info.lowStockProductCount())
        .expiringLotCount(info.expiringLotCount())
        .deadStockLotCount(info.deadStockLotCount())
        .build();
  }

  public InventoryTurnoverResponse toResponse(InventoryTurnoverInfo info) {
    return InventoryTurnoverResponse.builder()
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .soldQuantity(info.soldQuantity())
        .averageInventory(info.averageInventory())
        .turnoverRate(info.turnoverRate())
        .daysOfInventory(info.daysOfInventory())
        .grade(info.grade())
        .build();
  }

  public InventoryAgingResponse toResponse(InventoryAgingInfo info) {
    return InventoryAgingResponse.builder()
        .asOfDate(info.asOfDate())
        .totalInventoryValue(info.totalInventoryValue())
        .totalLotCount(info.totalLotCount())
        .agingBuckets(
            info.agingBuckets() != null
                ? info.agingBuckets().stream().map(this::toResponse).toList()
                : null)
        .lotDetails(
            info.lotDetails() != null
                ? info.lotDetails().stream().map(this::toResponse).toList()
                : null)
        .build();
  }

  private InventoryAgingResponse.AgingBucket toResponse(InventoryAgingInfo.AgingBucket info) {
    return InventoryAgingResponse.AgingBucket.builder()
        .bucketLabel(info.bucketLabel())
        .minDays(info.minDays())
        .maxDays(info.maxDays())
        .lotCount(info.lotCount())
        .quantity(info.quantity())
        .inventoryValue(info.inventoryValue())
        .valueRatio(info.valueRatio())
        .build();
  }

  private InventoryAgingResponse.AgingLotDetail toResponse(InventoryAgingInfo.AgingLotDetail info) {
    return InventoryAgingResponse.AgingLotDetail.builder()
        .lotId(info.lotId())
        .lotNumber(info.lotNumber())
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .locationCode(info.locationCode())
        .inboundDate(info.inboundDate())
        .manufactureDate(info.manufactureDate())
        .expirationDate(info.expirationDate())
        .agingDays(info.agingDays())
        .daysUntilExpiration(info.daysUntilExpiration())
        .quantity(info.quantity())
        .inventoryValue(info.inventoryValue())
        .build();
  }

  public LowStockReportResponse toResponse(LowStockReportInfo info) {
    return LowStockReportResponse.builder()
        .asOfDate(info.asOfDate())
        .totalLowStockCount(info.totalLowStockCount())
        .criticalCount(info.criticalCount())
        .warningCount(info.warningCount())
        .noticeCount(info.noticeCount())
        .items(info.items() != null ? info.items().stream().map(this::toResponse).toList() : null)
        .build();
  }

  private LowStockReportResponse.LowStockItem toResponse(LowStockReportInfo.LowStockItem info) {
    return LowStockReportResponse.LowStockItem.builder()
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .categoryName(info.categoryName())
        .locationId(info.locationId())
        .locationCode(info.locationCode())
        .warehouseName(info.warehouseName())
        .severity(info.severity())
        .availableQuantity(info.availableQuantity())
        .reorderPoint(info.reorderPoint())
        .safetyStock(info.safetyStock())
        .shortageQuantity(info.shortageQuantity())
        .suggestedOrderQuantity(info.suggestedOrderQuantity())
        .estimatedStockoutDate(info.estimatedStockoutDate())
        .hasPendingOrder(info.hasPendingOrder())
        .pendingOrderQuantity(info.pendingOrderQuantity())
        .expectedInboundDate(info.expectedInboundDate())
        .build();
  }

  public DeadStockResponse toResponse(DeadStockInfo info) {
    return DeadStockResponse.builder()
        .asOfDate(info.asOfDate())
        .deadStockThresholdDays(info.deadStockThresholdDays())
        .totalDeadStockValue(info.totalDeadStockValue())
        .deadStockProductCount(info.deadStockProductCount())
        .deadStockRatio(info.deadStockRatio())
        .items(info.items() != null ? info.items().stream().map(this::toResponse).toList() : null)
        .build();
  }

  private DeadStockResponse.DeadStockItem toResponse(DeadStockInfo.DeadStockItem info) {
    return DeadStockResponse.DeadStockItem.builder()
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .categoryName(info.categoryName())
        .locationCode(info.locationCode())
        .warehouseName(info.warehouseName())
        .quantity(info.quantity())
        .inventoryValue(info.inventoryValue())
        .lastOutboundDate(info.lastOutboundDate())
        .lastInboundDate(info.lastInboundDate())
        .daysWithoutOutbound(info.daysWithoutOutbound())
        .annualTurnoverRate(info.annualTurnoverRate())
        .recommendedAction(info.recommendedAction())
        .build();
  }

  // ===== Purchase Analytics Info → Response =====

  public PurchaseSummaryResponse toResponse(PurchaseSummaryInfo info) {
    return PurchaseSummaryResponse.builder()
        .startDate(info.startDate())
        .endDate(info.endDate())
        .totalOrderCount(info.totalOrderCount())
        .totalOrderAmount(info.totalOrderAmount())
        .approvedOrderCount(info.approvedOrderCount())
        .approvedOrderAmount(info.approvedOrderAmount())
        .completedOrderCount(info.completedOrderCount())
        .completedOrderAmount(info.completedOrderAmount())
        .averageOrderAmount(info.averageOrderAmount())
        .averageLeadTimeDays(info.averageLeadTimeDays())
        .supplierCount(info.supplierCount())
        .growthRate(info.growthRate())
        .previousPeriodAmount(info.previousPeriodAmount())
        .build();
  }

  public PurchaseBySupplierResponse toResponse(PurchaseBySupplierInfo info) {
    return PurchaseBySupplierResponse.builder()
        .supplierId(info.supplierId())
        .supplierCode(info.supplierCode())
        .supplierName(info.supplierName())
        .orderCount(info.orderCount())
        .orderAmount(info.orderAmount())
        .orderRatio(info.orderRatio())
        .completedCount(info.completedCount())
        .completedAmount(info.completedAmount())
        .averageLeadTimeDays(info.averageLeadTimeDays())
        .onTimeDeliveryRate(info.onTimeDeliveryRate())
        .acceptanceRate(info.acceptanceRate())
        .growthRate(info.growthRate())
        .rank(info.rank())
        .build();
  }

  public LeadTimeAnalysisResponse toResponse(LeadTimeAnalysisInfo info) {
    return LeadTimeAnalysisResponse.builder()
        .startDate(info.startDate())
        .endDate(info.endDate())
        .analyzedOrderCount(info.analyzedOrderCount())
        .overallAverageLeadTime(info.overallAverageLeadTime())
        .minLeadTime(info.minLeadTime())
        .maxLeadTime(info.maxLeadTime())
        .onTimeDeliveryRate(info.onTimeDeliveryRate())
        .delayedDeliveryCount(info.delayedDeliveryCount())
        .averageDelayDays(info.averageDelayDays())
        .supplierLeadTimes(
            info.supplierLeadTimes() != null
                ? info.supplierLeadTimes().stream().map(this::toResponse).toList()
                : null)
        .productLeadTimes(
            info.productLeadTimes() != null
                ? info.productLeadTimes().stream().map(this::toResponse).toList()
                : null)
        .build();
  }

  private LeadTimeAnalysisResponse.SupplierLeadTime toResponse(
      LeadTimeAnalysisInfo.SupplierLeadTime info) {
    return LeadTimeAnalysisResponse.SupplierLeadTime.builder()
        .supplierId(info.supplierId())
        .supplierCode(info.supplierCode())
        .supplierName(info.supplierName())
        .orderCount(info.orderCount())
        .averageLeadTime(info.averageLeadTime())
        .minLeadTime(info.minLeadTime())
        .maxLeadTime(info.maxLeadTime())
        .onTimeDeliveryRate(info.onTimeDeliveryRate())
        .averageDelayDays(info.averageDelayDays())
        .build();
  }

  private LeadTimeAnalysisResponse.ProductLeadTime toResponse(
      LeadTimeAnalysisInfo.ProductLeadTime info) {
    return LeadTimeAnalysisResponse.ProductLeadTime.builder()
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .primarySupplierName(info.primarySupplierName())
        .orderCount(info.orderCount())
        .averageLeadTime(info.averageLeadTime())
        .recommendedLeadTime(info.recommendedLeadTime())
        .build();
  }

  // ===== Sales Analytics Info → Response =====

  public SalesSummaryResponse toResponse(SalesSummaryInfo info) {
    return SalesSummaryResponse.builder()
        .startDate(info.startDate())
        .endDate(info.endDate())
        .totalOrderCount(info.totalOrderCount())
        .totalRevenue(info.totalRevenue())
        .totalShipmentCount(info.totalShipmentCount())
        .totalShippedAmount(info.totalShippedAmount())
        .averageOrderAmount(info.averageOrderAmount())
        .growthRate(info.growthRate())
        .previousPeriodRevenue(info.previousPeriodRevenue())
        .build();
  }

  public SalesByCustomerResponse toResponse(SalesByCustomerInfo info) {
    return SalesByCustomerResponse.builder()
        .customerId(info.customerId())
        .customerCode(info.customerCode())
        .customerName(info.customerName())
        .customerGrade(info.customerGrade())
        .orderCount(info.orderCount())
        .revenue(info.revenue())
        .revenueRatio(info.revenueRatio())
        .averageOrderAmount(info.averageOrderAmount())
        .growthRate(info.growthRate())
        .rank(info.rank())
        .build();
  }

  public SalesByProductResponse toResponse(SalesByProductInfo info) {
    return SalesByProductResponse.builder()
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .categoryName(info.categoryName())
        .orderCount(info.orderCount())
        .soldQuantity(info.soldQuantity())
        .revenue(info.revenue())
        .revenueRatio(info.revenueRatio())
        .rank(info.rank())
        .build();
  }

  public SalesByCategoryResponse toResponse(SalesByCategoryInfo info) {
    return SalesByCategoryResponse.builder()
        .categoryId(info.categoryId())
        .categoryCode(info.categoryCode())
        .categoryName(info.categoryName())
        .parentCategoryName(info.parentCategoryName())
        .productCount(info.productCount())
        .orderCount(info.orderCount())
        .soldQuantity(info.soldQuantity())
        .revenue(info.revenue())
        .revenueRatio(info.revenueRatio())
        .growthRate(info.growthRate())
        .rank(info.rank())
        .build();
  }

  public SalesTrendResponse toResponse(SalesTrendInfo info) {
    return SalesTrendResponse.builder()
        .startDate(info.startDate())
        .endDate(info.endDate())
        .aggregationType(info.aggregationType())
        .totalRevenue(info.totalRevenue())
        .totalOrderCount(info.totalOrderCount())
        .averageDailyRevenue(info.averageDailyRevenue())
        .growthRate(info.growthRate())
        .dataPoints(
            info.dataPoints() != null
                ? info.dataPoints().stream().map(this::toResponse).toList()
                : null)
        .build();
  }

  private SalesTrendResponse.TrendDataPoint toResponse(SalesTrendInfo.TrendDataPoint info) {
    return SalesTrendResponse.TrendDataPoint.builder()
        .date(info.date())
        .periodLabel(info.periodLabel())
        .orderCount(info.orderCount())
        .revenue(info.revenue())
        .growthRate(info.growthRate())
        .build();
  }

  public RevenueRecognitionResponse toResponse(RevenueRecognitionInfo info) {
    return RevenueRecognitionResponse.builder()
        .startDate(info.startDate())
        .endDate(info.endDate())
        .recognizedRevenue(info.recognizedRevenue())
        .deliveredOrderCount(info.deliveredOrderCount())
        .deferredRevenue(info.deferredRevenue())
        .pendingDeliveryCount(info.pendingDeliveryCount())
        .orderedRevenue(info.orderedRevenue())
        .recognitionRate(info.recognitionRate())
        .details(
            info.details() != null ? info.details().stream().map(this::toResponse).toList() : null)
        .build();
  }

  private RevenueRecognitionResponse.RevenueRecognitionDetail toResponse(
      RevenueRecognitionInfo.RevenueRecognitionDetail info) {
    return RevenueRecognitionResponse.RevenueRecognitionDetail.builder()
        .salesOrderId(info.salesOrderId())
        .orderNumber(info.orderNumber())
        .customerName(info.customerName())
        .orderDate(info.orderDate())
        .deliveredDate(info.deliveredDate())
        .orderAmount(info.orderAmount())
        .recognitionStatus(info.recognitionStatus())
        .build();
  }
}
