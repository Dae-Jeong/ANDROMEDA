package me.daejeong.andromeda.api.controller.sales;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.sales.SalesOrderItemDocs;
import me.daejeong.andromeda.api.dto.request.sales.CreateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.sales.ReallocateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.sales.UpdateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderAllocationResponse;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderItemResponse;
import me.daejeong.andromeda.api.mapper.sales.SalesMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.sales.SalesOrderItemService;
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
@Tag(name = "주문 품목", description = "주문별 품목 CRUD, LOT 할당 조회/재할당")
public class SalesOrderItemController {

  private final SalesOrderItemService salesOrderItemService;
  private final SalesMapper salesMapper;

  @ApiDocs(SalesOrderItemDocs.GetSalesOrderItems.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<SalesOrderItemResponse>>> getSalesOrderItems(
      @PathVariable Long soId, @Context RequestContext context) {
    var result = salesOrderItemService.getSalesOrderItems(soId);
    return ApiResponse.ok(salesMapper.toSalesOrderItemResponseList(result));
  }

  @ApiDocs(SalesOrderItemDocs.AddSalesOrderItem.class)
  @PostMapping
  public ResponseEntity<ApiBody<SalesOrderItemResponse>> addSalesOrderItem(
      @PathVariable Long soId,
      @RequestBody @Valid CreateSalesOrderItemRequest request,
      @Context RequestContext context) {
    var command = salesMapper.toCommand(request);
    var serviceContext = salesMapper.toServiceContext(context);
    var result = salesOrderItemService.addSalesOrderItem(soId, command, serviceContext);
    return ApiResponse.created(salesMapper.toResponse(result));
  }

  @ApiDocs(SalesOrderItemDocs.UpdateSalesOrderItem.class)
  @PatchMapping("/{itemId}")
  public ResponseEntity<ApiBody<SalesOrderItemResponse>> updateSalesOrderItem(
      @PathVariable Long soId,
      @PathVariable Long itemId,
      @RequestBody @Valid UpdateSalesOrderItemRequest request,
      @Context RequestContext context) {
    var command = salesMapper.toCommand(request);
    var serviceContext = salesMapper.toServiceContext(context);
    var result = salesOrderItemService.updateSalesOrderItem(soId, itemId, command, serviceContext);
    return ApiResponse.ok(salesMapper.toResponse(result));
  }

  @ApiDocs(SalesOrderItemDocs.DeleteSalesOrderItem.class)
  @DeleteMapping("/{itemId}")
  public ResponseEntity<Void> deleteSalesOrderItem(
      @PathVariable Long soId, @PathVariable Long itemId, @Context RequestContext context) {
    var serviceContext = salesMapper.toServiceContext(context);
    salesOrderItemService.deleteSalesOrderItem(soId, itemId, serviceContext);
    return ApiResponse.noContent();
  }

  @ApiDocs(SalesOrderItemDocs.GetSalesOrderItemAllocations.class)
  @GetMapping("/{itemId}/allocations")
  public ResponseEntity<ApiBody<List<SalesOrderAllocationResponse>>> getSalesOrderItemAllocations(
      @PathVariable Long soId, @PathVariable Long itemId, @Context RequestContext context) {
    var result = salesOrderItemService.getSalesOrderItemAllocations(soId, itemId);
    return ApiResponse.ok(salesMapper.toSalesOrderAllocationResponseList(result));
  }

  @ApiDocs(SalesOrderItemDocs.ReallocateSalesOrderItem.class)
  @PostMapping("/{itemId}/reallocate")
  public ResponseEntity<ApiBody<SalesOrderItemResponse>> reallocateSalesOrderItem(
      @PathVariable Long soId,
      @PathVariable Long itemId,
      @RequestBody @Valid ReallocateSalesOrderItemRequest request,
      @Context RequestContext context) {
    var command = salesMapper.toCommand(request);
    var serviceContext = salesMapper.toServiceContext(context);
    var result =
        salesOrderItemService.reallocateSalesOrderItem(soId, itemId, command, serviceContext);
    return ApiResponse.ok(salesMapper.toResponse(result));
  }
}
