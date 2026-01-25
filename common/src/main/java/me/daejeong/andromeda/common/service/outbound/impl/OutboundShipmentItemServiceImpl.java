package me.daejeong.andromeda.common.service.outbound.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.outbound.OutboundShipmentItem;
import me.daejeong.andromeda.common.dto.outbound.CreateOutboundShipmentItemCommand;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentItemInfo;
import me.daejeong.andromeda.common.dto.outbound.UpdateOutboundShipmentItemCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentItemRepository;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderItemRepository;
import me.daejeong.andromeda.common.service.outbound.OutboundShipmentItemService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 출고 배송 항목 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OutboundShipmentItemServiceImpl implements OutboundShipmentItemService {

  private final OutboundShipmentItemRepository outboundShipmentItemRepository;
  private final OutboundShipmentRepository outboundShipmentRepository;
  private final SalesOrderItemRepository salesOrderItemRepository;

  @Override
  public List<OutboundShipmentItemInfo> getOutboundShipmentItems(
      Long shipmentId, ServiceContext context) {
    // 출고 존재 확인
    outboundShipmentRepository
        .findById(shipmentId)
        .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    return outboundShipmentItemRepository.findByOutboundShipmentId(shipmentId).stream()
        .map(this::toInfo)
        .toList();
  }

  @Override
  @Transactional
  public OutboundShipmentItemInfo addOutboundShipmentItem(
      Long shipmentId, CreateOutboundShipmentItemCommand command, ServiceContext context) {
    var outboundShipment =
        outboundShipmentRepository
            .findById(shipmentId)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    var salesOrderItem =
        salesOrderItemRepository
            .findById(command.salesOrderItemId())
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_001));

    var item =
        OutboundShipmentItem.builder()
            .outboundShipment(outboundShipment)
            .salesOrderItem(salesOrderItem)
            .product(salesOrderItem.getProduct())
            .shippedQuantity(command.quantity())
            .notes(command.notes())
            .build();

    var saved = outboundShipmentItemRepository.save(item);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public OutboundShipmentItemInfo updateOutboundShipmentItem(
      Long shipmentId,
      Long itemId,
      UpdateOutboundShipmentItemCommand command,
      ServiceContext context) {
    // 출고 존재 확인
    outboundShipmentRepository
        .findById(shipmentId)
        .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    var item =
        outboundShipmentItemRepository
            .findById(itemId)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    item.update(command.quantity(), command.notes());

    return toInfo(item);
  }

  @Override
  @Transactional
  public void deleteOutboundShipmentItem(Long shipmentId, Long itemId, ServiceContext context) {
    // 출고 존재 확인
    outboundShipmentRepository
        .findById(shipmentId)
        .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    var item =
        outboundShipmentItemRepository
            .findById(itemId)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    outboundShipmentItemRepository.delete(item);
  }

  private OutboundShipmentItemInfo toInfo(OutboundShipmentItem item) {
    var product = item.getProduct();
    var salesOrderItem = item.getSalesOrderItem();

    return OutboundShipmentItemInfo.builder()
        .id(item.getId())
        .salesOrderItemId(salesOrderItem.getId())
        .productId(product.getId())
        .productCode(product.getCode())
        .productName(product.getName())
        .lotId(null)
        .lotNumber(null)
        .quantity(item.getShippedQuantity())
        .unit(salesOrderItem.getUnitSnapshot())
        .baseQuantity(item.getShippedQuantity())
        .notes(item.getNotes())
        .build();
  }
}
