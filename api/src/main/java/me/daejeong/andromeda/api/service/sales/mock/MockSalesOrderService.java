package me.daejeong.andromeda.api.service.sales.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.sales.CancelSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.ConfirmSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.CreateSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.UpdateSalesOrderRequest;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderItemResponse;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderResponse;
import me.daejeong.andromeda.api.dto.response.sales.StockCheckResponse;
import me.daejeong.andromeda.api.dto.search.SalesOrderSearchCriteria;
import me.daejeong.andromeda.api.service.sales.SalesOrderService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockSalesOrderService implements SalesOrderService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, SalesOrderResponse> orders = new ConcurrentHashMap<>();

  public MockSalesOrderService() {
    initMockData();
  }

  private void initMockData() {
    List<SalesOrderItemResponse> items1 =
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
                .build());

    orders.put(
        1L,
        SalesOrderResponse.builder()
            .id(1L)
            .orderNumber("SO-2024-0001")
            .customerId(1L)
            .customerCode("CUST001")
            .customerName("고객A")
            .status("CONFIRMED")
            .requestedDeliveryDate(LocalDate.now().plusDays(3))
            .deliveryAddress("서울시 송파구")
            .totalAmount(BigDecimal.valueOf(3175000))
            .notes("빠른 배송 부탁")
            .items(items1)
            .confirmedBy(1L)
            .confirmedByName("admin")
            .confirmedAt(LocalDateTime.now().minusHours(2))
            .createdAt(LocalDateTime.now().minusDays(1))
            .createdBy(1L)
            .createdByName("admin")
            .build());

    List<SalesOrderItemResponse> items2 =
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
                .build());

    orders.put(
        2L,
        SalesOrderResponse.builder()
            .id(2L)
            .orderNumber("SO-2024-0002")
            .customerId(2L)
            .customerCode("CUST002")
            .customerName("고객B")
            .status("PENDING")
            .requestedDeliveryDate(LocalDate.now().plusDays(5))
            .deliveryAddress("부산시 해운대구")
            .totalAmount(BigDecimal.valueOf(1500000))
            .items(items2)
            .createdAt(LocalDateTime.now())
            .createdBy(2L)
            .createdByName("manager")
            .build());
  }

  @Override
  public List<SalesOrderResponse> getSalesOrders(
      SalesOrderSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(orders.values());
  }

  @Override
  public SalesOrderResponse getSalesOrder(Long id, RequestContext context) {
    return orders.get(id);
  }

  @Override
  public SalesOrderResponse createSalesOrder(
      CreateSalesOrderRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    String orderNumber = "SO-2024-" + String.format("%04d", id);

    SalesOrderResponse order =
        SalesOrderResponse.builder()
            .id(id)
            .orderNumber(orderNumber)
            .customerId(request.customerId())
            .customerCode("CUST" + request.customerId())
            .customerName("고객")
            .status("PENDING")
            .requestedDeliveryDate(request.requestedDeliveryDate())
            .deliveryAddress(request.deliveryAddress())
            .totalAmount(BigDecimal.ZERO)
            .notes(request.notes())
            .items(List.of())
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .createdByName("user")
            .build();

    orders.put(id, order);
    return order;
  }

  @Override
  public SalesOrderResponse updateSalesOrder(
      Long id, UpdateSalesOrderRequest request, RequestContext context) {
    SalesOrderResponse existing = orders.get(id);
    if (existing == null) return null;

    SalesOrderResponse updated =
        SalesOrderResponse.builder()
            .id(id)
            .orderNumber(existing.orderNumber())
            .customerId(request.customerId() != null ? request.customerId() : existing.customerId())
            .customerCode(existing.customerCode())
            .customerName(existing.customerName())
            .status(existing.status())
            .requestedDeliveryDate(
                request.requestedDeliveryDate() != null
                    ? request.requestedDeliveryDate()
                    : existing.requestedDeliveryDate())
            .deliveryAddress(
                request.deliveryAddress() != null
                    ? request.deliveryAddress()
                    : existing.deliveryAddress())
            .totalAmount(existing.totalAmount())
            .notes(request.notes() != null ? request.notes() : existing.notes())
            .items(existing.items())
            .confirmedBy(existing.confirmedBy())
            .confirmedByName(existing.confirmedByName())
            .confirmedAt(existing.confirmedAt())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .createdByName(existing.createdByName())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    orders.put(id, updated);
    return updated;
  }

  @Override
  public void deleteSalesOrder(Long id, RequestContext context) {
    orders.remove(id);
  }

  @Override
  public SalesOrderResponse confirmSalesOrder(
      Long id, ConfirmSalesOrderRequest request, RequestContext context) {
    SalesOrderResponse existing = orders.get(id);
    if (existing == null) return null;

    SalesOrderResponse updated =
        SalesOrderResponse.builder()
            .id(id)
            .orderNumber(existing.orderNumber())
            .customerId(existing.customerId())
            .customerCode(existing.customerCode())
            .customerName(existing.customerName())
            .status("CONFIRMED")
            .requestedDeliveryDate(existing.requestedDeliveryDate())
            .deliveryAddress(existing.deliveryAddress())
            .totalAmount(existing.totalAmount())
            .notes(request.confirmNotes() != null ? request.confirmNotes() : existing.notes())
            .items(existing.items())
            .confirmedBy(context.userId())
            .confirmedByName("user")
            .confirmedAt(LocalDateTime.now())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .createdByName(existing.createdByName())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    orders.put(id, updated);
    return updated;
  }

  @Override
  public SalesOrderResponse cancelSalesOrder(
      Long id, CancelSalesOrderRequest request, RequestContext context) {
    SalesOrderResponse existing = orders.get(id);
    if (existing == null) return null;

    SalesOrderResponse updated =
        SalesOrderResponse.builder()
            .id(id)
            .orderNumber(existing.orderNumber())
            .customerId(existing.customerId())
            .customerCode(existing.customerCode())
            .customerName(existing.customerName())
            .status("CANCELLED")
            .requestedDeliveryDate(existing.requestedDeliveryDate())
            .deliveryAddress(existing.deliveryAddress())
            .totalAmount(existing.totalAmount())
            .notes(request.cancellationReason())
            .items(existing.items())
            .confirmedBy(existing.confirmedBy())
            .confirmedByName(existing.confirmedByName())
            .confirmedAt(existing.confirmedAt())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .createdByName(existing.createdByName())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    orders.put(id, updated);
    return updated;
  }

  @Override
  public StockCheckResponse checkStock(Long id, RequestContext context) {
    return StockCheckResponse.builder()
        .allAvailable(true)
        .insufficientItemCount(0)
        .items(List.of())
        .build();
  }

  @Override
  public List<me.daejeong.andromeda.api.dto.response.outbound.OutboundShipmentResponse>
      getOutboundShipments(Long salesOrderId, CursorPageRequest page, RequestContext context) {
    // Mock: 빈 목록 반환 (실제 구현에서는 OutboundShipmentService를 통해 조회)
    return List.of();
  }
}
