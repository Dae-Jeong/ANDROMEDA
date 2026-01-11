package me.daejeong.andromeda.api.service.outbound.mock;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.outbound.CompleteOutboundRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CreateOutboundShipmentRequest;
import me.daejeong.andromeda.api.dto.request.outbound.ShipOutboundRequest;
import me.daejeong.andromeda.api.dto.response.outbound.OutboundShipmentResponse;
import me.daejeong.andromeda.api.dto.response.outbound.ShipmentTrackingResponse;
import me.daejeong.andromeda.api.dto.search.OutboundShipmentSearchCriteria;
import me.daejeong.andromeda.api.service.outbound.OutboundShipmentService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockOutboundShipmentService implements OutboundShipmentService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, OutboundShipmentResponse> shipments = new ConcurrentHashMap<>();

  public MockOutboundShipmentService() {
    initMockData();
  }

  private void initMockData() {
    shipments.put(
        1L,
        OutboundShipmentResponse.builder()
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
        OutboundShipmentResponse.builder()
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
  public List<OutboundShipmentResponse> getOutboundShipments(
      OutboundShipmentSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(shipments.values());
  }

  @Override
  public OutboundShipmentResponse getOutboundShipment(Long id, RequestContext context) {
    return shipments.get(id);
  }

  @Override
  public OutboundShipmentResponse createOutboundShipment(
      CreateOutboundShipmentRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    OutboundShipmentResponse shipment =
        OutboundShipmentResponse.builder()
            .id(id)
            .shipmentNumber("OS-2024-" + String.format("%04d", id))
            .salesOrderId(request.salesOrderId())
            .salesOrderNumber("SO-2024-0001")
            .customerId(1L)
            .customerCode("CUST001")
            .customerName("고객")
            .status("PENDING")
            .deliveryAddress(request.deliveryAddress())
            .notes(request.notes())
            .items(List.of())
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    shipments.put(id, shipment);
    return shipment;
  }

  @Override
  public void deleteOutboundShipment(Long id, RequestContext context) {
    shipments.remove(id);
  }

  @Override
  public OutboundShipmentResponse shipOutbound(
      Long id, ShipOutboundRequest request, RequestContext context) {
    OutboundShipmentResponse existing = shipments.get(id);
    if (existing == null) return null;
    OutboundShipmentResponse updated =
        OutboundShipmentResponse.builder()
            .id(id)
            .shipmentNumber(existing.shipmentNumber())
            .salesOrderId(existing.salesOrderId())
            .salesOrderNumber(existing.salesOrderNumber())
            .customerId(existing.customerId())
            .customerCode(existing.customerCode())
            .customerName(existing.customerName())
            .status("SHIPPED")
            .carrier(existing.carrier())
            .trackingNumber(request.trackingNumber())
            .deliveryAddress(existing.deliveryAddress())
            .notes(existing.notes())
            .items(existing.items())
            .shippedAt(LocalDateTime.now())
            .shippedBy(context.userId())
            .shippedByName(context.username())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .build();
    shipments.put(id, updated);
    return updated;
  }

  @Override
  public OutboundShipmentResponse completeOutbound(
      Long id, CompleteOutboundRequest request, RequestContext context) {
    OutboundShipmentResponse existing = shipments.get(id);
    if (existing == null) return null;
    OutboundShipmentResponse updated =
        OutboundShipmentResponse.builder()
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
            .receivedBy(request.receivedBy())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .build();
    shipments.put(id, updated);
    return updated;
  }

  @Override
  public ShipmentTrackingResponse getShipmentTracking(Long id, RequestContext context) {
    OutboundShipmentResponse shipment = shipments.get(id);
    if (shipment == null) return null;
    return ShipmentTrackingResponse.builder()
        .shipmentId(id)
        .trackingNumber(shipment.trackingNumber())
        .carrier(shipment.carrier())
        .currentStatus(shipment.status())
        .estimatedDeliveryAt(LocalDateTime.now().plusDays(1))
        .events(
            List.of(
                ShipmentTrackingResponse.TrackingEventResponse.builder()
                    .eventAt(LocalDateTime.now().minusHours(2))
                    .status("출고")
                    .location("서울 물류센터")
                    .description("상품이 발송되었습니다")
                    .build(),
                ShipmentTrackingResponse.TrackingEventResponse.builder()
                    .eventAt(LocalDateTime.now().minusHours(1))
                    .status("이동중")
                    .location("김포 Hub")
                    .description("배송 중입니다")
                    .build()))
        .build();
  }
}
