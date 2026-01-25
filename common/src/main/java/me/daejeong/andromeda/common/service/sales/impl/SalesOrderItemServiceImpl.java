package me.daejeong.andromeda.common.service.sales.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.sales.SalesOrderAllocation;
import me.daejeong.andromeda.common.domain.sales.SalesOrderItem;
import me.daejeong.andromeda.common.dto.sales.CreateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.ReallocateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderAllocationInfo;
import me.daejeong.andromeda.common.dto.sales.SalesOrderItemInfo;
import me.daejeong.andromeda.common.dto.sales.UpdateSalesOrderItemCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.repository.product.ProductUnitRepository;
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
  private final ProductRepository productRepository;
  private final ProductUnitRepository productUnitRepository;

  @Override
  public List<SalesOrderItemInfo> getSalesOrderItems(Long soId) {
    var items = salesOrderItemRepository.findBySalesOrderId(soId);
    return items.stream().map(this::toInfo).toList();
  }

  @Override
  @Transactional
  public SalesOrderItemInfo addSalesOrderItem(
      Long soId, CreateSalesOrderItemCommand command, ServiceContext context) {
    var salesOrder =
        salesOrderRepository
            .findById(soId)
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_001));

    var product =
        productRepository
            .findById(command.productId())
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_001));

    var productUnit =
        productUnitRepository
            .findByProductIdAndUnit_Code(command.productId(), command.unit())
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_004));

    var salesOrderItem =
        SalesOrderItem.builder()
            .salesOrder(salesOrder)
            .product(product)
            .quantity(command.quantity())
            .unitSnapshot(productUnit.getUnit().getCode())
            .conversionRateSnapshot(productUnit.getConversionRate())
            .unitPrice(command.unitPrice())
            .notes(command.notes())
            .build();

    var saved = salesOrderItemRepository.save(salesOrderItem);
    salesOrder.addItem(saved);

    return toInfo(saved);
  }

  @Override
  @Transactional
  public SalesOrderItemInfo updateSalesOrderItem(
      Long soId, Long itemId, UpdateSalesOrderItemCommand command, ServiceContext context) {
    var salesOrder =
        salesOrderRepository
            .findById(soId)
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_001));

    var salesOrderItem =
        salesOrderItemRepository
            .findById(itemId)
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_005));

    var productUnit =
        productUnitRepository
            .findByProductIdAndUnit_Code(salesOrderItem.getProduct().getId(), command.unit())
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_004));

    salesOrderItem.update(
        command.quantity(),
        productUnit.getUnit().getCode(),
        productUnit.getConversionRate(),
        command.unitPrice(),
        command.notes());

    salesOrder.recalculateTotalAmount();

    return toInfo(salesOrderItem);
  }

  @Override
  @Transactional
  public void deleteSalesOrderItem(Long soId, Long itemId, ServiceContext context) {
    var salesOrder =
        salesOrderRepository
            .findById(soId)
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_001));

    var salesOrderItem =
        salesOrderItemRepository
            .findById(itemId)
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_005));

    if (!"PENDING".equals(salesOrder.getStatus())) {
      throw new BusinessException(ErrorCode.SALES_002);
    }

    salesOrder.removeItem(salesOrderItem);
    salesOrderItemRepository.delete(salesOrderItem);
  }

  @Override
  public List<SalesOrderAllocationInfo> getSalesOrderItemAllocations(Long soId, Long itemId) {
    var allocations = salesOrderAllocationRepository.findBySalesOrderItemId(itemId);
    return allocations.stream().map(this::toAllocationInfo).toList();
  }

  @Override
  @Transactional
  public SalesOrderItemInfo reallocateSalesOrderItem(
      Long soId, Long itemId, ReallocateSalesOrderItemCommand command, ServiceContext context) {
    salesOrderRepository
        .findById(soId)
        .orElseThrow(() -> new BusinessException(ErrorCode.SALES_001));

    var salesOrderItem =
        salesOrderItemRepository
            .findById(itemId)
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_005));

    // TODO: 실제 재할당 로직 구현 (기존 할당 해제 → 새로운 FIFO 기준 재할당)

    return toInfo(salesOrderItem);
  }

  private SalesOrderItemInfo toInfo(SalesOrderItem item) {
    return SalesOrderItemInfo.builder()
        .id(item.getId())
        .productId(item.getProduct().getId())
        .productCode(item.getProduct().getCode())
        .productName(item.getProduct().getName())
        .quantity(item.getQuantity())
        .unitSnapshot(item.getUnitSnapshot())
        .conversionRateSnapshot(item.getConversionRateSnapshot())
        .baseQuantity(item.getBaseQuantity())
        .unitPrice(item.getUnitPrice())
        .amount(item.getAmount())
        .shippedQuantity(item.getShippedQuantity())
        .remainingQuantity(item.getRemainingQuantity())
        .notes(item.getNotes())
        .build();
  }

  private SalesOrderAllocationInfo toAllocationInfo(SalesOrderAllocation allocation) {
    var lot = allocation.getLot();
    var location = allocation.getLocation();

    return SalesOrderAllocationInfo.builder()
        .id(allocation.getId())
        .salesOrderItemId(allocation.getSalesOrderItem().getId())
        .lotId(lot.getId())
        .lotNumber(lot.getLotNumber())
        .manufactureDate(lot.getManufactureDate())
        .expirationDate(lot.getExpirationDate())
        .allocatedQuantity(allocation.getAllocatedQuantity())
        .locationId(location.getId())
        .locationCode(location.getCode())
        .picked(allocation.getPicked())
        .build();
  }
}
