package me.daejeong.andromeda.common.repository.product;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.ProductUnit;
import org.springframework.data.jpa.repository.JpaRepository;

/** 제품 단위 Repository */
public interface ProductUnitRepository extends JpaRepository<ProductUnit, Long> {

  /** 제품별 단위 목록 조회 */
  List<ProductUnit> findByProductId(Long productId);

  /** 제품 ID와 단위 코드로 조회 */
  Optional<ProductUnit> findByProductIdAndUnit_Code(Long productId, String unitCode);

  /** 제품 ID와 단위 코드 존재 여부 확인 */
  boolean existsByProductIdAndUnit_Code(Long productId, String unitCode);

  /** 특정 단위를 사용하는 제품 단위 존재 여부 확인 */
  boolean existsByUnit_Code(String unitCode);
}
