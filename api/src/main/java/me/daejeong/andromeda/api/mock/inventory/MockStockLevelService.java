package me.daejeong.andromeda.api.mock.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.inventory.CreateStockLevelCommand;
import me.daejeong.andromeda.common.dto.inventory.StockLevelHistoryInfo;
import me.daejeong.andromeda.common.dto.inventory.StockLevelInfo;
import me.daejeong.andromeda.common.dto.inventory.StockLevelSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateStockLevelCommand;
import me.daejeong.andromeda.common.service.inventory.StockLevelService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockStockLevelService implements StockLevelService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, StockLevelInfo> stockLevels = new ConcurrentHashMap<>();

  public MockStockLevelService() {
    initMockData();
  }

  private void initMockData() {
    stockLevels.put(
        1L,
        StockLevelInfo.builder()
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
        StockLevelInfo.builder()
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
        StockLevelInfo.builder()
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
  public List<StockLevelInfo> getStockLevels(
      StockLevelSearchCondition condition, PageRequest page, ServiceContext context) {
    return new ArrayList<>(stockLevels.values());
  }

  @Override
  public StockLevelInfo getStockLevel(Long id, ServiceContext context) {
    return stockLevels.get(id);
  }

  @Override
  public StockLevelInfo createStockLevel(CreateStockLevelCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    StockLevelInfo stockLevel =
        StockLevelInfo.builder()
            .id(id)
            .productId(command.productId())
            .productCode("PRD" + command.productId())
            .productName("상품")
            .locationId(command.locationId())
            .locationCode("LOC" + command.locationId())
            .minQuantity(command.minQuantity())
            .maxQuantity(command.maxQuantity())
            .reorderPoint(command.reorderPoint())
            .reorderQuantity(command.reorderQuantity())
            .replenishmentStrategy(command.replenishmentStrategy())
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
  public StockLevelInfo updateStockLevel(
      Long id, UpdateStockLevelCommand command, ServiceContext context) {
    StockLevelInfo existing = stockLevels.get(id);
    if (existing == null) return null;

    StockLevelInfo updated =
        StockLevelInfo.builder()
            .id(id)
            .productId(existing.productId())
            .productCode(existing.productCode())
            .productName(existing.productName())
            .locationId(existing.locationId())
            .locationCode(existing.locationCode())
            .minQuantity(
                command.minQuantity() != null ? command.minQuantity() : existing.minQuantity())
            .maxQuantity(
                command.maxQuantity() != null ? command.maxQuantity() : existing.maxQuantity())
            .reorderPoint(
                command.reorderPoint() != null ? command.reorderPoint() : existing.reorderPoint())
            .reorderQuantity(
                command.reorderQuantity() != null
                    ? command.reorderQuantity()
                    : existing.reorderQuantity())
            .replenishmentStrategy(
                command.replenishmentStrategy() != null
                    ? command.replenishmentStrategy()
                    : existing.replenishmentStrategy())
            .currentQuantity(existing.currentQuantity())
            .currentAvailableQuantity(existing.currentAvailableQuantity())
            .active(command.active() != null ? command.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    stockLevels.put(id, updated);
    return updated;
  }

  @Override
  public void deleteStockLevel(Long id, ServiceContext context) {
    stockLevels.remove(id);
  }

  @Override
  public List<StockLevelHistoryInfo> getStockLevelHistory(
      Long id, PageRequest page, ServiceContext context) {
    return List.of(
        StockLevelHistoryInfo.builder()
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
        StockLevelHistoryInfo.builder()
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
  public List<StockLevelInfo> getReorderNeededStockLevels(
      PageRequest page, ServiceContext context) {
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
