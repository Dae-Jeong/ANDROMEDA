package me.daejeong.andromeda.api.service.product;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.product.CreateProductRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateProductRequest;
import me.daejeong.andromeda.api.dto.response.product.ProductDetailResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductHistoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductInventorySummaryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductResponse;
import me.daejeong.andromeda.api.dto.search.ProductSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 상품 서비스 */
public interface ProductService {

  /** 상품 목록 조회 */
  List<ProductResponse> getProducts(
      ProductSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 상품 상세 조회 */
  ProductDetailResponse getProduct(Long id, RequestContext context);

  /** 상품 생성 */
  ProductDetailResponse createProduct(CreateProductRequest request, RequestContext context);

  /** 상품 수정 */
  ProductDetailResponse updateProduct(
      Long id, UpdateProductRequest request, RequestContext context);

  /** 상품 삭제 */
  void deleteProduct(Long id, RequestContext context);

  /** 상품 변경 이력 조회 */
  List<ProductHistoryResponse> getProductHistory(
      Long id, CursorPageRequest page, RequestContext context);

  /** 상품 검색 */
  List<ProductResponse> searchProducts(
      String query, CursorPageRequest page, RequestContext context);

  /** 상품 재고 요약 조회 */
  ProductInventorySummaryResponse getInventorySummary(Long id, RequestContext context);
}
