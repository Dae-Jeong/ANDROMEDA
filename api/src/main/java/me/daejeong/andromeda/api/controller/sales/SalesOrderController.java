package me.daejeong.andromeda.api.controller.sales;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.sales.CancelSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.ConfirmSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.CreateSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.UpdateSalesOrderRequest;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderResponse;
import me.daejeong.andromeda.api.dto.response.sales.StockCheckResponse;
import me.daejeong.andromeda.api.dto.search.SalesOrderSearchCriteria;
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
 * 주문 관리 API
 *
 * <p>주문 CRUD, 확정/취소 워크플로우, 재고 확인 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/sales-orders")
@RequiredArgsConstructor
public class SalesOrderController {

  // private final SalesOrderService salesOrderService;

  /** 주문 목록 조회 */
  @GetMapping
  public ApiResponse<List<SalesOrderResponse>> getSalesOrders(
      @ModelAttribute SalesOrderSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("SalesOrderService 구현 필요");
  }

  /** 주문 상세 조회 */
  @GetMapping("/{id}")
  public ApiResponse<SalesOrderResponse> getSalesOrder(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("SalesOrderService 구현 필요");
  }

  /** 주문 생성 */
  @PostMapping
  public ApiResponse<SalesOrderResponse> createSalesOrder(
      @RequestBody @Valid CreateSalesOrderRequest request, @Context RequestContext context) {
    throw new UnsupportedOperationException("SalesOrderService 구현 필요");
  }

  /** 주문 수정 (PENDING 상태만) */
  @PatchMapping("/{id}")
  public ApiResponse<SalesOrderResponse> updateSalesOrder(
      @PathVariable Long id,
      @RequestBody @Valid UpdateSalesOrderRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("SalesOrderService 구현 필요");
  }

  /** 주문 삭제 (PENDING 상태만) */
  @DeleteMapping("/{id}")
  public ApiResponse<Void> deleteSalesOrder(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("SalesOrderService 구현 필요");
  }

  /** 주문 확정 (액션) - FIFO 재고 할당 */
  @PostMapping("/{id}/confirm")
  public ApiResponse<SalesOrderResponse> confirmSalesOrder(
      @PathVariable Long id,
      @RequestBody @Valid ConfirmSalesOrderRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("SalesOrderService 구현 필요");
  }

  /** 주문 취소 (액션) - 예약 해제 */
  @PostMapping("/{id}/cancel")
  public ApiResponse<SalesOrderResponse> cancelSalesOrder(
      @PathVariable Long id,
      @RequestBody @Valid CancelSalesOrderRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("SalesOrderService 구현 필요");
  }

  /** 주문 재고 확인 */
  @GetMapping("/{id}/stock-check")
  public ApiResponse<StockCheckResponse> checkStock(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("SalesOrderService 구현 필요");
  }
}
