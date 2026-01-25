package me.daejeong.andromeda.common.fixture;

import java.time.LocalDate;
import me.daejeong.andromeda.common.domain.inventory.Lot;
import me.daejeong.andromeda.common.domain.partner.Supplier;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.dto.inventory.CreateLotCommand;
import me.daejeong.andromeda.common.dto.inventory.LotSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateLotCommand;

/** LOT 테스트 픽스처 */
public class LotFixture {

  /** 기본 LOT 엔티티 생성 */
  public static Lot lot(Product product) {
    return Lot.builder()
        .product(product)
        .lotNumber("LOT-20241010-001")
        .manufactureDate(LocalDate.now().minusDays(30))
        .expirationDate(LocalDate.now().plusMonths(6))
        .notes("테스트 LOT")
        .createdBy(1L)
        .build();
  }

  /** 두 번째 LOT 엔티티 생성 */
  public static Lot secondLot(Product product) {
    return Lot.builder()
        .product(product)
        .lotNumber("LOT-20241010-002")
        .manufactureDate(LocalDate.now().minusDays(20))
        .expirationDate(LocalDate.now().plusMonths(8))
        .notes("테스트 LOT 2")
        .createdBy(1L)
        .build();
  }

  /** 커스텀 LOT 생성 */
  public static Lot lot(Product product, String lotNumber) {
    return Lot.builder()
        .product(product)
        .lotNumber(lotNumber)
        .manufactureDate(LocalDate.now().minusDays(30))
        .expirationDate(LocalDate.now().plusMonths(6))
        .createdBy(1L)
        .build();
  }

  /** 공급사가 있는 LOT 생성 */
  public static Lot lotWithSupplier(Product product, Supplier supplier) {
    return Lot.builder()
        .product(product)
        .lotNumber("LOT-2024-002")
        .manufactureDate(LocalDate.now().minusDays(30))
        .expirationDate(LocalDate.now().plusMonths(6))
        .supplier(supplier)
        .createdBy(1L)
        .build();
  }

  /** 만료된 LOT 생성 */
  public static Lot expiredLot(Product product) {
    return Lot.builder()
        .product(product)
        .lotNumber("LOT-EXPIRED-001")
        .manufactureDate(LocalDate.now().minusMonths(12))
        .expirationDate(LocalDate.now().minusDays(1))
        .createdBy(1L)
        .build();
  }

  /** 유통기한 임박 LOT 생성 (10일 남음) */
  public static Lot expiringSoonLot(Product product) {
    return Lot.builder()
        .product(product)
        .lotNumber("LOT-EXPIRING-001")
        .manufactureDate(LocalDate.now().minusMonths(6))
        .expirationDate(LocalDate.now().plusDays(10))
        .createdBy(1L)
        .build();
  }

  /** LOT 생성 커맨드 */
  public static CreateLotCommand createLotCommand(Long productId) {
    return new CreateLotCommand(
        productId, "LOT-NEW-001", LocalDate.now(), LocalDate.now().plusMonths(12), null, "신규 LOT");
  }

  /** LOT 수정 커맨드 */
  public static UpdateLotCommand updateLotCommand() {
    return new UpdateLotCommand(LocalDate.now().plusMonths(8), "수정된 LOT 메모", true);
  }

  /** LOT 검색 조건 (전체) */
  public static LotSearchCondition emptyCondition() {
    return LotSearchCondition.builder().build();
  }

  /** LOT 검색 조건 (상품 ID) */
  public static LotSearchCondition productCondition(Long productId) {
    return LotSearchCondition.builder().productId(productId).build();
  }
}
