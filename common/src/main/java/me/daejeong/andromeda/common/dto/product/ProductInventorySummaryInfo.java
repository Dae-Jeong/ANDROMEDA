package me.daejeong.andromeda.common.dto.product;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;

/**
 * 제품별 재고 요약 정보
 *
 * @param productId 제품 ID
 * @param productCode 제품 코드
 * @param productName 제품 이름
 * @param baseUnitCode 기본 단위 코드
 * @param totalQuantity 총 재고 수량 (기본 단위)
 * @param totalReservedQuantity 총 예약 수량 (기본 단위)
 * @param totalAvailableQuantity 총 가용 수량 (기본 단위)
 * @param totalInventoryValue 총 재고 가치 (수량 × 원가)
 * @param lotCount LOT 개수
 * @param expiringLotCount 유통기한 임박 LOT 수 (30일 이내)
 * @param locationDetails 로케이션별 재고 상세
 */
@Builder
public record ProductInventorySummaryInfo(
    Long productId,
    String productCode,
    String productName,
    String baseUnitCode,
    BigDecimal totalQuantity,
    BigDecimal totalReservedQuantity,
    BigDecimal totalAvailableQuantity,
    BigDecimal totalInventoryValue,
    Integer lotCount,
    Integer expiringLotCount,
    List<LocationInventoryDetail> locationDetails) {

  /** 로케이션별 재고 상세 */
  @Builder
  public record LocationInventoryDetail(
      Long warehouseId,
      String warehouseCode,
      String warehouseName,
      Long locationId,
      String locationCode,
      BigDecimal quantity,
      BigDecimal reservedQuantity,
      BigDecimal availableQuantity,
      Integer lotCount) {}
}
