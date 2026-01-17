package me.daejeong.andromeda.common.dto.sales;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;

/**
 * 재고 확인 정보
 *
 * @param allAvailable 전체 주문 가능 여부
 * @param insufficientItemCount 부족한 품목 수
 * @param items 품목별 재고 확인 결과
 */
@Builder
public record StockCheckInfo(
    Boolean allAvailable, Integer insufficientItemCount, List<StockCheckItemInfo> items) {

  /**
   * 품목별 재고 확인 결과
   *
   * @param productId 제품 ID
   * @param productCode 제품 코드
   * @param productName 제품 이름
   * @param requestedQuantity 요청 수량 (사용 단위)
   * @param requestedUnit 요청 단위
   * @param requestedBaseQuantity 요청 수량 (기본 단위 환산)
   * @param availableQuantity 가용 재고 수량 (기본 단위)
   * @param available 주문 가능 여부
   * @param shortageQuantity 부족 수량 (기본 단위)
   * @param availableLotCount 가용 LOT 수
   * @param includesExpiringLot 유통기한 임박 LOT 포함 여부
   * @param expectedInboundDate 예상 입고일
   * @param expectedInboundQuantity 예상 입고 수량 (기본 단위)
   */
  @Builder
  public record StockCheckItemInfo(
      Long productId,
      String productCode,
      String productName,
      BigDecimal requestedQuantity,
      String requestedUnit,
      BigDecimal requestedBaseQuantity,
      BigDecimal availableQuantity,
      Boolean available,
      BigDecimal shortageQuantity,
      Integer availableLotCount,
      Boolean includesExpiringLot,
      String expectedInboundDate,
      BigDecimal expectedInboundQuantity) {}
}
