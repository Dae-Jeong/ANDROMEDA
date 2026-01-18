package me.daejeong.andromeda.common.service.sales.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.sales.ReallocateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderAllocationInfo;
import me.daejeong.andromeda.common.repository.inventory.InventoryRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderAllocationRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderItemRepository;
import me.daejeong.andromeda.common.service.sales.SalesOrderAllocationService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 판매 주문 LOT 할당 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesOrderAllocationServiceImpl implements SalesOrderAllocationService {

  private final SalesOrderAllocationRepository salesOrderAllocationRepository;
  private final SalesOrderItemRepository salesOrderItemRepository;
  private final InventoryRepository inventoryRepository;

  @Override
  public List<SalesOrderAllocationInfo> getAllocationsBySalesOrder(Long salesOrderId) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<SalesOrderAllocationInfo> getAllocationsBySalesOrderItem(Long salesOrderItemId) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public List<SalesOrderAllocationInfo> allocateInventory(
      Long salesOrderItemId, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deallocateInventory(Long salesOrderItemId, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public List<SalesOrderAllocationInfo> reallocate(
      Long salesOrderItemId, ReallocateSalesOrderItemCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
