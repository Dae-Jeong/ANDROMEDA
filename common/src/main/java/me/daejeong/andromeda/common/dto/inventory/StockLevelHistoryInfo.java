package me.daejeong.andromeda.common.dto.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 재고 수준 변경 이력 정보
 *
 * @param id 이력 ID
 * @param stockLevelId 재고 수준 ID
 * @param changedField 변경된 필드
 * @param previousValue 이전 값
 * @param newValue 변경 후 값
 * @param reason 변경 사유
 * @param changedAt 변경 일시
 * @param changedBy 변경자 ID
 * @param changedByName 변경자 이름
 */
@Builder
public record StockLevelHistoryInfo(
    Long id,
    Long stockLevelId,
    String changedField,
    BigDecimal previousValue,
    BigDecimal newValue,
    String reason,
    LocalDateTime changedAt,
    Long changedBy,
    String changedByName) {}
