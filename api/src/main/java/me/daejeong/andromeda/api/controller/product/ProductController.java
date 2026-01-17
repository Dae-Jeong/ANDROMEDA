package me.daejeong.andromeda.api.controller.product;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.product.ProductDocs;
import me.daejeong.andromeda.api.dto.request.product.CreateProductRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateProductRequest;
import me.daejeong.andromeda.api.dto.response.product.ProductDetailResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductHistoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductInventorySummaryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductResponse;
import me.daejeong.andromeda.api.dto.search.ProductSearchCriteria;
import me.daejeong.andromeda.api.mapper.product.ProductMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.product.ProductService;
import org.springframework.http.ResponseEntity;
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
@Tag(name = "제품", description = "제품 CRUD, 검색, 변경 이력, 재고 요약")
public class ProductController {

  private final ProductService productService;
  private final ProductMapper productMapper;

  @ApiDocs(ProductDocs.GetProducts.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<ProductResponse>>> getProducts(
      @ModelAttribute ProductSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = productMapper.toCondition(criteria);
    var pageRequest = productMapper.toPageRequest(page);
    var result = productService.getProducts(condition, pageRequest);
    return ApiResponse.ok(productMapper.toResponseList(result));
  }

  @ApiDocs(ProductDocs.GetProduct.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<ProductDetailResponse>> getProduct(
      @PathVariable Long id, @Context RequestContext context) {
    var result = productService.getProduct(id);
    return ApiResponse.ok(productMapper.toDetailResponse(result));
  }

  @ApiDocs(ProductDocs.CreateProduct.class)
  @PostMapping
  public ResponseEntity<ApiBody<ProductDetailResponse>> createProduct(
      @RequestBody @Valid CreateProductRequest request, @Context RequestContext context) {
    var command = productMapper.toCommand(request);
    var serviceContext = productMapper.toServiceContext(context);
    var result = productService.createProduct(command, serviceContext);
    return ApiResponse.created(productMapper.toDetailResponse(result));
  }

  @ApiDocs(ProductDocs.UpdateProduct.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<ProductDetailResponse>> updateProduct(
      @PathVariable Long id,
      @RequestBody @Valid UpdateProductRequest request,
      @Context RequestContext context) {
    var command = productMapper.toCommand(request);
    var serviceContext = productMapper.toServiceContext(context);
    var result = productService.updateProduct(id, command, serviceContext);
    return ApiResponse.ok(productMapper.toDetailResponse(result));
  }

  @ApiDocs(ProductDocs.DeleteProduct.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteProduct(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = productMapper.toServiceContext(context);
    productService.deleteProduct(id, serviceContext);
    return ApiResponse.noContent();
  }

  @ApiDocs(ProductDocs.GetProductHistory.class)
  @GetMapping("/{id}/history")
  public ResponseEntity<ApiBody<List<ProductHistoryResponse>>> getProductHistory(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = productMapper.toPageRequest(page);
    var result = productService.getProductHistory(id, pageRequest);
    return ApiResponse.ok(productMapper.toHistoryResponseList(result));
  }

  @ApiDocs(ProductDocs.SearchProducts.class)
  @GetMapping("/search")
  public ResponseEntity<ApiBody<List<ProductResponse>>> searchProducts(
      @RequestParam String query,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = productMapper.toPageRequest(page);
    var result = productService.searchProducts(query, pageRequest);
    return ApiResponse.ok(productMapper.toResponseList(result));
  }

  @ApiDocs(ProductDocs.GetInventorySummary.class)
  @GetMapping("/{id}/inventory-summary")
  public ResponseEntity<ApiBody<ProductInventorySummaryResponse>> getInventorySummary(
      @PathVariable Long id, @Context RequestContext context) {
    var result = productService.getInventorySummary(id);
    return ApiResponse.ok(productMapper.toResponse(result));
  }
}
