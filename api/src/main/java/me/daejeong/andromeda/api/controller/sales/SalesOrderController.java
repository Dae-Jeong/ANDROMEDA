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
import me.daejeong.andromeda.api.service.sales.SalesOrderService;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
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

  @ApiDocs(SalesOrderDocs.GetSalesOrders.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<SalesOrderResponse>>> getSalesOrders(
      @ModelAttribute SalesOrderSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    return ApiResponse.ok(salesOrderService.getSalesOrders(criteria, page, context));
  }

  @ApiDocs(SalesOrderDocs.GetSalesOrder.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<SalesOrderResponse>> getSalesOrder(
      @PathVariable Long id, @Context RequestContext context) {
    return ApiResponse.ok(salesOrderService.getSalesOrder(id, context));
  }

  @ApiDocs(SalesOrderDocs.CreateSalesOrder.class)
  @PostMapping
  public ResponseEntity<ApiBody<SalesOrderResponse>> createSalesOrder(
      @RequestBody @Valid CreateSalesOrderRequest request, @Context RequestContext context) {
    return ApiResponse.created(salesOrderService.createSalesOrder(request, context));
  }

  @ApiDocs(SalesOrderDocs.UpdateSalesOrder.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<SalesOrderResponse>> updateSalesOrder(
      @PathVariable Long id,
      @RequestBody @Valid UpdateSalesOrderRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(salesOrderService.updateSalesOrder(id, request, context));
  }

  @ApiDocs(SalesOrderDocs.DeleteSalesOrder.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteSalesOrder(
      @PathVariable Long id, @Context RequestContext context) {
    salesOrderService.deleteSalesOrder(id, context);
    return ApiResponse.noContent();
  }

  @ApiDocs(SalesOrderDocs.ConfirmSalesOrder.class)
  @PostMapping("/{id}/confirm")
  public ResponseEntity<ApiBody<SalesOrderResponse>> confirmSalesOrder(
      @PathVariable Long id,
      @RequestBody @Valid ConfirmSalesOrderRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(salesOrderService.confirmSalesOrder(id, request, context));
  }

  @ApiDocs(SalesOrderDocs.CancelSalesOrder.class)
  @PostMapping("/{id}/cancel")
  public ResponseEntity<ApiBody<SalesOrderResponse>> cancelSalesOrder(
      @PathVariable Long id,
      @RequestBody @Valid CancelSalesOrderRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(salesOrderService.cancelSalesOrder(id, request, context));
  }

  @ApiDocs(SalesOrderDocs.CheckStock.class)
  @GetMapping("/{id}/stock-check")
  public ResponseEntity<ApiBody<StockCheckResponse>> checkStock(
      @PathVariable Long id, @Context RequestContext context) {
    return ApiResponse.ok(salesOrderService.checkStock(id, context));
  }

  @ApiDocs(SalesOrderDocs.GetOutboundShipments.class)
  @GetMapping("/{id}/outbound-shipments")
  public ResponseEntity<ApiBody<List<OutboundShipmentResponse>>> getOutboundShipments(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    return ApiResponse.ok(salesOrderService.getOutboundShipments(id, page, context));
  }
}
