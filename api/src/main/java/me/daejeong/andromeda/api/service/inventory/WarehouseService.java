package me.daejeong.andromeda.api.service.inventory;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.inventory.CreateWarehouseRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateWarehouseRequest;
import me.daejeong.andromeda.api.dto.response.inventory.LocationResponse;
import me.daejeong.andromeda.api.dto.response.inventory.WarehouseResponse;
import me.daejeong.andromeda.api.dto.search.WarehouseSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 창고 서비스 */
public interface WarehouseService {

  /** 창고 목록 조회 */
  List<WarehouseResponse> getWarehouses(
      WarehouseSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 창고 상세 조회 */
  WarehouseResponse getWarehouse(Long id, RequestContext context);

  /** 창고 생성 */
  WarehouseResponse createWarehouse(CreateWarehouseRequest request, RequestContext context);

  /** 창고 수정 */
  WarehouseResponse updateWarehouse(
      Long id, UpdateWarehouseRequest request, RequestContext context);

  /** 창고 삭제 */
  void deleteWarehouse(Long id, RequestContext context);

  /** 창고별 로케이션 목록 조회 */
  List<LocationResponse> getWarehouseLocations(
      Long id, CursorPageRequest page, RequestContext context);
}
