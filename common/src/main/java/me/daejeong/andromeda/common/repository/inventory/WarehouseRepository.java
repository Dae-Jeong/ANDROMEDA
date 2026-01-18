package me.daejeong.andromeda.common.repository.inventory;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.inventory.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;

/** 창고 Repository */
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

  /** 창고 코드로 조회 */
  Optional<Warehouse> findByCode(String code);

  /** 창고 코드 존재 여부 확인 */
  boolean existsByCode(String code);
}
