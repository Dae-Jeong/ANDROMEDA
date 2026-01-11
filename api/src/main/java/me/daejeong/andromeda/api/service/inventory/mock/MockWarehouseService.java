package me.daejeong.andromeda.api.service.inventory.mock;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.inventory.CreateWarehouseRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateWarehouseRequest;
import me.daejeong.andromeda.api.dto.response.inventory.LocationResponse;
import me.daejeong.andromeda.api.dto.response.inventory.WarehouseResponse;
import me.daejeong.andromeda.api.dto.search.WarehouseSearchCriteria;
import me.daejeong.andromeda.api.service.inventory.WarehouseService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockWarehouseService implements WarehouseService {

  private final AtomicLong idGenerator = new AtomicLong(10);
  private final Map<Long, WarehouseResponse> warehouses = new ConcurrentHashMap<>();

  public MockWarehouseService() {
    initMockData();
  }

  private void initMockData() {
    warehouses.put(
        1L,
        WarehouseResponse.builder()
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
        WarehouseResponse.builder()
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
  public List<WarehouseResponse> getWarehouses(
      WarehouseSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(warehouses.values());
  }

  @Override
  public WarehouseResponse getWarehouse(Long id, RequestContext context) {
    return warehouses.get(id);
  }

  @Override
  public WarehouseResponse createWarehouse(CreateWarehouseRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    WarehouseResponse warehouse =
        WarehouseResponse.builder()
            .id(id)
            .code(request.code())
            .name(request.name())
            .address(request.address())
            .description(request.description())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    warehouses.put(id, warehouse);
    return warehouse;
  }

  @Override
  public WarehouseResponse updateWarehouse(
      Long id, UpdateWarehouseRequest request, RequestContext context) {
    WarehouseResponse existing = warehouses.get(id);
    if (existing == null) return null;

    WarehouseResponse updated =
        WarehouseResponse.builder()
            .id(id)
            .code(request.code() != null ? request.code() : existing.code())
            .name(request.name() != null ? request.name() : existing.name())
            .address(request.address() != null ? request.address() : existing.address())
            .description(
                request.description() != null ? request.description() : existing.description())
            .active(request.active() != null ? request.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    warehouses.put(id, updated);
    return updated;
  }

  @Override
  public void deleteWarehouse(Long id, RequestContext context) {
    warehouses.remove(id);
  }

  @Override
  public List<LocationResponse> getWarehouseLocations(
      Long id, CursorPageRequest page, RequestContext context) {
    WarehouseResponse warehouse = warehouses.get(id);
    String warehouseName = warehouse != null ? warehouse.name() : "창고";

    return List.of(
        LocationResponse.builder()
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
        LocationResponse.builder()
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
