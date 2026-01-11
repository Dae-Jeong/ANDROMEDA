package me.daejeong.andromeda.api.service.purchase;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.purchase.ApprovePurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.request.purchase.BulkApprovePurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.request.purchase.GeneratePurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.request.purchase.RejectPurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseOrderResponse;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseSuggestionResponse;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 구매 제안 서비스 */
public interface PurchaseSuggestionService {

  /** 구매 제안 목록 조회 */
  List<PurchaseSuggestionResponse> getPurchaseSuggestions(
      CursorPageRequest page, RequestContext context);

  /** 구매 제안 상세 조회 */
  PurchaseSuggestionResponse getPurchaseSuggestion(Long id, RequestContext context);

  /** 구매 제안 생성 */
  List<PurchaseSuggestionResponse> generatePurchaseSuggestions(
      GeneratePurchaseSuggestionRequest request, RequestContext context);

  /** 구매 제안 승인 (구매 주문 생성) */
  PurchaseOrderResponse approvePurchaseSuggestion(
      Long id, ApprovePurchaseSuggestionRequest request, RequestContext context);

  /** 구매 제안 반려 */
  PurchaseSuggestionResponse rejectPurchaseSuggestion(
      Long id, RejectPurchaseSuggestionRequest request, RequestContext context);

  /** 구매 제안 일괄 승인 */
  List<PurchaseOrderResponse> bulkApprovePurchaseSuggestions(
      BulkApprovePurchaseSuggestionRequest request, RequestContext context);
}
