package me.daejeong.andromeda.common.service.purchase.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrder;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptInfo;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptItemInfo;
import me.daejeong.andromeda.common.dto.purchase.ApprovePurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.CancelPurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.CreatePurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderInfo;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderItemInfo;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderSearchCondition;
import me.daejeong.andromeda.common.dto.purchase.RejectPurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.UpdatePurchaseOrderCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptRepository;
import me.daejeong.andromeda.common.repository.partner.SupplierRepository;
import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderRepository;
import me.daejeong.andromeda.common.service.purchase.PurchaseOrderService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 발주 주문 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

  private final PurchaseOrderRepository purchaseOrderRepository;
  private final SupplierRepository supplierRepository;
  private final InboundReceiptRepository inboundReceiptRepository;

  @Override
  public List<PurchaseOrderInfo> getPurchaseOrders(
      PurchaseOrderSearchCondition condition, PageRequest page, ServiceContext context) {
    var purchaseOrders = purchaseOrderRepository.findAll();
    return purchaseOrders.stream().map(this::toInfo).toList();
  }

  @Override
  public PurchaseOrderInfo getPurchaseOrder(Long id, ServiceContext context) {
    var purchaseOrder =
        purchaseOrderRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_001));

    return toInfo(purchaseOrder);
  }

  @Override
  @Transactional
  public PurchaseOrderInfo createPurchaseOrder(
      CreatePurchaseOrderCommand command, ServiceContext context) {
    // 공급사 조회
    var supplier =
        supplierRepository
            .findById(command.supplierId())
            .orElseThrow(() -> new BusinessException(ErrorCode.PARTNER_003));

    // 발주 번호 생성
    var orderNumber = generateOrderNumber();

    // 발주서 생성
    var purchaseOrder =
        PurchaseOrder.builder()
            .orderNumber(orderNumber)
            .supplier(supplier)
            .expectedDeliveryDate(command.expectedDeliveryDate())
            .notes(command.notes())
            .createdBy(context.userId())
            .build();

    var saved = purchaseOrderRepository.save(purchaseOrder);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public PurchaseOrderInfo updatePurchaseOrder(
      Long id, UpdatePurchaseOrderCommand command, ServiceContext context) {
    // 발주서 조회
    var purchaseOrder =
        purchaseOrderRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_001));

    // 공급사 조회
    var supplier =
        supplierRepository
            .findById(command.supplierId())
            .orElseThrow(() -> new BusinessException(ErrorCode.PARTNER_003));

    // 발주서 수정 (PENDING 상태에서만 가능)
    purchaseOrder.update(
        supplier, command.expectedDeliveryDate(), command.notes(), context.userId());

    return toInfo(purchaseOrder);
  }

  @Override
  @Transactional
  public void deletePurchaseOrder(Long id, ServiceContext context) {
    // 발주서 조회
    var purchaseOrder =
        purchaseOrderRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_001));

    // 발주서 취소 (COMPLETED 상태에서는 취소 불가)
    purchaseOrder.cancel(context.userId());
  }

  @Override
  @Transactional
  public PurchaseOrderInfo approvePurchaseOrder(
      Long id, ApprovePurchaseOrderCommand command, ServiceContext context) {
    var purchaseOrder =
        purchaseOrderRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_001));

    purchaseOrder.approve(context.userId());
    return toInfo(purchaseOrder);
  }

  @Override
  @Transactional
  public PurchaseOrderInfo rejectPurchaseOrder(
      Long id, RejectPurchaseOrderCommand command, ServiceContext context) {
    var purchaseOrder =
        purchaseOrderRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_001));

    purchaseOrder.reject(command.rejectionReason(), context.userId());
    return toInfo(purchaseOrder);
  }

  @Override
  @Transactional
  public PurchaseOrderInfo cancelPurchaseOrder(
      Long id, CancelPurchaseOrderCommand command, ServiceContext context) {
    var purchaseOrder =
        purchaseOrderRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_001));

    purchaseOrder.cancel(context.userId());
    return toInfo(purchaseOrder);
  }

  @Override
  public List<InboundReceiptInfo> getInboundReceipts(
      Long purchaseOrderId, PageRequest page, ServiceContext context) {
    // 발주서 존재 여부 확인
    purchaseOrderRepository
        .findById(purchaseOrderId)
        .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_001));

    var inboundReceipts = inboundReceiptRepository.findByPurchaseOrderId(purchaseOrderId);
    return inboundReceipts.stream().map(this::toInboundReceiptInfo).toList();
  }

  /** 발주 번호 생성 (PO-yyyyMMdd-HHmmssSSS) */
  private String generateOrderNumber() {
    var formatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmssSSS");
    return "PO-" + LocalDateTime.now().format(formatter);
  }

  /** PurchaseOrder -> PurchaseOrderInfo 변환 */
  private PurchaseOrderInfo toInfo(PurchaseOrder purchaseOrder) {
    var supplier = purchaseOrder.getSupplier();
    List<PurchaseOrderItemInfo> itemInfos = new ArrayList<>();

    // 품목 정보 변환
    for (var item : purchaseOrder.getItems()) {
      var product = item.getProduct();
      itemInfos.add(
          PurchaseOrderItemInfo.builder()
              .id(item.getId())
              .productId(product.getId())
              .productCode(product.getCode())
              .productName(product.getName())
              .quantity(item.getQuantity())
              .unitSnapshot(item.getUnitSnapshot())
              .conversionRateSnapshot(item.getConversionRateSnapshot())
              .baseQuantity(item.getBaseQuantity())
              .unitPrice(item.getUnitPrice())
              .amount(item.getAmount())
              .receivedQuantity(item.getReceivedQuantity())
              .remainingQuantity(item.getRemainingQuantity())
              .notes(item.getNotes())
              .build());
    }

    return PurchaseOrderInfo.builder()
        .id(purchaseOrder.getId())
        .orderNumber(purchaseOrder.getOrderNumber())
        .supplierId(supplier.getId())
        .supplierCode(supplier.getCode())
        .supplierName(supplier.getName())
        .status(purchaseOrder.getStatus())
        .expectedDeliveryDate(purchaseOrder.getExpectedDeliveryDate())
        .actualDeliveryDate(purchaseOrder.getActualDeliveryDate())
        .totalAmount(purchaseOrder.getTotalAmount())
        .notes(purchaseOrder.getNotes())
        .items(itemInfos)
        .approvedBy(purchaseOrder.getApprovedBy())
        .approvedAt(purchaseOrder.getApprovedAt())
        .createdAt(purchaseOrder.getCreatedAt())
        .createdBy(purchaseOrder.getCreatedBy())
        .updatedAt(purchaseOrder.getUpdatedAt())
        .updatedBy(purchaseOrder.getUpdatedBy())
        .build();
  }

  /** InboundReceipt -> InboundReceiptInfo 변환 */
  private InboundReceiptInfo toInboundReceiptInfo(
      me.daejeong.andromeda.common.domain.inbound.InboundReceipt inboundReceipt) {
    var supplier = inboundReceipt.getSupplier();
    var purchaseOrder = inboundReceipt.getPurchaseOrder();
    List<InboundReceiptItemInfo> itemInfos = new ArrayList<>();

    // 품목 정보 변환
    for (var item : inboundReceipt.getItems()) {
      var product = item.getProduct();
      var purchaseOrderItem = item.getPurchaseOrderItem();
      var lot = item.getLot();
      var location = item.getLocation();

      itemInfos.add(
          InboundReceiptItemInfo.builder()
              .id(item.getId())
              .purchaseOrderItemId(purchaseOrderItem != null ? purchaseOrderItem.getId() : null)
              .productId(product.getId())
              .productCode(product.getCode())
              .productName(product.getName())
              .receivedQuantity(item.getReceivedQuantity())
              .unitSnapshot(item.getUnitSnapshot())
              .conversionRateSnapshot(item.getConversionRateSnapshot())
              .acceptedQuantity(item.getAcceptedQuantity())
              .rejectedQuantity(item.getRejectedQuantity())
              .baseQuantity(item.getBaseQuantity())
              .lotId(lot != null ? lot.getId() : null)
              .lotNumber(item.getLotNumber())
              .manufactureDate(item.getManufactureDate())
              .expirationDate(item.getExpirationDate())
              .locationId(location != null ? location.getId() : null)
              .locationCode(location != null ? location.getCode() : null)
              .notes(item.getNotes())
              .build());
    }

    return InboundReceiptInfo.builder()
        .id(inboundReceipt.getId())
        .receiptNumber(inboundReceipt.getReceiptNumber())
        .purchaseOrderId(purchaseOrder != null ? purchaseOrder.getId() : null)
        .purchaseOrderNumber(purchaseOrder != null ? purchaseOrder.getOrderNumber() : null)
        .supplierId(supplier.getId())
        .supplierCode(supplier.getCode())
        .supplierName(supplier.getName())
        .status(inboundReceipt.getStatus())
        .receivedDate(inboundReceipt.getReceivedDate())
        .notes(inboundReceipt.getNotes())
        .items(itemInfos)
        .inspectedBy(inboundReceipt.getInspectedBy())
        .inspectedAt(inboundReceipt.getInspectedAt())
        .createdAt(inboundReceipt.getCreatedAt())
        .createdBy(inboundReceipt.getCreatedBy())
        .updatedAt(inboundReceipt.getUpdatedAt())
        .updatedBy(inboundReceipt.getUpdatedBy())
        .build();
  }
}
