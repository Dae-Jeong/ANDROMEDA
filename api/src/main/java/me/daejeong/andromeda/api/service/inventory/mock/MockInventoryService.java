package me.daejeong.andromeda.api.service.inventory.mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.inventory.AdjustInventoryRequest;
import me.daejeong.andromeda.api.dto.request.inventory.MoveInventoryRequest;
import me.daejeong.andromeda.api.dto.request.inventory.ReleaseReserveRequest;
import me.daejeong.andromeda.api.dto.request.inventory.ReserveInventoryRequest;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryTransactionResponse;
import me.daejeong.andromeda.api.dto.search.InventorySearchCriteria;
import me.daejeong.andromeda.api.service.inventory.InventoryService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockInventoryService implements InventoryService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final AtomicLong txIdGenerator = new AtomicLong(1000);
  private final Map<Long, InventoryResponse> inventories = new ConcurrentHashMap<>();

  public MockInventoryService() {
    initMockData();
  }

  private void initMockData() {
    inventories.put(
        1L,
        InventoryResponse.builder()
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
        InventoryResponse.builder()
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
        InventoryResponse.builder()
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
  public List<InventoryResponse> getInventory(
      InventorySearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(inventories.values());
  }

  @Override
  public InventoryResponse getInventoryById(Long id, RequestContext context) {
    return inventories.get(id);
  }

  @Override
  public InventoryTransactionResponse adjustInventory(
      AdjustInventoryRequest request, RequestContext context) {
    Long txId = txIdGenerator.incrementAndGet();
    InventoryResponse existing = inventories.get(request.inventoryId());

    BigDecimal beforeQty = existing != null ? existing.quantity() : BigDecimal.ZERO;
    BigDecimal afterQty = beforeQty.add(request.adjustmentQuantity());

    return InventoryTransactionResponse.builder()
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
        .quantity(request.adjustmentQuantity())
        .beforeQuantity(beforeQty)
        .afterQuantity(afterQty)
        .unit("EA")
        .referenceType(null)
        .referenceId(null)
        .reason(request.reason())
        .transactedAt(LocalDateTime.now())
        .transactedBy(context.userId())
        .transactedByName("user")
        .build();
  }

  @Override
  public InventoryTransactionResponse moveInventory(
      MoveInventoryRequest request, RequestContext context) {
    Long txId = txIdGenerator.incrementAndGet();
    InventoryResponse existing = inventories.get(request.inventoryId());

    return InventoryTransactionResponse.builder()
        .id(txId)
        .transactionType("MOVE")
        .productId(existing != null ? existing.productId() : 1L)
        .productCode(existing != null ? existing.productCode() : "PRD001")
        .productName(existing != null ? existing.productName() : "상품")
        .lotId(existing != null ? existing.lotId() : 1L)
        .lotNumber(existing != null ? existing.lotNumber() : "LOT001")
        .locationId(existing != null ? existing.locationId() : 1L)
        .locationCode(existing != null ? existing.locationCode() : "A-01-01")
        .toLocationId(request.toLocationId())
        .toLocationCode("LOC" + request.toLocationId())
        .quantity(request.quantity())
        .beforeQuantity(existing != null ? existing.quantity() : BigDecimal.ZERO)
        .afterQuantity(
            existing != null ? existing.quantity().subtract(request.quantity()) : BigDecimal.ZERO)
        .unit("EA")
        .referenceType(null)
        .referenceId(null)
        .reason(request.reason())
        .transactedAt(LocalDateTime.now())
        .transactedBy(context.userId())
        .transactedByName("user")
        .build();
  }

  @Override
  public InventoryResponse reserveInventory(
      ReserveInventoryRequest request, RequestContext context) {
    InventoryResponse existing = inventories.get(request.inventoryId());
    if (existing == null) {
      return InventoryResponse.builder()
          .id(request.inventoryId())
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
          .reservedQuantity(request.quantity())
          .availableQuantity(BigDecimal.valueOf(100).subtract(request.quantity()))
          .baseUnit("EA")
          .updatedAt(LocalDateTime.now())
          .updatedBy(context.userId())
          .build();
    }

    return InventoryResponse.builder()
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
        .reservedQuantity(existing.reservedQuantity().add(request.quantity()))
        .availableQuantity(existing.availableQuantity().subtract(request.quantity()))
        .baseUnit(existing.baseUnit())
        .updatedAt(LocalDateTime.now())
        .updatedBy(context.userId())
        .build();
  }

  @Override
  public InventoryResponse releaseReserve(ReleaseReserveRequest request, RequestContext context) {
    InventoryResponse existing = inventories.get(request.inventoryId());
    if (existing == null) {
      return InventoryResponse.builder()
          .id(request.inventoryId())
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

    return InventoryResponse.builder()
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
        .reservedQuantity(existing.reservedQuantity().subtract(request.quantity()))
        .availableQuantity(existing.availableQuantity().add(request.quantity()))
        .baseUnit(existing.baseUnit())
        .updatedAt(LocalDateTime.now())
        .updatedBy(context.userId())
        .build();
  }

  @Override
  public List<InventoryResponse> getAvailableInventory(
      InventorySearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return inventories.values().stream()
        .filter(i -> i.availableQuantity().compareTo(BigDecimal.ZERO) > 0)
        .toList();
  }

  @Override
  public List<InventoryResponse> getLowStockInventory(
      CursorPageRequest page, RequestContext context) {
    // Mock: 노트북만 재고 부족
    return List.of(inventories.get(1L));
  }
}
