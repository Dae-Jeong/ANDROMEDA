package me.daejeong.andromeda.common.repository.inventory;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inventory.Location;
import org.springframework.data.jpa.repository.JpaRepository;

/** 로케이션 Repository */
public interface LocationRepository extends JpaRepository<Location, Long> {

  /** 활성 로케이션 조회 */
  Optional<Location> findByIdAndIsActiveTrue(Long id);

  /** 로케이션 코드로 조회 */
  Optional<Location> findByCode(String code);

  /** 창고 내 로케이션 코드 존재 여부 확인 */
  boolean existsByWarehouseIdAndCode(Long warehouseId, String code);

  /** 창고별 로케이션 목록 조회 */
  List<Location> findByWarehouseId(Long warehouseId);

  /** 창고의 활성 로케이션 존재 여부 확인 */
  boolean existsByWarehouseIdAndIsActiveTrue(Long warehouseId);
}
