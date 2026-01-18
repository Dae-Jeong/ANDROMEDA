package me.daejeong.andromeda.common.repository.inbound;

import java.util.List;
import me.daejeong.andromeda.common.domain.inbound.InboundReceiptItem;
import org.springframework.data.jpa.repository.JpaRepository;

/** 입고 품목 Repository */
public interface InboundReceiptItemRepository extends JpaRepository<InboundReceiptItem, Long> {

  /** 입고별 품목 목록 조회 */
  List<InboundReceiptItem> findByInboundReceiptId(Long inboundReceiptId);

  /** 발주 품목별 입고 품목 조회 */
  List<InboundReceiptItem> findByPurchaseOrderItemId(Long purchaseOrderItemId);

  /** 입고의 품목 삭제 */
  void deleteByInboundReceiptId(Long inboundReceiptId);
}
