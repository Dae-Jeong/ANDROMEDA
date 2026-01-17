package me.daejeong.andromeda.common.service.product;

import java.math.BigDecimal;
import java.util.List;
import me.daejeong.andromeda.common.dto.product.CreateProductUnitCommand;
import me.daejeong.andromeda.common.dto.product.ProductUnitHistoryInfo;
import me.daejeong.andromeda.common.dto.product.ProductUnitInfo;
import me.daejeong.andromeda.common.dto.product.UnitConversionInfo;
import me.daejeong.andromeda.common.dto.product.UpdateProductUnitCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 상품 단위 서비스 */
public interface ProductUnitService {

  /** 상품 단위 목록 조회 */
  List<ProductUnitInfo> getProductUnits(Long productId);

  /** 상품 단위 추가 */
  ProductUnitInfo addProductUnit(
      Long productId, CreateProductUnitCommand command, ServiceContext context);

  /** 상품 단위 수정 */
  ProductUnitInfo updateProductUnit(
      Long productId, String unitCode, UpdateProductUnitCommand command, ServiceContext context);

  /** 상품 단위 삭제 */
  void deleteProductUnit(Long productId, String unitCode, ServiceContext context);

  /** 상품 단위 변경 이력 조회 */
  List<ProductUnitHistoryInfo> getUnitHistory(Long productId, PageRequest page);

  /** 단위 변환 계산 */
  UnitConversionInfo convertUnit(
      Long productId, String fromUnitCode, String toUnitCode, BigDecimal quantity);
}
