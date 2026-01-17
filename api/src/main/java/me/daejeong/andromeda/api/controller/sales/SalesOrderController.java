package me.daejeong.andromeda.api.controller.sales;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.sales.SalesOrderDocs;
import me.daejeong.andromeda.api.dto.request.sales.CancelSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.ConfirmSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.CreateSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.UpdateSalesOrderRequest;
import me.daejeong.andromeda.api.dto.response.outbound.OutboundShipmentResponse;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderResponse;
import me.daejeong.andromeda.api.dto.response.sales.StockCheckResponse;
import me.daejeong.andromeda.api.dto.search.SalesOrderSearchCriteria;
import me.daejeong.andromeda.api.mapper.sales.SalesMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.sales.SalesOrderService;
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
 * 주문 관리 API
 *
 * <p>주문 CRUD, 확정/취소 워크플로우, 재고 확인 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/sales-orders")
@RequiredArgsConstructor
@Tag(name = "주문", description = "주문 CRUD, 확정/취소, 재고 확인, 출고 조회")
public class SalesOrderController {

  private final SalesOrderService salesOrderService;
  private final SalesMapper salesMapper;

  @ApiDocs(SalesOrderDocs.GetSalesOrders.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<SalesOrderResponse>>> getSalesOrders(
      @ModelAttribute SalesOrderSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = salesMapper.toCondition(criteria);
    var pageRequest = salesMapper.toPageRequest(page);
    var result = salesOrderService.getSalesOrders(condition, pageRequest);
    return ApiResponse.ok(salesMapper.toSalesOrderResponseList(result));
  }

  @ApiDocs(SalesOrderDocs.GetSalesOrder.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<SalesOrderResponse>> getSalesOrder(
      @PathVariable Long id, @Context RequestContext context) {
    var result = salesOrderService.getSalesOrder(id);
    return ApiResponse.ok(salesMapper.toResponse(result));
  }

  @ApiDocs(SalesOrderDocs.CreateSalesOrder.class)
  @PostMapping
  public ResponseEntity<ApiBody<SalesOrderResponse>> createSalesOrder(
      @RequestBody @Valid CreateSalesOrderRequest request, @Context RequestContext context) {
    var command = salesMapper.toCommand(request);
    var serviceContext = salesMapper.toServiceContext(context);
    var result = salesOrderService.createSalesOrder(command, serviceContext);
    return ApiResponse.created(salesMapper.toResponse(result));
  }

  @ApiDocs(SalesOrderDocs.UpdateSalesOrder.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<SalesOrderResponse>> updateSalesOrder(
      @PathVariable Long id,
      @RequestBody @Valid UpdateSalesOrderRequest request,
      @Context RequestContext context) {
    var command = salesMapper.toCommand(request);
    var serviceContext = salesMapper.toServiceContext(context);
    var result = salesOrderService.updateSalesOrder(id, command, serviceContext);
    return ApiResponse.ok(salesMapper.toResponse(result));
  }

  @ApiDocs(SalesOrderDocs.DeleteSalesOrder.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteSalesOrder(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = salesMapper.toServiceContext(context);
    salesOrderService.deleteSalesOrder(id, serviceContext);
    return ApiResponse.noContent();
  }

  @ApiDocs(SalesOrderDocs.ConfirmSalesOrder.class)
  @PostMapping("/{id}/confirm")
  public ResponseEntity<ApiBody<SalesOrderResponse>> confirmSalesOrder(
      @PathVariable Long id,
      @RequestBody @Valid ConfirmSalesOrderRequest request,
      @Context RequestContext context) {
    var command = salesMapper.toCommand(request);
    var serviceContext = salesMapper.toServiceContext(context);
    var result = salesOrderService.confirmSalesOrder(id, command, serviceContext);
    return ApiResponse.ok(salesMapper.toResponse(result));
  }

  @ApiDocs(SalesOrderDocs.CancelSalesOrder.class)
  @PostMapping("/{id}/cancel")
  public ResponseEntity<ApiBody<SalesOrderResponse>> cancelSalesOrder(
      @PathVariable Long id,
      @RequestBody @Valid CancelSalesOrderRequest request,
      @Context RequestContext context) {
    var command = salesMapper.toCommand(request);
    var serviceContext = salesMapper.toServiceContext(context);
    var result = salesOrderService.cancelSalesOrder(id, command, serviceContext);
    return ApiResponse.ok(salesMapper.toResponse(result));
  }

  @ApiDocs(SalesOrderDocs.CheckStock.class)
  @GetMapping("/{id}/stock-check")
  public ResponseEntity<ApiBody<StockCheckResponse>> checkStock(
      @PathVariable Long id, @Context RequestContext context) {
    var result = salesOrderService.checkStock(id);
    return ApiResponse.ok(salesMapper.toResponse(result));
  }

  @ApiDocs(SalesOrderDocs.GetOutboundShipments.class)
  @GetMapping("/{id}/outbound-shipments")
  public ResponseEntity<ApiBody<List<OutboundShipmentResponse>>> getOutboundShipments(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = salesMapper.toPageRequest(page);
    var result = salesOrderService.getOutboundShipments(id, pageRequest);
    return ApiResponse.ok(salesMapper.toOutboundShipmentResponseList(result));
  }
}
