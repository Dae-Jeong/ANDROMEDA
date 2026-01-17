package me.daejeong.andromeda.common.service.purchase;

import java.util.List;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptInfo;
import me.daejeong.andromeda.common.dto.purchase.ApprovePurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.CancelPurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.CreatePurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderInfo;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderSearchCondition;
import me.daejeong.andromeda.common.dto.purchase.RejectPurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.UpdatePurchaseOrderCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 발주 주문 서비스 */
public interface PurchaseOrderService {

  /** 발주서 목록 조회 */
  List<PurchaseOrderInfo> getPurchaseOrders(
      PurchaseOrderSearchCondition condition, PageRequest page, ServiceContext context);

  /** 발주서 상세 조회 */
  PurchaseOrderInfo getPurchaseOrder(Long id, ServiceContext context);

  /** 발주서 생성 */
  PurchaseOrderInfo createPurchaseOrder(CreatePurchaseOrderCommand command, ServiceContext context);

  /** 발주서 수정 */
  PurchaseOrderInfo updatePurchaseOrder(
      Long id, UpdatePurchaseOrderCommand command, ServiceContext context);

  /** 발주서 삭제 */
  void deletePurchaseOrder(Long id, ServiceContext context);

  /** 발주서 승인 */
  PurchaseOrderInfo approvePurchaseOrder(
      Long id, ApprovePurchaseOrderCommand command, ServiceContext context);

  /** 발주서 반려 */
  PurchaseOrderInfo rejectPurchaseOrder(
      Long id, RejectPurchaseOrderCommand command, ServiceContext context);

  /** 발주서 취소 */
  PurchaseOrderInfo cancelPurchaseOrder(
      Long id, CancelPurchaseOrderCommand command, ServiceContext context);

  /** 발주서별 입고 목록 조회 */
  List<InboundReceiptInfo> getInboundReceipts(
      Long purchaseOrderId, PageRequest page, ServiceContext context);
}
