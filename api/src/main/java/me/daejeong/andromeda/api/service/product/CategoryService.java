package me.daejeong.andromeda.api.service.product;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.product.CreateCategoryRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateCategoryRequest;
import me.daejeong.andromeda.api.dto.response.product.CategoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductResponse;
import me.daejeong.andromeda.api.dto.search.CategorySearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 카테고리 서비스 */
public interface CategoryService {

  /** 카테고리 목록 조회 */
  List<CategoryResponse> getCategories(
      CategorySearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 카테고리 상세 조회 */
  CategoryResponse getCategory(Long id, RequestContext context);

  /** 카테고리 생성 */
  CategoryResponse createCategory(CreateCategoryRequest request, RequestContext context);

  /** 카테고리 수정 */
  CategoryResponse updateCategory(Long id, UpdateCategoryRequest request, RequestContext context);

  /** 카테고리 삭제 */
  void deleteCategory(Long id, RequestContext context);

  /** 하위 카테고리 조회 */
  List<CategoryResponse> getChildCategories(Long id, RequestContext context);

  /** 카테고리별 상품 조회 */
  List<ProductResponse> getCategoryProducts(
      Long id, CursorPageRequest page, RequestContext context);

  /** 카테고리 전체 계층 트리 조회 */
  List<CategoryResponse> getCategoryTree(RequestContext context);

  /** 카테고리 위치 이동 */
  CategoryResponse moveCategory(Long id, Long newParentId, RequestContext context);
}
