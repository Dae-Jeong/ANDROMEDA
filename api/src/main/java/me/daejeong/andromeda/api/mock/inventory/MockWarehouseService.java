package me.daejeong.andromeda.api.mock.inventory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.inventory.CreateWarehouseCommand;
import me.daejeong.andromeda.common.dto.inventory.LocationInfo;
import me.daejeong.andromeda.common.dto.inventory.UpdateWarehouseCommand;
import me.daejeong.andromeda.common.dto.inventory.WarehouseInfo;
import me.daejeong.andromeda.common.dto.inventory.WarehouseSearchCondition;
import me.daejeong.andromeda.common.service.inventory.WarehouseService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockWarehouseService implements WarehouseService {

  private final AtomicLong idGenerator = new AtomicLong(10);
  private final Map<Long, WarehouseInfo> warehouses = new ConcurrentHashMap<>();

  public MockWarehouseService() {
    initMockData();
  }

  private void initMockData() {
    warehouses.put(
        1L,
        WarehouseInfo.builder()
            .id(1L)
            .code("WH001")
            .name("본사 창고")
            .address("서울시 강남구")
            .description("메인 물류 창고")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(365))
            .createdBy(1L)
            .build());

    warehouses.put(
        2L,
        WarehouseInfo.builder()
            .id(2L)
            .code("WH002")
            .name("부산 창고")
            .address("부산시 해운대구")
            .description("남부 지역 물류 창고")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(200))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<WarehouseInfo> getWarehouses(
      WarehouseSearchCondition condition, PageRequest page, ServiceContext context) {
    return new ArrayList<>(warehouses.values());
  }

  @Override
  public WarehouseInfo getWarehouse(Long id, ServiceContext context) {
    return warehouses.get(id);
  }

  @Override
  public WarehouseInfo createWarehouse(CreateWarehouseCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    WarehouseInfo warehouse =
        WarehouseInfo.builder()
            .id(id)
            .code(command.code())
            .name(command.name())
            .address(command.address())
            .description(command.description())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    warehouses.put(id, warehouse);
    return warehouse;
  }

  @Override
  public WarehouseInfo updateWarehouse(
      Long id, UpdateWarehouseCommand command, ServiceContext context) {
    WarehouseInfo existing = warehouses.get(id);
    if (existing == null) return null;

    WarehouseInfo updated =
        WarehouseInfo.builder()
            .id(id)
            .code(command.code() != null ? command.code() : existing.code())
            .name(command.name() != null ? command.name() : existing.name())
            .address(command.address() != null ? command.address() : existing.address())
            .description(
                command.description() != null ? command.description() : existing.description())
            .active(command.active() != null ? command.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    warehouses.put(id, updated);
    return updated;
  }

  @Override
  public void deleteWarehouse(Long id, ServiceContext context) {
    warehouses.remove(id);
  }

  @Override
  public List<LocationInfo> getWarehouseLocations(
      Long id, PageRequest page, ServiceContext context) {
    WarehouseInfo warehouse = warehouses.get(id);
    String warehouseName = warehouse != null ? warehouse.name() : "창고";

    return List.of(
        LocationInfo.builder()
            .id(1L)
            .warehouseId(id)
            .warehouseName(warehouseName)
            .code("A-01-01")
            .name("A존 1열 1단")
            .zone("A")
            .aisle("01")
            .rack("01")
            .level("01")
            .locationType("STORAGE")
            .description("일반 보관 구역")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(30))
            .createdBy(1L)
            .build(),
        LocationInfo.builder()
            .id(2L)
            .warehouseId(id)
            .warehouseName(warehouseName)
            .code("A-01-02")
            .name("A존 1열 2단")
            .zone("A")
            .aisle("01")
            .rack("01")
            .level("02")
            .locationType("STORAGE")
            .description("일반 보관 구역")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(30))
            .createdBy(1L)
            .build());
  }
}
