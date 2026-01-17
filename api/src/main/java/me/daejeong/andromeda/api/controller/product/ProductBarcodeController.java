package me.daejeong.andromeda.api.controller.product;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.product.ProductBarcodeDocs;
import me.daejeong.andromeda.api.dto.request.product.CreateBarcodeRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateBarcodeRequest;
import me.daejeong.andromeda.api.dto.response.product.BarcodeResponse;
import me.daejeong.andromeda.api.mapper.product.ProductMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.product.BarcodeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 제품 바코드 관리 API
 *
 * <p>제품별 바코드 등록, 수정, 삭제, 주 바코드 설정 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/products/{productId}/barcodes")
@RequiredArgsConstructor
@Tag(name = "제품 바코드", description = "제품별 바코드 등록, 수정, 삭제, 주 바코드 설정")
public class ProductBarcodeController {

  private final BarcodeService barcodeService;
  private final ProductMapper productMapper;

  @ApiDocs(ProductBarcodeDocs.GetBarcodes.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<BarcodeResponse>>> getBarcodes(
      @PathVariable Long productId, @Context RequestContext context) {
    var result = barcodeService.getBarcodes(productId);
    return ApiResponse.ok(productMapper.toBarcodeResponseList(result));
  }

  @ApiDocs(ProductBarcodeDocs.CreateBarcode.class)
  @PostMapping
  public ResponseEntity<ApiBody<BarcodeResponse>> createBarcode(
      @PathVariable Long productId,
      @RequestBody @Valid CreateBarcodeRequest request,
      @Context RequestContext context) {
    var command = productMapper.toCommand(request);
    var serviceContext = productMapper.toServiceContext(context);
    var result = barcodeService.createBarcode(productId, command, serviceContext);
    return ApiResponse.created(productMapper.toResponse(result));
  }

  @ApiDocs(ProductBarcodeDocs.UpdateBarcode.class)
  @PatchMapping("/{barcodeId}")
  public ResponseEntity<ApiBody<BarcodeResponse>> updateBarcode(
      @PathVariable Long productId,
      @PathVariable Long barcodeId,
      @RequestBody @Valid UpdateBarcodeRequest request,
      @Context RequestContext context) {
    var command = productMapper.toCommand(request);
    var serviceContext = productMapper.toServiceContext(context);
    var result = barcodeService.updateBarcode(productId, barcodeId, command, serviceContext);
    return ApiResponse.ok(productMapper.toResponse(result));
  }

  @ApiDocs(ProductBarcodeDocs.DeleteBarcode.class)
  @DeleteMapping("/{barcodeId}")
  public ResponseEntity<Void> deleteBarcode(
      @PathVariable Long productId, @PathVariable Long barcodeId, @Context RequestContext context) {
    var serviceContext = productMapper.toServiceContext(context);
    barcodeService.deleteBarcode(productId, barcodeId, serviceContext);
    return ApiResponse.noContent();
  }

  @ApiDocs(ProductBarcodeDocs.SetPrimaryBarcode.class)
  @PostMapping("/{barcodeId}/set-primary")
  public ResponseEntity<ApiBody<BarcodeResponse>> setPrimaryBarcode(
      @PathVariable Long productId, @PathVariable Long barcodeId, @Context RequestContext context) {
    var serviceContext = productMapper.toServiceContext(context);
    var result = barcodeService.setPrimaryBarcode(productId, barcodeId, serviceContext);
    return ApiResponse.ok(productMapper.toResponse(result));
  }
}
