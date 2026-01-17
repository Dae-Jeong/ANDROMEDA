package me.daejeong.andromeda.common.service.purchase;

import java.util.List;
import me.daejeong.andromeda.common.dto.purchase.ApprovePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.BulkApprovePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.GeneratePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderInfo;
import me.daejeong.andromeda.common.dto.purchase.PurchaseSuggestionInfo;
import me.daejeong.andromeda.common.dto.purchase.RejectPurchaseSuggestionCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 발주 제안 서비스 */
public interface PurchaseSuggestionService {

  /** 발주 제안 목록 조회 */
  List<PurchaseSuggestionInfo> getPurchaseSuggestions(PageRequest page, ServiceContext context);

  /** 발주 제안 상세 조회 */
  PurchaseSuggestionInfo getPurchaseSuggestion(Long id, ServiceContext context);

  /** 발주 제안 생성 */
  List<PurchaseSuggestionInfo> generatePurchaseSuggestions(
      GeneratePurchaseSuggestionCommand command, ServiceContext context);

  /** 발주 제안 승인 (발주서 생성) */
  PurchaseOrderInfo approvePurchaseSuggestion(
      Long id, ApprovePurchaseSuggestionCommand command, ServiceContext context);

  /** 발주 제안 반려 */
  PurchaseSuggestionInfo rejectPurchaseSuggestion(
      Long id, RejectPurchaseSuggestionCommand command, ServiceContext context);

  /** 발주 제안 일괄 승인 */
  List<PurchaseOrderInfo> bulkApprovePurchaseSuggestions(
      BulkApprovePurchaseSuggestionCommand command, ServiceContext context);
}
