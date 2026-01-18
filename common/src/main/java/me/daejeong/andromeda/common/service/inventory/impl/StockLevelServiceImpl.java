package me.daejeong.andromeda.common.service.inventory.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.inventory.StockLevel;
import me.daejeong.andromeda.common.dto.inventory.CreateStockLevelCommand;
import me.daejeong.andromeda.common.dto.inventory.StockLevelHistoryInfo;
import me.daejeong.andromeda.common.dto.inventory.StockLevelInfo;
import me.daejeong.andromeda.common.dto.inventory.StockLevelSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateStockLevelCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.inventory.LocationRepository;
import me.daejeong.andromeda.common.repository.inventory.StockLevelRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.service.inventory.StockLevelService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 재고 수준 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockLevelServiceImpl implements StockLevelService {

  private final StockLevelRepository stockLevelRepository;
  private final ProductRepository productRepository;
  private final LocationRepository locationRepository;

  @Override
  public List<StockLevelInfo> getStockLevels(
      StockLevelSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public StockLevelInfo getStockLevel(Long id, ServiceContext context) {
    var stockLevel =
        stockLevelRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_016));

    return toInfo(stockLevel);
  }

  @Override
  @Transactional
  public StockLevelInfo createStockLevel(CreateStockLevelCommand command, ServiceContext context) {
    // 제품 조회
    var product =
        productRepository
            .findByIdAndDeletedAtIsNull(command.productId())
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_001));

    // 로케이션 조회
    var location =
        locationRepository
            .findById(command.locationId())
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_004));

    // 중복 검사
    if (stockLevelRepository.existsByProductIdAndLocationId(
        command.productId(), command.locationId())) {
      throw new BusinessException(ErrorCode.INVENTORY_017);
    }

    var stockLevel =
        StockLevel.builder()
            .product(product)
            .location(location)
            .minQuantity(command.minQuantity())
            .maxQuantity(command.maxQuantity())
            .reorderPoint(command.reorderPoint())
            .reorderQuantity(command.reorderQuantity())
            .replenishmentStrategy(command.replenishmentStrategy())
            .createdBy(context.userId())
            .build();

    var saved = stockLevelRepository.save(stockLevel);

    return toInfo(saved);
  }

  @Override
  @Transactional
  public StockLevelInfo updateStockLevel(
      Long id, UpdateStockLevelCommand command, ServiceContext context) {
    var stockLevel =
        stockLevelRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_016));

    stockLevel.update(
        command.minQuantity(),
        command.maxQuantity(),
        command.reorderPoint(),
        command.reorderQuantity(),
        command.replenishmentStrategy(),
        context.userId());

    return toInfo(stockLevel);
  }

  @Override
  @Transactional
  public void deleteStockLevel(Long id, ServiceContext context) {
    var stockLevel =
        stockLevelRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_016));

    stockLevel.deactivate(context.userId());
  }

  @Override
  public List<StockLevelHistoryInfo> getStockLevelHistory(
      Long id, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<StockLevelInfo> getReorderNeededStockLevels(
      PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  private StockLevelInfo toInfo(StockLevel stockLevel) {
    var product = stockLevel.getProduct();
    var location = stockLevel.getLocation();

    return StockLevelInfo.builder()
        .id(stockLevel.getId())
        .productId(product.getId())
        .productCode(product.getCode())
        .productName(product.getName())
        .locationId(location.getId())
        .locationCode(location.getCode())
        .minQuantity(stockLevel.getMinQuantity())
        .maxQuantity(stockLevel.getMaxQuantity())
        .reorderPoint(stockLevel.getReorderPoint())
        .reorderQuantity(stockLevel.getReorderQuantity())
        .replenishmentStrategy(stockLevel.getReplenishmentStrategy())
        .active(stockLevel.getActive())
        .createdAt(stockLevel.getCreatedAt())
        .createdBy(stockLevel.getCreatedBy())
        .updatedAt(stockLevel.getUpdatedAt())
        .updatedBy(stockLevel.getUpdatedBy())
        .build();
  }
}
