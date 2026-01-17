package me.daejeong.andromeda.api.controller.product;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.product.BarcodeDocs;
import me.daejeong.andromeda.api.dto.response.product.ProductResponse;
import me.daejeong.andromeda.api.mapper.product.ProductMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.product.BarcodeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 바코드 조회 API
 *
 * <p>바코드로 제품 조회 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/barcodes")
@RequiredArgsConstructor
@Tag(name = "바코드", description = "바코드로 제품 조회")
public class BarcodeController {

  private final BarcodeService barcodeService;
  private final ProductMapper productMapper;

  @ApiDocs(BarcodeDocs.GetProductByBarcode.class)
  @GetMapping("/{barcode}/product")
  public ResponseEntity<ApiBody<ProductResponse>> getProductByBarcode(
      @PathVariable String barcode, @Context RequestContext context) {
    var result = barcodeService.getProductByBarcode(barcode);
    return ApiResponse.ok(productMapper.toResponse(result));
  }
}
