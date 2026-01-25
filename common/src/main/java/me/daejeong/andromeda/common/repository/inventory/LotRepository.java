package me.daejeong.andromeda.common.repository.inventory;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inventory.Lot;
import org.springframework.data.jpa.repository.JpaRepository;

/** LOT Repository */
public interface LotRepository extends JpaRepository<Lot, Long> {

  /** LOT 번호로 조회 */
  Optional<Lot> findByLotNumber(String lotNumber);

  /** LOT 번호 존재 여부 확인 */
  boolean existsByLotNumber(String lotNumber);

  /** 제품별 LOT 목록 조회 (FIFO 정렬) */
  List<Lot> findByProductIdOrderByManufactureDateAscIdAsc(Long productId);

  /** 유통기한 임박 LOT 조회 */
  List<Lot> findByExpirationDateBetween(LocalDate startDate, LocalDate endDate);

  /** 제품별 LOT 목록 조회 */
  List<Lot> findByProductId(Long productId);

  /** 특정 날짜 이전에 만료되는 LOT 조회 */
  List<Lot> findByExpirationDateBefore(LocalDate date);
}
