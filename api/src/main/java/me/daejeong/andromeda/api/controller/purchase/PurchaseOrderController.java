package me.daejeong.andromeda.api.controller.purchase;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.purchase.ApprovePurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.CancelPurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.CreatePurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.RejectPurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.UpdatePurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseOrderResponse;
import me.daejeong.andromeda.api.dto.search.PurchaseOrderSearchCriteria;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 발주서 관리 API
 *
 * <p>발주서 CRUD, 승인/반려/취소 워크플로우 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

  // private final PurchaseOrderService purchaseOrderService;

  /** 발주서 목록 조회 */
  @GetMapping
  public ApiResponse<List<PurchaseOrderResponse>> getPurchaseOrders(
      @ModelAttribute PurchaseOrderSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseOrderService 구현 필요");
  }

  /** 발주서 상세 조회 */
  @GetMapping("/{id}")
  public ApiResponse<PurchaseOrderResponse> getPurchaseOrder(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseOrderService 구현 필요");
  }

  /** 발주서 생성 */
  @PostMapping
  public ApiResponse<PurchaseOrderResponse> createPurchaseOrder(
      @RequestBody @Valid CreatePurchaseOrderRequest request, @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseOrderService 구현 필요");
  }

  /** 발주서 수정 (PENDING 상태만) */
  @PatchMapping("/{id}")
  public ApiResponse<PurchaseOrderResponse> updatePurchaseOrder(
      @PathVariable Long id,
      @RequestBody @Valid UpdatePurchaseOrderRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseOrderService 구현 필요");
  }

  /** 발주서 삭제 (PENDING 상태만) */
  @DeleteMapping("/{id}")
  public ApiResponse<Void> deletePurchaseOrder(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseOrderService 구현 필요");
  }

  /** 발주서 승인 (액션) */
  @PostMapping("/{id}/approve")
  public ApiResponse<PurchaseOrderResponse> approvePurchaseOrder(
      @PathVariable Long id,
      @RequestBody @Valid ApprovePurchaseOrderRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseOrderService 구현 필요");
  }

  /** 발주서 반려 (액션) */
  @PostMapping("/{id}/reject")
  public ApiResponse<PurchaseOrderResponse> rejectPurchaseOrder(
      @PathVariable Long id,
      @RequestBody @Valid RejectPurchaseOrderRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseOrderService 구현 필요");
  }

  /** 발주서 취소 (액션) */
  @PostMapping("/{id}/cancel")
  public ApiResponse<PurchaseOrderResponse> cancelPurchaseOrder(
      @PathVariable Long id,
      @RequestBody @Valid CancelPurchaseOrderRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("PurchaseOrderService 구현 필요");
  }
}
