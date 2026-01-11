package me.daejeong.andromeda.api.service.sales.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.sales.CreateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.sales.ReallocateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.sales.UpdateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderAllocationResponse;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderItemResponse;
import me.daejeong.andromeda.api.service.sales.SalesOrderItemService;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockSalesOrderItemService implements SalesOrderItemService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, List<SalesOrderItemResponse>> orderItems = new ConcurrentHashMap<>();

  public MockSalesOrderItemService() {
    initMockData();
  }

  private void initMockData() {
    orderItems.put(
        1L,
        new ArrayList<>(
            List.of(
                SalesOrderItemResponse.builder()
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
                SalesOrderItemResponse.builder()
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
                SalesOrderItemResponse.builder()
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
  public List<SalesOrderItemResponse> getSalesOrderItems(Long soId, RequestContext context) {
    return orderItems.getOrDefault(soId, List.of());
  }

  @Override
  public SalesOrderItemResponse addSalesOrderItem(
      Long soId, CreateSalesOrderItemRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    BigDecimal amount =
        request.unitPrice() != null
            ? request.unitPrice().multiply(request.quantity())
            : BigDecimal.ZERO;

    SalesOrderItemResponse item =
        SalesOrderItemResponse.builder()
            .id(id)
            .productId(request.productId())
            .productCode("PRD" + request.productId())
            .productName("상품")
            .quantity(request.quantity())
            .unitSnapshot(request.unit())
            .conversionRateSnapshot(BigDecimal.ONE)
            .baseQuantity(request.quantity())
            .unitPrice(request.unitPrice())
            .amount(amount)
            .shippedQuantity(BigDecimal.ZERO)
            .remainingQuantity(request.quantity())
            .notes(request.notes())
            .build();

    orderItems.computeIfAbsent(soId, k -> new ArrayList<>()).add(item);
    return item;
  }

  @Override
  public SalesOrderItemResponse updateSalesOrderItem(
      Long soId, Long itemId, UpdateSalesOrderItemRequest request, RequestContext context) {
    List<SalesOrderItemResponse> items = orderItems.get(soId);
    if (items == null) return null;

    for (int i = 0; i < items.size(); i++) {
      SalesOrderItemResponse item = items.get(i);
      if (item.id().equals(itemId)) {
        BigDecimal qty = request.quantity() != null ? request.quantity() : item.quantity();
        BigDecimal price = request.unitPrice() != null ? request.unitPrice() : item.unitPrice();
        BigDecimal amount = price != null ? price.multiply(qty) : BigDecimal.ZERO;

        SalesOrderItemResponse updated =
            SalesOrderItemResponse.builder()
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
                .shippedQuantity(item.shippedQuantity())
                .remainingQuantity(qty)
                .notes(request.notes() != null ? request.notes() : item.notes())
                .build();

        items.set(i, updated);
        return updated;
      }
    }
    return null;
  }

  @Override
  public void deleteSalesOrderItem(Long soId, Long itemId, RequestContext context) {
    List<SalesOrderItemResponse> items = orderItems.get(soId);
    if (items != null) {
      items.removeIf(item -> item.id().equals(itemId));
    }
  }

  @Override
  public List<SalesOrderAllocationResponse> getSalesOrderItemAllocations(
      Long soId, Long itemId, RequestContext context) {
    return List.of(
        SalesOrderAllocationResponse.builder()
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
  public SalesOrderItemResponse reallocateSalesOrderItem(
      Long soId, Long itemId, ReallocateSalesOrderItemRequest request, RequestContext context) {
    List<SalesOrderItemResponse> items = orderItems.get(soId);
    if (items == null) return null;

    for (SalesOrderItemResponse item : items) {
      if (item.id().equals(itemId)) {
        return item;
      }
    }
    return null;
  }
}
