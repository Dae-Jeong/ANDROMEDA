package me.daejeong.andromeda.common.dto.inventory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * LOT별 재고 조회 정보
 *
 * @param lotId LOT ID
 * @param lotNumber LOT 번호
 * @param productId 제품 ID
 * @param productCode 제품 코드
 * @param productName 제품 이름
 * @param baseUnitCode 기본 단위 코드
 * @param manufactureDate 제조일
 * @param expirationDate 유통기한
 * @param status LOT 상태
 * @param totalQuantity 총 재고 수량
 * @param totalReservedQuantity 총 예약 수량
 * @param totalAvailableQuantity 총 가용 수량
 * @param locations 로케이션별 재고 상세
 */
@Builder
public record LotInventoryInfo(
    Long lotId,
    String lotNumber,
    Long productId,
    String productCode,
    String productName,
    String baseUnitCode,
    LocalDate manufactureDate,
    LocalDate expirationDate,
    String status,
    BigDecimal totalQuantity,
    BigDecimal totalReservedQuantity,
    BigDecimal totalAvailableQuantity,
    List<LocationDetail> locations) {

  /** 로케이션별 재고 상세 */
  @Builder
  public record LocationDetail(
      Long inventoryId,
      Long warehouseId,
      String warehouseCode,
      String warehouseName,
      Long locationId,
      String locationCode,
      BigDecimal quantity,
      BigDecimal reservedQuantity,
      BigDecimal availableQuantity) {}
}
