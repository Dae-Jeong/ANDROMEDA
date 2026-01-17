package me.daejeong.andromeda.api.mock.inventory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.inventory.CreateLocationCommand;
import me.daejeong.andromeda.common.dto.inventory.LocationInfo;
import me.daejeong.andromeda.common.dto.inventory.LocationInventoryInfo;
import me.daejeong.andromeda.common.dto.inventory.LocationSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateLocationCommand;
import me.daejeong.andromeda.common.service.inventory.LocationService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockLocationService implements LocationService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, LocationInfo> locations = new ConcurrentHashMap<>();

  public MockLocationService() {
    initMockData();
  }

  private void initMockData() {
    locations.put(
        1L,
        LocationInfo.builder()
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
        LocationInfo.builder()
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
        LocationInfo.builder()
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
  public List<LocationInfo> getLocations(
      LocationSearchCondition condition, PageRequest page, ServiceContext context) {
    return new ArrayList<>(locations.values());
  }

  @Override
  public LocationInfo getLocation(Long id, ServiceContext context) {
    return locations.get(id);
  }

  @Override
  public LocationInfo createLocation(CreateLocationCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    LocationInfo location =
        LocationInfo.builder()
            .id(id)
            .warehouseId(command.warehouseId())
            .warehouseName("창고")
            .code(command.code())
            .name(command.name())
            .zone(command.zone())
            .aisle(command.aisle())
            .rack(command.rack())
            .level(command.level())
            .locationType(command.locationType())
            .description(command.description())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    locations.put(id, location);
    return location;
  }

  @Override
  public LocationInfo updateLocation(
      Long id, UpdateLocationCommand command, ServiceContext context) {
    LocationInfo existing = locations.get(id);
    if (existing == null) return null;

    LocationInfo updated =
        LocationInfo.builder()
            .id(id)
            .warehouseId(existing.warehouseId())
            .warehouseName(existing.warehouseName())
            .code(command.code() != null ? command.code() : existing.code())
            .name(command.name() != null ? command.name() : existing.name())
            .zone(command.zone() != null ? command.zone() : existing.zone())
            .aisle(command.aisle() != null ? command.aisle() : existing.aisle())
            .rack(command.rack() != null ? command.rack() : existing.rack())
            .level(command.level() != null ? command.level() : existing.level())
            .locationType(
                command.locationType() != null ? command.locationType() : existing.locationType())
            .description(
                command.description() != null ? command.description() : existing.description())
            .active(command.active() != null ? command.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    locations.put(id, updated);
    return updated;
  }

  @Override
  public void deleteLocation(Long id, ServiceContext context) {
    locations.remove(id);
  }

  @Override
  public LocationInventoryInfo getLocationInventory(Long id, ServiceContext context) {
    LocationInfo loc = locations.get(id);

    return LocationInventoryInfo.builder()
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
                LocationInventoryInfo.InventoryDetail.builder()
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
                LocationInventoryInfo.InventoryDetail.builder()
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
