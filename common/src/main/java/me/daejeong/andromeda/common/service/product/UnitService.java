package me.daejeong.andromeda.common.service.product;

import java.util.List;
import me.daejeong.andromeda.common.dto.product.CreateUnitCommand;
import me.daejeong.andromeda.common.dto.product.UnitInfo;
import me.daejeong.andromeda.common.dto.product.UpdateUnitCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 단위 서비스 */
public interface UnitService {

  /** 단위 목록 조회 */
  List<UnitInfo> getUnits(PageRequest page);

  /** 단위 상세 조회 */
  UnitInfo getUnit(String unitCode);

  /** 단위 생성 */
  UnitInfo createUnit(CreateUnitCommand command, ServiceContext context);

  /** 단위 수정 */
  UnitInfo updateUnit(String unitCode, UpdateUnitCommand command, ServiceContext context);

  /** 단위 삭제 */
  void deleteUnit(String unitCode, ServiceContext context);

  /** 전체 단위 조회 (페이징 없음, 드롭다운용) */
  List<UnitInfo> getAllUnits();
}
