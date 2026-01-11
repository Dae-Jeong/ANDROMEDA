package me.daejeong.andromeda.api.service.inventory;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.inventory.CreateLocationRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateLocationRequest;
import me.daejeong.andromeda.api.dto.response.inventory.LocationInventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LocationResponse;
import me.daejeong.andromeda.api.dto.search.LocationSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 로케이션 서비스 */
public interface LocationService {

  /** 로케이션 목록 조회 */
  List<LocationResponse> getLocations(
      LocationSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 로케이션 상세 조회 */
  LocationResponse getLocation(Long id, RequestContext context);

  /** 로케이션 생성 */
  LocationResponse createLocation(CreateLocationRequest request, RequestContext context);

  /** 로케이션 수정 */
  LocationResponse updateLocation(Long id, UpdateLocationRequest request, RequestContext context);

  /** 로케이션 삭제 */
  void deleteLocation(Long id, RequestContext context);

  /** 로케이션별 재고 조회 */
  LocationInventoryResponse getLocationInventory(Long id, RequestContext context);
}
