package me.daejeong.andromeda.common.service.sales.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentInfo;
import me.daejeong.andromeda.common.dto.sales.CancelSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.ConfirmSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.CreateSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderInfo;
import me.daejeong.andromeda.common.dto.sales.SalesOrderSearchCondition;
import me.daejeong.andromeda.common.dto.sales.StockCheckInfo;
import me.daejeong.andromeda.common.dto.sales.UpdateSalesOrderCommand;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderRepository;
import me.daejeong.andromeda.common.service.sales.SalesOrderService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 판매 주문 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesOrderServiceImpl implements SalesOrderService {

  private final SalesOrderRepository salesOrderRepository;
  private final OutboundShipmentRepository outboundShipmentRepository;

  @Override
  public List<SalesOrderInfo> getSalesOrders(
      SalesOrderSearchCondition condition, PageRequest page) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public SalesOrderInfo getSalesOrder(Long id) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public SalesOrderInfo createSalesOrder(CreateSalesOrderCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public SalesOrderInfo updateSalesOrder(
      Long id, UpdateSalesOrderCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteSalesOrder(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public SalesOrderInfo confirmSalesOrder(
      Long id, ConfirmSalesOrderCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public SalesOrderInfo cancelSalesOrder(
      Long id, CancelSalesOrderCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public StockCheckInfo checkStock(Long id) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<OutboundShipmentInfo> getOutboundShipments(Long salesOrderId, PageRequest page) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
