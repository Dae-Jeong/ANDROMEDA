package me.daejeong.andromeda.api.service.inventory.mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.inventory.CreateStockLevelRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateStockLevelRequest;
import me.daejeong.andromeda.api.dto.response.inventory.StockLevelHistoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.StockLevelResponse;
import me.daejeong.andromeda.api.dto.search.StockLevelSearchCriteria;
import me.daejeong.andromeda.api.service.inventory.StockLevelService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockStockLevelService implements StockLevelService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, StockLevelResponse> stockLevels = new ConcurrentHashMap<>();

  public MockStockLevelService() {
    initMockData();
  }

  private void initMockData() {
    stockLevels.put(
        1L,
        StockLevelResponse.builder()
            .id(1L)
            .productId(1L)
            .productCode("PRD001")
            .productName("노트북 A")
            .locationId(1L)
            .locationCode("A-01-01")
            .minQuantity(BigDecimal.valueOf(10))
            .maxQuantity(BigDecimal.valueOf(100))
            .reorderPoint(BigDecimal.valueOf(50))
            .reorderQuantity(BigDecimal.valueOf(20))
            .replenishmentStrategy("SAFETY_STOCK")
            .currentQuantity(BigDecimal.valueOf(40))
            .currentAvailableQuantity(BigDecimal.valueOf(35))
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(30))
            .createdBy(1L)
            .build());

    stockLevels.put(
        2L,
        StockLevelResponse.builder()
            .id(2L)
            .productId(2L)
            .productCode("PRD002")
            .productName("마우스 B")
            .locationId(1L)
            .locationCode("A-01-01")
            .minQuantity(BigDecimal.valueOf(50))
            .maxQuantity(BigDecimal.valueOf(500))
            .reorderPoint(BigDecimal.valueOf(200))
            .reorderQuantity(BigDecimal.valueOf(100))
            .replenishmentStrategy("DEMAND_BASED")
            .currentQuantity(BigDecimal.valueOf(180))
            .currentAvailableQuantity(BigDecimal.valueOf(170))
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(20))
            .createdBy(1L)
            .build());

    stockLevels.put(
        3L,
        StockLevelResponse.builder()
            .id(3L)
            .productId(3L)
            .productCode("PRD003")
            .productName("키보드 C")
            .locationId(2L)
            .locationCode("A-01-02")
            .minQuantity(BigDecimal.valueOf(30))
            .maxQuantity(BigDecimal.valueOf(300))
            .reorderPoint(BigDecimal.valueOf(100))
            .reorderQuantity(BigDecimal.valueOf(50))
            .replenishmentStrategy("FIXED")
            .currentQuantity(BigDecimal.valueOf(95))
            .currentAvailableQuantity(BigDecimal.valueOf(90))
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(10))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<StockLevelResponse> getStockLevels(
      StockLevelSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(stockLevels.values());
  }

  @Override
  public StockLevelResponse getStockLevel(Long id, RequestContext context) {
    return stockLevels.get(id);
  }

  @Override
  public StockLevelResponse createStockLevel(
      CreateStockLevelRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    StockLevelResponse stockLevel =
        StockLevelResponse.builder()
            .id(id)
            .productId(request.productId())
            .productCode("PRD" + request.productId())
            .productName("상품")
            .locationId(request.locationId())
            .locationCode("LOC" + request.locationId())
            .minQuantity(request.minQuantity())
            .maxQuantity(request.maxQuantity())
            .reorderPoint(request.reorderPoint())
            .reorderQuantity(request.reorderQuantity())
            .replenishmentStrategy(request.replenishmentStrategy())
            .currentQuantity(BigDecimal.ZERO)
            .currentAvailableQuantity(BigDecimal.ZERO)
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    stockLevels.put(id, stockLevel);
    return stockLevel;
  }

  @Override
  public StockLevelResponse updateStockLevel(
      Long id, UpdateStockLevelRequest request, RequestContext context) {
    StockLevelResponse existing = stockLevels.get(id);
    if (existing == null) return null;

    StockLevelResponse updated =
        StockLevelResponse.builder()
            .id(id)
            .productId(existing.productId())
            .productCode(existing.productCode())
            .productName(existing.productName())
            .locationId(existing.locationId())
            .locationCode(existing.locationCode())
            .minQuantity(
                request.minQuantity() != null ? request.minQuantity() : existing.minQuantity())
            .maxQuantity(
                request.maxQuantity() != null ? request.maxQuantity() : existing.maxQuantity())
            .reorderPoint(
                request.reorderPoint() != null ? request.reorderPoint() : existing.reorderPoint())
            .reorderQuantity(
                request.reorderQuantity() != null
                    ? request.reorderQuantity()
                    : existing.reorderQuantity())
            .replenishmentStrategy(
                request.replenishmentStrategy() != null
                    ? request.replenishmentStrategy()
                    : existing.replenishmentStrategy())
            .currentQuantity(existing.currentQuantity())
            .currentAvailableQuantity(existing.currentAvailableQuantity())
            .active(request.active() != null ? request.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    stockLevels.put(id, updated);
    return updated;
  }

  @Override
  public void deleteStockLevel(Long id, RequestContext context) {
    stockLevels.remove(id);
  }

  @Override
  public List<StockLevelHistoryResponse> getStockLevelHistory(
      Long id, CursorPageRequest page, RequestContext context) {
    return List.of(
        StockLevelHistoryResponse.builder()
            .id(1L)
            .stockLevelId(id)
            .changedField("minQuantity")
            .previousValue(BigDecimal.valueOf(5))
            .newValue(BigDecimal.valueOf(10))
            .reason("안전재고 상향 조정")
            .changedAt(LocalDateTime.now().minusDays(1))
            .changedBy(1L)
            .changedByName("admin")
            .build(),
        StockLevelHistoryResponse.builder()
            .id(2L)
            .stockLevelId(id)
            .changedField("reorderPoint")
            .previousValue(BigDecimal.valueOf(30))
            .newValue(BigDecimal.valueOf(50))
            .reason("발주점 조정")
            .changedAt(LocalDateTime.now().minusHours(6))
            .changedBy(1L)
            .changedByName("admin")
            .build());
  }

  @Override
  public List<StockLevelResponse> getReorderNeededStockLevels(
      CursorPageRequest page, RequestContext context) {
    // 현재 수량이 발주점 이하인 항목 반환
    return stockLevels.values().stream()
        .filter(
            sl ->
                sl.currentQuantity() != null
                    && sl.reorderPoint() != null
                    && sl.currentQuantity().compareTo(sl.reorderPoint()) <= 0)
        .toList();
  }
}
