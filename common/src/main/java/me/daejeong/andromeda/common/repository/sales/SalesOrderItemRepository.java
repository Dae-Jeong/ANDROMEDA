package me.daejeong.andromeda.common.repository.sales;

import java.util.List;
import me.daejeong.andromeda.common.domain.sales.SalesOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

/** 판매 주문 품목 Repository */
public interface SalesOrderItemRepository extends JpaRepository<SalesOrderItem, Long> {

  /** 주문별 품목 목록 조회 */
  List<SalesOrderItem> findBySalesOrderId(Long salesOrderId);

  /** 주문의 특정 제품+단위 품목 존재 여부 확인 */
  boolean existsBySalesOrderIdAndProductIdAndUnitSnapshot(
      Long salesOrderId, Long productId, String unitSnapshot);

  /** 주문의 품목 삭제 */
  void deleteBySalesOrderId(Long salesOrderId);
}
