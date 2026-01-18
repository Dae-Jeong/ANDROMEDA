package me.daejeong.andromeda.common.service.purchase.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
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
    throw new UnsupportedOperationException("Not implemented yet");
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
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public PurchaseOrderInfo approvePurchaseSuggestion(
      Long id, ApprovePurchaseSuggestionCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public PurchaseSuggestionInfo rejectPurchaseSuggestion(
      Long id, RejectPurchaseSuggestionCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public List<PurchaseOrderInfo> bulkApprovePurchaseSuggestions(
      BulkApprovePurchaseSuggestionCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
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
