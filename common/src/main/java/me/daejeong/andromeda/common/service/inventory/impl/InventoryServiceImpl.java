package me.daejeong.andromeda.common.service.inventory.impl;

import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.inventory.Inventory;
import me.daejeong.andromeda.common.domain.inventory.InventoryTransaction;
import me.daejeong.andromeda.common.dto.inventory.AdjustInventoryCommand;
import me.daejeong.andromeda.common.dto.inventory.InventoryInfo;
import me.daejeong.andromeda.common.dto.inventory.InventorySearchCondition;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionInfo;
import me.daejeong.andromeda.common.dto.inventory.MoveInventoryCommand;
import me.daejeong.andromeda.common.dto.inventory.ReleaseReserveCommand;
import me.daejeong.andromeda.common.dto.inventory.ReserveInventoryCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.inventory.InventoryRepository;
import me.daejeong.andromeda.common.repository.inventory.InventoryTransactionRepository;
import me.daejeong.andromeda.common.service.inventory.InventoryService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 재고 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryServiceImpl implements InventoryService {

  private final InventoryRepository inventoryRepository;
  private final InventoryTransactionRepository inventoryTransactionRepository;

  @Override
  public List<InventoryInfo> getInventory(
      InventorySearchCondition condition, PageRequest page, ServiceContext context) {
    List<Inventory> inventories;

    if (condition.productId() != null) {
      inventories = inventoryRepository.findByProductId(condition.productId());
    } else {
      inventories = inventoryRepository.findAll();
    }

    return inventories.stream().map(this::toInfo).toList();
  }

  @Override
  public InventoryInfo getInventoryById(Long id, ServiceContext context) {
    var inventory =
        inventoryRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_014));

    return toInfo(inventory);
  }

  @Override
  @Transactional
  public InventoryTransactionInfo adjustInventory(
      AdjustInventoryCommand command, ServiceContext context) {
    var inventory =
        inventoryRepository
            .findById(command.inventoryId())
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_014));

    var beforeQuantity = inventory.getQuantity();
    var adjustmentQuantity = command.adjustmentQuantity();

    if (adjustmentQuantity.compareTo(BigDecimal.ZERO) > 0) {
      inventory.increaseQuantity(adjustmentQuantity, context.userId());
    } else {
      inventory.decreaseQuantity(adjustmentQuantity.abs(), context.userId());
    }

    inventoryRepository.save(inventory);

    var transaction =
        InventoryTransaction.builder()
            .product(inventory.getProduct())
            .lot(inventory.getLot())
            .location(inventory.getLocation())
            .transactionType("ADJUSTMENT")
            .quantityChange(adjustmentQuantity)
            .quantityAfter(inventory.getQuantity())
            .referenceType("ADJUSTMENT")
            .reason(command.reason())
            .createdBy(context.userId())
            .build();

    inventoryTransactionRepository.save(transaction);

    return toTransactionInfo(transaction, inventory, beforeQuantity);
  }

  @Override
  @Transactional
  public InventoryTransactionInfo moveInventory(
      MoveInventoryCommand command, ServiceContext context) {
    var inventory =
        inventoryRepository
            .findById(command.inventoryId())
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_014));

    var beforeQuantity = inventory.getQuantity();

    inventoryRepository.save(inventory);

    var transaction =
        InventoryTransaction.builder()
            .product(inventory.getProduct())
            .lot(inventory.getLot())
            .location(inventory.getLocation())
            .transactionType("TRANSFER")
            .quantityChange(command.quantity().negate())
            .quantityAfter(inventory.getQuantity())
            .referenceType("TRANSFER")
            .reason(command.reason())
            .createdBy(context.userId())
            .build();

    inventoryTransactionRepository.save(transaction);

    return toTransactionInfo(transaction, inventory, beforeQuantity);
  }

  @Override
  @Transactional
  public InventoryInfo reserveInventory(ReserveInventoryCommand command, ServiceContext context) {
    var inventory =
        inventoryRepository
            .findById(command.inventoryId())
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_014));

    inventory.reserve(command.quantity(), context.userId());
    inventoryRepository.save(inventory);

    return toInfo(inventory);
  }

  @Override
  @Transactional
  public InventoryInfo releaseReserve(ReleaseReserveCommand command, ServiceContext context) {
    var inventory =
        inventoryRepository
            .findById(command.inventoryId())
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_014));

    inventory.releaseReservation(command.quantity(), context.userId());
    inventoryRepository.save(inventory);

    return toInfo(inventory);
  }

  @Override
  public List<InventoryInfo> getAvailableInventory(
      InventorySearchCondition condition, PageRequest page, ServiceContext context) {
    return inventoryRepository.findAll().stream()
        .filter(inventory -> inventory.getAvailableQuantity().compareTo(BigDecimal.ZERO) > 0)
        .map(this::toInfo)
        .toList();
  }

  @Override
  public List<InventoryInfo> getLowStockInventory(PageRequest page, ServiceContext context) {
    // TODO: 안전 재고 수준 기준으로 필터링 (현재는 전체 반환)
    return inventoryRepository.findAll().stream().map(this::toInfo).toList();
  }

  private InventoryInfo toInfo(Inventory inventory) {
    var product = inventory.getProduct();
    var lot = inventory.getLot();
    var location = inventory.getLocation();
    var warehouse = location.getWarehouse();

    return InventoryInfo.builder()
        .id(inventory.getId())
        .productId(product.getId())
        .productCode(product.getCode())
        .productName(product.getName())
        .lotId(lot.getId())
        .lotNumber(lot.getLotNumber())
        .locationId(location.getId())
        .locationCode(location.getCode())
        .warehouseId(warehouse.getId())
        .warehouseName(warehouse.getName())
        .quantity(inventory.getQuantity())
        .reservedQuantity(inventory.getReservedQuantity())
        .availableQuantity(inventory.getAvailableQuantity())
        .baseUnit(product.getBaseUnit() != null ? product.getBaseUnit().getName() : null)
        .updatedAt(inventory.getUpdatedAt())
        .updatedBy(inventory.getUpdatedBy())
        .build();
  }

  private InventoryTransactionInfo toTransactionInfo(
      InventoryTransaction transaction, Inventory inventory, BigDecimal beforeQuantity) {
    var product = transaction.getProduct();
    var lot = transaction.getLot();
    var location = transaction.getLocation();

    return InventoryTransactionInfo.builder()
        .id(inventory.getId())
        .transactionType(transaction.getTransactionType())
        .productId(product.getId())
        .productCode(product.getCode())
        .productName(product.getName())
        .lotId(lot != null ? lot.getId() : null)
        .lotNumber(lot != null ? lot.getLotNumber() : null)
        .locationId(location != null ? location.getId() : null)
        .locationCode(location != null ? location.getCode() : null)
        .quantity(transaction.getQuantityChange().abs())
        .beforeQuantity(beforeQuantity)
        .afterQuantity(transaction.getQuantityAfter())
        .referenceType(transaction.getReferenceType())
        .referenceId(transaction.getReferenceId())
        .reason(transaction.getReason())
        .transactedAt(transaction.getTransactionAt())
        .transactedBy(transaction.getCreatedBy())
        .build();
  }
}
