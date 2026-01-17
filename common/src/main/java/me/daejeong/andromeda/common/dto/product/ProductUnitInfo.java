package me.daejeong.andromeda.common.dto.product;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 제품 단위 정보
 *
 * @param id 제품 단위 ID
 * @param productId 제품 ID
 * @param unitCode 단위 코드
 * @param unitName 단위 이름
 * @param allowDecimal 소수점 허용 여부
 * @param conversionRate 변환 비율 (해당 단위 1개 = 기본 단위 N개)
 * @param isPrimary 주 단위 여부
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record ProductUnitInfo(
    Long id,
    Long productId,
    String unitCode,
    String unitName,
    Boolean allowDecimal,
    BigDecimal conversionRate,
    Boolean isPrimary,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
