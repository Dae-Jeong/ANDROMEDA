package me.daejeong.andromeda.api.service.product;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.product.CreateUnitRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateUnitRequest;
import me.daejeong.andromeda.api.dto.response.product.UnitResponse;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 단위 서비스 */
public interface UnitService {

  /** 단위 목록 조회 */
  List<UnitResponse> getUnits(CursorPageRequest page, RequestContext context);

  /** 단위 상세 조회 */
  UnitResponse getUnit(String unitCode, RequestContext context);

  /** 단위 생성 */
  UnitResponse createUnit(CreateUnitRequest request, RequestContext context);

  /** 단위 수정 */
  UnitResponse updateUnit(String unitCode, UpdateUnitRequest request, RequestContext context);

  /** 단위 삭제 */
  void deleteUnit(String unitCode, RequestContext context);

  /** 전체 단위 조회 (페이징 없음, 드롭다운용) */
  List<UnitResponse> getAllUnits(RequestContext context);
}
