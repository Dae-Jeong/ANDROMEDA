package me.daejeong.andromeda.common.dto.inventory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 로케이션별 재고 조회 정보
 *
 * @param locationId 로케이션 ID
 * @param locationCode 로케이션 코드
 * @param locationName 로케이션 이름
 * @param warehouseId 창고 ID
 * @param warehouseCode 창고 코드
 * @param warehouseName 창고 이름
 * @param totalQuantity 총 재고 수량
 * @param totalReservedQuantity 총 예약 수량
 * @param totalAvailableQuantity 총 가용 수량
 * @param inventories 제품/LOT별 재고 상세
 */
@Builder
public record LocationInventoryInfo(
    Long locationId,
    String locationCode,
    String locationName,
    Long warehouseId,
    String warehouseCode,
    String warehouseName,
    BigDecimal totalQuantity,
    BigDecimal totalReservedQuantity,
    BigDecimal totalAvailableQuantity,
    List<InventoryDetail> inventories) {

  /** 재고 상세 */
  @Builder
  public record InventoryDetail(
      Long inventoryId,
      Long productId,
      String productCode,
      String productName,
      String baseUnitCode,
      Long lotId,
      String lotNumber,
      LocalDate manufactureDate,
      LocalDate expirationDate,
      Integer daysUntilExpiration,
      BigDecimal quantity,
      BigDecimal reservedQuantity,
      BigDecimal availableQuantity) {}
}
