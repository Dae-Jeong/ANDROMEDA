package me.daejeong.andromeda.common.fixture;

import java.math.BigDecimal;
import me.daejeong.andromeda.common.domain.partner.Supplier;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.domain.purchase.PurchaseSuggestion;

/** 발주 제안 테스트 픽스처 */
public class PurchaseSuggestionFixture {

  /** 기본 발주 제안 엔티티 생성 */
  public static PurchaseSuggestion purchaseSuggestion(Product product, Supplier supplier) {
    return PurchaseSuggestion.builder()
        .product(product)
        .supplier(supplier)
        .currentQuantity(new BigDecimal("50"))
        .reorderPoint(new BigDecimal("100"))
        .suggestedQuantity(new BigDecimal("200"))
        .build();
  }

  /** 커스텀 발주 제안 엔티티 생성 */
  public static PurchaseSuggestion purchaseSuggestion(
      Product product,
      Supplier supplier,
      BigDecimal currentQuantity,
      BigDecimal reorderPoint,
      BigDecimal suggestedQuantity) {
    return PurchaseSuggestion.builder()
        .product(product)
        .supplier(supplier)
        .currentQuantity(currentQuantity)
        .reorderPoint(reorderPoint)
        .suggestedQuantity(suggestedQuantity)
        .build();
  }

  /** 공급사 없이 발주 제안 엔티티 생성 */
  public static PurchaseSuggestion purchaseSuggestionWithoutSupplier(Product product) {
    return PurchaseSuggestion.builder()
        .product(product)
        .currentQuantity(new BigDecimal("50"))
        .reorderPoint(new BigDecimal("100"))
        .suggestedQuantity(new BigDecimal("200"))
        .build();
  }
}
