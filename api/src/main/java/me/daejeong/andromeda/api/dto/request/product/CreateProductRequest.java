package me.daejeong.andromeda.api.dto.request.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import me.daejeong.andromeda.common.validation.annotation.ValidProductCode;
import me.daejeong.andromeda.common.validation.annotation.ValidUnitCode;

/* 제품 생성 요청 DTO */
@Builder
public record CreateProductRequest(
    /* 제품 코드 (유일값) */
    @NotBlank(message = "제품 코드는 필수입니다") @ValidProductCode String code,

    /* 제품 이름 */
    @NotBlank(message = "제품 이름은 필수입니다") @Size(max = 200, message = "제품 이름은 200자를 초과할 수 없습니다")
        String name,

    /* 카테고리 ID */
    @NotNull(message = "카테고리 ID는 필수입니다") Long categoryId,

    /* 기본 단위 코드 (예: EA, KG) */
    @NotBlank(message = "기본 단위 코드는 필수입니다") @ValidUnitCode String baseUnitCode,

    /* 제품 설명 (선택) */
    @Size(max = 1000, message = "제품 설명은 1000자를 초과할 수 없습니다") String description,

    /* 제조사 (선택) */
    @Size(max = 200, message = "제조사는 200자를 초과할 수 없습니다") String manufacturer,

    /* 원산지 (선택) */
    @Size(max = 100, message = "원산지는 100자를 초과할 수 없습니다") String origin,

    /* SKU (Stock Keeping Unit, 선택) */
    @Size(max = 100, message = "SKU는 100자를 초과할 수 없습니다") String sku) {}
