package me.daejeong.andromeda.common.fixture;

import java.math.BigDecimal;
import me.daejeong.andromeda.common.domain.inventory.Inventory;
import me.daejeong.andromeda.common.domain.inventory.Location;
import me.daejeong.andromeda.common.domain.inventory.Lot;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.dto.inventory.AdjustInventoryCommand;
import me.daejeong.andromeda.common.dto.inventory.InventorySearchCondition;
import me.daejeong.andromeda.common.dto.inventory.MoveInventoryCommand;
import me.daejeong.andromeda.common.dto.inventory.ReleaseReserveCommand;
import me.daejeong.andromeda.common.dto.inventory.ReserveInventoryCommand;

/** 재고 테스트 픽스처 */
public class InventoryFixture {

  /** 기본 재고 엔티티 생성 (수량 0) */
  public static Inventory inventory(Product product, Lot lot, Location location) {
    return Inventory.builder().product(product).lot(lot).location(location).build();
  }

  /** 수량이 있는 재고 생성 Note: ReflectionTestUtils는 테스트 클래스에서 직접 사용 */
  public static Inventory inventoryWithQuantity(
      Product product, Lot lot, Location location, BigDecimal quantity) {
    Inventory inventory = Inventory.builder().product(product).lot(lot).location(location).build();
    // 테스트에서 ReflectionTestUtils로 quantity 설정 필요
    inventory.increaseQuantity(quantity, 1L);
    return inventory;
  }

  /** 예약된 재고 생성 Note: ReflectionTestUtils는 테스트 클래스에서 직접 사용 */
  public static Inventory inventoryWithReserved(
      Product product,
      Lot lot,
      Location location,
      BigDecimal quantity,
      BigDecimal reservedQuantity) {
    Inventory inventory = Inventory.builder().product(product).lot(lot).location(location).build();
    inventory.increaseQuantity(quantity, 1L);
    inventory.reserve(reservedQuantity, 1L);
    return inventory;
  }

  /** 재고 조정 커맨드 (증가) */
  public static AdjustInventoryCommand increaseAdjustCommand(Long inventoryId, BigDecimal amount) {
    return new AdjustInventoryCommand(inventoryId, amount, "INCREASE", "입고 조정");
  }

  /** 재고 조정 커맨드 (감소) */
  public static AdjustInventoryCommand decreaseAdjustCommand(Long inventoryId, BigDecimal amount) {
    return new AdjustInventoryCommand(inventoryId, amount.negate(), "DECREASE", "출고 조정");
  }

  /** 재고 이동 커맨드 */
  public static MoveInventoryCommand moveCommand(
      Long inventoryId, Long toLocationId, BigDecimal quantity) {
    return new MoveInventoryCommand(inventoryId, quantity, toLocationId, "로케이션 이동");
  }

  /** 재고 예약 커맨드 */
  public static ReserveInventoryCommand reserveCommand(Long inventoryId, BigDecimal quantity) {
    return new ReserveInventoryCommand(inventoryId, quantity, "SALES_ORDER", 1L);
  }

  /** 예약 해제 커맨드 */
  public static ReleaseReserveCommand releaseReserveCommand(Long inventoryId, BigDecimal quantity) {
    return new ReleaseReserveCommand(inventoryId, quantity, "SALES_ORDER", 1L);
  }

  /** 재고 검색 조건 (전체) */
  public static InventorySearchCondition emptyCondition() {
    return InventorySearchCondition.builder().build();
  }

  /** 재고 검색 조건 (상품 ID) */
  public static InventorySearchCondition productCondition(Long productId) {
    return InventorySearchCondition.builder().productId(productId).build();
  }

  /** 재고 검색 조건 (로케이션 ID) */
  public static InventorySearchCondition locationCondition(Long locationId) {
    return InventorySearchCondition.builder().locationId(locationId).build();
  }

  /** 재고 검색 조건 (LOT ID) */
  public static InventorySearchCondition lotCondition(Long lotId) {
    return InventorySearchCondition.builder().lotId(lotId).build();
  }

  /** 재고 검색 조건 (재고 부족만) */
  public static InventorySearchCondition lowStockCondition() {
    return InventorySearchCondition.builder().lowStock(true).build();
  }
}
