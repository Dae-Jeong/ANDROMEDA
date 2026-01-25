package me.daejeong.andromeda.common.fixture;

import java.time.LocalDateTime;
import java.util.List;
import me.daejeong.andromeda.common.domain.product.Category;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.domain.product.Unit;
import me.daejeong.andromeda.common.dto.product.CreateProductCommand;
import me.daejeong.andromeda.common.dto.product.ProductDetailInfo;
import me.daejeong.andromeda.common.dto.product.ProductInfo;
import me.daejeong.andromeda.common.dto.product.ProductSearchCondition;
import me.daejeong.andromeda.common.dto.product.UpdateProductCommand;

/** Product 테스트 픽스처 */
public class ProductFixture {

  /** 기본 상품 생성 */
  public static Product product() {
    return Product.builder()
        .code("PROD-001")
        .name("테스트 상품")
        .description("테스트용 상품입니다")
        .manufacturer("테스트 제조사")
        .origin("대한민국")
        .sku("SKU-001")
        .createdBy(1L)
        .build();
  }

  /** 두 번째 상품 생성 */
  public static Product secondProduct() {
    return Product.builder()
        .code("PROD-002")
        .name("테스트 상품 2")
        .description("테스트용 상품 2입니다")
        .manufacturer("테스트 제조사 2")
        .origin("일본")
        .sku("SKU-002")
        .createdBy(1L)
        .build();
  }

  /** 카테고리와 단위를 포함한 상품 생성 */
  public static Product product(Category category, Unit baseUnit) {
    return Product.builder()
        .code("PROD-001")
        .name("테스트 상품")
        .category(category)
        .baseUnit(baseUnit)
        .description("테스트용 상품입니다")
        .manufacturer("테스트 제조사")
        .origin("대한민국")
        .sku("SKU-001")
        .createdBy(1L)
        .build();
  }

  /** 커스텀 상품 생성 */
  public static Product product(String code, String name, Category category, Unit baseUnit) {
    return Product.builder()
        .code(code)
        .name(name)
        .category(category)
        .baseUnit(baseUnit)
        .createdBy(1L)
        .build();
  }

  /** ProductInfo 생성 */
  public static ProductInfo productInfo() {
    return ProductInfo.builder()
        .id(1L)
        .code("PROD-001")
        .name("테스트 상품")
        .category(CategoryFixture.categoryInfo())
        .baseUnitCode("EA")
        .baseUnitName("개")
        .description("테스트용 상품입니다")
        .manufacturer("테스트 제조사")
        .origin("대한민국")
        .sku("SKU-001")
        .active(true)
        .createdAt(LocalDateTime.now())
        .createdBy(1L)
        .build();
  }

  /** ProductInfo 생성 (커스텀) */
  public static ProductInfo productInfo(Long id, String code, String name) {
    return ProductInfo.builder()
        .id(id)
        .code(code)
        .name(name)
        .baseUnitCode("EA")
        .baseUnitName("개")
        .active(true)
        .createdAt(LocalDateTime.now())
        .createdBy(1L)
        .build();
  }

  /** ProductDetailInfo 생성 */
  public static ProductDetailInfo productDetailInfo() {
    return ProductDetailInfo.builder()
        .id(1L)
        .code("PROD-001")
        .name("테스트 상품")
        .category(CategoryFixture.categoryInfo())
        .baseUnitCode("EA")
        .baseUnitName("개")
        .description("테스트용 상품입니다")
        .manufacturer("테스트 제조사")
        .origin("대한민국")
        .sku("SKU-001")
        .units(List.of())
        .barcodes(List.of())
        .active(true)
        .createdAt(LocalDateTime.now())
        .createdBy(1L)
        .build();
  }

  /** ProductDetailInfo 생성 (커스텀) */
  public static ProductDetailInfo productDetailInfo(Long id, String code, String name) {
    return ProductDetailInfo.builder()
        .id(id)
        .code(code)
        .name(name)
        .baseUnitCode("EA")
        .baseUnitName("개")
        .units(List.of())
        .barcodes(List.of())
        .active(true)
        .createdAt(LocalDateTime.now())
        .createdBy(1L)
        .build();
  }

  /** 상품 생성 커맨드 */
  public static CreateProductCommand createProductCommand() {
    return CreateProductCommand.builder()
        .code("NEW-PROD-001")
        .name("신규 상품")
        .categoryId(1L)
        .baseUnitCode("EA")
        .description("신규 상품 설명")
        .manufacturer("신규 제조사")
        .origin("대한민국")
        .sku("NEW-SKU-001")
        .build();
  }

  /** 상품 생성 커맨드 (커스텀) */
  public static CreateProductCommand createProductCommand(String code, String name) {
    return CreateProductCommand.builder()
        .code(code)
        .name(name)
        .categoryId(1L)
        .baseUnitCode("EA")
        .build();
  }

  /** 상품 수정 커맨드 */
  public static UpdateProductCommand updateProductCommand() {
    return UpdateProductCommand.builder()
        .name("수정된 상품명")
        .categoryId(1L)
        .description("수정된 설명")
        .manufacturer("수정된 제조사")
        .origin("일본")
        .sku("UPDATED-SKU")
        .build();
  }

  /** 상품 검색 조건 (빈 조건) */
  public static ProductSearchCondition emptySearchCondition() {
    return ProductSearchCondition.builder().build();
  }

  /** 상품 검색 조건 (이름으로 검색) */
  public static ProductSearchCondition searchConditionByName(String name) {
    return ProductSearchCondition.builder().name(name).build();
  }

  /** 상품 검색 조건 (코드로 검색) */
  public static ProductSearchCondition searchConditionByCode(String code) {
    return ProductSearchCondition.builder().code(code).build();
  }

  /** 상품 검색 조건 (카테고리로 검색) */
  public static ProductSearchCondition searchConditionByCategory(Long categoryId) {
    return ProductSearchCondition.builder().categoryId(categoryId).build();
  }

  /** 상품 검색 조건 (활성 상태로 검색) */
  public static ProductSearchCondition searchConditionByActive(Boolean active) {
    return ProductSearchCondition.builder().active(active).build();
  }
}
