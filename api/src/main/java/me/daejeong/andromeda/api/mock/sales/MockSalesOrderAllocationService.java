package me.daejeong.andromeda.api.mock.sales;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.sales.ReallocateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderAllocationInfo;
import me.daejeong.andromeda.common.service.sales.SalesOrderAllocationService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/** Mock 판매 주문 LOT 할당 서비스 */
@Service
@Profile("mock")
public class MockSalesOrderAllocationService implements SalesOrderAllocationService {

  private final AtomicLong idGenerator = new AtomicLong(1);
  private final Map<Long, SalesOrderAllocationInfo> allocations = new ConcurrentHashMap<>();

  @PostConstruct
  void init() {
    // 주문 1, 품목 1 - 2개 LOT에서 할당
    createMockAllocation(
        1L, // salesOrderItemId
        1L, // lotId
        "LOT-2024-0001",
        LocalDate.of(2024, 1, 15),
        LocalDate.of(2025, 1, 15),
        new BigDecimal("70"),
        1L,
        "LOC-A-01",
        true);

    createMockAllocation(
        1L, // salesOrderItemId
        2L, // lotId
        "LOT-2024-0002",
        LocalDate.of(2024, 2, 10),
        LocalDate.of(2025, 2, 10),
        new BigDecimal("30"),
        1L,
        "LOC-A-01",
        false);

    // 주문 1, 품목 2
    createMockAllocation(
        2L, // salesOrderItemId
        3L, // lotId
        "LOT-2024-0003",
        LocalDate.of(2024, 3, 1),
        LocalDate.of(2025, 3, 1),
        new BigDecimal("50"),
        2L,
        "LOC-B-01",
        false);

    // 주문 2, 품목 3
    createMockAllocation(
        3L, // salesOrderItemId
        1L, // lotId
        "LOT-2024-0001",
        LocalDate.of(2024, 1, 15),
        LocalDate.of(2025, 1, 15),
        new BigDecimal("20"),
        1L,
        "LOC-A-01",
        false);
  }

  private void createMockAllocation(
      Long salesOrderItemId,
      Long lotId,
      String lotNumber,
      LocalDate manufactureDate,
      LocalDate expirationDate,
      BigDecimal allocatedQuantity,
      Long locationId,
      String locationCode,
      Boolean picked) {
    Long id = idGenerator.getAndIncrement();
    SalesOrderAllocationInfo allocation =
        SalesOrderAllocationInfo.builder()
            .id(id)
            .salesOrderItemId(salesOrderItemId)
            .lotId(lotId)
            .lotNumber(lotNumber)
            .manufactureDate(manufactureDate)
            .expirationDate(expirationDate)
            .allocatedQuantity(allocatedQuantity)
            .locationId(locationId)
            .locationCode(locationCode)
            .picked(picked)
            .build();
    allocations.put(id, allocation);
  }

  @Override
  public List<SalesOrderAllocationInfo> getAllocationsBySalesOrder(Long salesOrderId) {
    // Mock: salesOrderId 1 -> salesOrderItemId 1, 2 / salesOrderId 2 -> salesOrderItemId 3
    List<Long> itemIds;
    if (salesOrderId == 1L) {
      itemIds = List.of(1L, 2L);
    } else if (salesOrderId == 2L) {
      itemIds = List.of(3L);
    } else {
      itemIds = List.of();
    }

    return allocations.values().stream()
        .filter(a -> itemIds.contains(a.salesOrderItemId()))
        .toList();
  }

  @Override
  public List<SalesOrderAllocationInfo> getAllocationsBySalesOrderItem(Long salesOrderItemId) {
    return allocations.values().stream()
        .filter(a -> a.salesOrderItemId().equals(salesOrderItemId))
        .toList();
  }

  @Override
  public List<SalesOrderAllocationInfo> reallocate(
      Long salesOrderItemId, ReallocateSalesOrderItemCommand command, ServiceContext context) {
    // Mock: 기존 할당 유지, 실제로는 재할당 로직 수행
    return getAllocationsBySalesOrderItem(salesOrderItemId);
  }
}
