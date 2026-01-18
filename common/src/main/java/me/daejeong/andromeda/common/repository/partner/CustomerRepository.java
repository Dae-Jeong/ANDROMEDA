package me.daejeong.andromeda.common.repository.partner;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.partner.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

/** 고객 Repository */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

  /** 삭제되지 않은 고객 조회 */
  Optional<Customer> findByIdAndDeletedAtIsNull(Long id);

  /** 고객 코드로 조회 */
  Optional<Customer> findByCode(String code);

  /** 고객 코드 존재 여부 확인 */
  boolean existsByCode(String code);
}
