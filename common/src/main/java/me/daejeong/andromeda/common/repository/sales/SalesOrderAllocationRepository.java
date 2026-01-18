package me.daejeong.andromeda.common.repository.sales;

import java.util.List;
import me.daejeong.andromeda.common.domain.sales.SalesOrderAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** 판매 주문 LOT 할당 Repository */
public interface SalesOrderAllocationRepository extends JpaRepository<SalesOrderAllocation, Long> {

  /** 주문 품목별 할당 목록 조회 */
  List<SalesOrderAllocation> findBySalesOrderItemId(Long salesOrderItemId);

  /** 주문별 할당 목록 조회 (FIFO 정렬) */
  @Query(
      "SELECT a FROM SalesOrderAllocation a JOIN a.lot l "
          + "WHERE a.salesOrderItem.salesOrder.id = :salesOrderId "
          + "ORDER BY l.manufactureDate ASC, l.id ASC")
  List<SalesOrderAllocation> findBySalesOrderIdOrderByFifo(
      @Param("salesOrderId") Long salesOrderId);

  /** 주문의 할당 삭제 */
  @Query("DELETE FROM SalesOrderAllocation a WHERE a.salesOrderItem.salesOrder.id = :salesOrderId")
  void deleteBySalesOrderId(@Param("salesOrderId") Long salesOrderId);

  /** 주문 품목의 할당 삭제 */
  void deleteBySalesOrderItemId(Long salesOrderItemId);
}
