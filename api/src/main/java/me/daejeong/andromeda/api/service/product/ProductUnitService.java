package me.daejeong.andromeda.api.service.product;

import java.math.BigDecimal;
import java.util.List;
import me.daejeong.andromeda.api.dto.request.product.CreateProductUnitRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateProductUnitRequest;
import me.daejeong.andromeda.api.dto.response.product.ProductUnitHistoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductUnitResponse;
import me.daejeong.andromeda.api.dto.response.product.UnitConversionResponse;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 상품 단위 서비스 */
public interface ProductUnitService {

  /** 상품 단위 목록 조회 */
  List<ProductUnitResponse> getProductUnits(Long productId, RequestContext context);

  /** 상품 단위 추가 */
  ProductUnitResponse addProductUnit(
      Long productId, CreateProductUnitRequest request, RequestContext context);

  /** 상품 단위 수정 */
  ProductUnitResponse updateProductUnit(
      Long productId, String unitCode, UpdateProductUnitRequest request, RequestContext context);

  /** 상품 단위 삭제 */
  void deleteProductUnit(Long productId, String unitCode, RequestContext context);

  /** 상품 단위 변경 이력 조회 */
  List<ProductUnitHistoryResponse> getUnitHistory(
      Long productId, CursorPageRequest page, RequestContext context);

  /** 단위 변환 계산 */
  UnitConversionResponse convertUnit(
      Long productId,
      String fromUnitCode,
      String toUnitCode,
      BigDecimal quantity,
      RequestContext context);
}
