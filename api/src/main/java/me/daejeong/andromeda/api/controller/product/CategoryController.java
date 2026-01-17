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
import me.daejeong.andromeda.api.mapper.product.ProductMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.product.CategoryService;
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
  private final ProductMapper productMapper;

  @ApiDocs(CategoryDocs.GetCategories.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<CategoryResponse>>> getCategories(
      @ModelAttribute CategorySearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = productMapper.toCondition(criteria);
    var pageRequest = productMapper.toPageRequest(page);
    var result = categoryService.getCategories(condition, pageRequest);
    return ApiResponse.ok(productMapper.toCategoryResponseList(result));
  }

  @ApiDocs(CategoryDocs.GetCategory.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<CategoryResponse>> getCategory(
      @PathVariable Long id, @Context RequestContext context) {
    var result = categoryService.getCategory(id);
    return ApiResponse.ok(productMapper.toResponse(result));
  }

  @ApiDocs(CategoryDocs.CreateCategory.class)
  @PostMapping
  public ResponseEntity<ApiBody<CategoryResponse>> createCategory(
      @RequestBody @Valid CreateCategoryRequest request, @Context RequestContext context) {
    var command = productMapper.toCommand(request);
    var serviceContext = productMapper.toServiceContext(context);
    var result = categoryService.createCategory(command, serviceContext);
    return ApiResponse.created(productMapper.toResponse(result));
  }

  @ApiDocs(CategoryDocs.UpdateCategory.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<CategoryResponse>> updateCategory(
      @PathVariable Long id,
      @RequestBody @Valid UpdateCategoryRequest request,
      @Context RequestContext context) {
    var command = productMapper.toCommand(request);
    var serviceContext = productMapper.toServiceContext(context);
    var result = categoryService.updateCategory(id, command, serviceContext);
    return ApiResponse.ok(productMapper.toResponse(result));
  }

  @ApiDocs(CategoryDocs.DeleteCategory.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteCategory(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = productMapper.toServiceContext(context);
    categoryService.deleteCategory(id, serviceContext);
    return ApiResponse.noContent();
  }

  @ApiDocs(CategoryDocs.GetChildCategories.class)
  @GetMapping("/{id}/children")
  public ResponseEntity<ApiBody<List<CategoryResponse>>> getChildCategories(
      @PathVariable Long id, @Context RequestContext context) {
    var result = categoryService.getChildCategories(id);
    return ApiResponse.ok(productMapper.toCategoryResponseList(result));
  }

  @ApiDocs(CategoryDocs.GetCategoryProducts.class)
  @GetMapping("/{id}/products")
  public ResponseEntity<ApiBody<List<ProductResponse>>> getCategoryProducts(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = productMapper.toPageRequest(page);
    var result = categoryService.getCategoryProducts(id, pageRequest);
    return ApiResponse.ok(productMapper.toResponseList(result));
  }
}
