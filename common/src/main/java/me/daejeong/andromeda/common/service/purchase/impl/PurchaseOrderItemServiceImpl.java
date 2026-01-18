package me.daejeong.andromeda.common.service.purchase.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.purchase.CreatePurchaseOrderItemCommand;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderItemInfo;
import me.daejeong.andromeda.common.dto.purchase.UpdatePurchaseOrderItemCommand;
import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderItemRepository;
import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderRepository;
import me.daejeong.andromeda.common.service.purchase.PurchaseOrderItemService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 발주 주문 항목 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseOrderItemServiceImpl implements PurchaseOrderItemService {

  private final PurchaseOrderItemRepository purchaseOrderItemRepository;
  private final PurchaseOrderRepository purchaseOrderRepository;

  @Override
  public List<PurchaseOrderItemInfo> getPurchaseOrderItems(Long poId, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public PurchaseOrderItemInfo addPurchaseOrderItem(
      Long poId, CreatePurchaseOrderItemCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public PurchaseOrderItemInfo updatePurchaseOrderItem(
      Long poId, Long itemId, UpdatePurchaseOrderItemCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deletePurchaseOrderItem(Long poId, Long itemId, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
