package me.daejeong.andromeda.common.service.product;

import java.util.List;
import me.daejeong.andromeda.common.dto.product.CategoryInfo;
import me.daejeong.andromeda.common.dto.product.CategorySearchCondition;
import me.daejeong.andromeda.common.dto.product.CreateCategoryCommand;
import me.daejeong.andromeda.common.dto.product.ProductInfo;
import me.daejeong.andromeda.common.dto.product.UpdateCategoryCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 카테고리 서비스 */
public interface CategoryService {

  /** 카테고리 목록 조회 */
  List<CategoryInfo> getCategories(CategorySearchCondition condition, PageRequest page);

  /** 카테고리 상세 조회 */
  CategoryInfo getCategory(Long id);

  /** 카테고리 생성 */
  CategoryInfo createCategory(CreateCategoryCommand command, ServiceContext context);

  /** 카테고리 수정 */
  CategoryInfo updateCategory(Long id, UpdateCategoryCommand command, ServiceContext context);

  /** 카테고리 삭제 */
  void deleteCategory(Long id, ServiceContext context);

  /** 하위 카테고리 조회 */
  List<CategoryInfo> getChildCategories(Long id);

  /** 카테고리별 상품 조회 */
  List<ProductInfo> getCategoryProducts(Long id, PageRequest page);

  /** 카테고리 전체 계층 트리 조회 */
  List<CategoryInfo> getCategoryTree();

  /** 카테고리 위치 이동 */
  CategoryInfo moveCategory(Long id, Long newParentId, ServiceContext context);
}
