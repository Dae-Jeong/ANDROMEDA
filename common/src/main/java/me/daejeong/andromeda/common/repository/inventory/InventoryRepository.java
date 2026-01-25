package me.daejeong.andromeda.common.repository.inventory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inventory.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** 재고 Repository */
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

  /** 제품, 로케이션, LOT으로 재고 조회 */
  Optional<Inventory> findByProductIdAndLocationIdAndLotId(
      Long productId, Long locationId, Long lotId);

  /** 로케이션별 재고 목록 조회 */
  List<Inventory> findByLocationId(Long locationId);

  /** LOT별 재고 목록 조회 */
  List<Inventory> findByLotId(Long lotId);

  /** 제품별 재고 목록 조회 */
  List<Inventory> findByProductId(Long productId);

  /** 로케이션에 재고 존재 여부 확인 */
  boolean existsByLocationId(Long locationId);

  /** LOT에 재고 존재 여부 확인 */
  boolean existsByLotId(Long lotId);

  /** 로케이션에 수량 있는 재고 존재 여부 확인 */
  boolean existsByLocationIdAndQuantityGreaterThan(Long locationId, BigDecimal quantity);

  /** 가용 재고가 있는 재고 목록 조회 (FIFO 정렬) */
  @Query(
      "SELECT i FROM Inventory i JOIN i.lot l "
          + "WHERE i.product.id = :productId AND (i.quantity - i.reservedQuantity) > 0 "
          + "ORDER BY l.manufactureDate ASC, l.id ASC")
  List<Inventory> findAvailableByProductIdOrderByFifo(@Param("productId") Long productId);

  /** 창고의 재고 존재 여부 확인 */
  @Query(
      "SELECT CASE WHEN COUNT(i) > 0 THEN true ELSE false END "
          + "FROM Inventory i WHERE i.location.warehouse.id = :warehouseId "
          + "AND i.quantity > 0")
  boolean existsByWarehouseIdAndQuantityGreaterThanZero(@Param("warehouseId") Long warehouseId);
}
