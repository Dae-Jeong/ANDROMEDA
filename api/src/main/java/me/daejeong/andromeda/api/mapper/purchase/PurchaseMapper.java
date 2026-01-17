package me.daejeong.andromeda.api.mapper.purchase;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.purchase.ApprovePurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.ApprovePurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.request.purchase.BulkApprovePurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.request.purchase.CancelPurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.CreatePurchaseOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.purchase.CreatePurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.GeneratePurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.request.purchase.RejectPurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.RejectPurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.request.purchase.UpdatePurchaseOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.purchase.UpdatePurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptResponse;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseOrderItemResponse;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseOrderResponse;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseSuggestionResponse;
import me.daejeong.andromeda.api.dto.search.PurchaseOrderSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptInfo;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptItemInfo;
import me.daejeong.andromeda.common.dto.purchase.ApprovePurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.ApprovePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.BulkApprovePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.CancelPurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.CreatePurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.CreatePurchaseOrderItemCommand;
import me.daejeong.andromeda.common.dto.purchase.GeneratePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderInfo;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderItemInfo;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderSearchCondition;
import me.daejeong.andromeda.common.dto.purchase.PurchaseSuggestionInfo;
import me.daejeong.andromeda.common.dto.purchase.RejectPurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.RejectPurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.UpdatePurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.UpdatePurchaseOrderItemCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Component;

/** Purchase API DTO <-> Service DTO 변환 매퍼 */
@Component
public class PurchaseMapper {

  // ===== Request -> Command =====

  public CreatePurchaseOrderCommand toCommand(CreatePurchaseOrderRequest request) {
    return CreatePurchaseOrderCommand.builder()
        .supplierId(request.supplierId())
        .expectedDeliveryDate(request.expectedDeliveryDate())
        .items(request.items().stream().map(this::toCommand).toList())
        .notes(request.notes())
        .build();
  }

  public CreatePurchaseOrderItemCommand toCommand(CreatePurchaseOrderItemRequest request) {
    return CreatePurchaseOrderItemCommand.builder()
        .productId(request.productId())
        .quantity(request.quantity())
        .unit(request.unit())
        .unitPrice(request.unitPrice())
        .notes(request.notes())
        .build();
  }

  public UpdatePurchaseOrderCommand toCommand(UpdatePurchaseOrderRequest request) {
    return UpdatePurchaseOrderCommand.builder()
        .supplierId(request.supplierId())
        .expectedDeliveryDate(request.expectedDeliveryDate())
        .notes(request.notes())
        .build();
  }

  public UpdatePurchaseOrderItemCommand toCommand(UpdatePurchaseOrderItemRequest request) {
    return UpdatePurchaseOrderItemCommand.builder()
        .quantity(request.quantity())
        .unit(request.unit())
        .unitPrice(request.unitPrice())
        .notes(request.notes())
        .build();
  }

  public ApprovePurchaseOrderCommand toCommand(ApprovePurchaseOrderRequest request) {
    return ApprovePurchaseOrderCommand.builder().approvalNotes(request.approvalNotes()).build();
  }

  public RejectPurchaseOrderCommand toCommand(RejectPurchaseOrderRequest request) {
    return RejectPurchaseOrderCommand.builder().rejectionReason(request.rejectionReason()).build();
  }

  public CancelPurchaseOrderCommand toCommand(CancelPurchaseOrderRequest request) {
    return CancelPurchaseOrderCommand.builder()
        .cancellationReason(request.cancellationReason())
        .build();
  }

  public GeneratePurchaseSuggestionCommand toCommand(GeneratePurchaseSuggestionRequest request) {
    return GeneratePurchaseSuggestionCommand.builder()
        .productIds(request.productIds())
        .locationIds(request.locationIds())
        .supplierIds(request.supplierIds())
        .categoryIds(request.categoryIds())
        .forceGenerate(request.forceGenerate())
        .reason(request.reason())
        .build();
  }

  public ApprovePurchaseSuggestionCommand toCommand(ApprovePurchaseSuggestionRequest request) {
    return ApprovePurchaseSuggestionCommand.builder()
        .approvalNotes(request != null ? request.approvalNotes() : null)
        .build();
  }

