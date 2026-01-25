package me.daejeong.andromeda.common.service.purchase.impl;

import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrderItem;
import me.daejeong.andromeda.common.dto.purchase.CreatePurchaseOrderItemCommand;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderItemInfo;
import me.daejeong.andromeda.common.dto.purchase.UpdatePurchaseOrderItemCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.repository.product.ProductUnitRepository;
import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderItemRepository;
import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderRepository;
import me.daejeong.andromeda.common.service.purchase.PurchaseOrderItemService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 발주 주문 항목 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseOrderItemServiceImpl implements PurchaseOrderItemService {

  private final PurchaseOrderItemRepository purchaseOrderItemRepository;
  private final PurchaseOrderRepository purchaseOrderRepository;
  private final ProductRepository productRepository;
  private final ProductUnitRepository productUnitRepository;

  @Override
  public List<PurchaseOrderItemInfo> getPurchaseOrderItems(Long poId, ServiceContext context) {
    // 발주서 존재 확인
    purchaseOrderRepository
        .findById(poId)
        .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_001));

    // 품목 목록 조회
    var items = purchaseOrderItemRepository.findByPurchaseOrderId(poId);
    return items.stream().map(this::toInfo).collect(Collectors.toList());
  }

  @Override
  @Transactional
  public PurchaseOrderItemInfo addPurchaseOrderItem(
      Long poId, CreatePurchaseOrderItemCommand command, ServiceContext context) {
    // 발주서 조회
    var purchaseOrder =
        purchaseOrderRepository
            .findById(poId)
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_001));

    // 제품 조회
    var product =
        productRepository
            .findById(command.productId())
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_001));

    // 제품 단위 조회 (변환율 확인)
    var productUnit =
        productUnitRepository
            .findByProductIdAndUnit_Code(command.productId(), command.unit())
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_007));

    // 발주 품목 생성
    var item =
        PurchaseOrderItem.builder()
            .purchaseOrder(purchaseOrder)
            .product(product)
            .quantity(command.quantity())
            .unitSnapshot(command.unit())
            .conversionRateSnapshot(productUnit.getConversionRate())
            .unitPrice(command.unitPrice())
            .notes(command.notes())
            .build();

    var saved = purchaseOrderItemRepository.save(item);

    // 발주서 총액 재계산
    purchaseOrder.addItem(saved);

    return toInfo(saved);
  }

  @Override
  @Transactional
  public PurchaseOrderItemInfo updatePurchaseOrderItem(
      Long poId, Long itemId, UpdatePurchaseOrderItemCommand command, ServiceContext context) {
    // 발주서 존재 확인
    purchaseOrderRepository
        .findById(poId)
        .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_001));

    // 품목 조회
    var item =
        purchaseOrderItemRepository
            .findById(itemId)
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_005));

    // 제품 단위 조회 (변환율 확인)
    var productUnit =
        productUnitRepository
            .findByProductIdAndUnit_Code(item.getProduct().getId(), command.unit())
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_007));

    // 품목 수정
    item.update(
        command.quantity(),
        command.unit(),
        productUnit.getConversionRate(),
        command.unitPrice(),
        command.notes());

    // 발주서 총액 재계산
    item.getPurchaseOrder().recalculateTotalAmount();

    return toInfo(item);
  }

  @Override
  @Transactional
  public void deletePurchaseOrderItem(Long poId, Long itemId, ServiceContext context) {
    // 발주서 조회
    var purchaseOrder =
        purchaseOrderRepository
            .findById(poId)
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_001));

    // 품목 조회
    var item =
        purchaseOrderItemRepository
            .findById(itemId)
            .orElseThrow(() -> new BusinessException(ErrorCode.PURCHASE_005));

    // 품목 삭제
    purchaseOrderItemRepository.delete(item);

    // 발주서 총액 재계산
    purchaseOrder.removeItem(item);
  }

  /** PurchaseOrderItem -> PurchaseOrderItemInfo 변환 */
  private PurchaseOrderItemInfo toInfo(PurchaseOrderItem item) {
    var product = item.getProduct();
    return PurchaseOrderItemInfo.builder()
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
        .build();
  }
}
