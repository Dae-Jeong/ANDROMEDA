package me.daejeong.andromeda.common.service.inventory;

import java.util.List;
import me.daejeong.andromeda.common.dto.inventory.CreateLocationCommand;
import me.daejeong.andromeda.common.dto.inventory.LocationInfo;
import me.daejeong.andromeda.common.dto.inventory.LocationInventoryInfo;
import me.daejeong.andromeda.common.dto.inventory.LocationSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateLocationCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 로케이션 서비스 */
public interface LocationService {

  /** 로케이션 목록 조회 */
  List<LocationInfo> getLocations(
      LocationSearchCondition condition, PageRequest page, ServiceContext context);

  /** 로케이션 상세 조회 */
  LocationInfo getLocation(Long id, ServiceContext context);

  /** 로케이션 생성 */
  LocationInfo createLocation(CreateLocationCommand command, ServiceContext context);

  /** 로케이션 수정 */
  LocationInfo updateLocation(Long id, UpdateLocationCommand command, ServiceContext context);

  /** 로케이션 삭제 */
  void deleteLocation(Long id, ServiceContext context);

  /** 로케이션별 재고 조회 */
  LocationInventoryInfo getLocationInventory(Long id, ServiceContext context);
}
