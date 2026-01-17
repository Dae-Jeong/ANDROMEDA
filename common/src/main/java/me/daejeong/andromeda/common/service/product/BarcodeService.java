package me.daejeong.andromeda.common.service.product;

import java.util.List;
import me.daejeong.andromeda.common.dto.product.BarcodeInfo;
import me.daejeong.andromeda.common.dto.product.CreateBarcodeCommand;
import me.daejeong.andromeda.common.dto.product.ProductInfo;
import me.daejeong.andromeda.common.dto.product.UpdateBarcodeCommand;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 바코드 서비스 */
public interface BarcodeService {

  /** 바코드로 상품 조회 */
  ProductInfo getProductByBarcode(String barcode);

  /** 상품별 바코드 목록 조회 */
  List<BarcodeInfo> getBarcodes(Long productId);

  /** 바코드 생성 */
  BarcodeInfo createBarcode(Long productId, CreateBarcodeCommand command, ServiceContext context);

  /** 바코드 수정 */
  BarcodeInfo updateBarcode(
      Long productId, Long barcodeId, UpdateBarcodeCommand command, ServiceContext context);

  /** 바코드 삭제 */
  void deleteBarcode(Long productId, Long barcodeId, ServiceContext context);

  /** 주 바코드 설정 */
  BarcodeInfo setPrimaryBarcode(Long productId, Long barcodeId, ServiceContext context);
}
