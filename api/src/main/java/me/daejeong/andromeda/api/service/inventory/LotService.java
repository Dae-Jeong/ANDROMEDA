package me.daejeong.andromeda.api.service.inventory;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.inventory.CreateLotRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateLotRequest;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryTransactionResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LotInventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LotResponse;
import me.daejeong.andromeda.api.dto.search.LotSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 로트 서비스 */
public interface LotService {

  /** 로트 목록 조회 */
  List<LotResponse> getLots(
      LotSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 로트 상세 조회 */
  LotResponse getLot(Long id, RequestContext context);

  /** 로트 생성 */
  LotResponse createLot(CreateLotRequest request, RequestContext context);

  /** 로트 수정 */
  LotResponse updateLot(Long id, UpdateLotRequest request, RequestContext context);

  /** 로트 삭제 */
  void deleteLot(Long id, RequestContext context);

  /** 로트별 재고 조회 */
  LotInventoryResponse getLotInventory(Long id, RequestContext context);

  /** 로트별 거래 내역 조회 */
  List<InventoryTransactionResponse> getLotTransactions(
      Long id, CursorPageRequest page, RequestContext context);

  /** 유통기한 임박 로트 조회 */
  List<LotResponse> getExpiringSoonLots(CursorPageRequest page, RequestContext context);
}
