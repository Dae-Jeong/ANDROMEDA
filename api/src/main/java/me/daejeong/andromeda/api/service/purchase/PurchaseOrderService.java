package me.daejeong.andromeda.api.service.purchase;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.purchase.ApprovePurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.CancelPurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.CreatePurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.RejectPurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.UpdatePurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseOrderResponse;
import me.daejeong.andromeda.api.dto.search.PurchaseOrderSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 구매 주문 서비스 */
public interface PurchaseOrderService {

  /** 구매 주문 목록 조회 */
  List<PurchaseOrderResponse> getPurchaseOrders(
      PurchaseOrderSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 구매 주문 상세 조회 */
  PurchaseOrderResponse getPurchaseOrder(Long id, RequestContext context);

  /** 구매 주문 생성 */
  PurchaseOrderResponse createPurchaseOrder(
      CreatePurchaseOrderRequest request, RequestContext context);

  /** 구매 주문 수정 */
  PurchaseOrderResponse updatePurchaseOrder(
      Long id, UpdatePurchaseOrderRequest request, RequestContext context);

  /** 구매 주문 삭제 */
  void deletePurchaseOrder(Long id, RequestContext context);

  /** 구매 주문 승인 */
  PurchaseOrderResponse approvePurchaseOrder(
      Long id, ApprovePurchaseOrderRequest request, RequestContext context);

  /** 구매 주문 반려 */
  PurchaseOrderResponse rejectPurchaseOrder(
      Long id, RejectPurchaseOrderRequest request, RequestContext context);

  /** 구매 주문 취소 */
  PurchaseOrderResponse cancelPurchaseOrder(
      Long id, CancelPurchaseOrderRequest request, RequestContext context);

  /** 발주서별 입고 목록 조회 */
  List<me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptResponse> getInboundReceipts(
      Long purchaseOrderId, CursorPageRequest page, RequestContext context);
}
