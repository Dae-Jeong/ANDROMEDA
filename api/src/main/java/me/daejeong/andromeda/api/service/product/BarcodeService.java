package me.daejeong.andromeda.api.service.product;

import me.daejeong.andromeda.api.dto.response.product.ProductResponse;
import me.daejeong.andromeda.api.support.RequestContext;

/** 바코드 서비스 */
public interface BarcodeService {

  /** 바코드로 상품 조회 */
  ProductResponse getProductByBarcode(String barcode, RequestContext context);
}
