package me.daejeong.andromeda.api.controller.purchase;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.purchase.PurchaseOrderItemDocs;
import me.daejeong.andromeda.api.dto.request.purchase.CreatePurchaseOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.purchase.UpdatePurchaseOrderItemRequest;
import me.daejeong.andromeda.api.dto.response.purchase.PurchaseOrderItemResponse;
import me.daejeong.andromeda.api.mapper.purchase.PurchaseMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.purchase.PurchaseOrderItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 발주서 품목 관리 API
 *
 * <p>발주서별 품목 CRUD 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/purchase-orders/{poId}/items")
@RequiredArgsConstructor
public class PurchaseOrderItemController {

  private final PurchaseOrderItemService purchaseOrderItemService;
  private final PurchaseMapper purchaseMapper;

  /** 발주서 품목 목록 조회 */
  @ApiDocs(PurchaseOrderItemDocs.GetPurchaseOrderItems.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<PurchaseOrderItemResponse>>> getPurchaseOrderItems(
      @PathVariable Long poId, @Context RequestContext context) {
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseOrderItemService.getPurchaseOrderItems(poId, serviceContext);
    return ApiResponse.ok(purchaseMapper.toPurchaseOrderItemResponseList(result));
  }

  /** 발주서 품목 추가 */
  @ApiDocs(PurchaseOrderItemDocs.AddPurchaseOrderItem.class)
  @PostMapping
  public ResponseEntity<ApiBody<PurchaseOrderItemResponse>> addPurchaseOrderItem(
      @PathVariable Long poId,
      @RequestBody @Valid CreatePurchaseOrderItemRequest request,
      @Context RequestContext context) {
    var command = purchaseMapper.toCommand(request);
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result = purchaseOrderItemService.addPurchaseOrderItem(poId, command, serviceContext);
    return ApiResponse.created(purchaseMapper.toResponse(result));
  }

  /** 발주서 품목 수정 */
  @ApiDocs(PurchaseOrderItemDocs.UpdatePurchaseOrderItem.class)
  @PatchMapping("/{itemId}")
  public ResponseEntity<ApiBody<PurchaseOrderItemResponse>> updatePurchaseOrderItem(
      @PathVariable Long poId,
      @PathVariable Long itemId,
      @RequestBody @Valid UpdatePurchaseOrderItemRequest request,
      @Context RequestContext context) {
    var command = purchaseMapper.toCommand(request);
    var serviceContext = purchaseMapper.toServiceContext(context);
    var result =
        purchaseOrderItemService.updatePurchaseOrderItem(poId, itemId, command, serviceContext);
    return ApiResponse.ok(purchaseMapper.toResponse(result));
  }

  /** 발주서 품목 삭제 */
  @ApiDocs(PurchaseOrderItemDocs.DeletePurchaseOrderItem.class)
  @DeleteMapping("/{itemId}")
  public ResponseEntity<Void> deletePurchaseOrderItem(
      @PathVariable Long poId, @PathVariable Long itemId, @Context RequestContext context) {
    var serviceContext = purchaseMapper.toServiceContext(context);
    purchaseOrderItemService.deletePurchaseOrderItem(poId, itemId, serviceContext);
    return ApiResponse.noContent();
  }
}
