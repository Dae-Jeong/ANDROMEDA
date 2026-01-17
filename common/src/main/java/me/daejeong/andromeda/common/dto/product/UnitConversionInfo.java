package me.daejeong.andromeda.common.dto.product;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 단위 변환 결과 정보
 *
 * @param productId 상품 ID
 * @param fromUnitCode 원본 단위 코드
 * @param fromUnitName 원본 단위 이름
 * @param fromQuantity 원본 수량
 * @param toUnitCode 변환 단위 코드
 * @param toUnitName 변환 단위 이름
 * @param toQuantity 변환 수량
 * @param conversionRate 적용된 변환 비율
 */
@Builder
public record UnitConversionInfo(
    Long productId,
    String fromUnitCode,
    String fromUnitName,
    BigDecimal fromQuantity,
    String toUnitCode,
    String toUnitName,
    BigDecimal toQuantity,
    BigDecimal conversionRate) {}
