package me.daejeong.andromeda.api.mock.purchase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.purchase.CreatePurchaseOrderItemCommand;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderItemInfo;
import me.daejeong.andromeda.common.dto.purchase.UpdatePurchaseOrderItemCommand;
import me.daejeong.andromeda.common.service.purchase.PurchaseOrderItemService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockPurchaseOrderItemService implements PurchaseOrderItemService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, List<PurchaseOrderItemInfo>> orderItems = new ConcurrentHashMap<>();

  public MockPurchaseOrderItemService() {
    initMockData();
  }

  private void initMockData() {
    orderItems.put(
        1L,
        new ArrayList<>(
            List.of(
                PurchaseOrderItemInfo.builder()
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
                PurchaseOrderItemInfo.builder()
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
                PurchaseOrderItemInfo.builder()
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
  public List<PurchaseOrderItemInfo> getPurchaseOrderItems(Long poId, ServiceContext context) {
    return orderItems.getOrDefault(poId, List.of());
  }

  @Override
  public PurchaseOrderItemInfo addPurchaseOrderItem(
      Long poId, CreatePurchaseOrderItemCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    var quantity = command.quantity();
    var unitPrice = command.unitPrice() != null ? command.unitPrice() : BigDecimal.ZERO;
    var amount = quantity.multiply(unitPrice);

    var item =
        PurchaseOrderItemInfo.builder()
            .id(id)
            .productId(command.productId())
            .productCode("PRD" + command.productId())
            .productName("상품")
            .quantity(quantity)
            .unitSnapshot(command.unit())
            .conversionRateSnapshot(BigDecimal.ONE)
            .baseQuantity(quantity)
            .unitPrice(unitPrice)
            .amount(amount)
            .receivedQuantity(BigDecimal.ZERO)
            .remainingQuantity(quantity)
            .notes(command.notes())
            .build();
    orderItems.computeIfAbsent(poId, k -> new ArrayList<>()).add(item);
    return item;
  }

  @Override
  public PurchaseOrderItemInfo updatePurchaseOrderItem(
      Long poId, Long itemId, UpdatePurchaseOrderItemCommand command, ServiceContext context) {
    var items = orderItems.get(poId);
    if (items == null) return null;

    for (int i = 0; i < items.size(); i++) {
      var item = items.get(i);
      if (item.id().equals(itemId)) {
        var qty = command.quantity() != null ? command.quantity() : item.quantity();
        var price = command.unitPrice() != null ? command.unitPrice() : item.unitPrice();
        var amount = qty.multiply(price);

        var updated =
            PurchaseOrderItemInfo.builder()
                .id(itemId)
                .productId(item.productId())
                .productCode(item.productCode())
                .productName(item.productName())
                .quantity(qty)
                .unitSnapshot(command.unit() != null ? command.unit() : item.unitSnapshot())
                .conversionRateSnapshot(item.conversionRateSnapshot())
                .baseQuantity(qty)
                .unitPrice(price)
                .amount(amount)
                .receivedQuantity(item.receivedQuantity())
                .remainingQuantity(qty.subtract(item.receivedQuantity()))
                .notes(command.notes() != null ? command.notes() : item.notes())
                .build();
        items.set(i, updated);
        return updated;
      }
    }
    return null;
  }

  @Override
  public void deletePurchaseOrderItem(Long poId, Long itemId, ServiceContext context) {
    var items = orderItems.get(poId);
    if (items != null) {
      items.removeIf(i -> i.id().equals(itemId));
    }
  }
}
