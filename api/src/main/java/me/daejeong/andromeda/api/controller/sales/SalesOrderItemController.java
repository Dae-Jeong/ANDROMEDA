package me.daejeong.andromeda.api.controller.sales;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.sales.CreateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.sales.ReallocateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.sales.UpdateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderAllocationResponse;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderItemResponse;
import me.daejeong.andromeda.api.service.sales.SalesOrderItemService;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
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
 * 주문 품목 관리 API
 *
 * <p>주문별 품목 CRUD, LOT 할당 조회/재할당 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/sales-orders/{soId}/items")
@RequiredArgsConstructor
public class SalesOrderItemController {

  private final SalesOrderItemService salesOrderItemService;

  /** 주문 품목 목록 조회 */
  @GetMapping
  public ResponseEntity<ApiBody<List<SalesOrderItemResponse>>> getSalesOrderItems(
      @PathVariable Long soId, @Context RequestContext context) {
    return ApiResponse.ok(salesOrderItemService.getSalesOrderItems(soId, context));
  }

  /** 주문 품목 추가 */
  @PostMapping
  public ResponseEntity<ApiBody<SalesOrderItemResponse>> addSalesOrderItem(
      @PathVariable Long soId,
      @RequestBody @Valid CreateSalesOrderItemRequest request,
      @Context RequestContext context) {
    return ApiResponse.created(salesOrderItemService.addSalesOrderItem(soId, request, context));
  }

  /** 주문 품목 수정 */
  @PatchMapping("/{itemId}")
  public ResponseEntity<ApiBody<SalesOrderItemResponse>> updateSalesOrderItem(
      @PathVariable Long soId,
      @PathVariable Long itemId,
      @RequestBody @Valid UpdateSalesOrderItemRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(
        salesOrderItemService.updateSalesOrderItem(soId, itemId, request, context));
  }

  /** 주문 품목 삭제 */
  @DeleteMapping("/{itemId}")
  public ResponseEntity<Void> deleteSalesOrderItem(
      @PathVariable Long soId, @PathVariable Long itemId, @Context RequestContext context) {
    salesOrderItemService.deleteSalesOrderItem(soId, itemId, context);
    return ApiResponse.noContent();
  }

  /** 주문 품목별 LOT 할당 조회 */
  @GetMapping("/{itemId}/allocations")
  public ResponseEntity<ApiBody<List<SalesOrderAllocationResponse>>> getSalesOrderItemAllocations(
      @PathVariable Long soId, @PathVariable Long itemId, @Context RequestContext context) {
    return ApiResponse.ok(
        salesOrderItemService.getSalesOrderItemAllocations(soId, itemId, context));
  }

  /** 주문 품목 재할당 (수동 LOT 지정) */
  @PostMapping("/{itemId}/reallocate")
  public ResponseEntity<ApiBody<SalesOrderItemResponse>> reallocateSalesOrderItem(
      @PathVariable Long soId,
      @PathVariable Long itemId,
      @RequestBody @Valid ReallocateSalesOrderItemRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(
        salesOrderItemService.reallocateSalesOrderItem(soId, itemId, request, context));
  }
}
