package me.daejeong.andromeda.api.mapper.outbound;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.outbound.AssignPackingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.AssignPickingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CompleteOutboundRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CompletePackingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CompletePickingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CreateOutboundShipmentItemRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CreateOutboundShipmentRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CreatePackingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CreatePickingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.PickingItemConfirmRequest;
import me.daejeong.andromeda.api.dto.request.outbound.ShipOutboundRequest;
import me.daejeong.andromeda.api.dto.request.outbound.UpdateOutboundShipmentItemRequest;
import me.daejeong.andromeda.api.dto.response.outbound.OutboundShipmentItemResponse;
import me.daejeong.andromeda.api.dto.response.outbound.OutboundShipmentResponse;
import me.daejeong.andromeda.api.dto.response.outbound.PackingTaskResponse;
import me.daejeong.andromeda.api.dto.response.outbound.PickingTaskLotResponse;
import me.daejeong.andromeda.api.dto.response.outbound.PickingTaskResponse;
import me.daejeong.andromeda.api.dto.response.outbound.ShipmentTrackingResponse;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderAllocationResponse;
import me.daejeong.andromeda.api.dto.search.OutboundShipmentSearchCriteria;
import me.daejeong.andromeda.api.dto.search.PackingTaskSearchCriteria;
import me.daejeong.andromeda.api.dto.search.PickingTaskSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.dto.outbound.AssignPackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.AssignPickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CompleteOutboundCommand;
import me.daejeong.andromeda.common.dto.outbound.CompletePackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CompletePickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CreateOutboundShipmentCommand;
import me.daejeong.andromeda.common.dto.outbound.CreateOutboundShipmentItemCommand;
import me.daejeong.andromeda.common.dto.outbound.CreatePackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CreatePickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentInfo;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentItemInfo;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentSearchCondition;
import me.daejeong.andromeda.common.dto.outbound.PackingTaskInfo;
import me.daejeong.andromeda.common.dto.outbound.PackingTaskSearchCondition;
import me.daejeong.andromeda.common.dto.outbound.PickingItemConfirmCommand;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskInfo;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskLotInfo;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskSearchCondition;
import me.daejeong.andromeda.common.dto.outbound.ShipOutboundCommand;
import me.daejeong.andromeda.common.dto.outbound.ShipmentTrackingInfo;
import me.daejeong.andromeda.common.dto.outbound.UpdateOutboundShipmentItemCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderAllocationInfo;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Component;

/** Outbound API DTO <-> Service DTO 변환 매퍼 */
@Component
public class OutboundMapper {

  // ===== Request -> Command (OutboundShipment) =====

  public CreateOutboundShipmentCommand toCommand(CreateOutboundShipmentRequest request) {
    return CreateOutboundShipmentCommand.builder()
        .salesOrderId(request.salesOrderId())
        .carrier(request.carrier())
        .deliveryAddress(request.deliveryAddress())
        .items(
            request.items() != null ? request.items().stream().map(this::toCommand).toList() : null)
        .notes(request.notes())
        .build();
  }

  public CreateOutboundShipmentItemCommand toCommand(CreateOutboundShipmentItemRequest request) {
    return CreateOutboundShipmentItemCommand.builder()
        .salesOrderItemId(request.salesOrderItemId())
        .lotId(request.lotId())
        .quantity(request.quantity())
        .unit(request.unit())
        .notes(request.notes())
        .build();
  }

  public UpdateOutboundShipmentItemCommand toCommand(UpdateOutboundShipmentItemRequest request) {
    return UpdateOutboundShipmentItemCommand.builder()
        .quantity(request.quantity())
        .notes(request.notes())
        .build();
  }

  public ShipOutboundCommand toCommand(ShipOutboundRequest request) {
    return ShipOutboundCommand.builder()
        .trackingNumber(request.trackingNumber())
        .shipmentNotes(request.shipmentNotes())
        // carrier는 Request에 없음 - 추후 추가 필요시 Request에 추가
        .build();
  }

