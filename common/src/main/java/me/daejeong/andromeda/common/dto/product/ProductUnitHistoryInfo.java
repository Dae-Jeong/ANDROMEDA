package me.daejeong.andromeda.common.dto.product;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 제품 단위 변환 이력 정보
 *
 * @param id 이력 ID
 * @param productId 제품 ID
 * @param productCode 제품 코드
 * @param productName 제품 이름
 * @param unitCode 단위 코드
 * @param unitName 단위 이름
 * @param conversionRate 변환 비율
 * @param validFrom 유효 시작일
 * @param validTo 유효 종료일
 * @param changeReason 변경 사유
 * @param changedBy 변경자 ID
 * @param changedByName 변경자 이름
 */
@Builder
public record ProductUnitHistoryInfo(
    Long id,
    Long productId,
    String productCode,
    String productName,
    String unitCode,
    String unitName,
    BigDecimal conversionRate,
    LocalDateTime validFrom,
    LocalDateTime validTo,
    String changeReason,
    Long changedBy,
    String changedByName) {}
