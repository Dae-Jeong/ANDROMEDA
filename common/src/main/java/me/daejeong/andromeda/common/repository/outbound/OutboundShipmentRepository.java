package me.daejeong.andromeda.common.repository.outbound;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.outbound.OutboundShipment;
import org.springframework.data.jpa.repository.JpaRepository;

/** 출고 Repository */
public interface OutboundShipmentRepository extends JpaRepository<OutboundShipment, Long> {

  /** 출고 번호로 조회 */
  Optional<OutboundShipment> findByShipmentNumber(String shipmentNumber);

  /** 출고 번호 존재 여부 확인 */
  boolean existsByShipmentNumber(String shipmentNumber);

  /** 판매 주문별 출고 목록 조회 */
  List<OutboundShipment> findBySalesOrderId(Long salesOrderId);

  /** 상태별 출고 목록 조회 */
  List<OutboundShipment> findByStatus(String status);
}
