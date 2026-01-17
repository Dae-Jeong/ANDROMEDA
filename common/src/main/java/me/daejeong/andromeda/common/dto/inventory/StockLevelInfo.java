package me.daejeong.andromeda.common.dto.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 재고 수준 정보
 *
 * @param id 재고 수준 ID
 * @param productId 제품 ID
 * @param productCode 제품 코드
 * @param productName 제품 이름
 * @param locationId 로케이션 ID
 * @param locationCode 로케이션 코드
 * @param minQuantity 최소 재고 수준
 * @param maxQuantity 최대 재고 수준
 * @param reorderPoint 발주점
 * @param reorderQuantity 발주 수량
 * @param replenishmentStrategy 재고 보충 전략
 * @param currentQuantity 현재 재고 수량
 * @param currentAvailableQuantity 현재 가용 수량
 * @param active 활성 여부
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record StockLevelInfo(
    Long id,
    Long productId,
    String productCode,
    String productName,
    Long locationId,
    String locationCode,
    BigDecimal minQuantity,
    BigDecimal maxQuantity,
    BigDecimal reorderPoint,
    BigDecimal reorderQuantity,
    String replenishmentStrategy,
    BigDecimal currentQuantity,
    BigDecimal currentAvailableQuantity,
    Boolean active,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
