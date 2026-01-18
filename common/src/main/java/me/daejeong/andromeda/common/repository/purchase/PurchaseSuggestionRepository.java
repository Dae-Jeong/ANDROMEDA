package me.daejeong.andromeda.common.repository.purchase;

import java.util.List;
import me.daejeong.andromeda.common.domain.purchase.PurchaseSuggestion;
import org.springframework.data.jpa.repository.JpaRepository;

/** 발주 제안 Repository */
public interface PurchaseSuggestionRepository extends JpaRepository<PurchaseSuggestion, Long> {

  /** 상태별 제안 목록 조회 */
  List<PurchaseSuggestion> findByStatus(String status);

  /** 제품과 로케이션으로 PENDING 상태 제안 존재 여부 확인 */
  boolean existsByProductIdAndLocationIdAndStatus(Long productId, Long locationId, String status);

  /** 제품별 제안 목록 조회 */
  List<PurchaseSuggestion> findByProductId(Long productId);
}
