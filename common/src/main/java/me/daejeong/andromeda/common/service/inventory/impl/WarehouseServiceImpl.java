package me.daejeong.andromeda.common.service.inventory.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.inventory.Warehouse;
import me.daejeong.andromeda.common.dto.inventory.CreateWarehouseCommand;
import me.daejeong.andromeda.common.dto.inventory.LocationInfo;
import me.daejeong.andromeda.common.dto.inventory.UpdateWarehouseCommand;
import me.daejeong.andromeda.common.dto.inventory.WarehouseInfo;
import me.daejeong.andromeda.common.dto.inventory.WarehouseSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.inventory.InventoryRepository;
import me.daejeong.andromeda.common.repository.inventory.LocationRepository;
import me.daejeong.andromeda.common.repository.inventory.WarehouseRepository;
import me.daejeong.andromeda.common.service.inventory.WarehouseService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 창고 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WarehouseServiceImpl implements WarehouseService {

  private final WarehouseRepository warehouseRepository;
  private final LocationRepository locationRepository;
  private final InventoryRepository inventoryRepository;

  @Override
  public List<WarehouseInfo> getWarehouses(
      WarehouseSearchCondition condition, PageRequest page, ServiceContext context) {
    return warehouseRepository.findAll().stream()
        .filter(
            w -> {
              if (condition.name() != null && !w.getName().contains(condition.name())) {
                return false;
              }
              if (condition.code() != null && !w.getCode().contains(condition.code())) {
                return false;
              }
              if (condition.active() != null && !condition.active().equals(w.getActive())) {
                return false;
              }
              return true;
            })
        .map(this::toInfo)
        .toList();
  }

  @Override
  public WarehouseInfo getWarehouse(Long id, ServiceContext context) {
    var warehouse =
        warehouseRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_006));

    return toInfo(warehouse);
  }

  @Override
  @Transactional
  public WarehouseInfo createWarehouse(CreateWarehouseCommand command, ServiceContext context) {
    // 코드 중복 검증
    if (warehouseRepository.existsByCode(command.code())) {
      throw new BusinessException(ErrorCode.INVENTORY_007);
    }

    var warehouse =
        Warehouse.builder()
            .code(command.code())
            .name(command.name())
            .address(command.address())
            .description(command.description())
            .createdBy(context.userId())
            .build();

    var saved = warehouseRepository.save(warehouse);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public WarehouseInfo updateWarehouse(
      Long id, UpdateWarehouseCommand command, ServiceContext context) {
    var warehouse =
        warehouseRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_006));

    warehouse.update(command.name(), command.address(), command.description(), context.userId());

    return toInfo(warehouse);
  }

  @Override
  @Transactional
  public void deleteWarehouse(Long id, ServiceContext context) {
    var warehouse =
        warehouseRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_006));

    // 활성 로케이션 존재 여부 확인
    if (locationRepository.existsByWarehouseIdAndActiveTrue(id)) {
      throw new BusinessException(ErrorCode.INVENTORY_008);
    }

    // 재고 존재 여부 확인
    if (inventoryRepository.existsByWarehouseIdAndQuantityGreaterThanZero(id)) {
      throw new BusinessException(ErrorCode.INVENTORY_009);
    }

    warehouse.deactivate(context.userId());
  }

  @Override
  public List<LocationInfo> getWarehouseLocations(
      Long id, PageRequest page, ServiceContext context) {
    warehouseRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_006));

    return locationRepository.findByWarehouseId(id).stream().map(this::toLocationInfo).toList();
  }

  private LocationInfo toLocationInfo(
      me.daejeong.andromeda.common.domain.inventory.Location location) {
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

  private WarehouseInfo toInfo(Warehouse warehouse) {
    return WarehouseInfo.builder()
        .id(warehouse.getId())
        .code(warehouse.getCode())
        .name(warehouse.getName())
        .address(warehouse.getAddress())
        .description(warehouse.getDescription())
        .active(warehouse.getActive())
        .createdAt(warehouse.getCreatedAt())
        .createdBy(warehouse.getCreatedBy())
        .updatedAt(warehouse.getUpdatedAt())
        .updatedBy(warehouse.getUpdatedBy())
        .build();
  }
}
