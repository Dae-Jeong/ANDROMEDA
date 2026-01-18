package me.daejeong.andromeda.common.service.sales.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.sales.CreateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.ReallocateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderAllocationInfo;
import me.daejeong.andromeda.common.dto.sales.SalesOrderItemInfo;
import me.daejeong.andromeda.common.dto.sales.UpdateSalesOrderItemCommand;
import me.daejeong.andromeda.common.repository.sales.SalesOrderAllocationRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderItemRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderRepository;
import me.daejeong.andromeda.common.service.sales.SalesOrderItemService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 판매 주문 항목 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesOrderItemServiceImpl implements SalesOrderItemService {

  private final SalesOrderItemRepository salesOrderItemRepository;
  private final SalesOrderRepository salesOrderRepository;
  private final SalesOrderAllocationRepository salesOrderAllocationRepository;

  @Override
  public List<SalesOrderItemInfo> getSalesOrderItems(Long soId) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public SalesOrderItemInfo addSalesOrderItem(
      Long soId, CreateSalesOrderItemCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public SalesOrderItemInfo updateSalesOrderItem(
      Long soId, Long itemId, UpdateSalesOrderItemCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteSalesOrderItem(Long soId, Long itemId, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<SalesOrderAllocationInfo> getSalesOrderItemAllocations(Long soId, Long itemId) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public SalesOrderItemInfo reallocateSalesOrderItem(
      Long soId, Long itemId, ReallocateSalesOrderItemCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
