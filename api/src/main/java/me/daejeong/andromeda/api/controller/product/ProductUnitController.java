package me.daejeong.andromeda.api.controller.product;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.product.ProductUnitDocs;
import me.daejeong.andromeda.api.dto.request.product.CreateProductUnitRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateProductUnitRequest;
import me.daejeong.andromeda.api.dto.response.product.ProductUnitHistoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductUnitResponse;
import me.daejeong.andromeda.api.mapper.product.ProductMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.product.ProductUnitService;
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
@Tag(name = "제품 단위", description = "제품별 사용 가능 단위 관리, 변환 비율 설정")
public class ProductUnitController {

  private final ProductUnitService productUnitService;
  private final ProductMapper productMapper;

  @ApiDocs(ProductUnitDocs.GetProductUnits.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<ProductUnitResponse>>> getProductUnits(
      @PathVariable Long productId, @Context RequestContext context) {
    var result = productUnitService.getProductUnits(productId);
    return ApiResponse.ok(productMapper.toProductUnitResponseList(result));
  }

  @ApiDocs(ProductUnitDocs.AddProductUnit.class)
  @PostMapping
  public ResponseEntity<ApiBody<ProductUnitResponse>> addProductUnit(
      @PathVariable Long productId,
      @RequestBody @Valid CreateProductUnitRequest request,
      @Context RequestContext context) {
    var command = productMapper.toCommand(request);
    var serviceContext = productMapper.toServiceContext(context);
    var result = productUnitService.addProductUnit(productId, command, serviceContext);
    return ApiResponse.created(productMapper.toResponse(result));
  }

  @ApiDocs(ProductUnitDocs.UpdateProductUnit.class)
  @PatchMapping("/{unitCode}")
  public ResponseEntity<ApiBody<ProductUnitResponse>> updateProductUnit(
      @PathVariable Long productId,
      @PathVariable String unitCode,
      @RequestBody @Valid UpdateProductUnitRequest request,
      @Context RequestContext context) {
    var command = productMapper.toCommand(request);
    var serviceContext = productMapper.toServiceContext(context);
    var result = productUnitService.updateProductUnit(productId, unitCode, command, serviceContext);
    return ApiResponse.ok(productMapper.toResponse(result));
  }

  @ApiDocs(ProductUnitDocs.DeleteProductUnit.class)
  @DeleteMapping("/{unitCode}")
  public ResponseEntity<Void> deleteProductUnit(
      @PathVariable Long productId,
      @PathVariable String unitCode,
      @Context RequestContext context) {
    var serviceContext = productMapper.toServiceContext(context);
    productUnitService.deleteProductUnit(productId, unitCode, serviceContext);
    return ApiResponse.noContent();
  }

  @ApiDocs(ProductUnitDocs.GetUnitHistory.class)
  @GetMapping("/history")
  public ResponseEntity<ApiBody<List<ProductUnitHistoryResponse>>> getUnitHistory(
      @PathVariable Long productId,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = productMapper.toPageRequest(page);
    var result = productUnitService.getUnitHistory(productId, pageRequest);
    return ApiResponse.ok(productMapper.toProductUnitHistoryResponseList(result));
  }
}
