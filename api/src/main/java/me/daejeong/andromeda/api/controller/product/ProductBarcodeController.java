package me.daejeong.andromeda.api.controller.product;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.product.CreateBarcodeRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateBarcodeRequest;
import me.daejeong.andromeda.api.dto.response.product.BarcodeResponse;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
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
public class ProductBarcodeController {

  // private final BarcodeService barcodeService;

  /** 제품별 바코드 목록 조회 */
  @GetMapping
  public ApiResponse<List<BarcodeResponse>> getBarcodes(
      @PathVariable Long productId, @Context RequestContext context) {
    throw new UnsupportedOperationException("BarcodeService 구현 필요");
  }

  /** 바코드 등록 */
  @PostMapping
  public ApiResponse<BarcodeResponse> createBarcode(
      @PathVariable Long productId,
      @RequestBody @Valid CreateBarcodeRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("BarcodeService 구현 필요");
  }

  /** 바코드 수정 (부분 수정) */
  @PatchMapping("/{barcodeId}")
  public ApiResponse<BarcodeResponse> updateBarcode(
      @PathVariable Long productId,
      @PathVariable Long barcodeId,
      @RequestBody @Valid UpdateBarcodeRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("BarcodeService 구현 필요");
  }

  /** 바코드 삭제 */
  @DeleteMapping("/{barcodeId}")
  public ApiResponse<Void> deleteBarcode(
      @PathVariable Long productId, @PathVariable Long barcodeId, @Context RequestContext context) {
    throw new UnsupportedOperationException("BarcodeService 구현 필요");
  }

  /** 주 바코드 설정 (액션) */
  @PostMapping("/{barcodeId}/set-primary")
  public ApiResponse<BarcodeResponse> setPrimaryBarcode(
      @PathVariable Long productId, @PathVariable Long barcodeId, @Context RequestContext context) {
    throw new UnsupportedOperationException("BarcodeService 구현 필요");
  }
}
