package me.daejeong.andromeda.common.service.product.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.product.Barcode;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.dto.product.BarcodeInfo;
import me.daejeong.andromeda.common.dto.product.CreateBarcodeCommand;
import me.daejeong.andromeda.common.dto.product.ProductInfo;
import me.daejeong.andromeda.common.dto.product.UpdateBarcodeCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.product.BarcodeRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.service.product.BarcodeService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 바코드 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BarcodeServiceImpl implements BarcodeService {

  private final BarcodeRepository barcodeRepository;
  private final ProductRepository productRepository;

  @Override
  public ProductInfo getProductByBarcode(String barcode) {
    var barcodeEntity =
        barcodeRepository
            .findByBarcode(barcode)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_003));

    var product = barcodeEntity.getProduct();
    return toProductInfo(product);
  }

  @Override
  public List<BarcodeInfo> getBarcodes(Long productId) {
    // 상품 존재 확인
    if (!productRepository.existsById(productId)) {
      throw new BusinessException(ErrorCode.PRODUCT_001);
    }
    return barcodeRepository.findByProductId(productId).stream().map(this::toInfo).toList();
  }

  @Override
  @Transactional
  public BarcodeInfo createBarcode(
      Long productId, CreateBarcodeCommand command, ServiceContext context) {
    // 상품 조회
    var product =
        productRepository
            .findById(productId)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_001));

    // 바코드 중복 검증
    if (barcodeRepository.existsByBarcode(command.barcode())) {
      throw new BusinessException(ErrorCode.PRODUCT_003);
    }

    // 기존 주 바코드가 있고, 새 바코드가 주 바코드이면 기존 것 해제
    if (Boolean.TRUE.equals(command.isPrimary())) {
      barcodeRepository
          .findByProductIdAndIsPrimaryTrue(productId)
          .ifPresent(existing -> existing.setPrimary(false, context.userId()));
    }

    var barcode =
        Barcode.builder()
            .product(product)
            .barcode(command.barcode())
            .barcodeType(command.barcodeType())
            .isPrimary(command.isPrimary())
            .createdBy(context.userId())
            .build();

    var saved = barcodeRepository.save(barcode);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public BarcodeInfo updateBarcode(
      Long productId, Long barcodeId, UpdateBarcodeCommand command, ServiceContext context) {
    // 상품 존재 확인
    if (!productRepository.existsById(productId)) {
      throw new BusinessException(ErrorCode.PRODUCT_001);
    }

    var barcode =
        barcodeRepository
            .findById(barcodeId)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_003));

    // 해당 상품의 바코드인지 확인
    if (!barcode.getProduct().getId().equals(productId)) {
      throw new BusinessException(ErrorCode.PRODUCT_003);
    }

    // 주 바코드 설정 시 기존 주 바코드 해제
    if (Boolean.TRUE.equals(command.isPrimary()) && !Boolean.TRUE.equals(barcode.getIsPrimary())) {
      barcodeRepository
          .findByProductIdAndIsPrimaryTrue(productId)
          .ifPresent(existing -> existing.setPrimary(false, context.userId()));
    }

    barcode.setPrimary(command.isPrimary(), context.userId());

    return toInfo(barcode);
  }

  @Override
  @Transactional
  public void deleteBarcode(Long productId, Long barcodeId, ServiceContext context) {
    // 상품 존재 확인
    if (!productRepository.existsById(productId)) {
      throw new BusinessException(ErrorCode.PRODUCT_001);
    }

    var barcode =
        barcodeRepository
            .findById(barcodeId)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_003));

    // 해당 상품의 바코드인지 확인
    if (!barcode.getProduct().getId().equals(productId)) {
      throw new BusinessException(ErrorCode.PRODUCT_003);
    }

    barcode.deactivate(context.userId());
  }

  @Override
  @Transactional
  public BarcodeInfo setPrimaryBarcode(Long productId, Long barcodeId, ServiceContext context) {
    // 상품 존재 확인
    if (!productRepository.existsById(productId)) {
      throw new BusinessException(ErrorCode.PRODUCT_001);
    }

    var barcode =
        barcodeRepository
            .findById(barcodeId)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_003));

    // 해당 상품의 바코드인지 확인
    if (!barcode.getProduct().getId().equals(productId)) {
      throw new BusinessException(ErrorCode.PRODUCT_003);
    }

    // 기존 주 바코드 해제
    barcodeRepository
        .findByProductIdAndIsPrimaryTrue(productId)
        .ifPresent(existing -> existing.setPrimary(false, context.userId()));

    // 새 주 바코드 설정
    barcode.setPrimary(true, context.userId());

    return toInfo(barcode);
  }

  private BarcodeInfo toInfo(Barcode barcode) {
    return BarcodeInfo.builder()
        .id(barcode.getId())
        .productId(barcode.getProduct().getId())
        .barcode(barcode.getBarcode())
        .barcodeType(barcode.getBarcodeType())
        .isPrimary(barcode.getIsPrimary())
        .active(barcode.getActive())
        .createdAt(barcode.getCreatedAt())
        .createdBy(barcode.getCreatedBy())
        .updatedAt(barcode.getUpdatedAt())
        .updatedBy(barcode.getUpdatedBy())
        .build();
  }

  private ProductInfo toProductInfo(Product product) {
    return ProductInfo.builder()
        .id(product.getId())
        .code(product.getCode())
        .name(product.getName())
        .baseUnitCode(product.getBaseUnit() != null ? product.getBaseUnit().getCode() : null)
        .baseUnitName(product.getBaseUnit() != null ? product.getBaseUnit().getName() : null)
        .description(product.getDescription())
        .manufacturer(product.getManufacturer())
        .origin(product.getOrigin())
        .sku(product.getSku())
        .active(product.getActive())
        .createdAt(product.getCreatedAt())
        .createdBy(product.getCreatedBy())
        .build();
  }
}
