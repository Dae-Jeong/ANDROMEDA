package me.daejeong.andromeda.common.repository.outbound;

import java.util.List;
import me.daejeong.andromeda.common.domain.outbound.OutboundShipmentItem;
import org.springframework.data.jpa.repository.JpaRepository;

/** 출고 품목 Repository */
public interface OutboundShipmentItemRepository extends JpaRepository<OutboundShipmentItem, Long> {

  /** 출고별 품목 목록 조회 */
  List<OutboundShipmentItem> findByOutboundShipmentId(Long outboundShipmentId);

  /** 출고의 품목 삭제 */
  void deleteByOutboundShipmentId(Long outboundShipmentId);
}
