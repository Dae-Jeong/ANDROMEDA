package me.daejeong.andromeda.api.service.purchase.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.purchase.*;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseOrderResponse;
import me.daejeong.andromeda.api.dto.search.PurchaseOrderSearchCriteria;
import me.daejeong.andromeda.api.service.purchase.PurchaseOrderService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockPurchaseOrderService implements PurchaseOrderService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, PurchaseOrderResponse> orders = new ConcurrentHashMap<>();

  public MockPurchaseOrderService() {
    initMockData();
  }

  private void initMockData() {
    orders.put(
        1L,
        PurchaseOrderResponse.builder()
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
        PurchaseOrderResponse.builder()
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
  public List<PurchaseOrderResponse> getPurchaseOrders(
      PurchaseOrderSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(orders.values());
  }

  @Override
  public PurchaseOrderResponse getPurchaseOrder(Long id, RequestContext context) {
    return orders.get(id);
  }

  @Override
  public PurchaseOrderResponse createPurchaseOrder(
      CreatePurchaseOrderRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    PurchaseOrderResponse order =
        PurchaseOrderResponse.builder()
            .id(id)
            .orderNumber("PO-2024-" + String.format("%04d", id))
            .supplierId(request.supplierId())
            .supplierCode("SUP" + request.supplierId())
            .supplierName("공급사")
            .status("PENDING")
            .expectedDeliveryDate(request.expectedDeliveryDate())
            .actualDeliveryDate(null)
            .totalAmount(BigDecimal.ZERO)
            .notes(request.notes())
            .items(List.of())
            .approvedBy(null)
            .approvedByName(null)
            .approvedAt(null)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .createdByName(context.username())
            .updatedAt(null)
            .updatedBy(null)
            .build();
    orders.put(id, order);
    return order;
  }

  @Override
  public PurchaseOrderResponse updatePurchaseOrder(
      Long id, UpdatePurchaseOrderRequest request, RequestContext context) {
    PurchaseOrderResponse existing = orders.get(id);
    if (existing == null) return null;

    PurchaseOrderResponse updated =
        PurchaseOrderResponse.builder()
            .id(id)
            .orderNumber(existing.orderNumber())
            .supplierId(request.supplierId() != null ? request.supplierId() : existing.supplierId())
            .supplierCode(existing.supplierCode())
            .supplierName(existing.supplierName())
            .status(existing.status())
            .expectedDeliveryDate(
                request.expectedDeliveryDate() != null
                    ? request.expectedDeliveryDate()
                    : existing.expectedDeliveryDate())
            .actualDeliveryDate(existing.actualDeliveryDate())
            .totalAmount(existing.totalAmount())
            .notes(request.notes() != null ? request.notes() : existing.notes())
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
  public void deletePurchaseOrder(Long id, RequestContext context) {
    orders.remove(id);
  }

  @Override
  public PurchaseOrderResponse approvePurchaseOrder(
      Long id, ApprovePurchaseOrderRequest request, RequestContext context) {
    PurchaseOrderResponse existing = orders.get(id);
    if (existing == null) return null;

    PurchaseOrderResponse updated =
        PurchaseOrderResponse.builder()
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
            .approvedByName(context.username())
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
  public PurchaseOrderResponse rejectPurchaseOrder(
      Long id, RejectPurchaseOrderRequest request, RequestContext context) {
    PurchaseOrderResponse existing = orders.get(id);
    if (existing == null) return null;

    PurchaseOrderResponse updated =
        PurchaseOrderResponse.builder()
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
            .approvedByName(context.username())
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
  public PurchaseOrderResponse cancelPurchaseOrder(
      Long id, CancelPurchaseOrderRequest request, RequestContext context) {
    PurchaseOrderResponse existing = orders.get(id);
    if (existing == null) return null;

    PurchaseOrderResponse updated =
        PurchaseOrderResponse.builder()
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
  public List<me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptResponse>
      getInboundReceipts(Long purchaseOrderId, CursorPageRequest page, RequestContext context) {
    // Mock: 빈 목록 반환 (실제 구현에서는 InboundReceiptService를 통해 조회)
    return List.of();
  }
}
