package me.daejeong.andromeda.common.service.inventory;

import java.util.List;
import me.daejeong.andromeda.common.dto.inventory.CreateLotCommand;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionInfo;
import me.daejeong.andromeda.common.dto.inventory.LotInfo;
import me.daejeong.andromeda.common.dto.inventory.LotInventoryInfo;
import me.daejeong.andromeda.common.dto.inventory.LotSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateLotCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** LOT 서비스 */
public interface LotService {

  /** LOT 목록 조회 */
  List<LotInfo> getLots(LotSearchCondition condition, PageRequest page, ServiceContext context);

  /** LOT 상세 조회 */
  LotInfo getLot(Long id, ServiceContext context);

  /** LOT 생성 */
  LotInfo createLot(CreateLotCommand command, ServiceContext context);

  /** LOT 수정 */
  LotInfo updateLot(Long id, UpdateLotCommand command, ServiceContext context);

  /** LOT 삭제 */
  void deleteLot(Long id, ServiceContext context);

  /** LOT별 재고 조회 */
  LotInventoryInfo getLotInventory(Long id, ServiceContext context);

  /** LOT별 거래 이력 조회 */
  List<InventoryTransactionInfo> getLotTransactions(
      Long id, PageRequest page, ServiceContext context);

  /** 유통기한 임박 LOT 목록 */
  List<LotInfo> getExpiringSoonLots(PageRequest page, ServiceContext context);
}
