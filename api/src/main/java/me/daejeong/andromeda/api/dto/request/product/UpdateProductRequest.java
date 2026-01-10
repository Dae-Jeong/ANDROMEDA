package me.daejeong.andromeda.api.dto.request.product;

import jakarta.validation.constraints.Size;
import lombok.Builder;

/* 제품 수정 요청 DTO (부분 수정, history 생성) */
@Builder
public record UpdateProductRequest(
    /* 제품 이름 */
    @Size(max = 200, message = "제품 이름은 200자를 초과할 수 없습니다") String name,

    /* 카테고리 ID */
    Long categoryId,

    /* 제품 설명 */
    @Size(max = 1000, message = "제품 설명은 1000자를 초과할 수 없습니다") String description,

    /* 제조사 */
    @Size(max = 200, message = "제조사는 200자를 초과할 수 없습니다") String manufacturer,

    /* 원산지 */
    @Size(max = 100, message = "원산지는 100자를 초과할 수 없습니다") String origin,

    /* SKU */
    @Size(max = 100, message = "SKU는 100자를 초과할 수 없습니다") String sku,

    /* 활성 여부 */
    Boolean active) {}