  public CompleteOutboundCommand toCommand(CompleteOutboundRequest request) {
    return CompleteOutboundCommand.builder()
        .deliveredAt(request.deliveredAt())
        .receivedBy(request.receivedBy())
        .completionNotes(request.completionNotes())
        .build();
  }

  public OutboundShipmentSearchCondition toCondition(OutboundShipmentSearchCriteria criteria) {
    return OutboundShipmentSearchCondition.builder()
        .shipmentNumber(criteria.shipmentNumber())
        .salesOrderId(criteria.salesOrderId())
        .customerId(criteria.customerId())
        .status(criteria.status())
        .carrier(criteria.carrier())
        .shippedDateFrom(criteria.shippedDateFrom())
        .shippedDateTo(criteria.shippedDateTo())
        .build();
  }

  // ===== Request -> Command (PickingTask) =====

  public CreatePickingTaskCommand toCommand(CreatePickingTaskRequest request) {
    return CreatePickingTaskCommand.builder()
        .salesOrderId(request.salesOrderId())
        .priority(request.priority())
        .notes(request.notes())
        .build();
  }

  public AssignPickingTaskCommand toCommand(AssignPickingTaskRequest request) {
    return AssignPickingTaskCommand.builder().pickerId(request.pickerId()).build();
  }

  public CompletePickingTaskCommand toCommand(CompletePickingTaskRequest request) {
    return CompletePickingTaskCommand.builder()
        .pickedItems(
            request.pickedItems() != null
                ? request.pickedItems().stream().map(this::toCommand).toList()
                : null)
        .completionNotes(request.completionNotes())
        .build();
  }

  public PickingItemConfirmCommand toCommand(PickingItemConfirmRequest request) {
    return PickingItemConfirmCommand.builder()
        .lotId(request.lotId())
        .locationId(request.locationId())
        .pickedQuantity(request.pickedQuantity())
        .notes(request.notes())
        .build();
  }

  public PickingTaskSearchCondition toCondition(PickingTaskSearchCriteria criteria) {
    return PickingTaskSearchCondition.builder()
        .status(criteria.status())
        .pickerId(criteria.pickerId())
        .salesOrderId(criteria.salesOrderId())
        .maxPriority(criteria.maxPriority())
        .build();
  }

  // ===== Request -> Command (PackingTask) =====

  public CreatePackingTaskCommand toCommand(CreatePackingTaskRequest request) {
    return CreatePackingTaskCommand.builder()
        .pickingTaskId(request.pickingTaskId())
        .priority(request.priority())
        .notes(request.notes())
        .build();
  }

  public AssignPackingTaskCommand toCommand(AssignPackingTaskRequest request) {
    return AssignPackingTaskCommand.builder().packerId(request.packerId()).build();
  }

  public CompletePackingTaskCommand toCommand(CompletePackingTaskRequest request) {
    return CompletePackingTaskCommand.builder()
        .boxCount(request.boxCount())
        .totalWeight(request.totalWeight())
        .completionNotes(request.completionNotes())
        .build();
  }

  public PackingTaskSearchCondition toCondition(PackingTaskSearchCriteria criteria) {
    return PackingTaskSearchCondition.builder()
        .salesOrderId(criteria.salesOrderId())
        .orderNumber(criteria.orderNumber())
        .pickingTaskId(criteria.pickingTaskId())
        .status(criteria.status())
        .packerId(criteria.packerId())
        .assignedDateFrom(criteria.assignedDateFrom())
        .assignedDateTo(criteria.assignedDateTo())
        .completedDateFrom(criteria.completedDateFrom())
        .completedDateTo(criteria.completedDateTo())
        .priority(criteria.priority())
        .build();
  }

  // ===== Common Conversions =====

  public PageRequest toPageRequest(CursorPageRequest page) {
    return PageRequest.of(page.cursor(), page.limit(), page.sort());
  }

