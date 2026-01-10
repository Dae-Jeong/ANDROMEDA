package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 재고 aging 분석 응답 DTO
 *
 * <p>사용: GET /analytics/inventory/aging
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>LOT별 체류 기간 분석
 *   <li>장기 재고 파악 및 폐기 관리
 *   <li>aging 구간별 재고 가치 분석
 * </ul>
 */
@Builder
public record InventoryAgingResponse(
    /* 기준일 */
    LocalDate asOfDate,

    /* 총 재고 가치 */
    BigDecimal totalInventoryValue,

    /* 총 LOT 수 */
    Long totalLotCount,

    /* aging 구간별 요약 */
    List<AgingBucket> agingBuckets,

    /* LOT 상세 (aging 오래된 순) */
    List<AgingLotDetail> lotDetails) {

  /** aging 구간별 요약 */
  @Builder
  public record AgingBucket(
      /* 구간 라벨 (0-30일, 31-60일, 61-90일, 90일+) */
      String bucketLabel,

      /* 최소 일수 */
      Integer minDays,

      /* 최대 일수 (null이면 무제한) */
      Integer maxDays,

      /* LOT 수 */
      Long lotCount,

      /* 재고 수량 (기본 단위) */
      BigDecimal quantity,

      /* 재고 가치 */
      BigDecimal inventoryValue,

      /* 전체 대비 비율 (%) */
      BigDecimal valueRatio) {}

  /** LOT별 aging 상세 */
  @Builder
  public record AgingLotDetail(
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

      /* 로케이션 코드 */
      String locationCode,

      /* 입고일 */
      LocalDate inboundDate,

      /* 제조일 */
      LocalDate manufactureDate,

      /* 유통기한 */
      LocalDate expirationDate,

      /* 체류 일수 */
      Integer agingDays,

      /* 유통기한까지 남은 일수 */
      Integer daysUntilExpiration,

      /* 재고 수량 (기본 단위) */
      BigDecimal quantity,

      /* 재고 가치 */
      BigDecimal inventoryValue) {}
}
