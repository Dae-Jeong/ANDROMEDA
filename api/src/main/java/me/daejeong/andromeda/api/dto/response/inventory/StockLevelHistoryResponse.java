package me.daejeong.andromeda.api.dto.response.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/* 재고 수준 변경 이력 응답 DTO */
@Builder
public record StockLevelHistoryResponse(
    /* 이력 ID */
    Long id,

    /* 재고 수준 ID */
    Long stockLevelId,

    /* 변경된 필드 */
    String changedField,

    /* 이전 값 */
    BigDecimal previousValue,

    /* 변경 후 값 */
    BigDecimal newValue,

    /* 변경 사유 */
    String reason,

    /* 변경 일시 */
    LocalDateTime changedAt,

    /* 변경자 ID */
    Long changedBy,

    /* 변경자 이름 */
    String changedByName) {}
