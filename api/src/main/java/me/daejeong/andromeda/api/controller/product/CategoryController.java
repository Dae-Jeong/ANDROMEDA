package me.daejeong.andromeda.api.controller.product;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.product.CategoryDocs;
import me.daejeong.andromeda.api.dto.request.product.CreateCategoryRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateCategoryRequest;
import me.daejeong.andromeda.api.dto.response.product.CategoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductResponse;
import me.daejeong.andromeda.api.dto.search.CategorySearchCriteria;
import me.daejeong.andromeda.api.service.product.CategoryService;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 카테고리 관리 API
 *
 * <p>카테고리 CRUD, 계층 구조 조회, 카테고리별 제품 조회 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "카테고리", description = "카테고리 CRUD, 계층 구조 조회, 카테고리별 제품 조회")
public class CategoryController {

  private final CategoryService categoryService;

  @ApiDocs(CategoryDocs.GetCategories.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<CategoryResponse>>> getCategories(
      @ModelAttribute CategorySearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    return ApiResponse.ok(categoryService.getCategories(criteria, page, context));
  }

  @ApiDocs(CategoryDocs.GetCategory.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<CategoryResponse>> getCategory(
      @PathVariable Long id, @Context RequestContext context) {
    return ApiResponse.ok(categoryService.getCategory(id, context));
  }

  @ApiDocs(CategoryDocs.CreateCategory.class)
  @PostMapping
  public ResponseEntity<ApiBody<CategoryResponse>> createCategory(
      @RequestBody @Valid CreateCategoryRequest request, @Context RequestContext context) {
    return ApiResponse.created(categoryService.createCategory(request, context));
  }

  @ApiDocs(CategoryDocs.UpdateCategory.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<CategoryResponse>> updateCategory(
      @PathVariable Long id,
      @RequestBody @Valid UpdateCategoryRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(categoryService.updateCategory(id, request, context));
  }

  @ApiDocs(CategoryDocs.DeleteCategory.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteCategory(
      @PathVariable Long id, @Context RequestContext context) {
    categoryService.deleteCategory(id, context);
    return ApiResponse.noContent();
  }

  @ApiDocs(CategoryDocs.GetChildCategories.class)
  @GetMapping("/{id}/children")
  public ResponseEntity<ApiBody<List<CategoryResponse>>> getChildCategories(
      @PathVariable Long id, @Context RequestContext context) {
    return ApiResponse.ok(categoryService.getChildCategories(id, context));
  }

  @ApiDocs(CategoryDocs.GetCategoryProducts.class)
  @GetMapping("/{id}/products")
  public ResponseEntity<ApiBody<List<ProductResponse>>> getCategoryProducts(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    return ApiResponse.ok(categoryService.getCategoryProducts(id, page, context));
  }
}
