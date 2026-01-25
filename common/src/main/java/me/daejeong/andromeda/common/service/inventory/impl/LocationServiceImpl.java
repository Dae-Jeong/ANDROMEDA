package me.daejeong.andromeda.common.service.inventory.impl;

import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.inventory.Location;
import me.daejeong.andromeda.common.dto.inventory.CreateLocationCommand;
import me.daejeong.andromeda.common.dto.inventory.LocationInfo;
import me.daejeong.andromeda.common.dto.inventory.LocationInventoryInfo;
import me.daejeong.andromeda.common.dto.inventory.LocationSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateLocationCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.inventory.InventoryRepository;
import me.daejeong.andromeda.common.repository.inventory.LocationRepository;
import me.daejeong.andromeda.common.repository.inventory.WarehouseRepository;
import me.daejeong.andromeda.common.service.inventory.LocationService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 로케이션 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LocationServiceImpl implements LocationService {

  private final LocationRepository locationRepository;
  private final WarehouseRepository warehouseRepository;
  private final InventoryRepository inventoryRepository;

  @Override
  public List<LocationInfo> getLocations(
      LocationSearchCondition condition, PageRequest page, ServiceContext context) {
    // 창고 ID로 필터링 조건이 있는 경우
    if (condition.warehouseId() != null) {
      return locationRepository.findByWarehouseId(condition.warehouseId()).stream()
          .map(this::toInfo)
          .toList();
    }

    // 전체 조회
    return locationRepository.findAll().stream()
        .filter(
            l -> {
              if (condition.code() != null && !l.getCode().contains(condition.code())) {
                return false;
              }
              if (condition.active() != null && !condition.active().equals(l.getActive())) {
                return false;
              }
              return true;
            })
        .map(this::toInfo)
        .toList();
  }

  @Override
  public LocationInfo getLocation(Long id, ServiceContext context) {
    var location =
        locationRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_005));

    return toInfo(location);
  }

  @Override
  @Transactional
  public LocationInfo createLocation(CreateLocationCommand command, ServiceContext context) {
    // 창고 존재 여부 확인
    var warehouse =
        warehouseRepository
            .findById(command.warehouseId())
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_006));

    // 창고 내 코드 중복 검증
    if (locationRepository.existsByWarehouseIdAndCode(command.warehouseId(), command.code())) {
      throw new BusinessException(ErrorCode.INVENTORY_010);
    }

    var location =
        Location.builder()
            .warehouse(warehouse)
            .code(command.code())
            .name(command.name())
            .zone(command.zone())
            .aisle(command.aisle())
            .rack(command.rack())
            .level(command.level())
            .locationType(command.locationType())
            .description(command.description())
            .createdBy(context.userId())
            .build();

    var saved = locationRepository.save(location);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public LocationInfo updateLocation(
      Long id, UpdateLocationCommand command, ServiceContext context) {
    var location =
        locationRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_005));

    location.update(
        command.name(),
        command.zone(),
        command.aisle(),
        command.rack(),
        command.level(),
        command.locationType(),
        command.description(),
        context.userId());

    return toInfo(location);
  }

  @Override
  @Transactional
  public void deleteLocation(Long id, ServiceContext context) {
    var location =
        locationRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_005));

    // 재고 존재 여부 확인
    if (inventoryRepository.existsByLocationIdAndQuantityGreaterThan(id, BigDecimal.ZERO)) {
      throw new BusinessException(ErrorCode.INVENTORY_011);
    }

    location.deactivate(context.userId());
  }

  @Override
  public LocationInventoryInfo getLocationInventory(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  private LocationInfo toInfo(Location location) {
    return LocationInfo.builder()
        .id(location.getId())
        .warehouseId(location.getWarehouse().getId())
        .warehouseName(location.getWarehouse().getName())
        .code(location.getCode())
        .name(location.getName())
        .zone(location.getZone())
        .aisle(location.getAisle())
        .rack(location.getRack())
        .level(location.getLevel())
        .locationType(location.getLocationType())
        .description(location.getDescription())
        .active(location.getActive())
        .createdAt(location.getCreatedAt())
        .createdBy(location.getCreatedBy())
        .updatedAt(location.getUpdatedAt())
        .updatedBy(location.getUpdatedBy())
        .build();
  }
}
