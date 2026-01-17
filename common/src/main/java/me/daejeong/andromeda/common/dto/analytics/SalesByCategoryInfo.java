package me.daejeong.andromeda.common.dto.analytics;

import java.math.BigDecimal;
import lombok.Builder;

/** 카테고리별 매출 분석 정보 */
@Builder
public record SalesByCategoryInfo(
    /* 카테고리 ID */
    Long categoryId,

    /* 카테고리 코드 */
    String categoryCode,

    /* 카테고리 이름 */
    String categoryName,

    /* 상위 카테고리 이름 */
    String parentCategoryName,

    /* 제품 수 */
    Long productCount,

    /* 주문 건수 */
    Long orderCount,

    /* 판매 수량 (기본 단위) */
    BigDecimal soldQuantity,

    /* 매출액 */
    BigDecimal revenue,

    /* 전체 매출 대비 비율 (%) */
    BigDecimal revenueRatio,

    /* 전기 대비 증감률 (%) */
    BigDecimal growthRate,

    /* 순위 */
    Integer rank) {}
