package me.daejeong.andromeda.common.service.inventory.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.inventory.CreateLocationCommand;
import me.daejeong.andromeda.common.dto.inventory.LocationInfo;
import me.daejeong.andromeda.common.dto.inventory.LocationInventoryInfo;
import me.daejeong.andromeda.common.dto.inventory.LocationSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateLocationCommand;
import me.daejeong.andromeda.common.repository.inventory.InventoryRepository;
import me.daejeong.andromeda.common.repository.inventory.LocationRepository;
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
  private final InventoryRepository inventoryRepository;

  @Override
  public List<LocationInfo> getLocations(
      LocationSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public LocationInfo getLocation(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public LocationInfo createLocation(CreateLocationCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public LocationInfo updateLocation(
      Long id, UpdateLocationCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteLocation(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public LocationInventoryInfo getLocationInventory(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
