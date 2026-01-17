package me.daejeong.andromeda.api.mapper.inbound;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.inbound.CompleteInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.request.inbound.CreateInboundReceiptItemRequest;
import me.daejeong.andromeda.api.dto.request.inbound.CreateInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.request.inbound.InspectInboundReceiptItemRequest;
import me.daejeong.andromeda.api.dto.request.inbound.InspectInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.request.inbound.UpdateInboundReceiptItemRequest;
import me.daejeong.andromeda.api.dto.request.inbound.UpdateInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptItemResponse;
import me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptResponse;
import me.daejeong.andromeda.api.dto.search.InboundReceiptSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.dto.inbound.CompleteInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.CreateInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.CreateInboundReceiptItemCommand;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptInfo;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptItemInfo;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptSearchCondition;
import me.daejeong.andromeda.common.dto.inbound.InspectInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.InspectInboundReceiptItemCommand;
import me.daejeong.andromeda.common.dto.inbound.UpdateInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.UpdateInboundReceiptItemCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Component;

/** Inbound API DTO <-> Service DTO 변환 매퍼 */
@Component
public class InboundMapper {

  // ===== Request -> Command (InboundReceipt) =====

  public CreateInboundReceiptCommand toCommand(CreateInboundReceiptRequest request) {
    return CreateInboundReceiptCommand.builder()
        .purchaseOrderId(request.purchaseOrderId())
        .supplierId(request.supplierId())
        .receivedDate(request.receivedDate())
        .items(
            request.items() != null ? request.items().stream().map(this::toCommand).toList() : null)
        .notes(request.notes())
        .build();
  }

  public CreateInboundReceiptItemCommand toCommand(CreateInboundReceiptItemRequest request) {
    return CreateInboundReceiptItemCommand.builder()
        .purchaseOrderItemId(request.purchaseOrderItemId())
        .productId(request.productId())
        .receivedQuantity(request.receivedQuantity())
        .unit(request.unit())
        .notes(request.notes())
        .build();
  }

  public UpdateInboundReceiptCommand toCommand(UpdateInboundReceiptRequest request) {
    return UpdateInboundReceiptCommand.builder()
        .receivedDate(request.receivedDate())
        .notes(request.notes())
        .build();
  }

  public UpdateInboundReceiptItemCommand toCommand(UpdateInboundReceiptItemRequest request) {
    return UpdateInboundReceiptItemCommand.builder()
        .receivedQuantity(request.receivedQuantity())
        .unit(request.unit())
        .notes(request.notes())
        .build();
  }

  public InspectInboundReceiptCommand toCommand(InspectInboundReceiptRequest request) {
    return InspectInboundReceiptCommand.builder()
        .items(
            request.items() != null ? request.items().stream().map(this::toCommand).toList() : null)
        .inspectionNotes(request.inspectionNotes())
        .build();
  }

  public InspectInboundReceiptItemCommand toCommand(InspectInboundReceiptItemRequest request) {
    return InspectInboundReceiptItemCommand.builder()
        .inboundReceiptItemId(request.inboundReceiptItemId())
        .acceptedQuantity(request.acceptedQuantity())
        .rejectedQuantity(request.rejectedQuantity())
        .manufactureDate(request.manufactureDate())
        .expirationDate(request.expirationDate())
        .lotNumber(request.lotNumber())
        .locationId(request.locationId())
        .notes(request.notes())
        .build();
  }

  public CompleteInboundReceiptCommand toCommand(CompleteInboundReceiptRequest request) {
    return CompleteInboundReceiptCommand.builder()
        .completionNotes(request.completionNotes())
        .build();
  }

  public InboundReceiptSearchCondition toCondition(InboundReceiptSearchCriteria criteria) {
    return InboundReceiptSearchCondition.builder()
        .receiptNumber(criteria.receiptNumber())
        .purchaseOrderId(criteria.purchaseOrderId())
        .supplierId(criteria.supplierId())
        .status(criteria.status())
        .receivedDateFrom(criteria.receivedDateFrom())
        .receivedDateTo(criteria.receivedDateTo())
        .pendingInspection(criteria.pendingInspection())
        .build();
  }

  // ===== Common Conversions =====

  public PageRequest toPageRequest(CursorPageRequest page) {
    return PageRequest.of(page.cursor(), page.limit(), page.sort());
  }

  public ServiceContext toServiceContext(RequestContext context) {
    return ServiceContext.of(context.userId(), context.warehouseId());
  }

  // ===== Info -> Response (InboundReceipt) =====

  public InboundReceiptResponse toResponse(InboundReceiptInfo info) {
    return InboundReceiptResponse.builder()
        .id(info.id())
        .receiptNumber(info.receiptNumber())
        .purchaseOrderId(info.purchaseOrderId())
        .purchaseOrderNumber(info.purchaseOrderNumber())
        .supplierId(info.supplierId())
        .supplierCode(info.supplierCode())
        .supplierName(info.supplierName())
        .status(info.status())
        .receivedDate(info.receivedDate())
        .notes(info.notes())
        .items(info.items() != null ? info.items().stream().map(this::toResponse).toList() : null)
        .inspectedBy(info.inspectedBy())
        .inspectedByName(info.inspectedByName())
        .inspectedAt(info.inspectedAt())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .createdByName(info.createdByName())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<InboundReceiptResponse> toInboundReceiptResponseList(
      List<InboundReceiptInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  // ===== Info -> Response (InboundReceiptItem) =====

  public InboundReceiptItemResponse toResponse(InboundReceiptItemInfo info) {
    return InboundReceiptItemResponse.builder()
        .id(info.id())
        .purchaseOrderItemId(info.purchaseOrderItemId())
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .receivedQuantity(info.receivedQuantity())
        .unitSnapshot(info.unitSnapshot())
        .conversionRateSnapshot(info.conversionRateSnapshot())
        .acceptedQuantity(info.acceptedQuantity())
        .rejectedQuantity(info.rejectedQuantity())
        .baseQuantity(info.baseQuantity())
        .lotId(info.lotId())
        .lotNumber(info.lotNumber())
        .manufactureDate(info.manufactureDate())
        .expirationDate(info.expirationDate())
        .locationId(info.locationId())
        .locationCode(info.locationCode())
        .notes(info.notes())
        .build();
  }

  public List<InboundReceiptItemResponse> toInboundReceiptItemResponseList(
      List<InboundReceiptItemInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }
}
