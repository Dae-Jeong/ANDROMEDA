package me.daejeong.andromeda.api.dto.response.product;

import java.math.BigDecimal;
import lombok.Builder;

/* 단위 변환 결과 응답 DTO */
@Builder
public record UnitConversionResponse(
    /* 상품 ID */
    Long productId,

    /* 원본 단위 코드 */
    String fromUnitCode,

    /* 원본 단위 이름 */
    String fromUnitName,

    /* 원본 수량 */
    BigDecimal fromQuantity,

    /* 변환 단위 코드 */
    String toUnitCode,

    /* 변환 단위 이름 */
    String toUnitName,

    /* 변환 수량 */
    BigDecimal toQuantity,

    /* 적용된 변환 비율 */
    BigDecimal conversionRate) {}
