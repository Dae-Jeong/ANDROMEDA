package me.daejeong.andromeda.common.service.sales;

import java.util.List;
import me.daejeong.andromeda.common.dto.sales.CreateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.ReallocateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderAllocationInfo;
import me.daejeong.andromeda.common.dto.sales.SalesOrderItemInfo;
import me.daejeong.andromeda.common.dto.sales.UpdateSalesOrderItemCommand;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 판매 주문 항목 서비스 */
public interface SalesOrderItemService {

  /** 판매 주문 항목 목록 조회 */
  List<SalesOrderItemInfo> getSalesOrderItems(Long soId);

  /** 판매 주문 항목 추가 */
  SalesOrderItemInfo addSalesOrderItem(
      Long soId, CreateSalesOrderItemCommand command, ServiceContext context);

  /** 판매 주문 항목 수정 */
  SalesOrderItemInfo updateSalesOrderItem(
      Long soId, Long itemId, UpdateSalesOrderItemCommand command, ServiceContext context);

  /** 판매 주문 항목 삭제 */
  void deleteSalesOrderItem(Long soId, Long itemId, ServiceContext context);

  /** 판매 주문 항목 할당 내역 조회 */
  List<SalesOrderAllocationInfo> getSalesOrderItemAllocations(Long soId, Long itemId);

  /** 판매 주문 항목 재할당 */
  SalesOrderItemInfo reallocateSalesOrderItem(
      Long soId, Long itemId, ReallocateSalesOrderItemCommand command, ServiceContext context);
}
