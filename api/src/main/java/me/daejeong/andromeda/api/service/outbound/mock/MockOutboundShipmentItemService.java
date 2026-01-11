package me.daejeong.andromeda.api.service.outbound.mock;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.outbound.CreateOutboundShipmentItemRequest;
import me.daejeong.andromeda.api.dto.request.outbound.UpdateOutboundShipmentItemRequest;
import me.daejeong.andromeda.api.dto.response.outbound.OutboundShipmentItemResponse;
import me.daejeong.andromeda.api.service.outbound.OutboundShipmentItemService;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockOutboundShipmentItemService implements OutboundShipmentItemService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, List<OutboundShipmentItemResponse>> shipmentItems =
      new ConcurrentHashMap<>();

  public MockOutboundShipmentItemService() {
    initMockData();
  }

  private void initMockData() {
    shipmentItems.put(
        1L,
        new ArrayList<>(
            List.of(
                OutboundShipmentItemResponse.builder()
                    .id(1L)
                    .salesOrderItemId(1L)
                    .productId(1L)
                    .productCode("PRD001")
                    .productName("노트북 A")
                    .lotId(1L)
                    .lotNumber("LOT001")
                    .quantity(BigDecimal.valueOf(2))
                    .unit("EA")
                    .baseQuantity(BigDecimal.valueOf(2))
                    .notes(null)
                    .build(),
                OutboundShipmentItemResponse.builder()
                    .id(2L)
                    .salesOrderItemId(2L)
                    .productId(2L)
                    .productCode("PRD002")
                    .productName("마우스 B")
                    .lotId(2L)
                    .lotNumber("LOT002")
                    .quantity(BigDecimal.valueOf(5))
                    .unit("EA")
                    .baseQuantity(BigDecimal.valueOf(5))
                    .notes(null)
                    .build())));
  }

  @Override
  public List<OutboundShipmentItemResponse> getOutboundShipmentItems(
      Long shipmentId, RequestContext context) {
    return shipmentItems.getOrDefault(shipmentId, List.of());
  }

  @Override
  public OutboundShipmentItemResponse addOutboundShipmentItem(
      Long shipmentId, CreateOutboundShipmentItemRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    OutboundShipmentItemResponse item =
        OutboundShipmentItemResponse.builder()
            .id(id)
            .salesOrderItemId(request.salesOrderItemId())
            .productId(1L)
            .productCode("PRD001")
            .productName("상품")
            .lotId(request.lotId())
            .lotNumber("LOT001")
            .quantity(request.quantity())
            .unit("EA")
            .baseQuantity(request.quantity())
            .notes(request.notes())
            .build();
    shipmentItems.computeIfAbsent(shipmentId, k -> new ArrayList<>()).add(item);
    return item;
  }

  @Override
  public OutboundShipmentItemResponse updateOutboundShipmentItem(
      Long shipmentId,
      Long itemId,
      UpdateOutboundShipmentItemRequest request,
      RequestContext context) {
    List<OutboundShipmentItemResponse> items = shipmentItems.get(shipmentId);
    if (items == null) return null;
    for (int i = 0; i < items.size(); i++) {
      OutboundShipmentItemResponse item = items.get(i);
      if (item.id().equals(itemId)) {
        OutboundShipmentItemResponse updated =
            OutboundShipmentItemResponse.builder()
                .id(itemId)
                .salesOrderItemId(item.salesOrderItemId())
                .productId(item.productId())
                .productCode(item.productCode())
                .productName(item.productName())
                .lotId(item.lotId())
                .lotNumber(item.lotNumber())
                .quantity(request.quantity() != null ? request.quantity() : item.quantity())
                .unit(item.unit())
                .baseQuantity(request.quantity() != null ? request.quantity() : item.baseQuantity())
                .notes(request.notes() != null ? request.notes() : item.notes())
                .build();
        items.set(i, updated);
        return updated;
      }
    }
    return null;
  }

  @Override
  public void deleteOutboundShipmentItem(Long shipmentId, Long itemId, RequestContext context) {
    List<OutboundShipmentItemResponse> items = shipmentItems.get(shipmentId);
    if (items != null) {
      items.removeIf(i -> i.id().equals(itemId));
    }
  }
}
