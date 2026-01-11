package me.daejeong.andromeda.api.service.inventory.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.inventory.CreateLocationRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateLocationRequest;
import me.daejeong.andromeda.api.dto.response.inventory.LocationInventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LocationResponse;
import me.daejeong.andromeda.api.dto.search.LocationSearchCriteria;
import me.daejeong.andromeda.api.service.inventory.LocationService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockLocationService implements LocationService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, LocationResponse> locations = new ConcurrentHashMap<>();

  public MockLocationService() {
    initMockData();
  }

  private void initMockData() {
    locations.put(
        1L,
        LocationResponse.builder()
            .id(1L)
            .warehouseId(1L)
            .warehouseName("본사 창고")
            .code("A-01-01")
            .name("A존 1열 1단")
            .zone("A")
            .aisle("01")
            .rack("01")
            .level("01")
            .locationType("STORAGE")
            .description("일반 보관 구역")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());

    locations.put(
        2L,
        LocationResponse.builder()
            .id(2L)
            .warehouseId(1L)
            .warehouseName("본사 창고")
            .code("A-01-02")
            .name("A존 1열 2단")
            .zone("A")
            .aisle("01")
            .rack("01")
            .level("02")
            .locationType("STORAGE")
            .description("일반 보관 구역")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());

    locations.put(
        3L,
        LocationResponse.builder()
            .id(3L)
            .warehouseId(1L)
            .warehouseName("본사 창고")
            .code("A-02-01")
            .name("A존 2열 1단")
            .zone("A")
            .aisle("02")
            .rack("01")
            .level("01")
            .locationType("PICKING")
            .description("피킹 구역")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<LocationResponse> getLocations(
      LocationSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(locations.values());
  }

  @Override
  public LocationResponse getLocation(Long id, RequestContext context) {
    return locations.get(id);
  }

  @Override
  public LocationResponse createLocation(CreateLocationRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    LocationResponse location =
        LocationResponse.builder()
            .id(id)
            .warehouseId(request.warehouseId())
            .warehouseName("창고")
            .code(request.code())
            .name(request.name())
            .zone(request.zone())
            .aisle(request.aisle())
            .rack(request.rack())
            .level(request.level())
            .locationType(request.locationType())
            .description(request.description())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    locations.put(id, location);
    return location;
  }

  @Override
  public LocationResponse updateLocation(
      Long id, UpdateLocationRequest request, RequestContext context) {
    LocationResponse existing = locations.get(id);
    if (existing == null) return null;

    LocationResponse updated =
        LocationResponse.builder()
            .id(id)
            .warehouseId(existing.warehouseId())
            .warehouseName(existing.warehouseName())
            .code(request.code() != null ? request.code() : existing.code())
            .name(request.name() != null ? request.name() : existing.name())
            .zone(request.zone() != null ? request.zone() : existing.zone())
            .aisle(request.aisle() != null ? request.aisle() : existing.aisle())
            .rack(request.rack() != null ? request.rack() : existing.rack())
            .level(request.level() != null ? request.level() : existing.level())
            .locationType(
                request.locationType() != null ? request.locationType() : existing.locationType())
            .description(
                request.description() != null ? request.description() : existing.description())
            .active(request.active() != null ? request.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    locations.put(id, updated);
    return updated;
  }

  @Override
  public void deleteLocation(Long id, RequestContext context) {
    locations.remove(id);
  }

  @Override
  public LocationInventoryResponse getLocationInventory(Long id, RequestContext context) {
    LocationResponse loc = locations.get(id);

    return LocationInventoryResponse.builder()
        .locationId(id)
        .locationCode(loc != null ? loc.code() : "")
        .locationName(loc != null ? loc.name() : "")
        .warehouseId(loc != null ? loc.warehouseId() : 1L)
        .warehouseCode("WH001")
        .warehouseName(loc != null ? loc.warehouseName() : "창고")
        .totalQuantity(BigDecimal.valueOf(100))
        .totalReservedQuantity(BigDecimal.valueOf(10))
        .totalAvailableQuantity(BigDecimal.valueOf(90))
        .inventories(
            List.of(
                LocationInventoryResponse.InventoryDetail.builder()
                    .inventoryId(1L)
                    .productId(1L)
                    .productCode("PRD001")
                    .productName("노트북 A")
                    .baseUnitCode("EA")
                    .lotId(1L)
                    .lotNumber("LOT001")
                    .manufactureDate(LocalDate.now().minusDays(30))
                    .expirationDate(LocalDate.now().plusDays(365))
                    .daysUntilExpiration(365)
                    .quantity(BigDecimal.valueOf(50))
                    .reservedQuantity(BigDecimal.valueOf(10))
                    .availableQuantity(BigDecimal.valueOf(40))
                    .build(),
                LocationInventoryResponse.InventoryDetail.builder()
                    .inventoryId(2L)
                    .productId(2L)
                    .productCode("PRD002")
                    .productName("마우스 B")
                    .baseUnitCode("EA")
                    .lotId(2L)
                    .lotNumber("LOT002")
                    .manufactureDate(LocalDate.now().minusDays(20))
                    .expirationDate(LocalDate.now().plusDays(730))
                    .daysUntilExpiration(730)
                    .quantity(BigDecimal.valueOf(50))
                    .reservedQuantity(BigDecimal.ZERO)
                    .availableQuantity(BigDecimal.valueOf(50))
                    .build()))
        .build();
  }
}
