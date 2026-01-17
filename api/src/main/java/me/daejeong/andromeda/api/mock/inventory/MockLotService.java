package me.daejeong.andromeda.api.mock.inventory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.inventory.CreateLotCommand;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionInfo;
import me.daejeong.andromeda.common.dto.inventory.LotInfo;
import me.daejeong.andromeda.common.dto.inventory.LotInventoryInfo;
import me.daejeong.andromeda.common.dto.inventory.LotSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateLotCommand;
import me.daejeong.andromeda.common.service.inventory.LotService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockLotService implements LotService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, LotInfo> lots = new ConcurrentHashMap<>();

  public MockLotService() {
    initMockData();
  }

  private void initMockData() {
    lots.put(
        1L,
        LotInfo.builder()
            .id(1L)
            .productId(1L)
            .productCode("PRD001")
            .productName("노트북 A")
            .lotNumber("LOT001")
            .manufactureDate(LocalDate.now().minusDays(30))
            .expirationDate(LocalDate.now().plusDays(365))
            .supplierId(1L)
            .supplierName("삼성전자")
            .notes("정상 LOT")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(30))
            .createdBy(1L)
            .build());

    lots.put(
        2L,
        LotInfo.builder()
            .id(2L)
            .productId(2L)
            .productCode("PRD002")
            .productName("마우스 B")
            .lotNumber("LOT002")
            .manufactureDate(LocalDate.now().minusDays(20))
            .expirationDate(LocalDate.now().plusDays(730))
            .supplierId(1L)
            .supplierName("삼성전자")
            .notes("정상 LOT")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(20))
            .createdBy(1L)
            .build());

    lots.put(
        3L,
        LotInfo.builder()
            .id(3L)
            .productId(3L)
            .productCode("PRD003")
            .productName("키보드 C")
            .lotNumber("LOT003")
            .manufactureDate(LocalDate.now().minusDays(10))
            .expirationDate(LocalDate.now().plusDays(30))
            .supplierId(2L)
            .supplierName("LG전자")
            .notes("유통기한 임박")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(10))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<LotInfo> getLots(
      LotSearchCondition condition, PageRequest page, ServiceContext context) {
    return new ArrayList<>(lots.values());
  }

  @Override
  public LotInfo getLot(Long id, ServiceContext context) {
    return lots.get(id);
  }

  @Override
  public LotInfo createLot(CreateLotCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    LotInfo lot =
        LotInfo.builder()
            .id(id)
            .productId(command.productId())
            .productCode("PRD" + command.productId())
            .productName("상품")
            .lotNumber(command.lotNumber())
            .manufactureDate(command.manufactureDate())
            .expirationDate(command.expirationDate())
            .supplierId(command.supplierId())
            .supplierName(command.supplierId() != null ? "공급사" : null)
            .notes(command.notes())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    lots.put(id, lot);
    return lot;
  }

  @Override
  public LotInfo updateLot(Long id, UpdateLotCommand command, ServiceContext context) {
    LotInfo existing = lots.get(id);
    if (existing == null) return null;

    LotInfo updated =
        LotInfo.builder()
            .id(id)
            .productId(existing.productId())
            .productCode(existing.productCode())
            .productName(existing.productName())
            .lotNumber(existing.lotNumber())
            .manufactureDate(existing.manufactureDate())
            .expirationDate(
                command.expirationDate() != null
                    ? command.expirationDate()
                    : existing.expirationDate())
            .supplierId(existing.supplierId())
            .supplierName(existing.supplierName())
            .notes(command.notes() != null ? command.notes() : existing.notes())
            .active(command.active() != null ? command.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    lots.put(id, updated);
    return updated;
  }

  @Override
  public void deleteLot(Long id, ServiceContext context) {
    lots.remove(id);
  }

  @Override
  public LotInventoryInfo getLotInventory(Long id, ServiceContext context) {
    LotInfo lot = lots.get(id);

    return LotInventoryInfo.builder()
        .lotId(id)
        .lotNumber(lot != null ? lot.lotNumber() : "")
        .productId(lot != null ? lot.productId() : 1L)
        .productCode(lot != null ? lot.productCode() : "PRD001")
        .productName(lot != null ? lot.productName() : "상품")
        .baseUnitCode("EA")
        .manufactureDate(lot != null ? lot.manufactureDate() : LocalDate.now())
        .expirationDate(lot != null ? lot.expirationDate() : LocalDate.now().plusDays(365))
        .status("ACTIVE")
        .totalQuantity(BigDecimal.valueOf(50))
        .totalReservedQuantity(BigDecimal.valueOf(10))
        .totalAvailableQuantity(BigDecimal.valueOf(40))
        .locations(
            List.of(
                LotInventoryInfo.LocationDetail.builder()
                    .inventoryId(1L)
                    .warehouseId(1L)
                    .warehouseCode("WH001")
                    .warehouseName("본사 창고")
                    .locationId(1L)
                    .locationCode("A-01-01")
                    .quantity(BigDecimal.valueOf(50))
                    .reservedQuantity(BigDecimal.valueOf(10))
                    .availableQuantity(BigDecimal.valueOf(40))
                    .build()))
        .build();
  }

  @Override
  public List<InventoryTransactionInfo> getLotTransactions(
      Long id, PageRequest page, ServiceContext context) {
    LotInfo lot = lots.get(id);
    return List.of(
        InventoryTransactionInfo.builder()
            .id(1L)
            .transactionType("INBOUND")
            .productId(lot != null ? lot.productId() : 1L)
            .productCode(lot != null ? lot.productCode() : "PRD001")
            .productName(lot != null ? lot.productName() : "상품")
            .lotId(id)
            .lotNumber(lot != null ? lot.lotNumber() : "LOT001")
            .locationId(1L)
            .locationCode("A-01-01")
            .toLocationId(null)
            .toLocationCode(null)
            .quantity(BigDecimal.valueOf(50))
            .beforeQuantity(BigDecimal.ZERO)
            .afterQuantity(BigDecimal.valueOf(50))
            .unit("EA")
            .referenceType("INBOUND_RECEIPT")
            .referenceId(1L)
            .reason("입고")
            .transactedAt(LocalDateTime.now().minusDays(7))
            .transactedBy(1L)
            .transactedByName("admin")
            .build());
  }

  @Override
  public List<LotInfo> getExpiringSoonLots(PageRequest page, ServiceContext context) {
    // 유통기한이 30일 이내인 LOT 반환
    LocalDate threshold = LocalDate.now().plusDays(30);
    return lots.values().stream()
        .filter(lot -> lot.expirationDate() != null && !lot.expirationDate().isAfter(threshold))
        .toList();
  }
}
