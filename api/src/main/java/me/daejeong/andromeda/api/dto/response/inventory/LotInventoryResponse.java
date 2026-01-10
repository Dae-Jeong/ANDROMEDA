package me.daejeong.andromeda.api.dto.response.inventory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * LOT별 재고 조회 응답 DTO
 *
 * <p>사용: GET /lots/{lotId}/inventory
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>특정 LOT이 어느 로케이션에 얼마나 있는지 확인
 *   <li>LOT 추적 및 재고 실사에 활용
 *   <li>3단계 수량 (총 수량, 예약 수량, 가용 수량) 포함
 * </ul>
 */
@Builder
public record LotInventoryResponse(
    /* LOT ID */
    Long lotId,

    /* LOT 번호 */
    String lotNumber,

    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* 기본 단위 코드 */
    String baseUnitCode,

    /* 제조일 */
    LocalDate manufactureDate,

    /* 유통기한 */
    LocalDate expirationDate,

    /* LOT 상태 (ACTIVE, EXPIRED, DEPLETED) */
    String status,

    /* 총 재고 수량 (모든 로케이션 합계) */
    BigDecimal totalQuantity,

    /* 총 예약 수량 */
    BigDecimal totalReservedQuantity,

    /* 총 가용 수량 */
    BigDecimal totalAvailableQuantity,

    /* 로케이션별 재고 상세 */
    List<LocationDetail> locations) {

  /** 로케이션별 재고 상세 */
  @Builder
  public record LocationDetail(
      /* 재고 ID */
      Long inventoryId,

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

      /* 재고 수량 */
      BigDecimal quantity,

      /* 예약 수량 */
      BigDecimal reservedQuantity,

      /* 가용 수량 */
      BigDecimal availableQuantity) {}
}
