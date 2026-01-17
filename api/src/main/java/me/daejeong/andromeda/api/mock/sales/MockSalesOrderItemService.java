package me.daejeong.andromeda.api.mock.sales;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.sales.CreateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.ReallocateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderAllocationInfo;
import me.daejeong.andromeda.common.dto.sales.SalesOrderItemInfo;
import me.daejeong.andromeda.common.dto.sales.UpdateSalesOrderItemCommand;
import me.daejeong.andromeda.common.service.sales.SalesOrderItemService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockSalesOrderItemService implements SalesOrderItemService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, List<SalesOrderItemInfo>> orderItems = new ConcurrentHashMap<>();

  public MockSalesOrderItemService() {
    initMockData();
  }

  private void initMockData() {
    orderItems.put(
        1L,
        new ArrayList<>(
            List.of(
                SalesOrderItemInfo.builder()
                    .id(1L)
                    .productId(1L)
                    .productCode("PRD001")
                    .productName("노트북 A")
                    .quantity(BigDecimal.valueOf(2))
                    .unitSnapshot("EA")
                    .conversionRateSnapshot(BigDecimal.ONE)
                    .baseQuantity(BigDecimal.valueOf(2))
                    .unitPrice(BigDecimal.valueOf(1500000))
                    .amount(BigDecimal.valueOf(3000000))
                    .shippedQuantity(BigDecimal.ZERO)
                    .remainingQuantity(BigDecimal.valueOf(2))
                    .build(),
                SalesOrderItemInfo.builder()
                    .id(2L)
                    .productId(2L)
                    .productCode("PRD002")
                    .productName("마우스 B")
                    .quantity(BigDecimal.valueOf(5))
                    .unitSnapshot("EA")
                    .conversionRateSnapshot(BigDecimal.ONE)
                    .baseQuantity(BigDecimal.valueOf(5))
                    .unitPrice(BigDecimal.valueOf(35000))
                    .amount(BigDecimal.valueOf(175000))
                    .shippedQuantity(BigDecimal.ZERO)
                    .remainingQuantity(BigDecimal.valueOf(5))
                    .build())));

    orderItems.put(
        2L,
        new ArrayList<>(
            List.of(
                SalesOrderItemInfo.builder()
                    .id(3L)
                    .productId(1L)
                    .productCode("PRD001")
                    .productName("노트북 A")
                    .quantity(BigDecimal.valueOf(1))
                    .unitSnapshot("EA")
                    .conversionRateSnapshot(BigDecimal.ONE)
                    .baseQuantity(BigDecimal.valueOf(1))
                    .unitPrice(BigDecimal.valueOf(1500000))
                    .amount(BigDecimal.valueOf(1500000))
                    .shippedQuantity(BigDecimal.ZERO)
                    .remainingQuantity(BigDecimal.valueOf(1))
                    .build())));
  }

  @Override
  public List<SalesOrderItemInfo> getSalesOrderItems(Long soId) {
    return orderItems.getOrDefault(soId, List.of());
  }

  @Override
  public SalesOrderItemInfo addSalesOrderItem(
      Long soId, CreateSalesOrderItemCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    BigDecimal amount =
        command.unitPrice() != null
            ? command.unitPrice().multiply(command.quantity())
            : BigDecimal.ZERO;

    SalesOrderItemInfo item =
        SalesOrderItemInfo.builder()
            .id(id)
            .productId(command.productId())
            .productCode("PRD" + command.productId())
            .productName("상품")
            .quantity(command.quantity())
            .unitSnapshot(command.unit())
            .conversionRateSnapshot(BigDecimal.ONE)
            .baseQuantity(command.quantity())
            .unitPrice(command.unitPrice())
            .amount(amount)
            .shippedQuantity(BigDecimal.ZERO)
            .remainingQuantity(command.quantity())
            .notes(command.notes())
            .build();

    orderItems.computeIfAbsent(soId, k -> new ArrayList<>()).add(item);
    return item;
  }

  @Override
  public SalesOrderItemInfo updateSalesOrderItem(
      Long soId, Long itemId, UpdateSalesOrderItemCommand command, ServiceContext context) {
    List<SalesOrderItemInfo> items = orderItems.get(soId);
    if (items == null) return null;

    for (int i = 0; i < items.size(); i++) {
      SalesOrderItemInfo item = items.get(i);
      if (item.id().equals(itemId)) {
        BigDecimal qty = command.quantity() != null ? command.quantity() : item.quantity();
        BigDecimal price = command.unitPrice() != null ? command.unitPrice() : item.unitPrice();
        BigDecimal amount = price != null ? price.multiply(qty) : BigDecimal.ZERO;

        SalesOrderItemInfo updated =
            SalesOrderItemInfo.builder()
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
                .shippedQuantity(item.shippedQuantity())
                .remainingQuantity(qty)
                .notes(command.notes() != null ? command.notes() : item.notes())
                .build();

        items.set(i, updated);
        return updated;
      }
    }
    return null;
  }

  @Override
  public void deleteSalesOrderItem(Long soId, Long itemId, ServiceContext context) {
    List<SalesOrderItemInfo> items = orderItems.get(soId);
    if (items != null) {
      items.removeIf(item -> item.id().equals(itemId));
    }
  }

  @Override
  public List<SalesOrderAllocationInfo> getSalesOrderItemAllocations(Long soId, Long itemId) {
    return List.of(
        SalesOrderAllocationInfo.builder()
            .id(1L)
            .salesOrderItemId(itemId)
            .lotId(1L)
            .lotNumber("LOT001")
            .manufactureDate(LocalDate.now().minusDays(30))
            .expirationDate(LocalDate.now().plusDays(60))
            .allocatedQuantity(BigDecimal.valueOf(2))
            .locationId(1L)
            .locationCode("A-01-01")
            .picked(false)
            .build());
  }

  @Override
  public SalesOrderItemInfo reallocateSalesOrderItem(
      Long soId, Long itemId, ReallocateSalesOrderItemCommand command, ServiceContext context) {
    List<SalesOrderItemInfo> items = orderItems.get(soId);
    if (items == null) return null;

    for (SalesOrderItemInfo item : items) {
      if (item.id().equals(itemId)) {
        return item;
      }
    }
    return null;
  }
}
