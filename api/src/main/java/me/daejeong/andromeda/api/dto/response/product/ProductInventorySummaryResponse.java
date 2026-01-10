package me.daejeong.andromeda.api.dto.response.product;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;

/**
 * 제품별 재고 요약 응답 DTO
 *
 * <p>사용: GET /products/{productId}/inventory-summary
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>제품의 전체 창고/로케이션에 걸친 재고 현황 제공
 *   <li>3단계 수량 (총 수량, 예약 수량, 가용 수량) 포함
 *   <li>로케이션별 상세 내역 포함
 * </ul>
 */
@Builder
public record ProductInventorySummaryResponse(
    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* 기본 단위 코드 */
    String baseUnitCode,

    /* 총 재고 수량 (기본 단위) */
    BigDecimal totalQuantity,

    /* 총 예약 수량 (기본 단위) */
    BigDecimal totalReservedQuantity,

    /* 총 가용 수량 (기본 단위) */
    BigDecimal totalAvailableQuantity,

    /* 총 재고 가치 (수량 × 원가) */
    BigDecimal totalInventoryValue,

    /* LOT 개수 */
    Integer lotCount,

    /* 유통기한 임박 LOT 수 (30일 이내) */
    Integer expiringLotCount,

    /* 로케이션별 재고 상세 */
    List<LocationInventoryDetail> locationDetails) {

  /** 로케이션별 재고 상세 */
  @Builder
  public record LocationInventoryDetail(
      /* 창고 ID */
      Long warehouseId,

      /* 창고 코드 */
      String warehouseCode,

      /* 창고 이름 */
      String warehouseName,

      /* 로케이션 ID */
      Long locationId,

      /* 로케이션 코드 */
      String locationCode,

      /* 재고 수량 (기본 단위) */
      BigDecimal quantity,

      /* 예약 수량 (기본 단위) */
      BigDecimal reservedQuantity,

      /* 가용 수량 (기본 단위) */
      BigDecimal availableQuantity,

      /* LOT 개수 */
      Integer lotCount) {}
}
