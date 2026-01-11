package me.daejeong.andromeda.api.service.inventory;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.inventory.AdjustInventoryRequest;
import me.daejeong.andromeda.api.dto.request.inventory.MoveInventoryRequest;
import me.daejeong.andromeda.api.dto.request.inventory.ReleaseReserveRequest;
import me.daejeong.andromeda.api.dto.request.inventory.ReserveInventoryRequest;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryTransactionResponse;
import me.daejeong.andromeda.api.dto.search.InventorySearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 재고 서비스 */
public interface InventoryService {

  /** 재고 목록 조회 */
  List<InventoryResponse> getInventory(
      InventorySearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 재고 상세 조회 */
  InventoryResponse getInventoryById(Long id, RequestContext context);

  /** 재고 조정 */
  InventoryTransactionResponse adjustInventory(
      AdjustInventoryRequest request, RequestContext context);

  /** 재고 이동 */
  InventoryTransactionResponse moveInventory(MoveInventoryRequest request, RequestContext context);

  /** 재고 예약 */
  InventoryResponse reserveInventory(ReserveInventoryRequest request, RequestContext context);

  /** 재고 예약 해제 */
  InventoryResponse releaseReserve(ReleaseReserveRequest request, RequestContext context);

  /** 가용 재고 목록 조회 */
  List<InventoryResponse> getAvailableInventory(
      InventorySearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 부족 재고 목록 조회 */
  List<InventoryResponse> getLowStockInventory(CursorPageRequest page, RequestContext context);
}
