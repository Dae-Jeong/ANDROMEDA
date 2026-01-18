package me.daejeong.andromeda.common.fixture;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.domain.product.ProductUnit;
import me.daejeong.andromeda.common.domain.product.Unit;
import me.daejeong.andromeda.common.dto.product.CreateProductUnitCommand;
import me.daejeong.andromeda.common.dto.product.ProductUnitInfo;
import me.daejeong.andromeda.common.dto.product.UpdateProductUnitCommand;

/** ProductUnit 테스트 픽스처 */
public class ProductUnitFixture {

  /** 기본 상품 단위 생성 (EA 단위, 변환율 1:1) */
  public static ProductUnit productUnit(Product product, Unit unit) {
    return ProductUnit.builder()
        .product(product)
        .unit(unit)
        .conversionRate(BigDecimal.ONE)
        .isDefaultSalesUnit(true)
        .isDefaultPurchaseUnit(true)
        .createdBy(1L)
        .build();
  }

  /** 박스 상품 단위 생성 (BOX 단위, 변환율 12:1) */
  public static ProductUnit boxProductUnit(Product product, Unit boxUnit) {
    return ProductUnit.builder()
        .product(product)
        .unit(boxUnit)
        .conversionRate(new BigDecimal("12"))
        .isDefaultSalesUnit(false)
        .isDefaultPurchaseUnit(false)
        .createdBy(1L)
        .build();
  }

  /** 커스텀 상품 단위 생성 */
  public static ProductUnit productUnit(
      Product product,
      Unit unit,
      BigDecimal conversionRate,
      Boolean isDefaultSalesUnit,
      Boolean isDefaultPurchaseUnit) {
    return ProductUnit.builder()
        .product(product)
        .unit(unit)
        .conversionRate(conversionRate)
        .isDefaultSalesUnit(isDefaultSalesUnit)
        .isDefaultPurchaseUnit(isDefaultPurchaseUnit)
        .createdBy(1L)
        .build();
  }

  /** ProductUnitInfo 생성 */
  public static ProductUnitInfo productUnitInfo() {
    return ProductUnitInfo.builder()
        .id(1L)
        .productId(1L)
        .unitCode("EA")
        .unitName("개")
        .allowDecimal(false)
        .conversionRate(BigDecimal.ONE)
        .isPrimary(true)
        .createdAt(LocalDateTime.now())
        .createdBy(1L)
        .build();
  }

  /** ProductUnitInfo 생성 (커스텀) */
  public static ProductUnitInfo productUnitInfo(
      Long id, String unitCode, String unitName, BigDecimal conversionRate) {
    return ProductUnitInfo.builder()
        .id(id)
        .productId(1L)
        .unitCode(unitCode)
        .unitName(unitName)
        .allowDecimal(false)
        .conversionRate(conversionRate)
        .isPrimary(false)
        .createdAt(LocalDateTime.now())
        .createdBy(1L)
        .build();
  }

  /** 상품 단위 생성 커맨드 */
  public static CreateProductUnitCommand createProductUnitCommand() {
    return CreateProductUnitCommand.builder()
        .unitCode("BOX")
        .conversionRate(new BigDecimal("12"))
        .isPrimary(false)
        .build();
  }

  /** 상품 단위 생성 커맨드 (커스텀) */
  public static CreateProductUnitCommand createProductUnitCommand(
      String unitCode, BigDecimal conversionRate) {
    return CreateProductUnitCommand.builder()
        .unitCode(unitCode)
        .conversionRate(conversionRate)
        .isPrimary(false)
        .build();
  }

  /** 상품 단위 수정 커맨드 */
  public static UpdateProductUnitCommand updateProductUnitCommand() {
    return UpdateProductUnitCommand.builder()
        .conversionRate(new BigDecimal("24"))
        .isPrimary(true)
        .build();
  }
}
