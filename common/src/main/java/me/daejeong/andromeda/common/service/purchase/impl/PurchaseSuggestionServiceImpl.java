package me.daejeong.andromeda.common.service.purchase.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrder;
import me.daejeong.andromeda.common.domain.purchase.PurchaseSuggestion;
import me.daejeong.andromeda.common.dto.purchase.ApprovePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.BulkApprovePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.GeneratePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderInfo;
import me.daejeong.andromeda.common.dto.purchase.PurchaseSuggestionInfo;
import me.daejeong.andromeda.common.dto.purchase.RejectPurchaseSuggestionCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderRepository;
import me.daejeong.andromeda.common.repository.purchase.PurchaseSuggestionRepository;
import me.daejeong.andromeda.common.service.purchase.PurchaseSuggestionService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 발주 제안 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseSuggestionServiceImpl implements PurchaseSuggestionService {

  private final PurchaseSuggestionRepository purchaseSuggestionRepository;
  private final PurchaseOrderRepository purchaseOrderRepository;

  @Override
  public List<PurchaseSuggestionInfo> getPurchaseSuggestions(
      PageRequest page, ServiceContext context) {
    return purchaseSuggestionRepository.findAll().stream().map(this::toInfo).toList();
  }

  @Override
  public PurchaseSuggestionInfo getPurchaseSuggestion(Long id, ServiceContext context) {
    var suggestion =
        purchaseSuggestionRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_006));

    return toInfo(suggestion);
  }

  @Override
  @Transactional
  public List<PurchaseSuggestionInfo> generatePurchaseSuggestions(
      GeneratePurchaseSuggestionCommand command, ServiceContext context) {
    // TODO: 재고 분석 기반 자동 발주 제안 생성 로직 구현 예정
    // 현재는 빈 목록 반환
    return List.of();
  }

  @Override
  @Transactional
  public PurchaseOrderInfo approvePurchaseSuggestion(
      Long id, ApprovePurchaseSuggestionCommand command, ServiceContext context) {
    var suggestion =
        purchaseSuggestionRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_006));

    suggestion.approve(context.userId());

    // 발주서 생성 및 연결
    var purchaseOrder =
        PurchaseOrder.builder()
            .orderNumber(generateOrderNumber())
            .supplier(suggestion.getSupplier())
            .notes(command != null ? command.approvalNotes() : null)
            .createdBy(context.userId())
            .build();

    purchaseOrderRepository.save(purchaseOrder);
    suggestion.linkPurchaseOrder(purchaseOrder, context.userId());

    return toPurchaseOrderInfo(purchaseOrder);
  }

  /** 발주 번호 생성 */
  private String generateOrderNumber() {
    return "PO-"
        + java.time.LocalDate.now().toString().replace("-", "")
        + "-"
        + System.currentTimeMillis() % 10000;
  }

  /** PurchaseOrder -> PurchaseOrderInfo 변환 */
  private PurchaseOrderInfo toPurchaseOrderInfo(PurchaseOrder order) {
    var supplier = order.getSupplier();
    return PurchaseOrderInfo.builder()
        .id(order.getId())
        .orderNumber(order.getOrderNumber())
        .supplierId(supplier != null ? supplier.getId() : null)
        .supplierCode(supplier != null ? supplier.getCode() : null)
        .supplierName(supplier != null ? supplier.getName() : null)
        .status(order.getStatus())
        .expectedDeliveryDate(order.getExpectedDeliveryDate())
        .actualDeliveryDate(order.getActualDeliveryDate())
        .totalAmount(order.getTotalAmount())
        .notes(order.getNotes())
        .items(List.of())
        .approvedBy(order.getApprovedBy())
        .approvedAt(order.getApprovedAt())
        .createdAt(order.getCreatedAt())
        .createdBy(order.getCreatedBy())
        .updatedAt(order.getUpdatedAt())
        .updatedBy(order.getUpdatedBy())
        .build();
  }

  @Override
  @Transactional
  public PurchaseSuggestionInfo rejectPurchaseSuggestion(
      Long id, RejectPurchaseSuggestionCommand command, ServiceContext context) {
    var suggestion =
        purchaseSuggestionRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_006));

    suggestion.reject(context.userId());

    return toInfo(suggestion);
  }

  @Override
  @Transactional
  public List<PurchaseOrderInfo> bulkApprovePurchaseSuggestions(
      BulkApprovePurchaseSuggestionCommand command, ServiceContext context) {
    if (command == null || command.suggestionIds() == null || command.suggestionIds().isEmpty()) {
      return List.of();
    }

    return command.suggestionIds().stream()
        .map(
            id ->
                approvePurchaseSuggestion(
                    id,
                    ApprovePurchaseSuggestionCommand.builder()
                        .approvalNotes(command.approvalNotes())
                        .build(),
                    context))
        .toList();
  }

  /** PurchaseSuggestion -> PurchaseSuggestionInfo 변환 */
  private PurchaseSuggestionInfo toInfo(PurchaseSuggestion suggestion) {
    var product = suggestion.getProduct();
    var supplier = suggestion.getSupplier();
    var purchaseOrder = suggestion.getPurchaseOrder();

    return PurchaseSuggestionInfo.builder()
        .id(suggestion.getId())
        .productId(product.getId())
        .productCode(product.getCode())
        .productName(product.getName())
        .supplierId(supplier != null ? supplier.getId() : null)
        .supplierName(supplier != null ? supplier.getName() : null)
        .currentQuantity(suggestion.getCurrentQuantity())
        .reorderPoint(suggestion.getReorderPoint())
        .suggestedQuantity(suggestion.getSuggestedQuantity())
        .status(suggestion.getStatus())
        .purchaseOrderId(purchaseOrder != null ? purchaseOrder.getId() : null)
        .suggestedAt(suggestion.getCreatedAt())
        .processedAt(suggestion.getUpdatedAt())
        .processedBy(suggestion.getUpdatedBy())
        .build();
  }
}
