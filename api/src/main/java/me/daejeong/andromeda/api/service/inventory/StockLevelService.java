package me.daejeong.andromeda.api.service.inventory;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.inventory.CreateStockLevelRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateStockLevelRequest;
import me.daejeong.andromeda.api.dto.response.inventory.StockLevelHistoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.StockLevelResponse;
import me.daejeong.andromeda.api.dto.search.StockLevelSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 재고 수준 서비스 */
public interface StockLevelService {

  /** 재고 수준 목록 조회 */
  List<StockLevelResponse> getStockLevels(
      StockLevelSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 재고 수준 상세 조회 */
  StockLevelResponse getStockLevel(Long id, RequestContext context);

  /** 재고 수준 생성 */
  StockLevelResponse createStockLevel(CreateStockLevelRequest request, RequestContext context);

  /** 재고 수준 수정 */
  StockLevelResponse updateStockLevel(
      Long id, UpdateStockLevelRequest request, RequestContext context);

  /** 재고 수준 삭제 */
  void deleteStockLevel(Long id, RequestContext context);

  /** 재고 수준 변경 이력 조회 */
  List<StockLevelHistoryResponse> getStockLevelHistory(
      Long id, CursorPageRequest page, RequestContext context);

  /** 재주문 필요 재고 조회 */
  List<StockLevelResponse> getReorderNeededStockLevels(
      CursorPageRequest page, RequestContext context);
}
