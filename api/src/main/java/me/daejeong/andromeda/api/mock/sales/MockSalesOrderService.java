package me.daejeong.andromeda.api.mock.sales;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentInfo;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentItemInfo;
import me.daejeong.andromeda.common.dto.sales.CancelSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.ConfirmSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.CreateSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderInfo;
import me.daejeong.andromeda.common.dto.sales.SalesOrderItemInfo;
import me.daejeong.andromeda.common.dto.sales.SalesOrderSearchCondition;
import me.daejeong.andromeda.common.dto.sales.StockCheckInfo;
import me.daejeong.andromeda.common.dto.sales.UpdateSalesOrderCommand;
import me.daejeong.andromeda.common.service.sales.SalesOrderService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockSalesOrderService implements SalesOrderService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, SalesOrderInfo> orders = new ConcurrentHashMap<>();

  public MockSalesOrderService() {
    initMockData();
  }

  private void initMockData() {
    List<SalesOrderItemInfo> items1 =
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
                .build());

    orders.put(
        1L,
        SalesOrderInfo.builder()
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

    List<SalesOrderItemInfo> items2 =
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
                .build());

    orders.put(
        2L,
        SalesOrderInfo.builder()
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
  public List<SalesOrderInfo> getSalesOrders(
      SalesOrderSearchCondition condition, PageRequest page) {
    return new ArrayList<>(orders.values());
  }

  @Override
  public SalesOrderInfo getSalesOrder(Long id) {
    return orders.get(id);
  }

  @Override
  public SalesOrderInfo createSalesOrder(CreateSalesOrderCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    String orderNumber = "SO-2024-" + String.format("%04d", id);

    List<SalesOrderItemInfo> items = new ArrayList<>();
    BigDecimal totalAmount = BigDecimal.ZERO;

    if (command.items() != null) {
      long itemId = id * 100;
      for (var itemCmd : command.items()) {
        itemId++;
        BigDecimal amount =
            itemCmd.unitPrice() != null
                ? itemCmd.unitPrice().multiply(itemCmd.quantity())
                : BigDecimal.ZERO;

        items.add(
            SalesOrderItemInfo.builder()
                .id(itemId)
                .productId(itemCmd.productId())
                .productCode("PRD" + itemCmd.productId())
                .productName("상품")
                .quantity(itemCmd.quantity())
                .unitSnapshot(itemCmd.unit())
                .conversionRateSnapshot(BigDecimal.ONE)
                .baseQuantity(itemCmd.quantity())
                .unitPrice(itemCmd.unitPrice())
                .amount(amount)
                .shippedQuantity(BigDecimal.ZERO)
                .remainingQuantity(itemCmd.quantity())
                .notes(itemCmd.notes())
                .build());

        totalAmount = totalAmount.add(amount);
      }
    }

    SalesOrderInfo order =
        SalesOrderInfo.builder()
            .id(id)
            .orderNumber(orderNumber)
            .customerId(command.customerId())
            .customerCode("CUST" + command.customerId())
            .customerName("고객")
            .status("PENDING")
            .requestedDeliveryDate(command.requestedDeliveryDate())
            .deliveryAddress(command.deliveryAddress())
            .totalAmount(totalAmount)
            .notes(command.notes())
            .items(items)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .createdByName("user")
            .build();

    orders.put(id, order);
    return order;
  }

  @Override
  public SalesOrderInfo updateSalesOrder(
      Long id, UpdateSalesOrderCommand command, ServiceContext context) {
    SalesOrderInfo existing = orders.get(id);
    if (existing == null) return null;

    SalesOrderInfo updated =
        SalesOrderInfo.builder()
            .id(id)
            .orderNumber(existing.orderNumber())
            .customerId(command.customerId() != null ? command.customerId() : existing.customerId())
            .customerCode(existing.customerCode())
            .customerName(existing.customerName())
            .status(existing.status())
            .requestedDeliveryDate(
                command.requestedDeliveryDate() != null
                    ? command.requestedDeliveryDate()
                    : existing.requestedDeliveryDate())
            .deliveryAddress(
                command.deliveryAddress() != null
                    ? command.deliveryAddress()
                    : existing.deliveryAddress())
            .totalAmount(existing.totalAmount())
            .notes(command.notes() != null ? command.notes() : existing.notes())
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
  public void deleteSalesOrder(Long id, ServiceContext context) {
    orders.remove(id);
  }

  @Override
  public SalesOrderInfo confirmSalesOrder(
      Long id, ConfirmSalesOrderCommand command, ServiceContext context) {
    SalesOrderInfo existing = orders.get(id);
    if (existing == null) return null;

    SalesOrderInfo updated =
        SalesOrderInfo.builder()
            .id(id)
            .orderNumber(existing.orderNumber())
            .customerId(existing.customerId())
            .customerCode(existing.customerCode())
            .customerName(existing.customerName())
            .status("CONFIRMED")
            .requestedDeliveryDate(existing.requestedDeliveryDate())
            .deliveryAddress(existing.deliveryAddress())
            .totalAmount(existing.totalAmount())
            .notes(command.confirmNotes() != null ? command.confirmNotes() : existing.notes())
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
  public SalesOrderInfo cancelSalesOrder(
      Long id, CancelSalesOrderCommand command, ServiceContext context) {
    SalesOrderInfo existing = orders.get(id);
    if (existing == null) return null;

    SalesOrderInfo updated =
        SalesOrderInfo.builder()
            .id(id)
            .orderNumber(existing.orderNumber())
            .customerId(existing.customerId())
            .customerCode(existing.customerCode())
            .customerName(existing.customerName())
            .status("CANCELLED")
            .requestedDeliveryDate(existing.requestedDeliveryDate())
            .deliveryAddress(existing.deliveryAddress())
            .totalAmount(existing.totalAmount())
            .notes(command.cancellationReason())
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
  public StockCheckInfo checkStock(Long id) {
    return StockCheckInfo.builder()
        .allAvailable(true)
        .insufficientItemCount(0)
        .items(List.of())
        .build();
  }

  @Override
  public List<OutboundShipmentInfo> getOutboundShipments(Long salesOrderId, PageRequest page) {
    SalesOrderInfo order = orders.get(salesOrderId);
    if (order == null || !"CONFIRMED".equals(order.status())) {
      return List.of();
    }

    var shipmentItems =
        List.of(
            OutboundShipmentItemInfo.builder()
                .id(1L)
                .salesOrderItemId(1L)
                .productId(1L)
                .productCode("PRD001")
                .productName("노트북 A")
                .lotId(1L)
                .lotNumber("LOT-2024-001")
                .quantity(BigDecimal.valueOf(2))
                .unit("EA")
                .baseQuantity(BigDecimal.valueOf(2))
                .build());

    return List.of(
        OutboundShipmentInfo.builder()
            .id(1L)
            .shipmentNumber("OS-2024-00001")
            .salesOrderId(salesOrderId)
            .salesOrderNumber(order.orderNumber())
            .customerId(order.customerId())
            .customerCode(order.customerCode())
            .customerName(order.customerName())
            .status("PENDING")
            .carrier("CJ대한통운")
            .trackingNumber("1234567890")
            .deliveryAddress(order.deliveryAddress())
            .items(shipmentItems)
            .createdAt(LocalDateTime.now().minusDays(1))
            .createdBy(1L)
            .build());
  }
}
