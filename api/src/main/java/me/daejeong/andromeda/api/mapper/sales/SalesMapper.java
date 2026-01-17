package me.daejeong.andromeda.api.mapper.sales;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.sales.CancelSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.ConfirmSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.CreateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.sales.CreateSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.ReallocateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.sales.UpdateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.sales.UpdateSalesOrderRequest;
import me.daejeong.andromeda.api.dto.response.outbound.OutboundShipmentItemResponse;
import me.daejeong.andromeda.api.dto.response.outbound.OutboundShipmentResponse;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderAllocationResponse;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderItemResponse;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderResponse;
import me.daejeong.andromeda.api.dto.response.sales.StockCheckResponse;
import me.daejeong.andromeda.api.dto.search.SalesOrderSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentInfo;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentItemInfo;
import me.daejeong.andromeda.common.dto.sales.CancelSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.ConfirmSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.CreateSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.CreateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.ReallocateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderAllocationInfo;
import me.daejeong.andromeda.common.dto.sales.SalesOrderInfo;
import me.daejeong.andromeda.common.dto.sales.SalesOrderItemInfo;
import me.daejeong.andromeda.common.dto.sales.SalesOrderSearchCondition;
import me.daejeong.andromeda.common.dto.sales.StockCheckInfo;
import me.daejeong.andromeda.common.dto.sales.UpdateSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.UpdateSalesOrderItemCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Component;

/** Sales API DTO <-> Service DTO 변환 매퍼 */
@Component
public class SalesMapper {

  // ===== Request -> Command (SalesOrder) =====

  public CreateSalesOrderCommand toCommand(CreateSalesOrderRequest request) {
    return CreateSalesOrderCommand.builder()
        .customerId(request.customerId())
        .requestedDeliveryDate(request.requestedDeliveryDate())
        .deliveryAddress(request.deliveryAddress())
        .items(
            request.items() != null ? request.items().stream().map(this::toCommand).toList() : null)
        .notes(request.notes())
        .build();
  }

  public UpdateSalesOrderCommand toCommand(UpdateSalesOrderRequest request) {
    return UpdateSalesOrderCommand.builder()
        .customerId(request.customerId())
        .requestedDeliveryDate(request.requestedDeliveryDate())
        .deliveryAddress(request.deliveryAddress())
        .notes(request.notes())
        .build();
  }

  public ConfirmSalesOrderCommand toCommand(ConfirmSalesOrderRequest request) {
    return ConfirmSalesOrderCommand.builder().confirmNotes(request.confirmNotes()).build();
  }

  public CancelSalesOrderCommand toCommand(CancelSalesOrderRequest request) {
    return CancelSalesOrderCommand.builder()
        .cancellationReason(request.cancellationReason())
        .build();
  }

  public SalesOrderSearchCondition toCondition(SalesOrderSearchCriteria criteria) {
    return SalesOrderSearchCondition.builder()
        .orderNumber(criteria.orderNumber())
        .customerId(criteria.customerId())
        .status(criteria.status())
        .createdDateFrom(criteria.createdDateFrom())
        .createdDateTo(criteria.createdDateTo())
        .requestedDeliveryDateFrom(criteria.requestedDeliveryDateFrom())
        .requestedDeliveryDateTo(criteria.requestedDeliveryDateTo())
        .createdBy(criteria.createdBy())
        .build();
  }

  // ===== Request -> Command (SalesOrderItem) =====

  public CreateSalesOrderItemCommand toCommand(CreateSalesOrderItemRequest request) {
    return CreateSalesOrderItemCommand.builder()
        .productId(request.productId())
        .quantity(request.quantity())
        .unit(request.unit())
        .unitPrice(request.unitPrice())
        .notes(request.notes())
        .build();
  }

  public UpdateSalesOrderItemCommand toCommand(UpdateSalesOrderItemRequest request) {
    return UpdateSalesOrderItemCommand.builder()
        .quantity(request.quantity())
        .unit(request.unit())
        .unitPrice(request.unitPrice())
        .notes(request.notes())
        .build();
  }

  public ReallocateSalesOrderItemCommand toCommand(ReallocateSalesOrderItemRequest request) {
    return ReallocateSalesOrderItemCommand.builder().reason(request.reason()).build();
  }

  // ===== Common Conversions =====

  public PageRequest toPageRequest(CursorPageRequest page) {
    return PageRequest.of(page.cursor(), page.limit(), page.sort());
  }

  public ServiceContext toServiceContext(RequestContext context) {
    return ServiceContext.of(context.userId(), context.warehouseId());
  }

  // ===== Info -> Response (SalesOrder) =====

