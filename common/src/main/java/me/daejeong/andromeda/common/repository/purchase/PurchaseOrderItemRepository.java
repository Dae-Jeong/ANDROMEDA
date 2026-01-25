package me.daejeong.andromeda.common.repository.purchase;

import java.util.List;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

/** 발주 품목 Repository */
public interface PurchaseOrderItemRepository extends JpaRepository<PurchaseOrderItem, Long> {

  /** 발주서별 품목 목록 조회 */
  List<PurchaseOrderItem> findByPurchaseOrderId(Long purchaseOrderId);

  /** 발주서의 특정 제품+단위 품목 존재 여부 확인 */
  boolean existsByPurchaseOrderIdAndProductIdAndUnitSnapshot(
      Long purchaseOrderId, Long productId, String unitSnapshot);

  /** 발주서의 품목 삭제 */
  void deleteByPurchaseOrderId(Long purchaseOrderId);
}
