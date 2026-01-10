package me.daejeong.andromeda.api.dto.response.product;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/* 제품 단위 변환 이력 응답 DTO */
@Builder
public record ProductUnitHistoryResponse(
    /* 이력 ID */
    Long id,

    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* 단위 코드 */
    String unitCode,

    /* 단위 이름 */
    String unitName,

    /* 변환 비율 */
    BigDecimal conversionRate,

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
