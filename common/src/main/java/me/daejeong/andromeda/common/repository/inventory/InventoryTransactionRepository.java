package me.daejeong.andromeda.common.repository.inventory;

import java.util.List;
import me.daejeong.andromeda.common.domain.inventory.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

/** 재고 거래 Repository */
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {

  /** 참조 타입과 ID로 거래 내역 조회 */
  List<InventoryTransaction> findByReferenceTypeAndReferenceId(
      String referenceType, Long referenceId);

  /** 제품별 거래 내역 조회 */
  List<InventoryTransaction> findByProductIdOrderByTransactionAtDesc(Long productId);

  /** LOT별 거래 내역 조회 */
  List<InventoryTransaction> findByLotIdOrderByTransactionAtDesc(Long lotId);

  /** 로케이션별 거래 내역 조회 */
  List<InventoryTransaction> findByLocationIdOrderByTransactionAtDesc(Long locationId);

  /** LOT별 거래 내역 조회 (정렬 없음) */
  List<InventoryTransaction> findByLotId(Long lotId);
}
