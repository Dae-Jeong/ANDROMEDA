package me.daejeong.andromeda.api.controller.sales;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.sales.SalesOrderAllocationDocs;
import me.daejeong.andromeda.api.dto.request.sales.ReallocateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderAllocationResponse;
import me.daejeong.andromeda.api.mapper.sales.SalesMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.sales.SalesOrderAllocationService;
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
@Tag(name = "주문 LOT 할당", description = "주문별/품목별 LOT 할당 조회, 재할당")
public class SalesOrderAllocationController {

  private final SalesOrderAllocationService salesOrderAllocationService;
  private final SalesMapper salesMapper;

  @ApiDocs(SalesOrderAllocationDocs.GetAllocationsBySalesOrder.class)
  @GetMapping("/sales-orders/{soId}/allocations")
  public ResponseEntity<ApiBody<List<SalesOrderAllocationResponse>>> getAllocationsBySalesOrder(
      @PathVariable Long soId, @Context RequestContext context) {
    var result = salesOrderAllocationService.getAllocationsBySalesOrder(soId);
    return ApiResponse.ok(salesMapper.toSalesOrderAllocationResponseList(result));
  }

  @ApiDocs(SalesOrderAllocationDocs.GetAllocationsBySalesOrderItem.class)
  @GetMapping("/sales-order-items/{itemId}/allocations")
  public ResponseEntity<ApiBody<List<SalesOrderAllocationResponse>>> getAllocationsBySalesOrderItem(
      @PathVariable Long itemId, @Context RequestContext context) {
    var result = salesOrderAllocationService.getAllocationsBySalesOrderItem(itemId);
    return ApiResponse.ok(salesMapper.toSalesOrderAllocationResponseList(result));
  }

  @ApiDocs(SalesOrderAllocationDocs.Reallocate.class)
  @PostMapping("/sales-order-items/{itemId}/reallocate")
  public ResponseEntity<ApiBody<List<SalesOrderAllocationResponse>>> reallocate(
      @PathVariable Long itemId,
      @RequestBody @Valid ReallocateSalesOrderItemRequest request,
      @Context RequestContext context) {
    var command = salesMapper.toCommand(request);
    var serviceContext = salesMapper.toServiceContext(context);
    var result = salesOrderAllocationService.reallocate(itemId, command, serviceContext);
    return ApiResponse.ok(salesMapper.toSalesOrderAllocationResponseList(result));
  }
}
