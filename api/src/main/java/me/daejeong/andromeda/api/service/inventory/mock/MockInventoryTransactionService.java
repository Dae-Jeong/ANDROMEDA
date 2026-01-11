package me.daejeong.andromeda.api.service.inventory.mock;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryTransactionResponse;
import me.daejeong.andromeda.api.dto.search.InventoryTransactionSearchCriteria;
import me.daejeong.andromeda.api.service.inventory.InventoryTransactionService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/** Mock 재고 거래 이력 서비스 */
@Service
@Profile("mock")
public class MockInventoryTransactionService implements InventoryTransactionService {

  private final AtomicLong idGenerator = new AtomicLong(1);
  private final Map<Long, InventoryTransactionResponse> transactions = new ConcurrentHashMap<>();

  @PostConstruct
  void init() {
    // 입고 거래
    createMockTransaction(
        "INBOUND",
        1L,
        "PROD-001",
        "테스트 제품 A",
        1L,
        "LOT-2024-0001",
        1L,
        "LOC-A-01",
        null,
        null,
        new BigDecimal("100"),
        BigDecimal.ZERO,
        new BigDecimal("100"),
        "EA",
        "INBOUND_RECEIPT",
        1L,
        "입고 완료",
        1L,
        "홍길동");

    // 출고 거래
    createMockTransaction(
        "OUTBOUND",
        1L,
        "PROD-001",
        "테스트 제품 A",
        1L,
        "LOT-2024-0001",
        1L,
        "LOC-A-01",
        null,
        null,
        new BigDecimal("-30"),
        new BigDecimal("100"),
        new BigDecimal("70"),
        "EA",
        "SALES_ORDER",
        1L,
        "출고 완료",
        2L,
        "김영희");

    // 재고 조정
    createMockTransaction(
        "ADJUST",
        2L,
        "PROD-002",
        "테스트 제품 B",
        2L,
        "LOT-2024-0002",
        2L,
        "LOC-B-01",
        null,
        null,
        new BigDecimal("-5"),
        new BigDecimal("50"),
        new BigDecimal("45"),
        "EA",
        null,
        null,
        "재고 실사 - 파손",
        1L,
        "홍길동");

    // 재고 이동
    createMockTransaction(
        "MOVE",
        1L,
        "PROD-001",
        "테스트 제품 A",
        1L,
        "LOT-2024-0001",
        1L,
        "LOC-A-01",
        2L,
        "LOC-B-01",
        new BigDecimal("20"),
        new BigDecimal("70"),
        new BigDecimal("50"),
        "EA",
        null,
        null,
        "로케이션 이동",
        1L,
        "홍길동");

    // 재고 예약
    createMockTransaction(
        "RESERVE",
        1L,
        "PROD-001",
        "테스트 제품 A",
        1L,
        "LOT-2024-0001",
        1L,
        "LOC-A-01",
        null,
        null,
        new BigDecimal("10"),
        new BigDecimal("50"),
        new BigDecimal("40"),
        "EA",
        "SALES_ORDER",
        2L,
        "주문 예약",
        2L,
        "김영희");
  }

  private void createMockTransaction(
      String transactionType,
      Long productId,
      String productCode,
      String productName,
      Long lotId,
      String lotNumber,
      Long locationId,
      String locationCode,
      Long toLocationId,
      String toLocationCode,
      BigDecimal quantity,
      BigDecimal beforeQuantity,
      BigDecimal afterQuantity,
      String unit,
      String referenceType,
      Long referenceId,
      String reason,
      Long transactedBy,
      String transactedByName) {
    Long id = idGenerator.getAndIncrement();
    InventoryTransactionResponse response =
        InventoryTransactionResponse.builder()
            .id(id)
            .transactionType(transactionType)
            .productId(productId)
            .productCode(productCode)
            .productName(productName)
            .lotId(lotId)
            .lotNumber(lotNumber)
            .locationId(locationId)
            .locationCode(locationCode)
            .toLocationId(toLocationId)
            .toLocationCode(toLocationCode)
            .quantity(quantity)
            .beforeQuantity(beforeQuantity)
            .afterQuantity(afterQuantity)
            .unit(unit)
            .referenceType(referenceType)
            .referenceId(referenceId)
            .reason(reason)
            .transactedAt(LocalDateTime.now().minusDays(id))
            .transactedBy(transactedBy)
            .transactedByName(transactedByName)
            .build();
    transactions.put(id, response);
  }

  @Override
  public List<InventoryTransactionResponse> getTransactions(
      InventoryTransactionSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return transactions.values().stream()
        .filter(
            t ->
                criteria.transactionType() == null
                    || t.transactionType().equals(criteria.transactionType()))
        .filter(t -> criteria.productId() == null || t.productId().equals(criteria.productId()))
        .filter(t -> criteria.lotId() == null || t.lotId().equals(criteria.lotId()))
        .filter(t -> criteria.locationId() == null || t.locationId().equals(criteria.locationId()))
        .filter(
            t ->
                criteria.referenceType() == null
                    || (t.referenceType() != null
                        && t.referenceType().equals(criteria.referenceType())))
        .filter(
            t ->
                criteria.referenceId() == null
                    || (t.referenceId() != null && t.referenceId().equals(criteria.referenceId())))
        .toList();
  }

  @Override
  public InventoryTransactionResponse getTransaction(Long transactionId, RequestContext context) {
    return transactions.get(transactionId);
  }

  @Override
  public List<InventoryTransactionResponse> getTransactionsByReference(
      String referenceType, Long referenceId, CursorPageRequest page, RequestContext context) {
    return transactions.values().stream()
        .filter(
            t ->
                t.referenceType() != null
                    && t.referenceType().equals(referenceType)
                    && t.referenceId() != null
                    && t.referenceId().equals(referenceId))
        .toList();
  }

  @Override
  public List<InventoryTransactionResponse> getTransactionsByProduct(
      Long productId, CursorPageRequest page, RequestContext context) {
    return transactions.values().stream().filter(t -> t.productId().equals(productId)).toList();
  }

  @Override
  public List<InventoryTransactionResponse> getTransactionsByLot(
      Long lotId, CursorPageRequest page, RequestContext context) {
    return transactions.values().stream().filter(t -> t.lotId().equals(lotId)).toList();
  }

  @Override
  public List<InventoryTransactionResponse> getTransactionsByLocation(
      Long locationId, CursorPageRequest page, RequestContext context) {
    return transactions.values().stream().filter(t -> t.locationId().equals(locationId)).toList();
  }
}
