package me.daejeong.andromeda.api.controller.sales;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.sales.ReallocateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderAllocationResponse;
import me.daejeong.andromeda.api.service.sales.SalesOrderAllocationService;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 판매 주문 LOT 할당 API
 *
 * <p>주문 확정 시 FIFO 순서로 자동 생성되는 LOT 할당 정보를 조회하고 관리합니다.
 *
 * <p>주요 기능:
 *
 * <ul>
 *   <li>주문별 LOT 할당 내역 조회
 *   <li>주문 품목별 LOT 할당 내역 조회
 *   <li>LOT 재할당 (재고 실사 불일치 시)
 * </ul>
 *
 * <p>참고: 할당은 주문 확정 시 자동 생성되므로 별도 생성 API 없음
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class SalesOrderAllocationController {

  private final SalesOrderAllocationService salesOrderAllocationService;

  /**
   * 주문별 LOT 할당 내역 조회
   *
   * @param soId 판매 주문 ID
   * @param context 요청 컨텍스트
   * @return LOT 할당 목록
   */
  @GetMapping("/sales-orders/{soId}/allocations")
  public ResponseEntity<ApiBody<List<SalesOrderAllocationResponse>>> getAllocationsBySalesOrder(
      @PathVariable Long soId, @Context RequestContext context) {
    return ApiResponse.ok(salesOrderAllocationService.getAllocationsBySalesOrder(soId, context));
  }

  /**
   * 주문 품목별 LOT 할당 내역 조회
   *
   * @param itemId 주문 품목 ID
   * @param context 요청 컨텍스트
   * @return LOT 할당 목록
   */
  @GetMapping("/sales-order-items/{itemId}/allocations")
  public ResponseEntity<ApiBody<List<SalesOrderAllocationResponse>>> getAllocationsBySalesOrderItem(
      @PathVariable Long itemId, @Context RequestContext context) {
    return ApiResponse.ok(
        salesOrderAllocationService.getAllocationsBySalesOrderItem(itemId, context));
  }

  /**
   * LOT 재할당
   *
   * <p>재고 실사 후 불일치 발견 시 기존 할당을 해제하고 FIFO 순서로 재할당합니다.
   *
   * @param itemId 주문 품목 ID
   * @param request 재할당 요청 (사유)
   * @param context 요청 컨텍스트
   * @return 재할당된 LOT 할당 목록
   */
  @PostMapping("/sales-order-items/{itemId}/reallocate")
  public ResponseEntity<ApiBody<List<SalesOrderAllocationResponse>>> reallocate(
      @PathVariable Long itemId,
      @RequestBody @Valid ReallocateSalesOrderItemRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(salesOrderAllocationService.reallocate(itemId, request, context));
  }
}