  public RejectPurchaseSuggestionCommand toCommand(RejectPurchaseSuggestionRequest request) {
    return RejectPurchaseSuggestionCommand.builder()
        .rejectionReason(request.rejectionReason())
        .build();
  }

  public BulkApprovePurchaseSuggestionCommand toCommand(
      BulkApprovePurchaseSuggestionRequest request) {
    return BulkApprovePurchaseSuggestionCommand.builder()
        .suggestionIds(request.suggestionIds())
        .approvalNotes(request.approvalNotes())
        .build();
  }

  // ===== SearchCriteria -> SearchCondition =====

  public PurchaseOrderSearchCondition toCondition(PurchaseOrderSearchCriteria criteria) {
    return PurchaseOrderSearchCondition.builder()
        .orderNumber(criteria.orderNumber())
        .supplierId(criteria.supplierId())
        .status(criteria.status())
        .createdDateFrom(criteria.createdDateFrom())
        .createdDateTo(criteria.createdDateTo())
        .expectedDeliveryDateFrom(criteria.expectedDeliveryDateFrom())
        .expectedDeliveryDateTo(criteria.expectedDeliveryDateTo())
        .createdBy(criteria.createdBy())
        .build();
  }

  // ===== Common Conversions =====

  public PageRequest toPageRequest(CursorPageRequest page) {
    return PageRequest.of(page.cursor(), page.limit(), page.sort());
  }

  public ServiceContext toServiceContext(RequestContext context) {
    return ServiceContext.of(context.userId(), context.warehouseId());
  }

  // ===== Info -> Response =====

  public PurchaseOrderResponse toResponse(PurchaseOrderInfo info) {
    return PurchaseOrderResponse.builder()
        .id(info.id())
        .orderNumber(info.orderNumber())
        .supplierId(info.supplierId())
        .supplierCode(info.supplierCode())
        .supplierName(info.supplierName())
        .status(info.status())
        .expectedDeliveryDate(info.expectedDeliveryDate())
        .actualDeliveryDate(info.actualDeliveryDate())
        .totalAmount(info.totalAmount())
        .notes(info.notes())
        .items(info.items() != null ? info.items().stream().map(this::toResponse).toList() : null)
        .approvedBy(info.approvedBy())
        .approvedByName(info.approvedByName())
        .approvedAt(info.approvedAt())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .createdByName(info.createdByName())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<PurchaseOrderResponse> toPurchaseOrderResponseList(List<PurchaseOrderInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public PurchaseOrderItemResponse toResponse(PurchaseOrderItemInfo info) {
    return PurchaseOrderItemResponse.builder()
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
        .receivedQuantity(info.receivedQuantity())
        .remainingQuantity(info.remainingQuantity())
        .notes(info.notes())
        .build();
  }

  public List<PurchaseOrderItemResponse> toPurchaseOrderItemResponseList(
      List<PurchaseOrderItemInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public PurchaseSuggestionResponse toResponse(PurchaseSuggestionInfo info) {
    return PurchaseSuggestionResponse.builder()
        .id(info.id())
        .productId(info.productId())
        .productCode(info.productCode())
        .productName(info.productName())
        .supplierId(info.supplierId())
        .supplierName(info.supplierName())
        .currentQuantity(info.currentQuantity())
        .reorderPoint(info.reorderPoint())
        .suggestedQuantity(info.suggestedQuantity())
        .suggestedUnit(info.suggestedUnit())
        .estimatedUnitPrice(info.estimatedUnitPrice())
        .estimatedTotalAmount(info.estimatedTotalAmount())
        .replenishmentStrategy(info.replenishmentStrategy())
        .status(info.status())
        .decisionReason(info.decisionReason())
        .purchaseOrderId(info.purchaseOrderId())
        .suggestedAt(info.suggestedAt())
        .processedAt(info.processedAt())
        .processedBy(info.processedBy())
        .processedByName(info.processedByName())
        .build();
  }

  public List<PurchaseSuggestionResponse> toPurchaseSuggestionResponseList(
      List<PurchaseSuggestionInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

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
        .items(
            info.items() != null
                ? info.items().stream().map(this::toInboundReceiptItemResponse).toList()
                : null)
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

  private me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptItemResponse
      toInboundReceiptItemResponse(InboundReceiptItemInfo info) {
    return me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptItemResponse.builder()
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
}
