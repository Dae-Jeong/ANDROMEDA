package me.daejeong.andromeda.api.dto.response.partner;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 고객별 판매 요약 응답 DTO
 *
 * <p>사용: GET /customers/{customerId}/sales-summary
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>고객별 거래 현황 파악
 *   <li>매출 분석 및 VIP 고객 관리에 활용
 *   <li>기간별 매출 추이 제공
 * </ul>
 */
@Builder
public record CustomerSalesSummaryResponse(
    /* 고객 ID */
    Long customerId,

    /* 고객 코드 */
    String customerCode,

    /* 고객 이름 */
    String customerName,

    /* === 전체 기간 요약 === */

    /* 총 주문 건수 */
    Long totalOrderCount,

    /* 총 매출액 */
    BigDecimal totalRevenue,

    /* 평균 주문 금액 */
    BigDecimal averageOrderAmount,

    /* 첫 주문일 */
    LocalDate firstOrderDate,

    /* 최근 주문일 */
    LocalDate lastOrderDate,

    /* === 조회 기간 요약 === */

    /* 조회 기간 시작일 */
    LocalDate periodStartDate,

    /* 조회 기간 종료일 */
    LocalDate periodEndDate,

    /* 조회 기간 주문 건수 */
    Long periodOrderCount,

    /* 조회 기간 매출액 */
    BigDecimal periodRevenue,

    /* 전기 대비 증감률 (%) */
    BigDecimal growthRate,

    /* 주요 구매 제품 (상위 5개) */
    List<TopPurchasedProduct> topProducts) {

  /** 주요 구매 제품 */
  @Builder
  public record TopPurchasedProduct(
      /* 제품 ID */
      Long productId,

      /* 제품 코드 */
      String productCode,

      /* 제품 이름 */
      String productName,

      /* 주문 건수 */
      Long orderCount,

      /* 구매 수량 (기본 단위) */
      BigDecimal purchasedQuantity,

      /* 매출액 */
      BigDecimal revenue,

      /* 전체 매출 대비 비율 (%) */
      BigDecimal revenueRatio) {}
}
