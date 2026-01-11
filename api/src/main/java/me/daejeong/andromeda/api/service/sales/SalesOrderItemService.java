package me.daejeong.andromeda.api.service.sales;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.sales.CreateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.sales.ReallocateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.request.sales.UpdateSalesOrderItemRequest;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderAllocationResponse;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderItemResponse;
import me.daejeong.andromeda.api.support.RequestContext;

/** 판매 주문 항목 서비스 */
public interface SalesOrderItemService {

  /** 판매 주문 항목 목록 조회 */
  List<SalesOrderItemResponse> getSalesOrderItems(Long soId, RequestContext context);

  /** 판매 주문 항목 추가 */
  SalesOrderItemResponse addSalesOrderItem(
      Long soId, CreateSalesOrderItemRequest request, RequestContext context);

  /** 판매 주문 항목 수정 */
  SalesOrderItemResponse updateSalesOrderItem(
      Long soId, Long itemId, UpdateSalesOrderItemRequest request, RequestContext context);

  /** 판매 주문 항목 삭제 */
  void deleteSalesOrderItem(Long soId, Long itemId, RequestContext context);

  /** 판매 주문 항목 할당 내역 조회 */
  List<SalesOrderAllocationResponse> getSalesOrderItemAllocations(
      Long soId, Long itemId, RequestContext context);

  /** 판매 주문 항목 재할당 */
  SalesOrderItemResponse reallocateSalesOrderItem(
      Long soId, Long itemId, ReallocateSalesOrderItemRequest request, RequestContext context);
}
