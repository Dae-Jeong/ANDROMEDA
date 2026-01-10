package me.daejeong.andromeda.api.dto.response.inventory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 로케이션별 재고 조회 응답 DTO
 *
 * <p>사용: GET /locations/{locationId}/inventory
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>특정 로케이션에 어떤 제품/LOT이 있는지 확인
 *   <li>피킹 작업, 재고 실사에 활용
 *   <li>FIFO 순서 (manufactureDate ASC)로 정렬
 * </ul>
 */
@Builder
public record LocationInventoryResponse(
    /* 로케이션 ID */
    Long locationId,

    /* 로케이션 코드 */
    String locationCode,

    /* 로케이션 이름 */
    String locationName,

    /* 창고 ID */
    Long warehouseId,

    /* 창고 코드 */
    String warehouseCode,

    /* 창고 이름 */
    String warehouseName,

    /* 총 재고 수량 (모든 제품/LOT 합계) */
    BigDecimal totalQuantity,

    /* 총 예약 수량 */
    BigDecimal totalReservedQuantity,

    /* 총 가용 수량 */
    BigDecimal totalAvailableQuantity,

    /* 제품/LOT별 재고 상세 (FIFO 순서) */
    List<InventoryDetail> inventories) {

  /** 재고 상세 */
  @Builder
  public record InventoryDetail(
      /* 재고 ID */
      Long inventoryId,

      /* 제품 ID */
      Long productId,

      /* 제품 코드 */
      String productCode,

      /* 제품 이름 */
      String productName,

      /* 기본 단위 코드 */
      String baseUnitCode,

      /* LOT ID */
      Long lotId,

      /* LOT 번호 */
      String lotNumber,

      /* 제조일 */
      LocalDate manufactureDate,

      /* 유통기한 */
      LocalDate expirationDate,

      /* 유통기한까지 남은 일수 */
      Integer daysUntilExpiration,

      /* 재고 수량 */
      BigDecimal quantity,

      /* 예약 수량 */
      BigDecimal reservedQuantity,

      /* 가용 수량 */
      BigDecimal availableQuantity) {}
}
