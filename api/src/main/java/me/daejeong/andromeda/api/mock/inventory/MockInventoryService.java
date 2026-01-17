package me.daejeong.andromeda.api.mock.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.inventory.AdjustInventoryCommand;
import me.daejeong.andromeda.common.dto.inventory.InventoryInfo;
import me.daejeong.andromeda.common.dto.inventory.InventorySearchCondition;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionInfo;
import me.daejeong.andromeda.common.dto.inventory.MoveInventoryCommand;
import me.daejeong.andromeda.common.dto.inventory.ReleaseReserveCommand;
import me.daejeong.andromeda.common.dto.inventory.ReserveInventoryCommand;
import me.daejeong.andromeda.common.service.inventory.InventoryService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockInventoryService implements InventoryService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final AtomicLong txIdGenerator = new AtomicLong(1000);
  private final Map<Long, InventoryInfo> inventories = new ConcurrentHashMap<>();

  public MockInventoryService() {
    initMockData();
  }

  private void initMockData() {
    inventories.put(
        1L,
        InventoryInfo.builder()
            .id(1L)
            .productId(1L)
            .productCode("PRD001")
            .productName("노트북 A")
            .lotId(1L)
            .lotNumber("LOT001")
            .locationId(1L)
            .locationCode("A-01-01")
            .warehouseId(1L)
            .warehouseName("본사 창고")
            .quantity(BigDecimal.valueOf(50))
            .reservedQuantity(BigDecimal.valueOf(10))
            .availableQuantity(BigDecimal.valueOf(40))
            .baseUnit("EA")
            .updatedAt(LocalDateTime.now().minusDays(1))
            .updatedBy(1L)
            .build());

    inventories.put(
        2L,
        InventoryInfo.builder()
            .id(2L)
            .productId(2L)
            .productCode("PRD002")
            .productName("마우스 B")
            .lotId(2L)
            .lotNumber("LOT002")
            .locationId(2L)
            .locationCode("A-01-02")
            .warehouseId(1L)
            .warehouseName("본사 창고")
            .quantity(BigDecimal.valueOf(200))
            .reservedQuantity(BigDecimal.valueOf(20))
            .availableQuantity(BigDecimal.valueOf(180))
            .baseUnit("EA")
            .updatedAt(LocalDateTime.now().minusDays(1))
            .updatedBy(1L)
            .build());

    inventories.put(
        3L,
        InventoryInfo.builder()
            .id(3L)
            .productId(3L)
            .productCode("PRD003")
            .productName("키보드 C")
            .lotId(3L)
            .lotNumber("LOT003")
            .locationId(3L)
            .locationCode("A-02-01")
            .warehouseId(1L)
            .warehouseName("본사 창고")
            .quantity(BigDecimal.valueOf(100))
            .reservedQuantity(BigDecimal.valueOf(5))
            .availableQuantity(BigDecimal.valueOf(95))
            .baseUnit("EA")
            .updatedAt(LocalDateTime.now().minusDays(1))
            .updatedBy(1L)
            .build());
  }

  @Override
  public List<InventoryInfo> getInventory(
      InventorySearchCondition condition, PageRequest page, ServiceContext context) {
    return new ArrayList<>(inventories.values());
  }

  @Override
  public InventoryInfo getInventoryById(Long id, ServiceContext context) {
    return inventories.get(id);
  }

  @Override
  public InventoryTransactionInfo adjustInventory(
      AdjustInventoryCommand command, ServiceContext context) {
    Long txId = txIdGenerator.incrementAndGet();
    InventoryInfo existing = inventories.get(command.inventoryId());

    BigDecimal beforeQty = existing != null ? existing.quantity() : BigDecimal.ZERO;
    BigDecimal afterQty = beforeQty.add(command.adjustmentQuantity());

    return InventoryTransactionInfo.builder()
        .id(txId)
        .transactionType("ADJUST")
        .productId(existing != null ? existing.productId() : 1L)
        .productCode(existing != null ? existing.productCode() : "PRD001")
        .productName(existing != null ? existing.productName() : "상품")
        .lotId(existing != null ? existing.lotId() : 1L)
        .lotNumber(existing != null ? existing.lotNumber() : "LOT001")
        .locationId(existing != null ? existing.locationId() : 1L)
        .locationCode(existing != null ? existing.locationCode() : "A-01-01")
        .toLocationId(null)
        .toLocationCode(null)
        .quantity(command.adjustmentQuantity())
        .beforeQuantity(beforeQty)
        .afterQuantity(afterQty)
        .unit("EA")
        .referenceType(null)
        .referenceId(null)
        .reason(command.reason())
        .transactedAt(LocalDateTime.now())
        .transactedBy(context.userId())
        .transactedByName("user")
        .build();
  }

  @Override
  public InventoryTransactionInfo moveInventory(
      MoveInventoryCommand command, ServiceContext context) {
    Long txId = txIdGenerator.incrementAndGet();
    InventoryInfo existing = inventories.get(command.inventoryId());

    return InventoryTransactionInfo.builder()
        .id(txId)
        .transactionType("MOVE")
        .productId(existing != null ? existing.productId() : 1L)
        .productCode(existing != null ? existing.productCode() : "PRD001")
        .productName(existing != null ? existing.productName() : "상품")
        .lotId(existing != null ? existing.lotId() : 1L)
        .lotNumber(existing != null ? existing.lotNumber() : "LOT001")
        .locationId(existing != null ? existing.locationId() : 1L)
        .locationCode(existing != null ? existing.locationCode() : "A-01-01")
        .toLocationId(command.toLocationId())
        .toLocationCode("LOC" + command.toLocationId())
        .quantity(command.quantity())
        .beforeQuantity(existing != null ? existing.quantity() : BigDecimal.ZERO)
        .afterQuantity(
            existing != null ? existing.quantity().subtract(command.quantity()) : BigDecimal.ZERO)
        .unit("EA")
        .referenceType(null)
        .referenceId(null)
        .reason(command.reason())
        .transactedAt(LocalDateTime.now())
        .transactedBy(context.userId())
        .transactedByName("user")
        .build();
  }

  @Override
  public InventoryInfo reserveInventory(ReserveInventoryCommand command, ServiceContext context) {
    InventoryInfo existing = inventories.get(command.inventoryId());
    if (existing == null) {
      return InventoryInfo.builder()
          .id(command.inventoryId())
          .productId(1L)
          .productCode("PRD001")
          .productName("상품")
          .lotId(1L)
          .lotNumber("LOT001")
          .locationId(1L)
          .locationCode("A-01-01")
          .warehouseId(1L)
          .warehouseName("창고")
          .quantity(BigDecimal.valueOf(100))
          .reservedQuantity(command.quantity())
          .availableQuantity(BigDecimal.valueOf(100).subtract(command.quantity()))
          .baseUnit("EA")
          .updatedAt(LocalDateTime.now())
          .updatedBy(context.userId())
          .build();
    }

    return InventoryInfo.builder()
        .id(existing.id())
        .productId(existing.productId())
        .productCode(existing.productCode())
        .productName(existing.productName())
        .lotId(existing.lotId())
        .lotNumber(existing.lotNumber())
        .locationId(existing.locationId())
        .locationCode(existing.locationCode())
        .warehouseId(existing.warehouseId())
        .warehouseName(existing.warehouseName())
        .quantity(existing.quantity())
        .reservedQuantity(existing.reservedQuantity().add(command.quantity()))
        .availableQuantity(existing.availableQuantity().subtract(command.quantity()))
        .baseUnit(existing.baseUnit())
        .updatedAt(LocalDateTime.now())
        .updatedBy(context.userId())
        .build();
  }

  @Override
  public InventoryInfo releaseReserve(ReleaseReserveCommand command, ServiceContext context) {
    InventoryInfo existing = inventories.get(command.inventoryId());
    if (existing == null) {
      return InventoryInfo.builder()
          .id(command.inventoryId())
          .productId(1L)
          .productCode("PRD001")
          .productName("상품")
          .lotId(1L)
          .lotNumber("LOT001")
          .locationId(1L)
          .locationCode("A-01-01")
          .warehouseId(1L)
          .warehouseName("창고")
          .quantity(BigDecimal.valueOf(100))
          .reservedQuantity(BigDecimal.ZERO)
          .availableQuantity(BigDecimal.valueOf(100))
          .baseUnit("EA")
          .updatedAt(LocalDateTime.now())
          .updatedBy(context.userId())
          .build();
    }

    return InventoryInfo.builder()
        .id(existing.id())
        .productId(existing.productId())
        .productCode(existing.productCode())
        .productName(existing.productName())
        .lotId(existing.lotId())
        .lotNumber(existing.lotNumber())
        .locationId(existing.locationId())
        .locationCode(existing.locationCode())
        .warehouseId(existing.warehouseId())
        .warehouseName(existing.warehouseName())
        .quantity(existing.quantity())
        .reservedQuantity(existing.reservedQuantity().subtract(command.quantity()))
        .availableQuantity(existing.availableQuantity().add(command.quantity()))
        .baseUnit(existing.baseUnit())
        .updatedAt(LocalDateTime.now())
        .updatedBy(context.userId())
        .build();
  }

  @Override
  public List<InventoryInfo> getAvailableInventory(
      InventorySearchCondition condition, PageRequest page, ServiceContext context) {
    return inventories.values().stream()
        .filter(i -> i.availableQuantity().compareTo(BigDecimal.ZERO) > 0)
        .toList();
  }

  @Override
  public List<InventoryInfo> getLowStockInventory(PageRequest page, ServiceContext context) {
    // Mock: 노트북만 재고 부족
    return List.of(inventories.get(1L));
  }
}
