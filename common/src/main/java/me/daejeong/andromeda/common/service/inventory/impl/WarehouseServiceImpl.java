package me.daejeong.andromeda.common.service.inventory.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.inventory.CreateWarehouseCommand;
import me.daejeong.andromeda.common.dto.inventory.LocationInfo;
import me.daejeong.andromeda.common.dto.inventory.UpdateWarehouseCommand;
import me.daejeong.andromeda.common.dto.inventory.WarehouseInfo;
import me.daejeong.andromeda.common.dto.inventory.WarehouseSearchCondition;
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

  @Override
  public List<WarehouseInfo> getWarehouses(
      WarehouseSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public WarehouseInfo getWarehouse(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public WarehouseInfo createWarehouse(CreateWarehouseCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public WarehouseInfo updateWarehouse(
      Long id, UpdateWarehouseCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteWarehouse(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<LocationInfo> getWarehouseLocations(
      Long id, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