  public SalesOrderResponse toResponse(SalesOrderInfo info) {
    return SalesOrderResponse.builder()
        .id(info.id())
        .orderNumber(info.orderNumber())
        .customerId(info.customerId())
        .customerCode(info.customerCode())
        .customerName(info.customerName())
        .status(info.status())
        .requestedDeliveryDate(info.requestedDeliveryDate())
        .deliveryAddress(info.deliveryAddress())
        .totalAmount(info.totalAmount())
        .notes(info.notes())
        .items(info.items() != null ? info.items().stream().map(this::toResponse).toList() : null)
        .confirmedBy(info.confirmedBy())
        .confirmedByName(info.confirmedByName())
        .confirmedAt(info.confirmedAt())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .createdByName(info.createdByName())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<SalesOrderResponse> toSalesOrderResponseList(List<SalesOrderInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  // ===== Info -> Response (SalesOrderItem) =====

  public SalesOrderItemResponse toResponse(SalesOrderItemInfo info) {
    return SalesOrderItemResponse.builder()
        .id(info.id())
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .quantity(info.quantity())
        .unitSnapshot(info.unitSnapshot())
        .conversionRateSnapshot(info.conversionRateSnapshot())
        .baseQuantity(info.baseQuantity())
        .unitPrice(info.unitPrice())
        .amount(info.amount())
        .shippedQuantity(info.shippedQuantity())
        .remainingQuantity(info.remainingQuantity())
        .notes(info.notes())
        .build();
  }

  public List<SalesOrderItemResponse> toSalesOrderItemResponseList(
      List<SalesOrderItemInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  // ===== Info -> Response (SalesOrderAllocation) =====

  public SalesOrderAllocationResponse toResponse(SalesOrderAllocationInfo info) {
    return SalesOrderAllocationResponse.builder()
        .id(info.id())
        .salesOrderItemId(info.salesOrderItemId())
        .lotId(info.lotId())
        .lotNumber(info.lotNumber())
        .manufactureDate(info.manufactureDate())
        .expirationDate(info.expirationDate())
        .allocatedQuantity(info.allocatedQuantity())
        .locationId(info.locationId())
        .locationCode(info.locationCode())
        .picked(info.picked())
        .build();
  }

  public List<SalesOrderAllocationResponse> toSalesOrderAllocationResponseList(
      List<SalesOrderAllocationInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  // ===== Info -> Response (StockCheck) =====

  public StockCheckResponse toResponse(StockCheckInfo info) {
    return StockCheckResponse.builder()
        .allAvailable(info.allAvailable())
        .insufficientItemCount(info.insufficientItemCount())
        .items(info.items() != null ? info.items().stream().map(this::toResponse).toList() : null)
        .build();
  }

  private StockCheckResponse.StockCheckItem toResponse(StockCheckInfo.StockCheckItemInfo info) {
    return StockCheckResponse.StockCheckItem.builder()
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .requestedQuantity(info.requestedQuantity())
        .requestedUnit(info.requestedUnit())
        .requestedBaseQuantity(info.requestedBaseQuantity())
        .availableQuantity(info.availableQuantity())
        .available(info.available())
        .shortageQuantity(info.shortageQuantity())
        .availableLotCount(info.availableLotCount())
        .includesExpiringLot(info.includesExpiringLot())
        .expectedInboundDate(info.expectedInboundDate())
        .expectedInboundQuantity(info.expectedInboundQuantity())
        .build();
  }

  // ===== Info -> Response (OutboundShipment) =====

  public OutboundShipmentResponse toResponse(OutboundShipmentInfo info) {
    return OutboundShipmentResponse.builder()
        .id(info.id())
        .shipmentNumber(info.shipmentNumber())
        .salesOrderId(info.salesOrderId())
        .salesOrderNumber(info.salesOrderNumber())
        .customerId(info.customerId())
        .customerCode(info.customerCode())
        .customerName(info.customerName())
        .status(info.status())
        .carrier(info.carrier())
        .trackingNumber(info.trackingNumber())
        .deliveryAddress(info.deliveryAddress())
        .notes(info.notes())
        .items(info.items() != null ? info.items().stream().map(this::toResponse).toList() : null)
        .shippedAt(info.shippedAt())
        .shippedBy(info.shippedBy())
        .shippedByName(info.shippedByName())
        .deliveredAt(info.deliveredAt())
        .receivedBy(info.receivedBy())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  private OutboundShipmentItemResponse toResponse(OutboundShipmentItemInfo info) {
    return OutboundShipmentItemResponse.builder()
        .id(info.id())
        .salesOrderItemId(info.salesOrderItemId())
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .lotId(info.lotId())
        .lotNumber(info.lotNumber())
        .quantity(info.quantity())
        .unit(info.unit())
        .baseQuantity(info.baseQuantity())
        .notes(info.notes())
        .build();
  }

  public List<OutboundShipmentResponse> toOutboundShipmentResponseList(
      List<OutboundShipmentInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }
}
