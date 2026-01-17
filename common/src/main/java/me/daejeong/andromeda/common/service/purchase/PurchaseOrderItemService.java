package me.daejeong.andromeda.common.service.purchase;

import java.util.List;
import me.daejeong.andromeda.common.dto.purchase.CreatePurchaseOrderItemCommand;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderItemInfo;
import me.daejeong.andromeda.common.dto.purchase.UpdatePurchaseOrderItemCommand;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 발주 주문 항목 서비스 */
public interface PurchaseOrderItemService {

  /** 발주서 품목 목록 조회 */
  List<PurchaseOrderItemInfo> getPurchaseOrderItems(Long poId, ServiceContext context);

  /** 발주서 품목 추가 */
  PurchaseOrderItemInfo addPurchaseOrderItem(
      Long poId, CreatePurchaseOrderItemCommand command, ServiceContext context);

  /** 발주서 품목 수정 */
  PurchaseOrderItemInfo updatePurchaseOrderItem(
      Long poId, Long itemId, UpdatePurchaseOrderItemCommand command, ServiceContext context);

  /** 발주서 품목 삭제 */
  void deletePurchaseOrderItem(Long poId, Long itemId, ServiceContext context);
}
