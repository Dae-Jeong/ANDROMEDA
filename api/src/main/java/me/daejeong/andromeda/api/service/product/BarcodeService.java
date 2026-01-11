package me.daejeong.andromeda.api.service.product;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.product.CreateBarcodeRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateBarcodeRequest;
import me.daejeong.andromeda.api.dto.response.product.BarcodeResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductResponse;
import me.daejeong.andromeda.api.support.RequestContext;

/** 바코드 서비스 */
public interface BarcodeService {

  /** 바코드로 상품 조회 */
  ProductResponse getProductByBarcode(String barcode, RequestContext context);

  /** 상품별 바코드 목록 조회 */
  List<BarcodeResponse> getBarcodes(Long productId, RequestContext context);

  /** 바코드 생성 */
  BarcodeResponse createBarcode(
      Long productId, CreateBarcodeRequest request, RequestContext context);

  /** 바코드 수정 */
  BarcodeResponse updateBarcode(
      Long productId, Long barcodeId, UpdateBarcodeRequest request, RequestContext context);

  /** 바코드 삭제 */
  void deleteBarcode(Long productId, Long barcodeId, RequestContext context);

  /** 주 바코드 설정 */
  BarcodeResponse setPrimaryBarcode(Long productId, Long barcodeId, RequestContext context);
}
