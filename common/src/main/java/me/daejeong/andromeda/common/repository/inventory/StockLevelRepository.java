package me.daejeong.andromeda.common.repository.inventory;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inventory.StockLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** 재고 수준 Repository */
public interface StockLevelRepository extends JpaRepository<StockLevel, Long> {

  /** 제품과 로케이션으로 조회 */
  Optional<StockLevel> findByProductIdAndLocationId(Long productId, Long locationId);

  /** 제품과 로케이션 존재 여부 확인 */
  boolean existsByProductIdAndLocationId(Long productId, Long locationId);

  /** 제품별 재고 수준 목록 조회 */
  List<StockLevel> findByProductId(Long productId);

  /** 로케이션별 재고 수준 목록 조회 */
  List<StockLevel> findByLocationId(Long locationId);

  /** 발주 필요 항목 조회 (가용 재고 <= 발주점) */
  @Query(
      "SELECT sl FROM StockLevel sl "
          + "WHERE sl.reorderPoint > 0 "
          + "AND EXISTS (SELECT 1 FROM Inventory i "
          + "WHERE i.product.id = sl.product.id "
          + "AND i.location.id = sl.location.id "
          + "GROUP BY i.product.id, i.location.id "
          + "HAVING COALESCE(SUM(i.quantity - i.reservedQuantity), 0) <= sl.reorderPoint)")
  List<StockLevel> findReorderNeeded();
}
