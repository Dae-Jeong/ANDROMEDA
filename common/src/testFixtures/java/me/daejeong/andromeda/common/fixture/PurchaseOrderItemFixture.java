package me.daejeong.andromeda.common.fixture;

import java.math.BigDecimal;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrder;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrderItem;
import me.daejeong.andromeda.common.dto.purchase.CreatePurchaseOrderItemCommand;
import me.daejeong.andromeda.common.dto.purchase.UpdatePurchaseOrderItemCommand;

/** 발주 품목 테스트 픽스처 */
public class PurchaseOrderItemFixture {

  /** 기본 발주 품목 엔티티 생성 */
  public static PurchaseOrderItem purchaseOrderItem(PurchaseOrder purchaseOrder, Product product) {
    return PurchaseOrderItem.builder()
        .purchaseOrder(purchaseOrder)
        .product(product)
        .quantity(new BigDecimal("100"))
        .unitSnapshot("EA")
        .conversionRateSnapshot(BigDecimal.ONE)
        .unitPrice(new BigDecimal("1000"))
        .notes("테스트 발주 품목")
        .build();
  }

  /** 커스텀 발주 품목 엔티티 생성 */
  public static PurchaseOrderItem purchaseOrderItem(
      PurchaseOrder purchaseOrder, Product product, BigDecimal quantity, BigDecimal unitPrice) {
    return PurchaseOrderItem.builder()
        .purchaseOrder(purchaseOrder)
        .product(product)
        .quantity(quantity)
        .unitSnapshot("EA")
        .conversionRateSnapshot(BigDecimal.ONE)
        .unitPrice(unitPrice)
        .notes("테스트 발주 품목")
        .build();
  }

  // ========== Command ==========

  /** 발주 품목 생성 커맨드 */
  public static CreatePurchaseOrderItemCommand createPurchaseOrderItemCommand(Long productId) {
    return CreatePurchaseOrderItemCommand.builder()
        .productId(productId)
        .quantity(new BigDecimal("100"))
        .unit("EA")
        .unitPrice(new BigDecimal("1000"))
        .notes("테스트 품목")
        .build();
  }

  /** 커스텀 발주 품목 생성 커맨드 */
  public static CreatePurchaseOrderItemCommand createPurchaseOrderItemCommand(
      Long productId, BigDecimal quantity, BigDecimal unitPrice) {
    return CreatePurchaseOrderItemCommand.builder()
        .productId(productId)
        .quantity(quantity)
        .unit("EA")
        .unitPrice(unitPrice)
        .notes("테스트 품목")
        .build();
  }

  /** 발주 품목 수정 커맨드 */
  public static UpdatePurchaseOrderItemCommand updatePurchaseOrderItemCommand() {
    return UpdatePurchaseOrderItemCommand.builder()
        .quantity(new BigDecimal("200"))
        .unit("EA")
        .unitPrice(new BigDecimal("1500"))
        .notes("수정된 품목")
        .build();
  }

  /** 커스텀 발주 품목 수정 커맨드 */
  public static UpdatePurchaseOrderItemCommand updatePurchaseOrderItemCommand(
      BigDecimal quantity, BigDecimal unitPrice) {
    return UpdatePurchaseOrderItemCommand.builder()
        .quantity(quantity)
        .unit("EA")
        .unitPrice(unitPrice)
        .notes("수정된 품목")
        .build();
  }
}
