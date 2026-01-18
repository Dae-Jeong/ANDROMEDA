package me.daejeong.andromeda.common.fixture;

import java.time.LocalDateTime;
import me.daejeong.andromeda.common.domain.product.Barcode;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.dto.product.BarcodeInfo;
import me.daejeong.andromeda.common.dto.product.CreateBarcodeCommand;
import me.daejeong.andromeda.common.dto.product.UpdateBarcodeCommand;

/** Barcode 테스트 픽스처 */
public class BarcodeFixture {

  /** 기본 바코드 생성 (주 바코드) */
  public static Barcode primaryBarcode(Product product) {
    return Barcode.builder()
        .product(product)
        .barcode("8801234567890")
        .barcodeType("EAN13")
        .isPrimary(true)
        .createdBy(1L)
        .build();
  }

  /** 보조 바코드 생성 */
  public static Barcode secondaryBarcode(Product product) {
    return Barcode.builder()
        .product(product)
        .barcode("8809876543210")
        .barcodeType("EAN13")
        .isPrimary(false)
        .createdBy(1L)
        .build();
  }

  /** 커스텀 바코드 생성 */
  public static Barcode barcode(
      Product product, String barcodeValue, String type, Boolean isPrimary) {
    return Barcode.builder()
        .product(product)
        .barcode(barcodeValue)
        .barcodeType(type)
        .isPrimary(isPrimary)
        .createdBy(1L)
        .build();
  }

  /** BarcodeInfo 생성 */
  public static BarcodeInfo barcodeInfo() {
    return BarcodeInfo.builder()
        .id(1L)
        .productId(1L)
        .barcode("8801234567890")
        .barcodeType("EAN13")
        .isPrimary(true)
        .active(true)
        .createdAt(LocalDateTime.now())
        .createdBy(1L)
        .build();
  }

  /** BarcodeInfo 생성 (커스텀) */
  public static BarcodeInfo barcodeInfo(Long id, String barcodeValue, Boolean isPrimary) {
    return BarcodeInfo.builder()
        .id(id)
        .productId(1L)
        .barcode(barcodeValue)
        .barcodeType("EAN13")
        .isPrimary(isPrimary)
        .active(true)
        .createdAt(LocalDateTime.now())
        .createdBy(1L)
        .build();
  }

  /** 바코드 생성 커맨드 */
  public static CreateBarcodeCommand createBarcodeCommand() {
    return CreateBarcodeCommand.builder()
        .barcode("8801111222233")
        .barcodeType("EAN13")
        .isPrimary(false)
        .description("새 바코드")
        .build();
  }

  /** 주 바코드 생성 커맨드 */
  public static CreateBarcodeCommand createPrimaryBarcodeCommand() {
    return CreateBarcodeCommand.builder()
        .barcode("8801111222233")
        .barcodeType("EAN13")
        .isPrimary(true)
        .description("주 바코드")
        .build();
  }

  /** 바코드 수정 커맨드 */
  public static UpdateBarcodeCommand updateBarcodeCommand() {
    return UpdateBarcodeCommand.builder()
        .barcodeType("CODE128")
        .isPrimary(false)
        .description("수정된 설명")
        .active(true)
        .build();
  }
}
