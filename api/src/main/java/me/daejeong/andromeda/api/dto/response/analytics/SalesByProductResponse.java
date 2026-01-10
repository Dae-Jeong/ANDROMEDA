package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import lombok.Builder;

/** 제품별 매출 분석 응답 DTO */
@Builder
public record SalesByProductResponse(
    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* 카테고리 이름 */
    String categoryName,

    /* 주문 건수 */
    Long orderCount,

    /* 판매 수량 (기본 단위) */
    BigDecimal soldQuantity,

    /* 매출액 */
    BigDecimal revenue,

    /* 전체 매출 대비 비율 (%) */
    BigDecimal revenueRatio,

    /* 순위 */
    Integer rank) {}
