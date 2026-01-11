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
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseSuggestionResponse;
import me.daejeong.andromeda.api.service.purchase.PurchaseSuggestionService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockPurchaseSuggestionService implements PurchaseSuggestionService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final AtomicLong poIdGenerator = new AtomicLong(1000);
  private final Map<Long, PurchaseSuggestionResponse> suggestions = new ConcurrentHashMap<>();

  public MockPurchaseSuggestionService() {
    initMockData();
  }

  private void initMockData() {
    suggestions.put(
        1L,
        PurchaseSuggestionResponse.builder()
            .id(1L)
            .productId(1L)
            .productCode("PRD001")
            .productName("노트북 A")
            .supplierId(1L)
            .supplierName("삼성전자")
            .currentQuantity(BigDecimal.valueOf(40))
            .reorderPoint(BigDecimal.valueOf(50))
            .suggestedQuantity(BigDecimal.valueOf(30))
            .suggestedUnit("EA")
            .estimatedUnitPrice(BigDecimal.valueOf(1000000))
            .estimatedTotalAmount(BigDecimal.valueOf(30000000))
            .replenishmentStrategy("SAFETY_STOCK")
            .status("PENDING")
            .decisionReason(null)
            .purchaseOrderId(null)
            .suggestedAt(LocalDateTime.now())
            .processedAt(null)
            .processedBy(null)
            .processedByName(null)
            .build());

    suggestions.put(
        2L,
        PurchaseSuggestionResponse.builder()
            .id(2L)
            .productId(2L)
            .productCode("PRD002")
            .productName("마우스 B")
            .supplierId(2L)
            .supplierName("LG전자")
            .currentQuantity(BigDecimal.valueOf(180))
            .reorderPoint(BigDecimal.valueOf(200))
            .suggestedQuantity(BigDecimal.valueOf(150))
            .suggestedUnit("EA")
            .estimatedUnitPrice(BigDecimal.valueOf(20000))
            .estimatedTotalAmount(BigDecimal.valueOf(3000000))
            .replenishmentStrategy("DEMAND_BASED")
            .status("PENDING")
            .decisionReason(null)
            .purchaseOrderId(null)
            .suggestedAt(LocalDateTime.now())
            .processedAt(null)
            .processedBy(null)
            .processedByName(null)
            .build());
  }

  @Override
  public List<PurchaseSuggestionResponse> getPurchaseSuggestions(
      CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(suggestions.values());
  }

  @Override
  public PurchaseSuggestionResponse getPurchaseSuggestion(Long id, RequestContext context) {
    return suggestions.get(id);
  }

  @Override
  public List<PurchaseSuggestionResponse> generatePurchaseSuggestions(
      GeneratePurchaseSuggestionRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    PurchaseSuggestionResponse suggestion =
        PurchaseSuggestionResponse.builder()
            .id(id)
            .productId(1L)
            .productCode("PRD001")
            .productName("노트북 A")
            .supplierId(1L)
            .supplierName("삼성전자")
            .currentQuantity(BigDecimal.valueOf(40))
            .reorderPoint(BigDecimal.valueOf(50))
            .suggestedQuantity(BigDecimal.valueOf(30))
            .suggestedUnit("EA")
            .estimatedUnitPrice(BigDecimal.valueOf(1000000))
            .estimatedTotalAmount(BigDecimal.valueOf(30000000))
            .replenishmentStrategy("SAFETY_STOCK")
            .status("PENDING")
            .decisionReason(null)
            .purchaseOrderId(null)
            .suggestedAt(LocalDateTime.now())
            .processedAt(null)
            .processedBy(null)
            .processedByName(null)
            .build();
    suggestions.put(id, suggestion);
    return List.of(suggestion);
  }

  @Override
  public PurchaseOrderResponse approvePurchaseSuggestion(
      Long id, ApprovePurchaseSuggestionRequest request, RequestContext context) {
    PurchaseSuggestionResponse suggestion = suggestions.get(id);
    Long poId = poIdGenerator.incrementAndGet();

    if (suggestion != null) {
      PurchaseSuggestionResponse updated =
          PurchaseSuggestionResponse.builder()
              .id(id)
              .productId(suggestion.productId())
              .productCode(suggestion.productCode())
              .productName(suggestion.productName())
              .supplierId(suggestion.supplierId())
              .supplierName(suggestion.supplierName())
              .currentQuantity(suggestion.currentQuantity())
              .reorderPoint(suggestion.reorderPoint())
              .suggestedQuantity(suggestion.suggestedQuantity())
              .suggestedUnit(suggestion.suggestedUnit())
              .estimatedUnitPrice(suggestion.estimatedUnitPrice())
              .estimatedTotalAmount(suggestion.estimatedTotalAmount())
              .replenishmentStrategy(suggestion.replenishmentStrategy())
              .status("APPROVED")
              .decisionReason(null)
              .purchaseOrderId(poId)
              .suggestedAt(suggestion.suggestedAt())
              .processedAt(LocalDateTime.now())
              .processedBy(context.userId())
              .processedByName(context.username())
              .build();
      suggestions.put(id, updated);
    }

    return PurchaseOrderResponse.builder()
        .id(poId)
        .orderNumber("PO-2024-" + String.format("%04d", poId))
        .supplierId(suggestion != null ? suggestion.supplierId() : 1L)
        .supplierCode("SUP" + (suggestion != null ? suggestion.supplierId() : 1L))
        .supplierName(suggestion != null ? suggestion.supplierName() : "공급사")
        .status("PENDING")
        .expectedDeliveryDate(LocalDate.now().plusDays(7))
        .actualDeliveryDate(null)
        .totalAmount(suggestion != null ? suggestion.estimatedTotalAmount() : BigDecimal.ZERO)
        .notes("발주 제안에서 생성")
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
  }

  @Override
  public PurchaseSuggestionResponse rejectPurchaseSuggestion(
      Long id, RejectPurchaseSuggestionRequest request, RequestContext context) {
    PurchaseSuggestionResponse existing = suggestions.get(id);
    if (existing == null) return null;

    PurchaseSuggestionResponse updated =
        PurchaseSuggestionResponse.builder()
            .id(id)
            .productId(existing.productId())
            .productCode(existing.productCode())
            .productName(existing.productName())
            .supplierId(existing.supplierId())
            .supplierName(existing.supplierName())
            .currentQuantity(existing.currentQuantity())
            .reorderPoint(existing.reorderPoint())
            .suggestedQuantity(existing.suggestedQuantity())
            .suggestedUnit(existing.suggestedUnit())
            .estimatedUnitPrice(existing.estimatedUnitPrice())
            .estimatedTotalAmount(existing.estimatedTotalAmount())
            .replenishmentStrategy(existing.replenishmentStrategy())
            .status("REJECTED")
            .decisionReason(request.rejectionReason())
            .purchaseOrderId(null)
            .suggestedAt(existing.suggestedAt())
            .processedAt(LocalDateTime.now())
            .processedBy(context.userId())
            .processedByName(context.username())
            .build();
    suggestions.put(id, updated);
    return updated;
  }

  @Override
  public List<PurchaseOrderResponse> bulkApprovePurchaseSuggestions(
      BulkApprovePurchaseSuggestionRequest request, RequestContext context) {
    return request.suggestionIds().stream()
        .map(id -> approvePurchaseSuggestion(id, null, context))
        .toList();
  }
}
