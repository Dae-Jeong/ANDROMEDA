package me.daejeong.andromeda.api.mock.purchase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptInfo;
import me.daejeong.andromeda.common.dto.purchase.ApprovePurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.CancelPurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.CreatePurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderInfo;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderSearchCondition;
import me.daejeong.andromeda.common.dto.purchase.RejectPurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.UpdatePurchaseOrderCommand;
import me.daejeong.andromeda.common.service.purchase.PurchaseOrderService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockPurchaseOrderService implements PurchaseOrderService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, PurchaseOrderInfo> orders = new ConcurrentHashMap<>();

  public MockPurchaseOrderService() {
    initMockData();
  }

  private void initMockData() {
    orders.put(
        1L,
        PurchaseOrderInfo.builder()
            .id(1L)
            .orderNumber("PO-2024-0001")
            .supplierId(1L)
            .supplierCode("SUP001")
            .supplierName("삼성전자")
            .status("PENDING")
            .expectedDeliveryDate(LocalDate.now().plusDays(7))
            .actualDeliveryDate(null)
            .totalAmount(BigDecimal.valueOf(5000000))
            .notes("긴급 발주")
            .items(List.of())
            .approvedBy(null)
            .approvedByName(null)
            .approvedAt(null)
            .createdAt(LocalDateTime.now().minusDays(5))
            .createdBy(1L)
            .createdByName("admin")
            .updatedAt(null)
            .updatedBy(null)
            .build());

    orders.put(
        2L,
        PurchaseOrderInfo.builder()
            .id(2L)
            .orderNumber("PO-2024-0002")
            .supplierId(2L)
            .supplierCode("SUP002")
            .supplierName("LG전자")
            .status("APPROVED")
            .expectedDeliveryDate(LocalDate.now().plusDays(14))
            .actualDeliveryDate(null)
            .totalAmount(BigDecimal.valueOf(3000000))
            .notes("빠른 배송 요청")
            .items(List.of())
            .approvedBy(2L)
            .approvedByName("manager")
            .approvedAt(LocalDateTime.now().minusDays(2))
            .createdAt(LocalDateTime.now().minusDays(3))
            .createdBy(2L)
            .createdByName("manager")
            .updatedAt(LocalDateTime.now().minusDays(2))
            .updatedBy(2L)
            .build());
  }

  @Override
  public List<PurchaseOrderInfo> getPurchaseOrders(
      PurchaseOrderSearchCondition condition, PageRequest page, ServiceContext context) {
    return new ArrayList<>(orders.values());
  }

  @Override
  public PurchaseOrderInfo getPurchaseOrder(Long id, ServiceContext context) {
    return orders.get(id);
  }

  @Override
  public PurchaseOrderInfo createPurchaseOrder(
      CreatePurchaseOrderCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    var order =
        PurchaseOrderInfo.builder()
            .id(id)
            .orderNumber("PO-2024-" + String.format("%04d", id))
            .supplierId(command.supplierId())
            .supplierCode("SUP" + command.supplierId())
            .supplierName("공급사")
            .status("PENDING")
            .expectedDeliveryDate(command.expectedDeliveryDate())
            .actualDeliveryDate(null)
            .totalAmount(BigDecimal.ZERO)
            .notes(command.notes())
            .items(List.of())
            .approvedBy(null)
            .approvedByName(null)
            .approvedAt(null)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .createdByName("사용자")
            .updatedAt(null)
            .updatedBy(null)
            .build();
    orders.put(id, order);
    return order;
  }

  @Override
  public PurchaseOrderInfo updatePurchaseOrder(
      Long id, UpdatePurchaseOrderCommand command, ServiceContext context) {
    var existing = orders.get(id);
    if (existing == null) return null;

    var updated =
        PurchaseOrderInfo.builder()
            .id(id)
            .orderNumber(existing.orderNumber())
            .supplierId(command.supplierId() != null ? command.supplierId() : existing.supplierId())
            .supplierCode(existing.supplierCode())
            .supplierName(existing.supplierName())
            .status(existing.status())
            .expectedDeliveryDate(
                command.expectedDeliveryDate() != null
                    ? command.expectedDeliveryDate()
                    : existing.expectedDeliveryDate())
            .actualDeliveryDate(existing.actualDeliveryDate())
            .totalAmount(existing.totalAmount())
            .notes(command.notes() != null ? command.notes() : existing.notes())
            .items(existing.items())
            .approvedBy(existing.approvedBy())
            .approvedByName(existing.approvedByName())
            .approvedAt(existing.approvedAt())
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
  public void deletePurchaseOrder(Long id, ServiceContext context) {
    orders.remove(id);
  }

  @Override
  public PurchaseOrderInfo approvePurchaseOrder(
      Long id, ApprovePurchaseOrderCommand command, ServiceContext context) {
    var existing = orders.get(id);
    if (existing == null) return null;

    var updated =
        PurchaseOrderInfo.builder()
            .id(id)
            .orderNumber(existing.orderNumber())
            .supplierId(existing.supplierId())
            .supplierCode(existing.supplierCode())
            .supplierName(existing.supplierName())
            .status("APPROVED")
            .expectedDeliveryDate(existing.expectedDeliveryDate())
            .actualDeliveryDate(existing.actualDeliveryDate())
            .totalAmount(existing.totalAmount())
            .notes(existing.notes())
            .items(existing.items())
            .approvedBy(context.userId())
            .approvedByName("승인자")
            .approvedAt(LocalDateTime.now())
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
  public PurchaseOrderInfo rejectPurchaseOrder(
      Long id, RejectPurchaseOrderCommand command, ServiceContext context) {
    var existing = orders.get(id);
    if (existing == null) return null;

    var updated =
        PurchaseOrderInfo.builder()
            .id(id)
            .orderNumber(existing.orderNumber())
            .supplierId(existing.supplierId())
            .supplierCode(existing.supplierCode())
            .supplierName(existing.supplierName())
            .status("REJECTED")
            .expectedDeliveryDate(existing.expectedDeliveryDate())
            .actualDeliveryDate(existing.actualDeliveryDate())
            .totalAmount(existing.totalAmount())
            .notes(existing.notes())
            .items(existing.items())
            .approvedBy(context.userId())
            .approvedByName("반려자")
            .approvedAt(LocalDateTime.now())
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
  public PurchaseOrderInfo cancelPurchaseOrder(
      Long id, CancelPurchaseOrderCommand command, ServiceContext context) {
    var existing = orders.get(id);
    if (existing == null) return null;

    var updated =
        PurchaseOrderInfo.builder()
            .id(id)
            .orderNumber(existing.orderNumber())
            .supplierId(existing.supplierId())
            .supplierCode(existing.supplierCode())
            .supplierName(existing.supplierName())
            .status("CANCELLED")
            .expectedDeliveryDate(existing.expectedDeliveryDate())
            .actualDeliveryDate(existing.actualDeliveryDate())
            .totalAmount(existing.totalAmount())
            .notes(existing.notes())
            .items(existing.items())
            .approvedBy(existing.approvedBy())
            .approvedByName(existing.approvedByName())
            .approvedAt(existing.approvedAt())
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
  public List<InboundReceiptInfo> getInboundReceipts(
      Long purchaseOrderId, PageRequest page, ServiceContext context) {
    // Mock: 빈 목록 반환 (실제 구현에서는 InboundReceiptService를 통해 조회)
    return List.of();
  }
}