  public ServiceContext toServiceContext(RequestContext context) {
    return ServiceContext.of(context.userId(), context.warehouseId());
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

  public List<OutboundShipmentResponse> toOutboundShipmentResponseList(
      List<OutboundShipmentInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public OutboundShipmentItemResponse toResponse(OutboundShipmentItemInfo info) {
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

  public List<OutboundShipmentItemResponse> toOutboundShipmentItemResponseList(
      List<OutboundShipmentItemInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public ShipmentTrackingResponse toResponse(ShipmentTrackingInfo info) {
    return ShipmentTrackingResponse.builder()
        .shipmentId(info.shipmentId())
        .trackingNumber(info.trackingNumber())
        .carrier(info.carrier())
        .currentStatus(info.currentStatus())
        .estimatedDeliveryAt(info.estimatedDeliveryAt())
        .events(
            info.events() != null
                ? info.events().stream().map(this::toTrackingEventResponse).toList()
                : null)
        .build();
  }

  private ShipmentTrackingResponse.TrackingEventResponse toTrackingEventResponse(
      ShipmentTrackingInfo.TrackingEventInfo info) {
    return ShipmentTrackingResponse.TrackingEventResponse.builder()
        .eventAt(info.eventAt())
        .status(info.status())
        .location(info.location())
        .description(info.description())
        .build();
  }

  // ===== Info -> Response (PickingTask) =====

  public PickingTaskResponse toResponse(PickingTaskInfo info) {
    return PickingTaskResponse.builder()
        .id(info.id())
        .taskNumber(info.taskNumber())
        .salesOrderId(info.salesOrderId())
        .salesOrderNumber(info.salesOrderNumber())
        .customerName(info.customerName())
        .status(info.status())
        .priority(info.priority())
        .pickerId(info.pickerId())
        .pickerName(info.pickerName())
        .pickingList(
            info.pickingList() != null
                ? info.pickingList().stream().map(this::toResponse).toList()
                : null)
        .notes(info.notes())
        .assignedAt(info.assignedAt())
        .startedAt(info.startedAt())
        .completedAt(info.completedAt())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .build();
  }

  public List<PickingTaskResponse> toPickingTaskResponseList(List<PickingTaskInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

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

  public PickingTaskLotResponse toResponse(PickingTaskLotInfo info) {
    return PickingTaskLotResponse.builder()
        .pickingTaskId(info.pickingTaskId())
        .orderNumber(info.orderNumber())
        .totalItemCount(info.totalItemCount())
        .completedItemCount(info.completedItemCount())
        .lots(
            info.lots() != null
                ? info.lots().stream().map(this::toPickingLotDetail).toList()
                : null)
        .build();
  }

  private PickingTaskLotResponse.PickingLotDetail toPickingLotDetail(
      PickingTaskLotInfo.PickingLotDetailInfo info) {
    return PickingTaskLotResponse.PickingLotDetail.builder()
        .allocationId(info.allocationId())
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .baseUnitCode(info.baseUnitCode())
        .lotId(info.lotId())
        .lotNumber(info.lotNumber())
        .manufactureDate(info.manufactureDate())
        .expirationDate(info.expirationDate())
        .locationId(info.locationId())
        .locationCode(info.locationCode())
        .pickQuantity(info.pickQuantity())
        .pickedQuantity(info.pickedQuantity())
        .picked(info.picked())
        .pickingOrder(info.pickingOrder())
        .build();
  }

  public List<PickingTaskLotResponse> toPickingTaskLotResponseList(
      List<PickingTaskLotInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  // ===== Info -> Response (PackingTask) =====

  public PackingTaskResponse toResponse(PackingTaskInfo info) {
    return PackingTaskResponse.builder()
        .id(info.id())
        .taskNumber(info.taskNumber())
        .pickingTaskId(info.pickingTaskId())
        .pickingTaskNumber(info.pickingTaskNumber())
        .salesOrderId(info.salesOrderId())
        .salesOrderNumber(info.salesOrderNumber())
        .customerName(info.customerName())
        .status(info.status())
        .priority(info.priority())
        .packerId(info.packerId())
        .packerName(info.packerName())
        .boxCount(info.boxCount())
        .totalWeight(info.totalWeight())
        .notes(info.notes())
        .assignedAt(info.assignedAt())
        .startedAt(info.startedAt())
        .completedAt(info.completedAt())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .build();
  }

  public List<PackingTaskResponse> toPackingTaskResponseList(List<PackingTaskInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }
}
