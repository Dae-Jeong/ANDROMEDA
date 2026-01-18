package me.daejeong.andromeda.common.service.inventory.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.inventory.Inventory;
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
    throw new UnsupportedOperationException("Not implemented yet");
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
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public InventoryTransactionInfo moveInventory(
      MoveInventoryCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public InventoryInfo reserveInventory(ReserveInventoryCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public InventoryInfo releaseReserve(ReleaseReserveCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<InventoryInfo> getAvailableInventory(
      InventorySearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<InventoryInfo> getLowStockInventory(PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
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
}
