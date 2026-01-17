package me.daejeong.andromeda.common.service.sales;

import java.util.List;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentInfo;
import me.daejeong.andromeda.common.dto.sales.CancelSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.ConfirmSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.CreateSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderInfo;
import me.daejeong.andromeda.common.dto.sales.SalesOrderSearchCondition;
import me.daejeong.andromeda.common.dto.sales.StockCheckInfo;
import me.daejeong.andromeda.common.dto.sales.UpdateSalesOrderCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 판매 주문 서비스 */
public interface SalesOrderService {

  /** 판매 주문 목록 조회 */
  List<SalesOrderInfo> getSalesOrders(SalesOrderSearchCondition condition, PageRequest page);

  /** 판매 주문 상세 조회 */
  SalesOrderInfo getSalesOrder(Long id);

  /** 판매 주문 생성 */
  SalesOrderInfo createSalesOrder(CreateSalesOrderCommand command, ServiceContext context);

  /** 판매 주문 수정 */
  SalesOrderInfo updateSalesOrder(Long id, UpdateSalesOrderCommand command, ServiceContext context);

  /** 판매 주문 삭제 */
  void deleteSalesOrder(Long id, ServiceContext context);

  /** 판매 주문 확정 */
  SalesOrderInfo confirmSalesOrder(
      Long id, ConfirmSalesOrderCommand command, ServiceContext context);

  /** 판매 주문 취소 */
  SalesOrderInfo cancelSalesOrder(Long id, CancelSalesOrderCommand command, ServiceContext context);

  /** 재고 확인 */
  StockCheckInfo checkStock(Long id);

  /** 주문별 출고 목록 조회 */
  List<OutboundShipmentInfo> getOutboundShipments(Long salesOrderId, PageRequest page);
}
