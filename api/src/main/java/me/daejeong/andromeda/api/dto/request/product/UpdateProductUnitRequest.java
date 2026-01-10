package me.daejeong.andromeda.api.dto.request.product;

import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import lombok.Builder;

/* 제품 단위 변환 비율 수정 요청 DTO (부분 수정, history 생성) */
@Builder
public record UpdateProductUnitRequest(
    /* 변환 비율 */
    @Positive(message = "변환 비율은 0보다 커야 합니다") BigDecimal conversionRate,

    /* 주 단위 여부 */
    Boolean isPrimary) {}
