package me.daejeong.andromeda.api.controller.product;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.product.CreateProductUnitRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateProductUnitRequest;
import me.daejeong.andromeda.api.dto.response.product.ProductUnitHistoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductUnitResponse;
import me.daejeong.andromeda.api.service.product.ProductUnitService;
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
 * 제품 단위 변환 API
 *
 * <p>제품별 사용 가능 단위 관리 및 변환 비율 설정 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/products/{productId}/units")
@RequiredArgsConstructor
public class ProductUnitController {

  private final ProductUnitService productUnitService;

  /** 제품별 사용 가능 단위 조회 */
  @GetMapping
  public ResponseEntity<ApiBody<List<ProductUnitResponse>>> getProductUnits(
      @PathVariable Long productId, @Context RequestContext context) {
    return ApiResponse.ok(productUnitService.getProductUnits(productId, context));
  }

  /** 제품 단위 추가 */
  @PostMapping
  public ResponseEntity<ApiBody<ProductUnitResponse>> addProductUnit(
      @PathVariable Long productId,
      @RequestBody @Valid CreateProductUnitRequest request,
      @Context RequestContext context) {
    return ApiResponse.created(productUnitService.addProductUnit(productId, request, context));
  }

  /** 단위 변환 비율 수정 (부분 수정, history 생성) */
  @PatchMapping("/{unitCode}")
  public ResponseEntity<ApiBody<ProductUnitResponse>> updateProductUnit(
      @PathVariable Long productId,
      @PathVariable String unitCode,
      @RequestBody @Valid UpdateProductUnitRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(
        productUnitService.updateProductUnit(productId, unitCode, request, context));
  }

  /** 제품 단위 삭제 */
  @DeleteMapping("/{unitCode}")
  public ResponseEntity<Void> deleteProductUnit(
      @PathVariable Long productId,
      @PathVariable String unitCode,
      @Context RequestContext context) {
    productUnitService.deleteProductUnit(productId, unitCode, context);
    return ApiResponse.noContent();
  }

  /** 단위 변환 이력 조회 */
  @GetMapping("/history")
  public ResponseEntity<ApiBody<List<ProductUnitHistoryResponse>>> getUnitHistory(
      @PathVariable Long productId,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    return ApiResponse.ok(productUnitService.getUnitHistory(productId, page, context));
  }
}
