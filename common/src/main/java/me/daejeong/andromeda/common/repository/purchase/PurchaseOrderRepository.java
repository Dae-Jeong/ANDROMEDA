package me.daejeong.andromeda.common.repository.purchase;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;

/** 발주서 Repository */
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

  /** 발주 번호로 조회 */
  Optional<PurchaseOrder> findByOrderNumber(String orderNumber);

  /** 발주 번호 존재 여부 확인 */
  boolean existsByOrderNumber(String orderNumber);

  /** 공급사별 발주 목록 조회 */
  List<PurchaseOrder> findBySupplierId(Long supplierId);

  /** 공급사의 특정 상태 발주 존재 여부 확인 */
  boolean existsBySupplierIdAndStatusIn(Long supplierId, List<String> statuses);

  /** 상태별 발주 목록 조회 */
  List<PurchaseOrder> findByStatus(String status);
}
