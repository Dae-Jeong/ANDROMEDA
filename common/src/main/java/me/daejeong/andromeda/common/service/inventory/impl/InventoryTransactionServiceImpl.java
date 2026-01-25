package me.daejeong.andromeda.common.service.inventory.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.inventory.InventoryTransaction;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionInfo;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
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
    return inventoryTransactionRepository.findAll().stream().map(this::toInfo).toList();
  }

  @Override
  public InventoryTransactionInfo getTransaction(Long transactionId, ServiceContext context) {
    var transaction =
        inventoryTransactionRepository
            .findById(transactionId)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_015));

    return toInfo(transaction);
  }

  @Override
  public List<InventoryTransactionInfo> getTransactionsByReference(
      String referenceType, Long referenceId, PageRequest page, ServiceContext context) {
    return inventoryTransactionRepository
        .findByReferenceTypeAndReferenceId(referenceType, referenceId)
        .stream()
        .map(this::toInfo)
        .toList();
  }

  @Override
  public List<InventoryTransactionInfo> getTransactionsByProduct(
      Long productId, PageRequest page, ServiceContext context) {
    return inventoryTransactionRepository
        .findByProductIdOrderByTransactionAtDesc(productId)
        .stream()
        .map(this::toInfo)
        .toList();
  }

  @Override
  public List<InventoryTransactionInfo> getTransactionsByLot(
      Long lotId, PageRequest page, ServiceContext context) {
    return inventoryTransactionRepository.findByLotIdOrderByTransactionAtDesc(lotId).stream()
        .map(this::toInfo)
        .toList();
  }

  @Override
  public List<InventoryTransactionInfo> getTransactionsByLocation(
      Long locationId, PageRequest page, ServiceContext context) {
    return inventoryTransactionRepository
        .findByLocationIdOrderByTransactionAtDesc(locationId)
        .stream()
        .map(this::toInfo)
        .toList();
  }

  private InventoryTransactionInfo toInfo(InventoryTransaction transaction) {
    var product = transaction.getProduct();
    var lot = transaction.getLot();
    var location = transaction.getLocation();

    return InventoryTransactionInfo.builder()
        .id(transaction.getId())
        .transactionType(transaction.getTransactionType())
        .productId(product.getId())
        .productCode(product.getCode())
        .productName(product.getName())
        .lotId(lot != null ? lot.getId() : null)
        .lotNumber(lot != null ? lot.getLotNumber() : null)
        .locationId(location != null ? location.getId() : null)
        .locationCode(location != null ? location.getCode() : null)
        .quantity(transaction.getQuantityChange())
        .afterQuantity(transaction.getQuantityAfter())
        .unit(product.getBaseUnit() != null ? product.getBaseUnit().getName() : null)
        .referenceType(transaction.getReferenceType())
        .referenceId(transaction.getReferenceId())
        .reason(transaction.getReason())
        .transactedAt(transaction.getTransactionAt())
        .transactedBy(transaction.getCreatedBy())
        .build();
  }
}
