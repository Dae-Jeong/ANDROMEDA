package me.daejeong.andromeda.common.repository.product;

import me.daejeong.andromeda.common.domain.product.Unit;
import org.springframework.data.jpa.repository.JpaRepository;

/** 단위 Repository */
public interface UnitRepository extends JpaRepository<Unit, String> {

  /** 단위 코드 존재 여부 확인 */
  boolean existsByCode(String code);
}
