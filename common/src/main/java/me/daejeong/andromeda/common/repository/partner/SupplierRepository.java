package me.daejeong.andromeda.common.repository.partner;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.partner.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

/** 공급사 Repository */
public interface SupplierRepository extends JpaRepository<Supplier, Long> {

  /** 삭제되지 않은 공급사 조회 */
  Optional<Supplier> findByIdAndDeletedAtIsNull(Long id);

  /** 공급사 코드로 조회 */
  Optional<Supplier> findByCode(String code);

  /** 공급사 코드 존재 여부 확인 */
  boolean existsByCode(String code);
}
