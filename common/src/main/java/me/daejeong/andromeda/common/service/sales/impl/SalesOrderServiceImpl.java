package me.daejeong.andromeda.common.service.sales.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.sales.SalesOrder;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentInfo;
import me.daejeong.andromeda.common.dto.sales.CancelSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.ConfirmSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.CreateSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderInfo;
import me.daejeong.andromeda.common.dto.sales.SalesOrderItemInfo;
import me.daejeong.andromeda.common.dto.sales.SalesOrderSearchCondition;
import me.daejeong.andromeda.common.dto.sales.StockCheckInfo;
import me.daejeong.andromeda.common.dto.sales.UpdateSalesOrderCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentRepository;
import me.daejeong.andromeda.common.repository.partner.CustomerRepository;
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
  private final CustomerRepository customerRepository;
  private final OutboundShipmentRepository outboundShipmentRepository;

  private static final DateTimeFormatter ORDER_NUMBER_FORMATTER =
      DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

  @Override
  public List<SalesOrderInfo> getSalesOrders(
      SalesOrderSearchCondition condition, PageRequest page) {
    return salesOrderRepository.findAll().stream().map(this::toInfo).collect(Collectors.toList());
  }

  @Override
  public SalesOrderInfo getSalesOrder(Long id) {
    var salesOrder =
        salesOrderRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_001));

    return toInfo(salesOrder);
  }

  @Override
  @Transactional
  public SalesOrderInfo createSalesOrder(CreateSalesOrderCommand command, ServiceContext context) {
    var customer =
        customerRepository
            .findById(command.customerId())
            .orElseThrow(() -> new BusinessException(ErrorCode.PARTNER_001));

    var salesOrder =
        SalesOrder.builder()
            .orderNumber(generateOrderNumber())
            .customer(customer)
            .requestedDeliveryDate(command.requestedDeliveryDate())
            .deliveryAddress(command.deliveryAddress())
            .notes(command.notes())
            .createdBy(context.userId())
            .build();

    var saved = salesOrderRepository.save(salesOrder);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public SalesOrderInfo updateSalesOrder(
      Long id, UpdateSalesOrderCommand command, ServiceContext context) {
    var salesOrder =
        salesOrderRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_001));

    var customer =
        customerRepository
            .findById(command.customerId())
            .orElseThrow(() -> new BusinessException(ErrorCode.PARTNER_001));

    salesOrder.update(
        customer,
        command.requestedDeliveryDate(),
        command.deliveryAddress(),
        command.notes(),
        context.userId());

    return toInfo(salesOrder);
  }

  @Override
  @Transactional
  public void deleteSalesOrder(Long id, ServiceContext context) {
    var salesOrder =
        salesOrderRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_001));

    if (!"PENDING".equals(salesOrder.getStatus())) {
      throw new BusinessException(ErrorCode.SALES_002);
    }

    salesOrderRepository.delete(salesOrder);
  }

  @Override
  @Transactional
  public SalesOrderInfo confirmSalesOrder(
      Long id, ConfirmSalesOrderCommand command, ServiceContext context) {
    var salesOrder =
        salesOrderRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_001));

    salesOrder.confirm(context.userId());
    return toInfo(salesOrder);
  }

  @Override
  @Transactional
  public SalesOrderInfo cancelSalesOrder(
      Long id, CancelSalesOrderCommand command, ServiceContext context) {
    var salesOrder =
        salesOrderRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_001));

    salesOrder.cancel(command.cancellationReason(), context.userId());
    return toInfo(salesOrder);
  }

  @Override
  public StockCheckInfo checkStock(Long id) {
    var salesOrder =
        salesOrderRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_001));

    // 주문 품목이 없는 경우 전체 가용으로 반환
    if (salesOrder.getItems().isEmpty()) {
      return StockCheckInfo.builder()
          .allAvailable(true)
          .insufficientItemCount(0)
          .items(List.of())
          .build();
    }

    // TODO: 실제 재고 확인 로직 구현 필요
    return StockCheckInfo.builder()
        .allAvailable(true)
        .insufficientItemCount(0)
        .items(List.of())
        .build();
  }

  @Override
  public List<OutboundShipmentInfo> getOutboundShipments(Long salesOrderId, PageRequest page) {
    // 판매 주문 존재 확인
    salesOrderRepository
        .findById(salesOrderId)
        .orElseThrow(() -> new BusinessException(ErrorCode.SALES_001));

    return outboundShipmentRepository.findBySalesOrderId(salesOrderId).stream()
        .map(this::toOutboundShipmentInfo)
        .collect(Collectors.toList());
  }

  private OutboundShipmentInfo toOutboundShipmentInfo(
      me.daejeong.andromeda.common.domain.outbound.OutboundShipment outboundShipment) {
    var customer = outboundShipment.getCustomer();
    var salesOrder = outboundShipment.getSalesOrder();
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
        .deliveredAt(outboundShipment.getDeliveredAt())
        .receivedBy(outboundShipment.getReceivedBy())
        .createdAt(outboundShipment.getCreatedAt())
        .createdBy(outboundShipment.getCreatedBy())
        .updatedAt(outboundShipment.getUpdatedAt())
        .updatedBy(outboundShipment.getUpdatedBy())
        .build();
  }

  private String generateOrderNumber() {
    return "SO-" + LocalDateTime.now().format(ORDER_NUMBER_FORMATTER);
  }

  private SalesOrderInfo toInfo(SalesOrder salesOrder) {
    var customer = salesOrder.getCustomer();
    var items =
        salesOrder.getItems().stream()
            .map(
                item ->
                    SalesOrderItemInfo.builder()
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
                        .build())
            .collect(Collectors.toList());

    return SalesOrderInfo.builder()
        .id(salesOrder.getId())
        .orderNumber(salesOrder.getOrderNumber())
        .customerId(customer.getId())
        .customerCode(customer.getCode())
        .customerName(customer.getName())
        .status(salesOrder.getStatus())
        .requestedDeliveryDate(salesOrder.getRequestedDeliveryDate())
        .deliveryAddress(salesOrder.getDeliveryAddress())
        .totalAmount(salesOrder.getTotalAmount())
        .notes(salesOrder.getNotes())
        .items(items)
        .confirmedBy(salesOrder.getConfirmedBy())
        .confirmedAt(salesOrder.getConfirmedAt())
        .createdAt(salesOrder.getCreatedAt())
        .createdBy(salesOrder.getCreatedBy())
        .updatedAt(salesOrder.getUpdatedAt())
        .updatedBy(salesOrder.getUpdatedBy())
        .build();
  }
}
