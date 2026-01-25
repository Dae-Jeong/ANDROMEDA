package me.daejeong.andromeda.common.service.product.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.product.ProductUnit;
import me.daejeong.andromeda.common.dto.product.CreateProductUnitCommand;
import me.daejeong.andromeda.common.dto.product.ProductUnitHistoryInfo;
import me.daejeong.andromeda.common.dto.product.ProductUnitInfo;
import me.daejeong.andromeda.common.dto.product.UnitConversionInfo;
import me.daejeong.andromeda.common.dto.product.UpdateProductUnitCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.repository.product.ProductUnitRepository;
import me.daejeong.andromeda.common.repository.product.UnitRepository;
import me.daejeong.andromeda.common.service.product.ProductUnitService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 상품 단위 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductUnitServiceImpl implements ProductUnitService {

  private final ProductUnitRepository productUnitRepository;
  private final ProductRepository productRepository;
  private final UnitRepository unitRepository;

  @Override
  public List<ProductUnitInfo> getProductUnits(Long productId) {
    // 상품 존재 확인
    if (!productRepository.existsById(productId)) {
      throw new BusinessException(ErrorCode.PRODUCT_001);
    }
    return productUnitRepository.findByProductId(productId).stream().map(this::toInfo).toList();
  }

  @Override
  @Transactional
  public ProductUnitInfo addProductUnit(
      Long productId, CreateProductUnitCommand command, ServiceContext context) {
    // 상품 조회
    var product =
        productRepository
            .findById(productId)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_001));

    // 단위 조회
    var unit =
        unitRepository
            .findById(command.unitCode())
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_004));

    // 중복 확인
    if (productUnitRepository.existsByProductIdAndUnit_Code(productId, command.unitCode())) {
      throw new BusinessException(ErrorCode.COMMON_005);
    }

    var productUnit =
        ProductUnit.builder()
            .product(product)
            .unit(unit)
            .conversionRate(command.conversionRate())
            .isDefaultSalesUnit(command.isPrimary())
            .isDefaultPurchaseUnit(command.isPrimary())
            .createdBy(context.userId())
            .build();

    var saved = productUnitRepository.save(productUnit);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public ProductUnitInfo updateProductUnit(
      Long productId, String unitCode, UpdateProductUnitCommand command, ServiceContext context) {
    // 상품 존재 확인
    if (!productRepository.existsById(productId)) {
      throw new BusinessException(ErrorCode.PRODUCT_001);
    }

    var productUnit =
        productUnitRepository
            .findByProductIdAndUnit_Code(productId, unitCode)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_004));

    productUnit.update(
        command.conversionRate(), command.isPrimary(), command.isPrimary(), context.userId());

    return toInfo(productUnit);
  }

  @Override
  @Transactional
  public void deleteProductUnit(Long productId, String unitCode, ServiceContext context) {
    // 상품 존재 확인
    if (!productRepository.existsById(productId)) {
      throw new BusinessException(ErrorCode.PRODUCT_001);
    }

    var productUnit =
        productUnitRepository
            .findByProductIdAndUnit_Code(productId, unitCode)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_004));

    productUnit.deactivate(context.userId());
  }

  @Override
  public List<ProductUnitHistoryInfo> getUnitHistory(Long productId, PageRequest page) {
    // TODO: 감사 로그 테이블 구현 후 추가
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public UnitConversionInfo convertUnit(
      Long productId, String fromUnitCode, String toUnitCode, BigDecimal quantity) {
    // 상품 존재 확인
    if (!productRepository.existsById(productId)) {
      throw new BusinessException(ErrorCode.PRODUCT_001);
    }

    // 원본 단위 조회
    var fromProductUnit =
        productUnitRepository
            .findByProductIdAndUnit_Code(productId, fromUnitCode)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_004));

    // 대상 단위 조회
    var toProductUnit =
        productUnitRepository
            .findByProductIdAndUnit_Code(productId, toUnitCode)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_004));

    // 변환 계산: (원본수량 * 원본변환율) / 대상변환율
    BigDecimal baseQuantity = quantity.multiply(fromProductUnit.getConversionRate());
    BigDecimal convertedQuantity =
        baseQuantity.divide(toProductUnit.getConversionRate(), 6, RoundingMode.HALF_UP);
    BigDecimal conversionRate =
        fromProductUnit
            .getConversionRate()
            .divide(toProductUnit.getConversionRate(), 6, RoundingMode.HALF_UP);

    return UnitConversionInfo.builder()
        .productId(productId)
        .fromUnitCode(fromUnitCode)
        .fromUnitName(fromProductUnit.getUnit().getName())
        .fromQuantity(quantity)
        .toUnitCode(toUnitCode)
        .toUnitName(toProductUnit.getUnit().getName())
        .toQuantity(convertedQuantity)
        .conversionRate(conversionRate)
        .build();
  }

  private ProductUnitInfo toInfo(ProductUnit productUnit) {
    return ProductUnitInfo.builder()
        .id(productUnit.getId())
        .productId(productUnit.getProduct().getId())
        .unitCode(productUnit.getUnit().getCode())
        .unitName(productUnit.getUnit().getName())
        .allowDecimal(productUnit.getUnit().getAllowDecimal())
        .conversionRate(productUnit.getConversionRate())
        .isPrimary(productUnit.getIsDefaultSalesUnit())
        .createdAt(productUnit.getCreatedAt())
        .createdBy(productUnit.getCreatedBy())
        .updatedAt(productUnit.getUpdatedAt())
        .updatedBy(productUnit.getUpdatedBy())
        .build();
  }
}
