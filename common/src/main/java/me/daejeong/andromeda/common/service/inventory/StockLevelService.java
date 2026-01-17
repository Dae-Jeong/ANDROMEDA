package me.daejeong.andromeda.common.service.inventory;

import java.util.List;
import me.daejeong.andromeda.common.dto.inventory.CreateStockLevelCommand;
import me.daejeong.andromeda.common.dto.inventory.StockLevelHistoryInfo;
import me.daejeong.andromeda.common.dto.inventory.StockLevelInfo;
import me.daejeong.andromeda.common.dto.inventory.StockLevelSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateStockLevelCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 재고 수준 서비스 */
public interface StockLevelService {

  /** 재고 수준 목록 조회 */
  List<StockLevelInfo> getStockLevels(
      StockLevelSearchCondition condition, PageRequest page, ServiceContext context);

  /** 재고 수준 상세 조회 */
  StockLevelInfo getStockLevel(Long id, ServiceContext context);

  /** 재고 수준 생성 */
  StockLevelInfo createStockLevel(CreateStockLevelCommand command, ServiceContext context);

  /** 재고 수준 수정 */
  StockLevelInfo updateStockLevel(Long id, UpdateStockLevelCommand command, ServiceContext context);

  /** 재고 수준 삭제 */
  void deleteStockLevel(Long id, ServiceContext context);

  /** 재고 수준 변경 이력 조회 */
  List<StockLevelHistoryInfo> getStockLevelHistory(
      Long id, PageRequest page, ServiceContext context);

  /** 발주 필요 재고 수준 목록 */
  List<StockLevelInfo> getReorderNeededStockLevels(PageRequest page, ServiceContext context);
}
