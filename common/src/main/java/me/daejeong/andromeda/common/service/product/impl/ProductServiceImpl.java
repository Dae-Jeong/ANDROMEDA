package me.daejeong.andromeda.common.service.product.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.product.Category;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.domain.product.Unit;
import me.daejeong.andromeda.common.dto.product.CategoryInfo;
import me.daejeong.andromeda.common.dto.product.CreateProductCommand;
import me.daejeong.andromeda.common.dto.product.ProductDetailInfo;
import me.daejeong.andromeda.common.dto.product.ProductHistoryInfo;
import me.daejeong.andromeda.common.dto.product.ProductInfo;
import me.daejeong.andromeda.common.dto.product.ProductInventorySummaryInfo;
import me.daejeong.andromeda.common.dto.product.ProductSearchCondition;
import me.daejeong.andromeda.common.dto.product.UpdateProductCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.product.CategoryRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.repository.product.UnitRepository;
import me.daejeong.andromeda.common.service.product.ProductService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 상품 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

  private final ProductRepository productRepository;
  private final CategoryRepository categoryRepository;
  private final UnitRepository unitRepository;

  @Override
  public List<ProductInfo> getProducts(ProductSearchCondition condition, PageRequest page) {
    // TODO: QueryDSL 또는 Specification 기반 동적 쿼리 구현
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public ProductDetailInfo getProduct(Long id) {
    var product =
        productRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_001));
    return toDetailInfo(product);
  }

  @Override
  @Transactional
  public ProductDetailInfo createProduct(CreateProductCommand command, ServiceContext context) {
    // 코드 중복 검증
    if (productRepository.existsByCode(command.code())) {
      throw new BusinessException(ErrorCode.PRODUCT_002);
    }

    // 카테고리 조회 (선택적)
    Category category = null;
    if (command.categoryId() != null) {
      category =
          categoryRepository
              .findById(command.categoryId())
              .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_005));
    }

    // 기본 단위 조회 (선택적)
    Unit baseUnit = null;
    if (command.baseUnitCode() != null) {
      baseUnit =
          unitRepository
              .findById(command.baseUnitCode())
              .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_004));
    }

    var product =
        Product.builder()
            .code(command.code())
            .name(command.name())
            .category(category)
            .baseUnit(baseUnit)
            .description(command.description())
            .manufacturer(command.manufacturer())
            .origin(command.origin())
            .sku(command.sku())
            .createdBy(context.userId())
            .build();

    var saved = productRepository.save(product);
    return toDetailInfo(saved);
  }

  @Override
  @Transactional
  public ProductDetailInfo updateProduct(
      Long id, UpdateProductCommand command, ServiceContext context) {
    var product =
        productRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_001));

    // 카테고리 조회 (선택적)
    Category category = product.getCategory();
    if (command.categoryId() != null) {
      category =
          categoryRepository
              .findById(command.categoryId())
              .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_005));
    }

    product.update(
        command.name(),
        category,
        product.getBaseUnit(),
        command.description(),
        command.manufacturer(),
        command.origin(),
        command.sku(),
        context.userId());

    return toDetailInfo(product);
  }

  @Override
  @Transactional
  public void deleteProduct(Long id, ServiceContext context) {
    var product =
        productRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_001));
    product.deactivate(context.userId());
  }

  @Override
  public List<ProductHistoryInfo> getProductHistory(Long id, PageRequest page) {
    // TODO: 감사 로그 테이블 구현 후 추가
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<ProductInfo> searchProducts(String query, PageRequest page) {
    // TODO: 검색 엔진 연동 또는 LIKE 검색 구현
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public ProductInventorySummaryInfo getInventorySummary(Long id) {
    // TODO: 재고 서비스 연동 후 구현
    throw new UnsupportedOperationException("Not implemented yet");
  }

  private ProductDetailInfo toDetailInfo(Product product) {
    return ProductDetailInfo.builder()
        .id(product.getId())
        .code(product.getCode())
        .name(product.getName())
        .category(product.getCategory() != null ? toCategoryInfo(product.getCategory()) : null)
        .baseUnitCode(product.getBaseUnit() != null ? product.getBaseUnit().getCode() : null)
        .baseUnitName(product.getBaseUnit() != null ? product.getBaseUnit().getName() : null)
        .description(product.getDescription())
        .manufacturer(product.getManufacturer())
        .origin(product.getOrigin())
        .sku(product.getSku())
        .units(List.of()) // TODO: ProductUnit 매핑
        .barcodes(List.of()) // TODO: Barcode 매핑
        .active(product.getActive())
        .createdAt(product.getCreatedAt())
        .createdBy(product.getCreatedBy())
        .updatedAt(product.getUpdatedAt())
        .updatedBy(product.getUpdatedBy())
        .build();
  }

  private CategoryInfo toCategoryInfo(Category category) {
    return CategoryInfo.builder()
        .id(category.getId())
        .code(category.getCode())
        .name(category.getName())
        .parentCategoryId(
            category.getParentCategory() != null ? category.getParentCategory().getId() : null)
        .parentCategoryName(
            category.getParentCategory() != null ? category.getParentCategory().getName() : null)
        .description(category.getDescription())
        .active(category.getActive())
        .createdAt(category.getCreatedAt())
        .createdBy(category.getCreatedBy())
        .updatedAt(category.getUpdatedAt())
        .updatedBy(category.getUpdatedBy())
        .build();
  }
}
