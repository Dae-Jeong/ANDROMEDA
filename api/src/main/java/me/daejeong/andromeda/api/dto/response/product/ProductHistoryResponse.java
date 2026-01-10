package me.daejeong.andromeda.api.dto.response.product;

import java.time.LocalDateTime;
import lombok.Builder;

/* 제품 변경 이력 응답 DTO */
@Builder
public record ProductHistoryResponse(
    /* 이력 ID */
    Long id,

    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* 카테고리 ID */
    Long categoryId,

    /* 카테고리 이름 */
    String categoryName,

    /* 제품 설명 */
    String description,

    /* 제조사 */
    String manufacturer,

    /* 원산지 */
    String origin,

    /* SKU */
    String sku,

    /* 유효 시작일 */
    LocalDateTime validFrom,

    /* 유효 종료일 (null이면 현재 유효) */
    LocalDateTime validTo,

    /* 변경 사유 */
    String changeReason,

    /* 변경자 ID */
    Long changedBy,

    /* 변경자 이름 */
    String changedByName) {}
