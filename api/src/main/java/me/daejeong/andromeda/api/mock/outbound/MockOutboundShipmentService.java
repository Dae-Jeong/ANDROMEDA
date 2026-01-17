package me.daejeong.andromeda.api.mock.outbound;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.outbound.CompleteOutboundCommand;
import me.daejeong.andromeda.common.dto.outbound.CreateOutboundShipmentCommand;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentInfo;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentSearchCondition;
import me.daejeong.andromeda.common.dto.outbound.ShipOutboundCommand;
import me.daejeong.andromeda.common.dto.outbound.ShipmentTrackingInfo;
import me.daejeong.andromeda.common.service.outbound.OutboundShipmentService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockOutboundShipmentService implements OutboundShipmentService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, OutboundShipmentInfo> shipments = new ConcurrentHashMap<>();

  public MockOutboundShipmentService() {
    initMockData();
  }

  private void initMockData() {
    shipments.put(
        1L,
        OutboundShipmentInfo.builder()
            .id(1L)
            .shipmentNumber("OS-2024-0001")
            .salesOrderId(1L)
            .salesOrderNumber("SO-2024-0001")
            .customerId(1L)
            .customerCode("CUST001")
            .customerName("고객A")
            .status("PENDING")
            .carrier(null)
            .trackingNumber(null)
            .deliveryAddress("서울시 송파구")
            .notes(null)
            .items(List.of())
            .createdAt(LocalDateTime.now().minusHours(2))
            .createdBy(1L)
            .build());
    shipments.put(
        2L,
        OutboundShipmentInfo.builder()
            .id(2L)
            .shipmentNumber("OS-2024-0002")
            .salesOrderId(2L)
            .salesOrderNumber("SO-2024-0002")
            .customerId(2L)
            .customerCode("CUST002")
            .customerName("고객B")
            .status("SHIPPED")
            .carrier("CJ대한통운")
            .trackingNumber("123456789012")
            .deliveryAddress("부산시 해운대구")
            .notes(null)
            .items(List.of())
            .shippedAt(LocalDateTime.now().minusHours(1))
            .shippedBy(1L)
            .shippedByName("admin")
            .createdAt(LocalDateTime.now().minusDays(1))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<OutboundShipmentInfo> getOutboundShipments(
      OutboundShipmentSearchCondition condition, PageRequest page, ServiceContext context) {
    return new ArrayList<>(shipments.values());
  }

  @Override
  public OutboundShipmentInfo getOutboundShipment(Long id, ServiceContext context) {
    return shipments.get(id);
  }

  @Override
  public OutboundShipmentInfo createOutboundShipment(
      CreateOutboundShipmentCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    OutboundShipmentInfo shipment =
        OutboundShipmentInfo.builder()
            .id(id)
            .shipmentNumber("OS-2024-" + String.format("%04d", id))
            .salesOrderId(command.salesOrderId())
            .salesOrderNumber("SO-2024-0001")
            .customerId(1L)
            .customerCode("CUST001")
            .customerName("고객")
            .status("PENDING")
            .deliveryAddress(command.deliveryAddress())
            .notes(command.notes())
            .items(List.of())
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    shipments.put(id, shipment);
    return shipment;
  }

  @Override
  public void deleteOutboundShipment(Long id, ServiceContext context) {
    shipments.remove(id);
  }

  @Override
  public OutboundShipmentInfo shipOutbound(
      Long id, ShipOutboundCommand command, ServiceContext context) {
    OutboundShipmentInfo existing = shipments.get(id);
    if (existing == null) return null;
    OutboundShipmentInfo updated =
        OutboundShipmentInfo.builder()
            .id(id)
            .shipmentNumber(existing.shipmentNumber())
            .salesOrderId(existing.salesOrderId())
            .salesOrderNumber(existing.salesOrderNumber())
            .customerId(existing.customerId())
            .customerCode(existing.customerCode())
            .customerName(existing.customerName())
            .status("SHIPPED")
            .carrier(existing.carrier())
            .trackingNumber(command.trackingNumber())
            .deliveryAddress(existing.deliveryAddress())
            .notes(existing.notes())
            .items(existing.items())
            .shippedAt(LocalDateTime.now())
            .shippedBy(context.userId())
            .shippedByName("user")
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .build();
    shipments.put(id, updated);
    return updated;
  }

  @Override
  public OutboundShipmentInfo completeOutbound(
      Long id, CompleteOutboundCommand command, ServiceContext context) {
    OutboundShipmentInfo existing = shipments.get(id);
    if (existing == null) return null;
    OutboundShipmentInfo updated =
        OutboundShipmentInfo.builder()
            .id(id)
            .shipmentNumber(existing.shipmentNumber())
            .salesOrderId(existing.salesOrderId())
            .salesOrderNumber(existing.salesOrderNumber())
            .customerId(existing.customerId())
            .customerCode(existing.customerCode())
            .customerName(existing.customerName())
            .status("DELIVERED")
            .carrier(existing.carrier())
            .trackingNumber(existing.trackingNumber())
            .deliveryAddress(existing.deliveryAddress())
            .notes(existing.notes())
            .items(existing.items())
            .shippedAt(existing.shippedAt())
            .shippedBy(existing.shippedBy())
            .shippedByName(existing.shippedByName())
            .deliveredAt(LocalDateTime.now())
            .receivedBy(command.receivedBy())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .build();
    shipments.put(id, updated);
    return updated;
  }

  @Override
  public ShipmentTrackingInfo getShipmentTracking(Long id, ServiceContext context) {
    OutboundShipmentInfo shipment = shipments.get(id);
    if (shipment == null) return null;
    return ShipmentTrackingInfo.builder()
        .shipmentId(id)
        .trackingNumber(shipment.trackingNumber())
        .carrier(shipment.carrier())
        .currentStatus(shipment.status())
        .estimatedDeliveryAt(LocalDateTime.now().plusDays(1))
        .events(
            List.of(
                ShipmentTrackingInfo.TrackingEventInfo.builder()
                    .eventAt(LocalDateTime.now().minusHours(2))
                    .status("출고")
                    .location("서울 물류센터")
                    .description("상품이 발송되었습니다")
                    .build(),
                ShipmentTrackingInfo.TrackingEventInfo.builder()
                    .eventAt(LocalDateTime.now().minusHours(1))
                    .status("이동중")
                    .location("김포 Hub")
                    .description("배송 중입니다")
                    .build()))
        .build();
  }
}
