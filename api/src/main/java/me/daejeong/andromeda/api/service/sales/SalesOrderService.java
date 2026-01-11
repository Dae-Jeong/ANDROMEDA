package me.daejeong.andromeda.api.service.sales;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.sales.CancelSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.ConfirmSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.CreateSalesOrderRequest;
import me.daejeong.andromeda.api.dto.request.sales.UpdateSalesOrderRequest;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderResponse;
import me.daejeong.andromeda.api.dto.response.sales.StockCheckResponse;
import me.daejeong.andromeda.api.dto.search.SalesOrderSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 판매 주문 서비스 */
public interface SalesOrderService {

  /** 판매 주문 목록 조회 */
  List<SalesOrderResponse> getSalesOrders(
      SalesOrderSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 판매 주문 상세 조회 */
  SalesOrderResponse getSalesOrder(Long id, RequestContext context);

  /** 판매 주문 생성 */
  SalesOrderResponse createSalesOrder(CreateSalesOrderRequest request, RequestContext context);

  /** 판매 주문 수정 */
  SalesOrderResponse updateSalesOrder(
      Long id, UpdateSalesOrderRequest request, RequestContext context);

  /** 판매 주문 삭제 */
  void deleteSalesOrder(Long id, RequestContext context);

  /** 판매 주문 확정 */
  SalesOrderResponse confirmSalesOrder(
      Long id, ConfirmSalesOrderRequest request, RequestContext context);

  /** 판매 주문 취소 */
  SalesOrderResponse cancelSalesOrder(
      Long id, CancelSalesOrderRequest request, RequestContext context);

  /** 재고 확인 */
  StockCheckResponse checkStock(Long id, RequestContext context);

  /** 주문별 출고 목록 조회 */
  List<me.daejeong.andromeda.api.dto.response.outbound.OutboundShipmentResponse>
      getOutboundShipments(Long salesOrderId, CursorPageRequest page, RequestContext context);
}
