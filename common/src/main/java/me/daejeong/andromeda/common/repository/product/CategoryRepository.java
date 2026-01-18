package me.daejeong.andromeda.common.repository.product;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.Category;
import org.springframework.data.jpa.repository.JpaRepository;

/** 카테고리 Repository */
public interface CategoryRepository extends JpaRepository<Category, Long> {

  /** 카테고리 코드로 조회 */
  Optional<Category> findByCode(String code);

  /** 카테고리 코드 존재 여부 확인 */
  boolean existsByCode(String code);

  /** 상위 카테고리로 하위 카테고리 조회 */
  List<Category> findByParentId(Long parentId);

  /** 최상위 카테고리 조회 */
  List<Category> findByParentIsNull();

  /** 하위 카테고리 존재 여부 확인 */
  boolean existsByParentId(Long parentId);
}
