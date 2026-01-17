package me.daejeong.andromeda.common.dto.outbound;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 피킹 작업 LOT 목록 정보
 *
 * @param pickingTaskId 피킹 작업 ID
 * @param orderNumber 주문 번호
 * @param totalItemCount 총 피킹 품목 수
 * @param completedItemCount 완료된 품목 수
 * @param lots 피킹할 LOT 목록
 */
@Builder
public record PickingTaskLotInfo(
    Long pickingTaskId,
    String orderNumber,
    Integer totalItemCount,
    Integer completedItemCount,
    List<PickingLotDetailInfo> lots) {

  /**
   * 피킹 LOT 상세 정보
   *
   * @param allocationId 할당 ID
   * @param productId 제품 ID
   * @param productCode 제품 코드
   * @param productName 제품 이름
   * @param baseUnitCode 기본 단위 코드
   * @param lotId LOT ID
   * @param lotNumber LOT 번호
   * @param manufactureDate 제조일
   * @param expirationDate 유통기한
   * @param locationId 로케이션 ID
   * @param locationCode 로케이션 코드
   * @param pickQuantity 피킹 수량
   * @param pickedQuantity 피킹 완료 수량
   * @param picked 피킹 완료 여부
   * @param pickingOrder 피킹 순서
   */
  @Builder
  public record PickingLotDetailInfo(
      Long allocationId,
      Long productId,
      String productCode,
      String productName,
      String baseUnitCode,
      Long lotId,
      String lotNumber,
      LocalDate manufactureDate,
      LocalDate expirationDate,
      Long locationId,
      String locationCode,
      BigDecimal pickQuantity,
      BigDecimal pickedQuantity,
      Boolean picked,
      Integer pickingOrder) {}
}
