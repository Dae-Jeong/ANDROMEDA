package me.daejeong.andromeda.common.dto.partner;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 고객별 판매 요약 정보
 *
 * @param customerId 고객 ID
 * @param customerCode 고객 코드
 * @param customerName 고객 이름
 * @param totalOrderCount 총 주문 건수
 * @param totalRevenue 총 매출액
 * @param averageOrderAmount 평균 주문 금액
 * @param firstOrderDate 첫 주문일
 * @param lastOrderDate 최근 주문일
 * @param periodStartDate 조회 기간 시작일
 * @param periodEndDate 조회 기간 종료일
 * @param periodOrderCount 조회 기간 주문 건수
 * @param periodRevenue 조회 기간 매출액
 * @param growthRate 전기 대비 증감률 (%)
 * @param topProducts 주요 구매 제품 (상위 5개)
 */
@Builder
public record CustomerSalesSummaryInfo(
    Long customerId,
    String customerCode,
    String customerName,
    Long totalOrderCount,
    BigDecimal totalRevenue,
    BigDecimal averageOrderAmount,
    LocalDate firstOrderDate,
    LocalDate lastOrderDate,
    LocalDate periodStartDate,
    LocalDate periodEndDate,
    Long periodOrderCount,
    BigDecimal periodRevenue,
    BigDecimal growthRate,
    List<TopPurchasedProduct> topProducts) {

  /** 주요 구매 제품 */
  @Builder
  public record TopPurchasedProduct(
      Long productId,
      String productCode,
      String productName,
      Long orderCount,
      BigDecimal purchasedQuantity,
      BigDecimal revenue,
      BigDecimal revenueRatio) {}
}
