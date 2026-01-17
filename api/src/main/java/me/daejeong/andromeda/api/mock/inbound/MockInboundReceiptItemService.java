package me.daejeong.andromeda.api.mock.inbound;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.inbound.CreateInboundReceiptItemCommand;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptItemInfo;
import me.daejeong.andromeda.common.dto.inbound.InspectInboundReceiptItemCommand;
import me.daejeong.andromeda.common.dto.inbound.UpdateInboundReceiptItemCommand;
import me.daejeong.andromeda.common.service.inbound.InboundReceiptItemService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockInboundReceiptItemService implements InboundReceiptItemService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final AtomicLong lotIdGenerator = new AtomicLong(1000);
  private final Map<Long, List<InboundReceiptItemInfo>> receiptItems = new ConcurrentHashMap<>();

  public MockInboundReceiptItemService() {
    initMockData();
  }

  private void initMockData() {
    receiptItems.put(
        1L,
        new ArrayList<>(
            List.of(
                InboundReceiptItemInfo.builder()
                    .id(1L)
                    .purchaseOrderItemId(1L)
                    .productId(1L)
                    .productCode("PRD001")
                    .productName("노트북 A")
                    .receivedQuantity(BigDecimal.valueOf(10))
                    .unitSnapshot("EA")
                    .conversionRateSnapshot(BigDecimal.ONE)
                    .acceptedQuantity(BigDecimal.valueOf(10))
                    .rejectedQuantity(BigDecimal.ZERO)
                    .baseQuantity(BigDecimal.valueOf(10))
                    .lotId(1L)
                    .lotNumber("LOT-2024-001")
                    .manufactureDate(LocalDate.now().minusDays(30))
                    .expirationDate(LocalDate.now().plusDays(365))
                    .locationId(1L)
                    .locationCode("A-01-01")
                    .notes("검수 완료")
                    .build(),
                InboundReceiptItemInfo.builder()
                    .id(2L)
                    .purchaseOrderItemId(2L)
                    .productId(2L)
                    .productCode("PRD002")
                    .productName("마우스 B")
                    .receivedQuantity(BigDecimal.valueOf(50))
                    .unitSnapshot("EA")
                    .conversionRateSnapshot(BigDecimal.ONE)
                    .acceptedQuantity(BigDecimal.valueOf(48))
                    .rejectedQuantity(BigDecimal.valueOf(2))
                    .baseQuantity(BigDecimal.valueOf(48))
                    .lotId(2L)
                    .lotNumber("LOT-2024-002")
                    .manufactureDate(LocalDate.now().minusDays(20))
                    .expirationDate(LocalDate.now().plusDays(730))
                    .locationId(2L)
                    .locationCode("A-01-02")
                    .notes("불량 2개")
                    .build())));
  }

  @Override
  public List<InboundReceiptItemInfo> getInboundReceiptItems(
      Long receiptId, ServiceContext context) {
    return receiptItems.getOrDefault(receiptId, List.of());
  }

  @Override
  public InboundReceiptItemInfo addInboundReceiptItem(
      Long receiptId, CreateInboundReceiptItemCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    var item =
        InboundReceiptItemInfo.builder()
            .id(id)
            .purchaseOrderItemId(command.purchaseOrderItemId())
            .productId(command.productId())
            .productCode("PRD" + command.productId())
            .productName("상품")
            .receivedQuantity(command.receivedQuantity())
            .unitSnapshot(command.unit())
            .conversionRateSnapshot(BigDecimal.ONE)
            .acceptedQuantity(null)
            .rejectedQuantity(null)
            .baseQuantity(null)
            .lotId(null)
            .lotNumber(null)
            .manufactureDate(null)
            .expirationDate(null)
            .locationId(null)
            .locationCode(null)
            .notes(command.notes())
            .build();
    receiptItems.computeIfAbsent(receiptId, k -> new ArrayList<>()).add(item);
    return item;
  }

  @Override
  public InboundReceiptItemInfo updateInboundReceiptItem(
      Long receiptId,
      Long itemId,
      UpdateInboundReceiptItemCommand command,
      ServiceContext context) {
    List<InboundReceiptItemInfo> items = receiptItems.get(receiptId);
    if (items == null) return null;

    for (int i = 0; i < items.size(); i++) {
      var item = items.get(i);
      if (item.id().equals(itemId)) {
        var updated =
            InboundReceiptItemInfo.builder()
                .id(itemId)
                .purchaseOrderItemId(item.purchaseOrderItemId())
                .productId(item.productId())
                .productCode(item.productCode())
                .productName(item.productName())
                .receivedQuantity(
                    command.receivedQuantity() != null
                        ? command.receivedQuantity()
                        : item.receivedQuantity())
                .unitSnapshot(command.unit() != null ? command.unit() : item.unitSnapshot())
                .conversionRateSnapshot(item.conversionRateSnapshot())
                .acceptedQuantity(item.acceptedQuantity())
                .rejectedQuantity(item.rejectedQuantity())
                .baseQuantity(item.baseQuantity())
                .lotId(item.lotId())
                .lotNumber(item.lotNumber())
                .manufactureDate(item.manufactureDate())
                .expirationDate(item.expirationDate())
                .locationId(item.locationId())
                .locationCode(item.locationCode())
                .notes(command.notes() != null ? command.notes() : item.notes())
                .build();
        items.set(i, updated);
        return updated;
      }
    }
    return null;
  }

  @Override
  public void deleteInboundReceiptItem(Long receiptId, Long itemId, ServiceContext context) {
    List<InboundReceiptItemInfo> items = receiptItems.get(receiptId);
    if (items != null) {
      items.removeIf(i -> i.id().equals(itemId));
    }
  }

  @Override
  public InboundReceiptItemInfo inspectInboundReceiptItem(
      Long receiptId,
      Long itemId,
      InspectInboundReceiptItemCommand command,
      ServiceContext context) {
    List<InboundReceiptItemInfo> items = receiptItems.get(receiptId);
    if (items == null) return null;

    for (int i = 0; i < items.size(); i++) {
      var item = items.get(i);
      if (item.id().equals(itemId)) {
        Long lotId = lotIdGenerator.incrementAndGet();
        BigDecimal baseQuantity =
            command
                .acceptedQuantity()
                .multiply(
                    item.conversionRateSnapshot() != null
                        ? item.conversionRateSnapshot()
                        : BigDecimal.ONE);

        var updated =
            InboundReceiptItemInfo.builder()
                .id(itemId)
                .purchaseOrderItemId(item.purchaseOrderItemId())
                .productId(item.productId())
                .productCode(item.productCode())
                .productName(item.productName())
                .receivedQuantity(item.receivedQuantity())
                .unitSnapshot(item.unitSnapshot())
                .conversionRateSnapshot(item.conversionRateSnapshot())
                .acceptedQuantity(command.acceptedQuantity())
                .rejectedQuantity(command.rejectedQuantity())
                .baseQuantity(baseQuantity)
                .lotId(lotId)
                .lotNumber(command.lotNumber() != null ? command.lotNumber() : "LOT-" + lotId)
                .manufactureDate(command.manufactureDate())
                .expirationDate(command.expirationDate())
                .locationId(command.locationId())
                .locationCode("LOC-" + command.locationId())
                .notes(command.notes() != null ? command.notes() : item.notes())
                .build();
        items.set(i, updated);
        return updated;
      }
    }
    return null;
  }
}
