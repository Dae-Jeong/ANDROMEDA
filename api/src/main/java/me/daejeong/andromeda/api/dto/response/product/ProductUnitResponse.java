package me.daejeong.andromeda.api.dto.response.product;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/* 제품 단위 응답 DTO */
@Builder
public record ProductUnitResponse(
    /* 제품 단위 ID */
    Long id,

    /* 제품 ID */
    Long productId,

    /* 단위 코드 */
    String unitCode,

    /* 단위 이름 */
    String unitName,

    /* 소수점 허용 여부 */
    Boolean allowDecimal,

    /* 변환 비율 (해당 단위 1개 = 기본 단위 N개) */
    BigDecimal conversionRate,

    /* 주 단위 여부 */
    Boolean isPrimary,

    /* 생성일시 */
    LocalDateTime createdAt,

    /* 생성자 ID */
    Long createdBy,

    /* 수정일시 */
    LocalDateTime updatedAt,

    /* 수정자 ID */
    Long updatedBy) {}
