package me.daejeong.andromeda.api.mock.inbound;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.inbound.CompleteInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.CreateInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptInfo;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptSearchCondition;
import me.daejeong.andromeda.common.dto.inbound.InspectInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.UpdateInboundReceiptCommand;
import me.daejeong.andromeda.common.service.inbound.InboundReceiptService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockInboundReceiptService implements InboundReceiptService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, InboundReceiptInfo> receipts = new ConcurrentHashMap<>();

  public MockInboundReceiptService() {
    initMockData();
  }

  private void initMockData() {
    receipts.put(
        1L,
        InboundReceiptInfo.builder()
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
        InboundReceiptInfo.builder()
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
  public List<InboundReceiptInfo> getInboundReceipts(
      InboundReceiptSearchCondition condition, PageRequest page, ServiceContext context) {
    return new ArrayList<>(receipts.values());
  }

  @Override
  public InboundReceiptInfo getInboundReceipt(Long id, ServiceContext context) {
    return receipts.get(id);
  }

  @Override
  public InboundReceiptInfo createInboundReceipt(
      CreateInboundReceiptCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    var receipt =
        InboundReceiptInfo.builder()
            .id(id)
            .receiptNumber("IR-2024-" + String.format("%04d", id))
            .purchaseOrderId(command.purchaseOrderId())
            .purchaseOrderNumber(
                command.purchaseOrderId() != null
                    ? "PO-2024-" + String.format("%04d", command.purchaseOrderId())
                    : null)
            .supplierId(command.supplierId())
            .supplierCode(command.supplierId() != null ? "SUP" + command.supplierId() : null)
            .supplierName(command.supplierId() != null ? "공급사" : null)
            .status("PENDING")
            .receivedDate(command.receivedDate())
            .notes(command.notes())
            .items(List.of())
            .inspectedBy(null)
            .inspectedByName(null)
            .inspectedAt(null)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .createdByName("사용자")
            .updatedAt(null)
            .updatedBy(null)
            .build();
    receipts.put(id, receipt);
    return receipt;
  }

  @Override
  public InboundReceiptInfo updateInboundReceipt(
      Long id, UpdateInboundReceiptCommand command, ServiceContext context) {
    var existing = receipts.get(id);
    if (existing == null) return null;

    var updated =
        InboundReceiptInfo.builder()
            .id(id)
            .receiptNumber(existing.receiptNumber())
            .purchaseOrderId(existing.purchaseOrderId())
            .purchaseOrderNumber(existing.purchaseOrderNumber())
            .supplierId(existing.supplierId())
            .supplierCode(existing.supplierCode())
            .supplierName(existing.supplierName())
            .status(existing.status())
            .receivedDate(
                command.receivedDate() != null ? command.receivedDate() : existing.receivedDate())
            .notes(command.notes() != null ? command.notes() : existing.notes())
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
  public void deleteInboundReceipt(Long id, ServiceContext context) {
    receipts.remove(id);
  }

  @Override
  public InboundReceiptInfo inspectInboundReceipt(
      Long id, InspectInboundReceiptCommand command, ServiceContext context) {
    var existing = receipts.get(id);
    if (existing == null) return null;

    var updated =
        InboundReceiptInfo.builder()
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
            .inspectedByName("검수자")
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
  public InboundReceiptInfo completeInboundReceipt(
      Long id, CompleteInboundReceiptCommand command, ServiceContext context) {
    var existing = receipts.get(id);
    if (existing == null) return null;

    var updated =
        InboundReceiptInfo.builder()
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
  public List<InboundReceiptInfo> getPendingInspection(PageRequest page, ServiceContext context) {
    return receipts.values().stream().filter(r -> "PENDING".equals(r.status())).toList();
  }
}
