package me.daejeong.andromeda.api.mock.outbound;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.outbound.CreateOutboundShipmentItemCommand;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentItemInfo;
import me.daejeong.andromeda.common.dto.outbound.UpdateOutboundShipmentItemCommand;
import me.daejeong.andromeda.common.service.outbound.OutboundShipmentItemService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockOutboundShipmentItemService implements OutboundShipmentItemService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, List<OutboundShipmentItemInfo>> shipmentItems = new ConcurrentHashMap<>();

  public MockOutboundShipmentItemService() {
    initMockData();
  }

  private void initMockData() {
    shipmentItems.put(
        1L,
        new ArrayList<>(
            List.of(
                OutboundShipmentItemInfo.builder()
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
                OutboundShipmentItemInfo.builder()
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
  public List<OutboundShipmentItemInfo> getOutboundShipmentItems(
      Long shipmentId, ServiceContext context) {
    return shipmentItems.getOrDefault(shipmentId, List.of());
  }

  @Override
  public OutboundShipmentItemInfo addOutboundShipmentItem(
      Long shipmentId, CreateOutboundShipmentItemCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    OutboundShipmentItemInfo item =
        OutboundShipmentItemInfo.builder()
            .id(id)
            .salesOrderItemId(command.salesOrderItemId())
            .productId(1L)
            .productCode("PRD001")
            .productName("상품")
            .lotId(command.lotId())
            .lotNumber("LOT001")
            .quantity(command.quantity())
            .unit("EA")
            .baseQuantity(command.quantity())
            .notes(command.notes())
            .build();
    shipmentItems.computeIfAbsent(shipmentId, k -> new ArrayList<>()).add(item);
    return item;
  }

  @Override
  public OutboundShipmentItemInfo updateOutboundShipmentItem(
      Long shipmentId,
      Long itemId,
      UpdateOutboundShipmentItemCommand command,
      ServiceContext context) {
    List<OutboundShipmentItemInfo> items = shipmentItems.get(shipmentId);
    if (items == null) return null;
    for (int i = 0; i < items.size(); i++) {
      OutboundShipmentItemInfo item = items.get(i);
      if (item.id().equals(itemId)) {
        OutboundShipmentItemInfo updated =
            OutboundShipmentItemInfo.builder()
                .id(itemId)
                .salesOrderItemId(item.salesOrderItemId())
                .productId(item.productId())
                .productCode(item.productCode())
                .productName(item.productName())
                .lotId(item.lotId())
                .lotNumber(item.lotNumber())
                .quantity(command.quantity() != null ? command.quantity() : item.quantity())
                .unit(item.unit())
                .baseQuantity(command.quantity() != null ? command.quantity() : item.baseQuantity())
                .notes(command.notes() != null ? command.notes() : item.notes())
                .build();
        items.set(i, updated);
        return updated;
      }
    }
    return null;
  }

  @Override
  public void deleteOutboundShipmentItem(Long shipmentId, Long itemId, ServiceContext context) {
    List<OutboundShipmentItemInfo> items = shipmentItems.get(shipmentId);
    if (items != null) {
      items.removeIf(i -> i.id().equals(itemId));
    }
  }
}
