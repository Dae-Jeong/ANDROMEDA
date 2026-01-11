package me.daejeong.andromeda.api.controller.product;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.product.CreateProductRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateProductRequest;
import me.daejeong.andromeda.api.dto.response.product.ProductDetailResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductHistoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductInventorySummaryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductResponse;
import me.daejeong.andromeda.api.dto.search.ProductSearchCriteria;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 제품 관리 API
 *
 * <p>제품 CRUD, 검색, 변경 이력, 재고 요약 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

  // private final ProductService productService;

  /** 제품 목록 조회 */
  @GetMapping
  public ApiResponse<List<ProductResponse>> getProducts(
      @ModelAttribute ProductSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("ProductService 구현 필요");
  }

  /** 제품 상세 조회 */
  @GetMapping("/{id}")
  public ApiResponse<ProductDetailResponse> getProduct(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("ProductService 구현 필요");
  }

  /** 제품 생성 */
  @PostMapping
  public ApiResponse<ProductDetailResponse> createProduct(
      @RequestBody @Valid CreateProductRequest request, @Context RequestContext context) {
    throw new UnsupportedOperationException("ProductService 구현 필요");
  }

  /** 제품 수정 (부분 수정, history 생성) */
  @PatchMapping("/{id}")
  public ApiResponse<ProductDetailResponse> updateProduct(
      @PathVariable Long id,
      @RequestBody @Valid UpdateProductRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("ProductService 구현 필요");
  }

  /** 제품 삭제 (soft delete) */
  @DeleteMapping("/{id}")
  public ApiResponse<Void> deleteProduct(@PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("ProductService 구현 필요");
  }

  /** 제품 변경 이력 조회 */
  @GetMapping("/{id}/history")
  public ApiResponse<List<ProductHistoryResponse>> getProductHistory(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("ProductService 구현 필요");
  }

  /** 제품 검색 (바코드, 이름, 코드) */
  @GetMapping("/search")
  public ApiResponse<List<ProductResponse>> searchProducts(
      @RequestParam String query,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("ProductService 구현 필요");
  }

  /** 제품별 재고 요약 (전체 로케이션) */
  @GetMapping("/{id}/inventory-summary")
  public ApiResponse<ProductInventorySummaryResponse> getInventorySummary(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("ProductService 구현 필요");
  }
}
