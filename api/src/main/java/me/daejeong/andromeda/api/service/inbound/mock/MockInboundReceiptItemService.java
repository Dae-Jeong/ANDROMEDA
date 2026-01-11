package me.daejeong.andromeda.api.service.inbound.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.inbound.*;
import me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptItemResponse;
import me.daejeong.andromeda.api.service.inbound.InboundReceiptItemService;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockInboundReceiptItemService implements InboundReceiptItemService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final AtomicLong lotIdGenerator = new AtomicLong(1000);
  private final Map<Long, List<InboundReceiptItemResponse>> receiptItems =
      new ConcurrentHashMap<>();

  public MockInboundReceiptItemService() {
    initMockData();
  }

  private void initMockData() {
    receiptItems.put(
        1L,
        new ArrayList<>(
            List.of(
                InboundReceiptItemResponse.builder()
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
                InboundReceiptItemResponse.builder()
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
  public List<InboundReceiptItemResponse> getInboundReceiptItems(
      Long receiptId, RequestContext context) {
    return receiptItems.getOrDefault(receiptId, List.of());
  }

  @Override
  public InboundReceiptItemResponse addInboundReceiptItem(
      Long receiptId, CreateInboundReceiptItemRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    InboundReceiptItemResponse item =
        InboundReceiptItemResponse.builder()
            .id(id)
            .purchaseOrderItemId(request.purchaseOrderItemId())
            .productId(request.productId())
            .productCode("PRD" + request.productId())
            .productName("상품")
            .receivedQuantity(request.receivedQuantity())
            .unitSnapshot(request.unit())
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
            .notes(request.notes())
            .build();
    receiptItems.computeIfAbsent(receiptId, k -> new ArrayList<>()).add(item);
    return item;
  }

  @Override
  public InboundReceiptItemResponse updateInboundReceiptItem(
      Long receiptId,
      Long itemId,
      UpdateInboundReceiptItemRequest request,
      RequestContext context) {
    List<InboundReceiptItemResponse> items = receiptItems.get(receiptId);
    if (items == null) return null;

    for (int i = 0; i < items.size(); i++) {
      InboundReceiptItemResponse item = items.get(i);
      if (item.id().equals(itemId)) {
        InboundReceiptItemResponse updated =
            InboundReceiptItemResponse.builder()
                .id(itemId)
                .purchaseOrderItemId(item.purchaseOrderItemId())
                .productId(item.productId())
                .productCode(item.productCode())
                .productName(item.productName())
                .receivedQuantity(
                    request.receivedQuantity() != null
                        ? request.receivedQuantity()
                        : item.receivedQuantity())
                .unitSnapshot(request.unit() != null ? request.unit() : item.unitSnapshot())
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
                .notes(request.notes() != null ? request.notes() : item.notes())
                .build();
        items.set(i, updated);
        return updated;
      }
    }
    return null;
  }

  @Override
  public void deleteInboundReceiptItem(Long receiptId, Long itemId, RequestContext context) {
    List<InboundReceiptItemResponse> items = receiptItems.get(receiptId);
    if (items != null) {
      items.removeIf(i -> i.id().equals(itemId));
    }
  }

  @Override
  public InboundReceiptItemResponse inspectInboundReceiptItem(
      Long receiptId,
      Long itemId,
      InspectInboundReceiptItemRequest request,
      RequestContext context) {
    List<InboundReceiptItemResponse> items = receiptItems.get(receiptId);
    if (items == null) return null;

    for (int i = 0; i < items.size(); i++) {
      InboundReceiptItemResponse item = items.get(i);
      if (item.id().equals(itemId)) {
        Long lotId = lotIdGenerator.incrementAndGet();
        BigDecimal baseQuantity =
            request
                .acceptedQuantity()
                .multiply(
                    item.conversionRateSnapshot() != null
                        ? item.conversionRateSnapshot()
                        : BigDecimal.ONE);

        InboundReceiptItemResponse updated =
            InboundReceiptItemResponse.builder()
                .id(itemId)
                .purchaseOrderItemId(item.purchaseOrderItemId())
                .productId(item.productId())
                .productCode(item.productCode())
                .productName(item.productName())
                .receivedQuantity(item.receivedQuantity())
                .unitSnapshot(item.unitSnapshot())
                .conversionRateSnapshot(item.conversionRateSnapshot())
                .acceptedQuantity(request.acceptedQuantity())
                .rejectedQuantity(request.rejectedQuantity())
                .baseQuantity(baseQuantity)
                .lotId(lotId)
                .lotNumber(request.lotNumber() != null ? request.lotNumber() : "LOT-" + lotId)
                .manufactureDate(request.manufactureDate())
                .expirationDate(request.expirationDate())
                .locationId(request.locationId())
                .locationCode("LOC-" + request.locationId())
                .notes(request.notes() != null ? request.notes() : item.notes())
                .build();
        items.set(i, updated);
        return updated;
      }
    }
    return null;
  }
}
