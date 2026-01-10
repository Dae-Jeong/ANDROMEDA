package me.daejeong.andromeda.api.dto.request.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/* 카테고리 생성 요청 DTO */
@Builder
public record CreateCategoryRequest(
    /* 카테고리 코드 (유일값) */
    @NotBlank(message = "카테고리 코드는 필수입니다") @Size(max = 50, message = "카테고리 코드는 50자를 초과할 수 없습니다")
        String code,

    /* 카테고리 이름 */
    @NotBlank(message = "카테고리 이름은 필수입니다") @Size(max = 100, message = "카테고리 이름은 100자를 초과할 수 없습니다")
        String name,

    /* 상위 카테고리 ID (선택, null이면 최상위 카테고리) */
    Long parentCategoryId,

    /* 설명 (선택) */
    @Size(max = 500, message = "설명은 500자를 초과할 수 없습니다") String description) {}
