package me.daejeong.andromeda.api.dto.response.outbound;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 피킹 작업 LOT 목록 응답 DTO
 *
 * <p>사용: GET /picking-tasks/{taskId}/lots
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>피커에게 어떤 LOT에서 얼마나 피킹해야 하는지 제공
 *   <li>FIFO 순서 (manufactureDate ASC, id ASC)로 정렬
 *   <li>SalesOrderAllocation 기반으로 생성됨
 * </ul>
 */
@Builder
public record PickingTaskLotResponse(
    /* 피킹 작업 ID */
    Long pickingTaskId,

    /* 주문 번호 */
    String orderNumber,

    /* 총 피킹 품목 수 */
    Integer totalItemCount,

    /* 완료된 품목 수 */
    Integer completedItemCount,

    /* 피킹할 LOT 목록 (FIFO 순서) */
    List<PickingLotDetail> lots) {

  /** 피킹 LOT 상세 */
  @Builder
  public record PickingLotDetail(
      /* 할당 ID (SalesOrderAllocation) */
      Long allocationId,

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

      /* 로케이션 ID */
      Long locationId,

      /* 로케이션 코드 */
      String locationCode,

      /* 피킹 수량 (기본 단위) */
      BigDecimal pickQuantity,

      /* 피킹 완료 수량 */
      BigDecimal pickedQuantity,

      /* 피킹 완료 여부 */
      Boolean picked,

      /* 피킹 순서 (FIFO 기준) */
      Integer pickingOrder) {}
}
