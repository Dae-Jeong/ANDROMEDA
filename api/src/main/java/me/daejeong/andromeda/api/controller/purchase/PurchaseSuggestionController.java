package me.daejeong.andromeda.api.controller.purchase;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.purchase.ApprovePurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.request.purchase.BulkApprovePurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.request.purchase.GeneratePurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.request.purchase.RejectPurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseOrderResponse;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseSuggestionResponse;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 발주 제안 관리 API
 *
 * <p>발주 제안 조회, 생성, 승인/반려/일괄 승인 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/purchase-suggestions")
@RequiredArgsConstructor
public class PurchaseSuggestionController {

  // private final PurchaseSuggestionService purchaseSuggestionService;

  /** 발주 제안 목록 조회 */
  @GetMapping
  public ApiResponse<List<PurchaseSuggestionResponse>> getPurchaseSuggestions(
      @ModelAttribute CursorPageRequest page, @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseSuggestionService 구현 필요");
  }

  /** 발주 제안 상세 조회 */
  @GetMapping("/{id}")
  public ApiResponse<PurchaseSuggestionResponse> getPurchaseSuggestion(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseSuggestionService 구현 필요");
  }

  /** 발주 제안 수동 생성 */
  @PostMapping("/generate")
  public ApiResponse<List<PurchaseSuggestionResponse>> generatePurchaseSuggestions(
      @RequestBody @Valid GeneratePurchaseSuggestionRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseSuggestionService 구현 필요");
  }

  /** 발주 제안 승인 (발주서 생성) */
  @PostMapping("/{id}/approve")
  public ApiResponse<PurchaseOrderResponse> approvePurchaseSuggestion(
      @PathVariable Long id,
      @RequestBody @Valid ApprovePurchaseSuggestionRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseSuggestionService 구현 필요");
  }

  /** 발주 제안 반려 */
  @PostMapping("/{id}/reject")
  public ApiResponse<PurchaseSuggestionResponse> rejectPurchaseSuggestion(
      @PathVariable Long id,
      @RequestBody @Valid RejectPurchaseSuggestionRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseSuggestionService 구현 필요");
  }

  /** 발주 제안 일괄 승인 */
  @PostMapping("/bulk-approve")
  public ApiResponse<List<PurchaseOrderResponse>> bulkApprovePurchaseSuggestions(
      @RequestBody @Valid BulkApprovePurchaseSuggestionRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseSuggestionService 구현 필요");
  }
}
