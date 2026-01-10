package me.daejeong.andromeda.api.dto.request.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/* 제품 단위 추가 요청 DTO */
@Builder
public record CreateProductUnitRequest(
    /* 단위 코드 */
    @NotBlank(message = "단위 코드는 필수입니다") @Size(max = 10, message = "단위 코드는 10자를 초과할 수 없습니다")
        String unitCode,

    /* 변환 비율 (예: 1 BOX = 20 EA이면 20.0) */
    @NotNull(message = "변환 비율은 필수입니다") @Positive(message = "변환 비율은 0보다 커야 합니다")
        BigDecimal conversionRate,

    /* 주 단위 여부 (기본 표시 단위) */
    Boolean isPrimary) {}
