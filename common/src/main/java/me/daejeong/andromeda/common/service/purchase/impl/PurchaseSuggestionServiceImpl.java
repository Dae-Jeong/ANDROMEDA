package me.daejeong.andromeda.common.service.purchase.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.purchase.ApprovePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.BulkApprovePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.GeneratePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderInfo;
import me.daejeong.andromeda.common.dto.purchase.PurchaseSuggestionInfo;
import me.daejeong.andromeda.common.dto.purchase.RejectPurchaseSuggestionCommand;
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
    throw new UnsupportedOperationException("Not implemented yet");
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
}
