package me.daejeong.andromeda.common.service.inventory;

import java.util.List;
import me.daejeong.andromeda.common.dto.inventory.CreateWarehouseCommand;
import me.daejeong.andromeda.common.dto.inventory.LocationInfo;
import me.daejeong.andromeda.common.dto.inventory.UpdateWarehouseCommand;
import me.daejeong.andromeda.common.dto.inventory.WarehouseInfo;
import me.daejeong.andromeda.common.dto.inventory.WarehouseSearchCondition;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 창고 서비스 */
public interface WarehouseService {

  /** 창고 목록 조회 */
  List<WarehouseInfo> getWarehouses(
      WarehouseSearchCondition condition, PageRequest page, ServiceContext context);

  /** 창고 상세 조회 */
  WarehouseInfo getWarehouse(Long id, ServiceContext context);

  /** 창고 생성 */
  WarehouseInfo createWarehouse(CreateWarehouseCommand command, ServiceContext context);

  /** 창고 수정 */
  WarehouseInfo updateWarehouse(Long id, UpdateWarehouseCommand command, ServiceContext context);

  /** 창고 삭제 */
  void deleteWarehouse(Long id, ServiceContext context);

  /** 창고별 로케이션 목록 */
  List<LocationInfo> getWarehouseLocations(Long id, PageRequest page, ServiceContext context);
}
