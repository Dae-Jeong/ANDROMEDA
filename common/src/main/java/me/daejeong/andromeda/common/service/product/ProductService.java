package me.daejeong.andromeda.common.service.product;

import java.util.List;
import me.daejeong.andromeda.common.dto.product.CreateProductCommand;
import me.daejeong.andromeda.common.dto.product.ProductDetailInfo;
import me.daejeong.andromeda.common.dto.product.ProductHistoryInfo;
import me.daejeong.andromeda.common.dto.product.ProductInfo;
import me.daejeong.andromeda.common.dto.product.ProductInventorySummaryInfo;
import me.daejeong.andromeda.common.dto.product.ProductSearchCondition;
import me.daejeong.andromeda.common.dto.product.UpdateProductCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 상품 서비스 */
public interface ProductService {

  /** 상품 목록 조회 */
  List<ProductInfo> getProducts(ProductSearchCondition condition, PageRequest page);

  /** 상품 상세 조회 */
  ProductDetailInfo getProduct(Long id);

  /** 상품 생성 */
  ProductDetailInfo createProduct(CreateProductCommand command, ServiceContext context);

  /** 상품 수정 */
  ProductDetailInfo updateProduct(Long id, UpdateProductCommand command, ServiceContext context);

  /** 상품 삭제 */
  void deleteProduct(Long id, ServiceContext context);

  /** 상품 변경 이력 조회 */
  List<ProductHistoryInfo> getProductHistory(Long id, PageRequest page);

  /** 상품 검색 */
  List<ProductInfo> searchProducts(String query, PageRequest page);

  /** 상품 재고 요약 조회 */
  ProductInventorySummaryInfo getInventorySummary(Long id);
}
