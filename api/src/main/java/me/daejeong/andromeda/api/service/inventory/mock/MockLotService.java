package me.daejeong.andromeda.api.service.inventory.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.inventory.CreateLotRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateLotRequest;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryTransactionResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LotInventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LotResponse;
import me.daejeong.andromeda.api.dto.search.LotSearchCriteria;
import me.daejeong.andromeda.api.service.inventory.LotService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockLotService implements LotService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, LotResponse> lots = new ConcurrentHashMap<>();

  public MockLotService() {
    initMockData();
  }

  private void initMockData() {
    lots.put(
        1L,
        LotResponse.builder()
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
        LotResponse.builder()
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
        LotResponse.builder()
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
  public List<LotResponse> getLots(
      LotSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(lots.values());
  }

  @Override
  public LotResponse getLot(Long id, RequestContext context) {
    return lots.get(id);
  }

  @Override
  public LotResponse createLot(CreateLotRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    LotResponse lot =
        LotResponse.builder()
            .id(id)
            .productId(request.productId())
            .productCode("PRD" + request.productId())
            .productName("상품")
            .lotNumber(request.lotNumber())
            .manufactureDate(request.manufactureDate())
            .expirationDate(request.expirationDate())
            .supplierId(request.supplierId())
            .supplierName(request.supplierId() != null ? "공급사" : null)
            .notes(request.notes())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    lots.put(id, lot);
    return lot;
  }

  @Override
  public LotResponse updateLot(Long id, UpdateLotRequest request, RequestContext context) {
    LotResponse existing = lots.get(id);
    if (existing == null) return null;

    LotResponse updated =
        LotResponse.builder()
            .id(id)
            .productId(existing.productId())
            .productCode(existing.productCode())
            .productName(existing.productName())
            .lotNumber(existing.lotNumber())
            .manufactureDate(existing.manufactureDate())
            .expirationDate(
                request.expirationDate() != null
                    ? request.expirationDate()
                    : existing.expirationDate())
            .supplierId(existing.supplierId())
            .supplierName(existing.supplierName())
            .notes(request.notes() != null ? request.notes() : existing.notes())
            .active(request.active() != null ? request.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    lots.put(id, updated);
    return updated;
  }

  @Override
  public void deleteLot(Long id, RequestContext context) {
    lots.remove(id);
  }

  @Override
  public LotInventoryResponse getLotInventory(Long id, RequestContext context) {
    LotResponse lot = lots.get(id);

    return LotInventoryResponse.builder()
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
                LotInventoryResponse.LocationDetail.builder()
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
  public List<InventoryTransactionResponse> getLotTransactions(
      Long id, CursorPageRequest page, RequestContext context) {
    LotResponse lot = lots.get(id);
    return List.of(
        InventoryTransactionResponse.builder()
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
  public List<LotResponse> getExpiringSoonLots(CursorPageRequest page, RequestContext context) {
    // 유통기한이 30일 이내인 LOT 반환
    LocalDate threshold = LocalDate.now().plusDays(30);
    return lots.values().stream()
        .filter(lot -> lot.expirationDate() != null && !lot.expirationDate().isAfter(threshold))
        .toList();
  }
}
