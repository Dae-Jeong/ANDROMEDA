package me.daejeong.andromeda.common.service.outbound.impl;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.outbound.OutboundShipment;
import me.daejeong.andromeda.common.dto.outbound.CompleteOutboundCommand;
import me.daejeong.andromeda.common.dto.outbound.CreateOutboundShipmentCommand;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentInfo;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentSearchCondition;
import me.daejeong.andromeda.common.dto.outbound.ShipOutboundCommand;
import me.daejeong.andromeda.common.dto.outbound.ShipmentTrackingInfo;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderRepository;
import me.daejeong.andromeda.common.service.outbound.OutboundShipmentService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 출고 배송 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OutboundShipmentServiceImpl implements OutboundShipmentService {

  private final OutboundShipmentRepository outboundShipmentRepository;
  private final SalesOrderRepository salesOrderRepository;

  @Override
  public List<OutboundShipmentInfo> getOutboundShipments(
      OutboundShipmentSearchCondition condition, PageRequest page, ServiceContext context) {
    List<OutboundShipment> shipments;

    if (condition.status() != null) {
      shipments = outboundShipmentRepository.findByStatus(condition.status());
    } else if (condition.salesOrderId() != null) {
      shipments = outboundShipmentRepository.findBySalesOrderId(condition.salesOrderId());
    } else {
      shipments = outboundShipmentRepository.findAll();
    }

    return shipments.stream().map(this::toInfo).toList();
  }

  @Override
  public OutboundShipmentInfo getOutboundShipment(Long id, ServiceContext context) {
    var outboundShipment =
        outboundShipmentRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    return toInfo(outboundShipment);
  }

  @Override
  @Transactional
  public OutboundShipmentInfo createOutboundShipment(
      CreateOutboundShipmentCommand command, ServiceContext context) {
    var salesOrder =
        salesOrderRepository
            .findById(command.salesOrderId())
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_001));

    var shipmentNumber = generateShipmentNumber();

    var outboundShipment =
        OutboundShipment.builder()
            .shipmentNumber(shipmentNumber)
            .salesOrder(salesOrder)
            .customer(salesOrder.getCustomer())
            .deliveryAddress(command.deliveryAddress())
            .notes(command.notes())
            .createdBy(context.userId())
            .build();

    var saved = outboundShipmentRepository.save(outboundShipment);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public void deleteOutboundShipment(Long id, ServiceContext context) {
    var outboundShipment =
        outboundShipmentRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    outboundShipment.cancel(context.userId());
  }

  @Override
  @Transactional
  public OutboundShipmentInfo shipOutbound(
      Long id, ShipOutboundCommand command, ServiceContext context) {
    var outboundShipment =
        outboundShipmentRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    outboundShipment.ship(command.carrier(), command.trackingNumber(), context.userId());

    return toInfo(outboundShipment);
  }

  @Override
  @Transactional
  public OutboundShipmentInfo completeOutbound(
      Long id, CompleteOutboundCommand command, ServiceContext context) {
    var outboundShipment =
        outboundShipmentRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    outboundShipment.deliver(command.receivedBy(), context.userId());

    return toInfo(outboundShipment);
  }

  @Override
  public ShipmentTrackingInfo getShipmentTracking(Long id, ServiceContext context) {
    var outboundShipment =
        outboundShipmentRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    return ShipmentTrackingInfo.builder()
        .shipmentId(outboundShipment.getId())
        .trackingNumber(outboundShipment.getTrackingNumber())
        .carrier(outboundShipment.getCarrier())
        .currentStatus(outboundShipment.getStatus())
        .estimatedDeliveryAt(null)
        .events(List.of())
        .build();
  }

  private String generateShipmentNumber() {
    return "OS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
  }

  private OutboundShipmentInfo toInfo(OutboundShipment outboundShipment) {
    var salesOrder = outboundShipment.getSalesOrder();
    var customer = outboundShipment.getCustomer();

    return OutboundShipmentInfo.builder()
        .id(outboundShipment.getId())
        .shipmentNumber(outboundShipment.getShipmentNumber())
        .salesOrderId(salesOrder.getId())
        .salesOrderNumber(salesOrder.getOrderNumber())
        .customerId(customer.getId())
        .customerCode(customer.getCode())
        .customerName(customer.getName())
        .status(outboundShipment.getStatus())
        .carrier(outboundShipment.getCarrier())
        .trackingNumber(outboundShipment.getTrackingNumber())
        .deliveryAddress(outboundShipment.getDeliveryAddress())
        .notes(outboundShipment.getNotes())
        .items(List.of())
        .shippedAt(outboundShipment.getShippedAt())
        .shippedBy(outboundShipment.getShippedBy())
        .shippedByName(null)
        .deliveredAt(outboundShipment.getDeliveredAt())
        .receivedBy(outboundShipment.getReceivedBy())
        .createdAt(outboundShipment.getCreatedAt())
        .createdBy(outboundShipment.getCreatedBy())
        .updatedAt(outboundShipment.getUpdatedAt())
        .updatedBy(outboundShipment.getUpdatedBy())
        .build();
  }
}
