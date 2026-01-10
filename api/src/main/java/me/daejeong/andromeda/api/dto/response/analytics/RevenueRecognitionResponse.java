package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 수익 인식 보고서 응답 DTO
 *
 * <p>사용: GET /analytics/sales/revenue-recognition
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>출고 완료 (DELIVERED) 기준 수익 인식
 *   <li>회계 보고서 작성에 활용
 *   <li>주문일과 출고 완료일 기준 수익 비교
 * </ul>
 */
@Builder
public record RevenueRecognitionResponse(
    /* 기간 시작일 */
    LocalDate startDate,

    /* 기간 종료일 */
    LocalDate endDate,

    /* === 수익 인식 기준 (출고 완료일 기준) === */

    /* 인식된 수익 (출고 완료 기준) */
    BigDecimal recognizedRevenue,

    /* 출고 완료 건수 */
    Long deliveredOrderCount,

    /* === 미인식 수익 (진행 중) === */

    /* 미인식 수익 (확정되었으나 출고 미완료) */
    BigDecimal deferredRevenue,

    /* 출고 진행 중 건수 */
    Long pendingDeliveryCount,

    /* === 비교 (주문일 기준) === */

    /* 주문일 기준 매출 (참고용) */
    BigDecimal orderedRevenue,

    /* 수익 인식 비율 (인식/주문 %) */
    BigDecimal recognitionRate,

    /* 상세 내역 */
    List<RevenueRecognitionDetail> details) {

  /** 수익 인식 상세 */
  @Builder
  public record RevenueRecognitionDetail(
      /* 주문 ID */
      Long salesOrderId,

      /* 주문 번호 */
      String orderNumber,

      /* 고객 이름 */
      String customerName,

      /* 주문일 */
      LocalDate orderDate,

      /* 출고 완료일 */
      LocalDate deliveredDate,

      /* 주문 금액 */
      BigDecimal orderAmount,

      /* 인식 상태 (RECOGNIZED, DEFERRED, CANCELLED) */
      String recognitionStatus) {}
}
