package me.daejeong.andromeda.common.repository.inbound;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inbound.InboundReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

/** 입고 Repository */
public interface InboundReceiptRepository extends JpaRepository<InboundReceipt, Long> {

  /** 입고 번호로 조회 */
  Optional<InboundReceipt> findByReceiptNumber(String receiptNumber);

  /** 입고 번호 존재 여부 확인 */
  boolean existsByReceiptNumber(String receiptNumber);

  /** 발주서별 입고 목록 조회 */
  List<InboundReceipt> findByPurchaseOrderId(Long purchaseOrderId);

  /** 상태별 입고 목록 조회 */
  List<InboundReceipt> findByStatus(String status);

  /** 검수 대기 입고 목록 조회 */
  List<InboundReceipt> findByStatusIn(List<String> statuses);
}
