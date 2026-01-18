package me.daejeong.andromeda.common.fixture;

import java.math.BigDecimal;
import me.daejeong.andromeda.common.domain.inventory.Location;
import me.daejeong.andromeda.common.domain.inventory.StockLevel;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.dto.inventory.CreateStockLevelCommand;
import me.daejeong.andromeda.common.dto.inventory.StockLevelSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateStockLevelCommand;

/** 재고 수준 테스트 픽스처 */
public class StockLevelFixture {

  /** 기본 재고 수준 엔티티 생성 */
  public static StockLevel stockLevel(Product product, Location location) {
    return StockLevel.builder()
        .product(product)
        .location(location)
        .minQuantity(BigDecimal.valueOf(10))
        .maxQuantity(BigDecimal.valueOf(100))
        .reorderPoint(BigDecimal.valueOf(20))
        .reorderQuantity(BigDecimal.valueOf(50))
        .replenishmentStrategy("FIFO")
        .createdBy(1L)
        .build();
  }

  /** 커스텀 재고 수준 생성 */
  public static StockLevel stockLevel(
      Product product,
      Location location,
      BigDecimal minQuantity,
      BigDecimal maxQuantity,
      BigDecimal reorderPoint,
      BigDecimal reorderQuantity) {
    return StockLevel.builder()
        .product(product)
        .location(location)
        .minQuantity(minQuantity)
        .maxQuantity(maxQuantity)
        .reorderPoint(reorderPoint)
        .reorderQuantity(reorderQuantity)
        .replenishmentStrategy("FIFO")
        .createdBy(1L)
        .build();
  }

  /** 재고 수준 생성 커맨드 */
  public static CreateStockLevelCommand createStockLevelCommand(Long productId, Long locationId) {
    return CreateStockLevelCommand.builder()
        .productId(productId)
        .locationId(locationId)
        .minQuantity(BigDecimal.valueOf(10))
        .maxQuantity(BigDecimal.valueOf(100))
        .reorderPoint(BigDecimal.valueOf(20))
        .reorderQuantity(BigDecimal.valueOf(50))
        .replenishmentStrategy("FIFO")
        .build();
  }

  /** 재고 수준 수정 커맨드 */
  public static UpdateStockLevelCommand updateStockLevelCommand() {
    return UpdateStockLevelCommand.builder()
        .minQuantity(BigDecimal.valueOf(15))
        .maxQuantity(BigDecimal.valueOf(150))
        .reorderPoint(BigDecimal.valueOf(30))
        .reorderQuantity(BigDecimal.valueOf(60))
        .replenishmentStrategy("FEFO")
        .active(true)
        .build();
  }

  /** 재고 수준 검색 조건 (전체) */
  public static StockLevelSearchCondition emptyCondition() {
    return StockLevelSearchCondition.builder().build();
  }

  /** 재고 수준 검색 조건 (제품 ID) */
  public static StockLevelSearchCondition productCondition(Long productId) {
    return StockLevelSearchCondition.builder().productId(productId).build();
  }

  /** 재고 수준 검색 조건 (로케이션 ID) */
  public static StockLevelSearchCondition locationCondition(Long locationId) {
    return StockLevelSearchCondition.builder().locationId(locationId).build();
  }
}
