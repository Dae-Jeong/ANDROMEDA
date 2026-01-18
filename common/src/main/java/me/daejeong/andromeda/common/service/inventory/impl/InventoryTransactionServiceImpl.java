package me.daejeong.andromeda.common.service.inventory.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionInfo;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionSearchCondition;
import me.daejeong.andromeda.common.repository.inventory.InventoryTransactionRepository;
import me.daejeong.andromeda.common.service.inventory.InventoryTransactionService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 재고 거래 이력 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryTransactionServiceImpl implements InventoryTransactionService {

  private final InventoryTransactionRepository inventoryTransactionRepository;

  @Override
  public List<InventoryTransactionInfo> getTransactions(
      InventoryTransactionSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public InventoryTransactionInfo getTransaction(Long transactionId, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<InventoryTransactionInfo> getTransactionsByReference(
      String referenceType, Long referenceId, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<InventoryTransactionInfo> getTransactionsByProduct(
      Long productId, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<InventoryTransactionInfo> getTransactionsByLot(
      Long lotId, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<InventoryTransactionInfo> getTransactionsByLocation(
      Long locationId, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
