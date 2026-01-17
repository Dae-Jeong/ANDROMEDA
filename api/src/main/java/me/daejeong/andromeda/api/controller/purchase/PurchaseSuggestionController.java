package me.daejeong.andromeda.api.controller.purchase;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.purchase.PurchaseSuggestionDocs;
import me.daejeong.andromeda.api.dto.request.purchase.ApprovePurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.request.purchase.BulkApprovePurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.request.purchase.GeneratePurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.request.purchase.RejectPurchaseSuggestionRequest;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseOrderResponse;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseSuggestionResponse;
import me.daejeong.andromeda.api.mapper.purchase.PurchaseMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.purchase.PurchaseSuggestionService;
import org.springframework.http.ResponseEntity;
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

  private final PurchaseSuggestionService purchaseSuggestionService;
  private final PurchaseMapper purchaseMapper;

  /** 발주 제안 목록 조회 */
  @ApiDocs(PurchaseSuggestionDocs.GetPurchaseSuggestions.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<PurchaseSuggestionResponse>>> getPurchaseSuggestions(
      @ModelAttribute CursorPageRequest page, @Context RequestContext context) {
    var pageRequest = purchaseMapper.toPageRequest(page);
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseSuggestionService.getPurchaseSuggestions(pageRequest, serviceContext);
    return ApiResponse.ok(purchaseMapper.toPurchaseSuggestionResponseList(result));
  }

  /** 발주 제안 상세 조회 */
  @ApiDocs(PurchaseSuggestionDocs.GetPurchaseSuggestion.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<PurchaseSuggestionResponse>> getPurchaseSuggestion(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseSuggestionService.getPurchaseSuggestion(id, serviceContext);
    return ApiResponse.ok(purchaseMapper.toResponse(result));
  }

  /** 발주 제안 수동 생성 */
  @ApiDocs(PurchaseSuggestionDocs.GeneratePurchaseSuggestions.class)
  @PostMapping("/generate")
  public ResponseEntity<ApiBody<List<PurchaseSuggestionResponse>>> generatePurchaseSuggestions(
      @RequestBody @Valid GeneratePurchaseSuggestionRequest request,
      @Context RequestContext context) {
    var command = purchaseMapper.toCommand(request);
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseSuggestionService.generatePurchaseSuggestions(command, serviceContext);
    return ApiResponse.created(purchaseMapper.toPurchaseSuggestionResponseList(result));
  }

  /** 발주 제안 승인 (발주서 생성) */
  @ApiDocs(PurchaseSuggestionDocs.ApprovePurchaseSuggestion.class)
  @PostMapping("/{id}/approve")
  public ResponseEntity<ApiBody<PurchaseOrderResponse>> approvePurchaseSuggestion(
      @PathVariable Long id,
      @RequestBody @Valid ApprovePurchaseSuggestionRequest request,
      @Context RequestContext context) {
    var command = purchaseMapper.toCommand(request);
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseSuggestionService.approvePurchaseSuggestion(id, command, serviceContext);
    return ApiResponse.ok(purchaseMapper.toResponse(result));
  }

  /** 발주 제안 반려 */
  @ApiDocs(PurchaseSuggestionDocs.RejectPurchaseSuggestion.class)
  @PostMapping("/{id}/reject")
  public ResponseEntity<ApiBody<PurchaseSuggestionResponse>> rejectPurchaseSuggestion(
      @PathVariable Long id,
      @RequestBody @Valid RejectPurchaseSuggestionRequest request,
      @Context RequestContext context) {
    var command = purchaseMapper.toCommand(request);
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseSuggestionService.rejectPurchaseSuggestion(id, command, serviceContext);
    return ApiResponse.ok(purchaseMapper.toResponse(result));
  }

  /** 발주 제안 일괄 승인 */
  @ApiDocs(PurchaseSuggestionDocs.BulkApprovePurchaseSuggestions.class)
  @PostMapping("/bulk-approve")
  public ResponseEntity<ApiBody<List<PurchaseOrderResponse>>> bulkApprovePurchaseSuggestions(
      @RequestBody @Valid BulkApprovePurchaseSuggestionRequest request,
      @Context RequestContext context) {
    var command = purchaseMapper.toCommand(request);
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseSuggestionService.bulkApprovePurchaseSuggestions(command, serviceContext);
    return ApiResponse.ok(purchaseMapper.toPurchaseOrderResponseList(result));
  }
}
