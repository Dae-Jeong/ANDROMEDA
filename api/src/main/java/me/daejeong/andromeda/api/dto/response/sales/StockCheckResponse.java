package me.daejeong.andromeda.api.dto.response.sales;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;

/**
 * 재고 확인 응답 DTO
 *
 * <p>사용: GET /sales-orders/stock-check
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>주문 생성 전 재고 확인용
 *   <li>품목별 가용 재고와 주문 가능 여부 제공
 *   <li>재고 부족 시 대안 정보 (대체 로케이션, 예상 입고일) 제공
 * </ul>
 *
 * <p>흐름:
 *
 * <ul>
 *   <li>1. 프론트엔드에서 주문할 품목 목록 전달 (쿼리 파라미터)
 *   <li>2. 각 품목별 가용 재고 확인
 *   <li>3. 주문 가능 여부 및 부족 시 대안 반환
 * </ul>
 */
@Builder
public record StockCheckResponse(
    /* 전체 주문 가능 여부 */
    Boolean allAvailable,

    /* 부족한 품목 수 */
    Integer insufficientItemCount,

    /* 품목별 재고 확인 결과 */
    List<StockCheckItem> items) {

  /** 품목별 재고 확인 결과 */
  @Builder
  public record StockCheckItem(
      /* 제품 ID */
      Long productId,

      /* 제품 코드 */
      String productCode,

      /* 제품 이름 */
      String productName,

      /* 요청 수량 (사용 단위) */
      BigDecimal requestedQuantity,

      /* 요청 단위 */
      String requestedUnit,

      /* 요청 수량 (기본 단위 환산) */
      BigDecimal requestedBaseQuantity,

      /* 가용 재고 수량 (기본 단위) */
      BigDecimal availableQuantity,

      /* 주문 가능 여부 */
      Boolean available,

      /* 부족 수량 (기본 단위, 부족한 경우) */
      BigDecimal shortageQuantity,

      /* 가용 LOT 수 */
      Integer availableLotCount,

      /* 유통기한 임박 LOT 포함 여부 (30일 이내) */
      Boolean includesExpiringLot,

      /* 예상 입고일 (재고 부족 시, 발주 진행 중인 경우) */
      String expectedInboundDate,

      /* 예상 입고 수량 (기본 단위) */
      BigDecimal expectedInboundQuantity) {}
}
