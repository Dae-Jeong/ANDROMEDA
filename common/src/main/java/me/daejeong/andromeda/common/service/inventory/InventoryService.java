package me.daejeong.andromeda.common.service.inventory;

import java.util.List;
import me.daejeong.andromeda.common.dto.inventory.AdjustInventoryCommand;
import me.daejeong.andromeda.common.dto.inventory.InventoryInfo;
import me.daejeong.andromeda.common.dto.inventory.InventorySearchCondition;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionInfo;
import me.daejeong.andromeda.common.dto.inventory.MoveInventoryCommand;
import me.daejeong.andromeda.common.dto.inventory.ReleaseReserveCommand;
import me.daejeong.andromeda.common.dto.inventory.ReserveInventoryCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 재고 서비스 */
public interface InventoryService {

  /** 재고 목록 조회 */
  List<InventoryInfo> getInventory(
      InventorySearchCondition condition, PageRequest page, ServiceContext context);

  /** 재고 상세 조회 */
  InventoryInfo getInventoryById(Long id, ServiceContext context);

  /** 재고 조정 */
  InventoryTransactionInfo adjustInventory(AdjustInventoryCommand command, ServiceContext context);

  /** 재고 이동 */
  InventoryTransactionInfo moveInventory(MoveInventoryCommand command, ServiceContext context);

  /** 재고 예약 */
  InventoryInfo reserveInventory(ReserveInventoryCommand command, ServiceContext context);

  /** 재고 예약 해제 */
  InventoryInfo releaseReserve(ReleaseReserveCommand command, ServiceContext context);

  /** 가용 재고 조회 */
  List<InventoryInfo> getAvailableInventory(
      InventorySearchCondition condition, PageRequest page, ServiceContext context);

  /** 재고 부족 목록 */
  List<InventoryInfo> getLowStockInventory(PageRequest page, ServiceContext context);
}
