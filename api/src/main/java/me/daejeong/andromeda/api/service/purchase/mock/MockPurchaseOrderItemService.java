package me.daejeong.andromeda.api.service.purchase.mock;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.purchase.CreatePurchaseOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.purchase.UpdatePurchaseOrderItemRequest;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseOrderItemResponse;
import me.daejeong.andromeda.api.service.purchase.PurchaseOrderItemService;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockPurchaseOrderItemService implements PurchaseOrderItemService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, List<PurchaseOrderItemResponse>> orderItems = new ConcurrentHashMap<>();

  public MockPurchaseOrderItemService() {
    initMockData();
  }

  private void initMockData() {
    orderItems.put(
        1L,
        new ArrayList<>(
            List.of(
                PurchaseOrderItemResponse.builder()
                    .id(1L)
                    .productId(1L)
                    .productCode("PRD001")
                    .productName("노트북 A")
                    .quantity(BigDecimal.valueOf(10))
                    .unitSnapshot("EA")
                    .conversionRateSnapshot(BigDecimal.ONE)
                    .baseQuantity(BigDecimal.valueOf(10))
                    .unitPrice(BigDecimal.valueOf(1000000))
                    .amount(BigDecimal.valueOf(10000000))
                    .receivedQuantity(BigDecimal.ZERO)
                    .remainingQuantity(BigDecimal.valueOf(10))
                    .notes(null)
                    .build(),
                PurchaseOrderItemResponse.builder()
                    .id(2L)
                    .productId(2L)
                    .productCode("PRD002")
                    .productName("마우스 B")
                    .quantity(BigDecimal.valueOf(50))
                    .unitSnapshot("EA")
                    .conversionRateSnapshot(BigDecimal.ONE)
                    .baseQuantity(BigDecimal.valueOf(50))
                    .unitPrice(BigDecimal.valueOf(20000))
                    .amount(BigDecimal.valueOf(1000000))
                    .receivedQuantity(BigDecimal.ZERO)
                    .remainingQuantity(BigDecimal.valueOf(50))
                    .notes(null)
                    .build())));

    orderItems.put(
        2L,
        new ArrayList<>(
            List.of(
                PurchaseOrderItemResponse.builder()
                    .id(3L)
                    .productId(3L)
                    .productCode("PRD003")
                    .productName("키보드 C")
                    .quantity(BigDecimal.valueOf(30))
                    .unitSnapshot("EA")
                    .conversionRateSnapshot(BigDecimal.ONE)
                    .baseQuantity(BigDecimal.valueOf(30))
                    .unitPrice(BigDecimal.valueOf(70000))
                    .amount(BigDecimal.valueOf(2100000))
                    .receivedQuantity(BigDecimal.valueOf(10))
                    .remainingQuantity(BigDecimal.valueOf(20))
                    .notes("부분 입고 완료")
                    .build())));
  }

  @Override
  public List<PurchaseOrderItemResponse> getPurchaseOrderItems(Long poId, RequestContext context) {
    return orderItems.getOrDefault(poId, List.of());
  }

  @Override
  public PurchaseOrderItemResponse addPurchaseOrderItem(
      Long poId, CreatePurchaseOrderItemRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    BigDecimal quantity = request.quantity();
    BigDecimal unitPrice = request.unitPrice() != null ? request.unitPrice() : BigDecimal.ZERO;
    BigDecimal amount = quantity.multiply(unitPrice);

    PurchaseOrderItemResponse item =
        PurchaseOrderItemResponse.builder()
            .id(id)
            .productId(request.productId())
            .productCode("PRD" + request.productId())
            .productName("상품")
            .quantity(quantity)
            .unitSnapshot(request.unit())
            .conversionRateSnapshot(BigDecimal.ONE)
            .baseQuantity(quantity)
            .unitPrice(unitPrice)
            .amount(amount)
            .receivedQuantity(BigDecimal.ZERO)
            .remainingQuantity(quantity)
            .notes(request.notes())
            .build();
    orderItems.computeIfAbsent(poId, k -> new ArrayList<>()).add(item);
    return item;
  }

  @Override
  public PurchaseOrderItemResponse updatePurchaseOrderItem(
      Long poId, Long itemId, UpdatePurchaseOrderItemRequest request, RequestContext context) {
    List<PurchaseOrderItemResponse> items = orderItems.get(poId);
    if (items == null) return null;

    for (int i = 0; i < items.size(); i++) {
      PurchaseOrderItemResponse item = items.get(i);
      if (item.id().equals(itemId)) {
        BigDecimal qty = request.quantity() != null ? request.quantity() : item.quantity();
        BigDecimal price = request.unitPrice() != null ? request.unitPrice() : item.unitPrice();
        BigDecimal amount = qty.multiply(price);

        PurchaseOrderItemResponse updated =
            PurchaseOrderItemResponse.builder()
                .id(itemId)
                .productId(item.productId())
                .productCode(item.productCode())
                .productName(item.productName())
                .quantity(qty)
                .unitSnapshot(request.unit() != null ? request.unit() : item.unitSnapshot())
                .conversionRateSnapshot(item.conversionRateSnapshot())
                .baseQuantity(qty)
                .unitPrice(price)
                .amount(amount)
                .receivedQuantity(item.receivedQuantity())
                .remainingQuantity(qty.subtract(item.receivedQuantity()))
                .notes(request.notes() != null ? request.notes() : item.notes())
                .build();
        items.set(i, updated);
        return updated;
      }
    }
    return null;
  }

  @Override
  public void deletePurchaseOrderItem(Long poId, Long itemId, RequestContext context) {
    List<PurchaseOrderItemResponse> items = orderItems.get(poId);
    if (items != null) {
      items.removeIf(i -> i.id().equals(itemId));
    }
  }
}
