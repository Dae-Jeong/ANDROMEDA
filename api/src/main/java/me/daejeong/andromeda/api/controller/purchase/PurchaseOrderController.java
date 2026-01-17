package me.daejeong.andromeda.api.controller.purchase;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.purchase.PurchaseOrderDocs;
import me.daejeong.andromeda.api.dto.request.purchase.ApprovePurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.CancelPurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.CreatePurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.RejectPurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.request.purchase.UpdatePurchaseOrderRequest;
import me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptResponse;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseOrderResponse;
import me.daejeong.andromeda.api.dto.search.PurchaseOrderSearchCriteria;
import me.daejeong.andromeda.api.mapper.purchase.PurchaseMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.purchase.PurchaseOrderService;
import org.springframework.http.ResponseEntity;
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

  private final PurchaseOrderService purchaseOrderService;
  private final PurchaseMapper purchaseMapper;

  /** 발주서 목록 조회 */
  @ApiDocs(PurchaseOrderDocs.GetPurchaseOrders.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<PurchaseOrderResponse>>> getPurchaseOrders(
      @ModelAttribute PurchaseOrderSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = purchaseMapper.toCondition(criteria);
    var pageRequest = purchaseMapper.toPageRequest(page);
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseOrderService.getPurchaseOrders(condition, pageRequest, serviceContext);
    return ApiResponse.ok(purchaseMapper.toPurchaseOrderResponseList(result));
  }

  /** 발주서 상세 조회 */
  @ApiDocs(PurchaseOrderDocs.GetPurchaseOrder.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<PurchaseOrderResponse>> getPurchaseOrder(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseOrderService.getPurchaseOrder(id, serviceContext);
    return ApiResponse.ok(purchaseMapper.toResponse(result));
  }

  /** 발주서 생성 */
  @ApiDocs(PurchaseOrderDocs.CreatePurchaseOrder.class)
  @PostMapping
  public ResponseEntity<ApiBody<PurchaseOrderResponse>> createPurchaseOrder(
      @RequestBody @Valid CreatePurchaseOrderRequest request, @Context RequestContext context) {
    var command = purchaseMapper.toCommand(request);
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseOrderService.createPurchaseOrder(command, serviceContext);
    return ApiResponse.created(purchaseMapper.toResponse(result));
  }

  /** 발주서 수정 (PENDING 상태만) */
  @ApiDocs(PurchaseOrderDocs.UpdatePurchaseOrder.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<PurchaseOrderResponse>> updatePurchaseOrder(
      @PathVariable Long id,
      @RequestBody @Valid UpdatePurchaseOrderRequest request,
      @Context RequestContext context) {
    var command = purchaseMapper.toCommand(request);
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseOrderService.updatePurchaseOrder(id, command, serviceContext);
    return ApiResponse.ok(purchaseMapper.toResponse(result));
  }

  /** 발주서 삭제 (PENDING 상태만) */
  @ApiDocs(PurchaseOrderDocs.DeletePurchaseOrder.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deletePurchaseOrder(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = purchaseMapper.toServiceContext(context);
    purchaseOrderService.deletePurchaseOrder(id, serviceContext);
    return ApiResponse.noContent();
  }

  /** 발주서 승인 (액션) */
  @ApiDocs(PurchaseOrderDocs.ApprovePurchaseOrder.class)
  @PostMapping("/{id}/approve")
  public ResponseEntity<ApiBody<PurchaseOrderResponse>> approvePurchaseOrder(
      @PathVariable Long id,
      @RequestBody @Valid ApprovePurchaseOrderRequest request,
      @Context RequestContext context) {
    var command = purchaseMapper.toCommand(request);
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseOrderService.approvePurchaseOrder(id, command, serviceContext);
    return ApiResponse.ok(purchaseMapper.toResponse(result));
  }

  /** 발주서 반려 (액션) */
  @ApiDocs(PurchaseOrderDocs.RejectPurchaseOrder.class)
  @PostMapping("/{id}/reject")
  public ResponseEntity<ApiBody<PurchaseOrderResponse>> rejectPurchaseOrder(
      @PathVariable Long id,
      @RequestBody @Valid RejectPurchaseOrderRequest request,
      @Context RequestContext context) {
    var command = purchaseMapper.toCommand(request);
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseOrderService.rejectPurchaseOrder(id, command, serviceContext);
    return ApiResponse.ok(purchaseMapper.toResponse(result));
  }

  /** 발주서 취소 (액션) */
  @ApiDocs(PurchaseOrderDocs.CancelPurchaseOrder.class)
  @PostMapping("/{id}/cancel")
  public ResponseEntity<ApiBody<PurchaseOrderResponse>> cancelPurchaseOrder(
      @PathVariable Long id,
      @RequestBody @Valid CancelPurchaseOrderRequest request,
      @Context RequestContext context) {
    var command = purchaseMapper.toCommand(request);
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseOrderService.cancelPurchaseOrder(id, command, serviceContext);
    return ApiResponse.ok(purchaseMapper.toResponse(result));
  }

  /** 발주서별 입고 목록 조회 */
  @ApiDocs(PurchaseOrderDocs.GetInboundReceipts.class)
  @GetMapping("/{id}/inbound-receipts")
  public ResponseEntity<ApiBody<List<InboundReceiptResponse>>> getInboundReceipts(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = purchaseMapper.toPageRequest(page);
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseOrderService.getInboundReceipts(id, pageRequest, serviceContext);
    return ApiResponse.ok(purchaseMapper.toInboundReceiptResponseList(result));
  }
}
