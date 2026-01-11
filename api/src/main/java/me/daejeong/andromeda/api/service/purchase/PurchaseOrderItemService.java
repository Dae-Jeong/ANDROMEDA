package me.daejeong.andromeda.api.service.purchase;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.purchase.CreatePurchaseOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.purchase.UpdatePurchaseOrderItemRequest;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseOrderItemResponse;
import me.daejeong.andromeda.api.support.RequestContext;

/** 구매 주문 항목 서비스 */
public interface PurchaseOrderItemService {

  /** 구매 주문 항목 목록 조회 */
  List<PurchaseOrderItemResponse> getPurchaseOrderItems(Long poId, RequestContext context);

  /** 구매 주문 항목 추가 */
  PurchaseOrderItemResponse addPurchaseOrderItem(
      Long poId, CreatePurchaseOrderItemRequest request, RequestContext context);

  /** 구매 주문 항목 수정 */
  PurchaseOrderItemResponse updatePurchaseOrderItem(
      Long poId, Long itemId, UpdatePurchaseOrderItemRequest request, RequestContext context);

  /** 구매 주문 항목 삭제 */
  void deletePurchaseOrderItem(Long poId, Long itemId, RequestContext context);
}
