package me.daejeong.andromeda.api.mock.purchase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.purchase.ApprovePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.BulkApprovePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.GeneratePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderInfo;
import me.daejeong.andromeda.common.dto.purchase.PurchaseSuggestionInfo;
import me.daejeong.andromeda.common.dto.purchase.RejectPurchaseSuggestionCommand;
import me.daejeong.andromeda.common.service.purchase.PurchaseSuggestionService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockPurchaseSuggestionService implements PurchaseSuggestionService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final AtomicLong poIdGenerator = new AtomicLong(1000);
  private final Map<Long, PurchaseSuggestionInfo> suggestions = new ConcurrentHashMap<>();

  public MockPurchaseSuggestionService() {
    initMockData();
  }

  private void initMockData() {
    suggestions.put(
        1L,
        PurchaseSuggestionInfo.builder()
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
        PurchaseSuggestionInfo.builder()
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
  public List<PurchaseSuggestionInfo> getPurchaseSuggestions(
      PageRequest page, ServiceContext context) {
    return new ArrayList<>(suggestions.values());
  }

  @Override
  public PurchaseSuggestionInfo getPurchaseSuggestion(Long id, ServiceContext context) {
    return suggestions.get(id);
  }

  @Override
  public List<PurchaseSuggestionInfo> generatePurchaseSuggestions(
      GeneratePurchaseSuggestionCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    var suggestion =
        PurchaseSuggestionInfo.builder()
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
  public PurchaseOrderInfo approvePurchaseSuggestion(
      Long id, ApprovePurchaseSuggestionCommand command, ServiceContext context) {
    var suggestion = suggestions.get(id);
    Long poId = poIdGenerator.incrementAndGet();

    if (suggestion != null) {
      var updated =
          PurchaseSuggestionInfo.builder()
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
              .processedByName("처리자")
              .build();
      suggestions.put(id, updated);
    }

    return PurchaseOrderInfo.builder()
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
        .createdByName("사용자")
        .updatedAt(null)
        .updatedBy(null)
        .build();
  }

  @Override
  public PurchaseSuggestionInfo rejectPurchaseSuggestion(
      Long id, RejectPurchaseSuggestionCommand command, ServiceContext context) {
    var existing = suggestions.get(id);
    if (existing == null) return null;

    var updated =
        PurchaseSuggestionInfo.builder()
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
            .decisionReason(command.rejectionReason())
            .purchaseOrderId(null)
            .suggestedAt(existing.suggestedAt())
            .processedAt(LocalDateTime.now())
            .processedBy(context.userId())
            .processedByName("처리자")
            .build();
    suggestions.put(id, updated);
    return updated;
  }

  @Override
  public List<PurchaseOrderInfo> bulkApprovePurchaseSuggestions(
      BulkApprovePurchaseSuggestionCommand command, ServiceContext context) {
    var approveCommand =
        ApprovePurchaseSuggestionCommand.builder().approvalNotes(command.approvalNotes()).build();
    return command.suggestionIds().stream()
        .map(id -> approvePurchaseSuggestion(id, approveCommand, context))
        .toList();
  }
}
