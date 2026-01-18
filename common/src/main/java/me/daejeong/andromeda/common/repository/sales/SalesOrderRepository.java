package me.daejeong.andromeda.common.repository.sales;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.sales.SalesOrder;
import org.springframework.data.jpa.repository.JpaRepository;

/** 판매 주문 Repository */
public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {

  /** 주문 번호로 조회 */
  Optional<SalesOrder> findByOrderNumber(String orderNumber);

  /** 주문 번호 존재 여부 확인 */
  boolean existsByOrderNumber(String orderNumber);

  /** 고객별 주문 목록 조회 */
  List<SalesOrder> findByCustomerId(Long customerId);

  /** 고객의 특정 상태 주문 존재 여부 확인 */
  boolean existsByCustomerIdAndStatusIn(Long customerId, List<String> statuses);

  /** 상태별 주문 목록 조회 */
  List<SalesOrder> findByStatus(String status);
}
