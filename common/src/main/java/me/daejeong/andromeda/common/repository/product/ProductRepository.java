package me.daejeong.andromeda.common.repository.product;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/** 제품 Repository */
public interface ProductRepository extends JpaRepository<Product, Long> {

  /** 삭제되지 않은 제품 조회 */
  Optional<Product> findByIdAndDeletedAtIsNull(Long id);

  /** 제품 코드로 조회 */
  Optional<Product> findByCode(String code);

  /** 제품 코드 존재 여부 확인 */
  boolean existsByCode(String code);

  /** 특정 카테고리의 제품 존재 여부 확인 */
  boolean existsByCategoryId(Long categoryId);

  /** 특정 기본 단위를 사용하는 제품 존재 여부 확인 */
  boolean existsByBaseUnitCode(String baseUnitCode);
}
