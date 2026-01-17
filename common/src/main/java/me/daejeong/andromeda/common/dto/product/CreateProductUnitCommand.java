package me.daejeong.andromeda.common.dto.product;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 상품 단위 생성 커맨드
 *
 * @param unitCode 단위 코드
 * @param conversionRate 변환 비율
 * @param isPrimary 주 단위 여부
 */
@Builder
public record CreateProductUnitCommand(
    String unitCode, BigDecimal conversionRate, Boolean isPrimary) {}
