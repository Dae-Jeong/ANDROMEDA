package me.daejeong.andromeda.api.service.inbound.mock;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.inbound.*;
import me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptResponse;
import me.daejeong.andromeda.api.dto.search.InboundReceiptSearchCriteria;
import me.daejeong.andromeda.api.service.inbound.InboundReceiptService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockInboundReceiptService implements InboundReceiptService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, InboundReceiptResponse> receipts = new ConcurrentHashMap<>();

  public MockInboundReceiptService() {
    initMockData();
  }

  private void initMockData() {
    receipts.put(
        1L,
        InboundReceiptResponse.builder()
            .id(1L)
            .receiptNumber("IR-2024-0001")
            .purchaseOrderId(1L)
            .purchaseOrderNumber("PO-2024-0001")
            .supplierId(1L)
            .supplierCode("SUP001")
            .supplierName("삼성전자")
            .status("INSPECTED")
            .receivedDate(LocalDate.now())
            .notes("정상 입고")
            .items(List.of())
            .inspectedBy(1L)
            .inspectedByName("admin")
            .inspectedAt(LocalDateTime.now().minusHours(2))
            .createdAt(LocalDateTime.now().minusDays(2))
            .createdBy(1L)
            .createdByName("admin")
            .updatedAt(LocalDateTime.now().minusHours(2))
            .updatedBy(1L)
            .build());

    receipts.put(
        2L,
        InboundReceiptResponse.builder()
            .id(2L)
            .receiptNumber("IR-2024-0002")
            .purchaseOrderId(2L)
            .purchaseOrderNumber("PO-2024-0002")
            .supplierId(2L)
            .supplierCode("SUP002")
            .supplierName("LG전자")
            .status("COMPLETED")
            .receivedDate(LocalDate.now().minusDays(1))
            .notes("완료")
            .items(List.of())
            .inspectedBy(2L)
            .inspectedByName("manager")
            .inspectedAt(LocalDateTime.now().minusDays(4))
            .createdAt(LocalDateTime.now().minusDays(5))
            .createdBy(2L)
            .createdByName("manager")
            .updatedAt(LocalDateTime.now().minusDays(4))
            .updatedBy(2L)
            .build());
  }

  @Override
  public List<InboundReceiptResponse> getInboundReceipts(
      InboundReceiptSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(receipts.values());
  }

  @Override
  public InboundReceiptResponse getInboundReceipt(Long id, RequestContext context) {
    return receipts.get(id);
  }

  @Override
  public InboundReceiptResponse createInboundReceipt(
      CreateInboundReceiptRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    InboundReceiptResponse receipt =
        InboundReceiptResponse.builder()
            .id(id)
            .receiptNumber("IR-2024-" + String.format("%04d", id))
            .purchaseOrderId(request.purchaseOrderId())
            .purchaseOrderNumber(
                request.purchaseOrderId() != null
                    ? "PO-2024-" + String.format("%04d", request.purchaseOrderId())
                    : null)
            .supplierId(request.supplierId())
            .supplierCode(request.supplierId() != null ? "SUP" + request.supplierId() : null)
            .supplierName(request.supplierId() != null ? "공급사" : null)
            .status("PENDING")
            .receivedDate(request.receivedDate())
            .notes(request.notes())
            .items(List.of())
            .inspectedBy(null)
            .inspectedByName(null)
            .inspectedAt(null)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .createdByName(context.username())
            .updatedAt(null)
            .updatedBy(null)
            .build();
    receipts.put(id, receipt);
    return receipt;
  }

  @Override
  public InboundReceiptResponse updateInboundReceipt(
      Long id, UpdateInboundReceiptRequest request, RequestContext context) {
    InboundReceiptResponse existing = receipts.get(id);
    if (existing == null) return null;

    InboundReceiptResponse updated =
        InboundReceiptResponse.builder()
            .id(id)
            .receiptNumber(existing.receiptNumber())
            .purchaseOrderId(existing.purchaseOrderId())
            .purchaseOrderNumber(existing.purchaseOrderNumber())
            .supplierId(existing.supplierId())
            .supplierCode(existing.supplierCode())
            .supplierName(existing.supplierName())
            .status(existing.status())
            .receivedDate(
                request.receivedDate() != null ? request.receivedDate() : existing.receivedDate())
            .notes(request.notes() != null ? request.notes() : existing.notes())
            .items(existing.items())
            .inspectedBy(existing.inspectedBy())
            .inspectedByName(existing.inspectedByName())
            .inspectedAt(existing.inspectedAt())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .createdByName(existing.createdByName())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    receipts.put(id, updated);
    return updated;
  }

  @Override
  public void deleteInboundReceipt(Long id, RequestContext context) {
    receipts.remove(id);
  }

  @Override
  public InboundReceiptResponse inspectInboundReceipt(
      Long id, InspectInboundReceiptRequest request, RequestContext context) {
    InboundReceiptResponse existing = receipts.get(id);
    if (existing == null) return null;

    InboundReceiptResponse updated =
        InboundReceiptResponse.builder()
            .id(id)
            .receiptNumber(existing.receiptNumber())
            .purchaseOrderId(existing.purchaseOrderId())
            .purchaseOrderNumber(existing.purchaseOrderNumber())
            .supplierId(existing.supplierId())
            .supplierCode(existing.supplierCode())
            .supplierName(existing.supplierName())
            .status("INSPECTED")
            .receivedDate(existing.receivedDate())
            .notes(existing.notes())
            .items(existing.items())
            .inspectedBy(context.userId())
            .inspectedByName(context.username())
            .inspectedAt(LocalDateTime.now())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .createdByName(existing.createdByName())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    receipts.put(id, updated);
    return updated;
  }

  @Override
  public InboundReceiptResponse completeInboundReceipt(
      Long id, CompleteInboundReceiptRequest request, RequestContext context) {
    InboundReceiptResponse existing = receipts.get(id);
    if (existing == null) return null;

    InboundReceiptResponse updated =
        InboundReceiptResponse.builder()
            .id(id)
            .receiptNumber(existing.receiptNumber())
            .purchaseOrderId(existing.purchaseOrderId())
            .purchaseOrderNumber(existing.purchaseOrderNumber())
            .supplierId(existing.supplierId())
            .supplierCode(existing.supplierCode())
            .supplierName(existing.supplierName())
            .status("COMPLETED")
            .receivedDate(existing.receivedDate())
            .notes(existing.notes())
            .items(existing.items())
            .inspectedBy(existing.inspectedBy())
            .inspectedByName(existing.inspectedByName())
            .inspectedAt(existing.inspectedAt())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .createdByName(existing.createdByName())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    receipts.put(id, updated);
    return updated;
  }

  @Override
  public List<InboundReceiptResponse> getPendingInspection(
      CursorPageRequest page, RequestContext context) {
    return receipts.values().stream().filter(r -> "PENDING".equals(r.status())).toList();
  }
}
