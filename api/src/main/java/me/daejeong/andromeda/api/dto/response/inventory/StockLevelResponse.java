package me.daejeong.andromeda.api.dto.response.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/* 재고 수준 응답 DTO */
@Builder
public record StockLevelResponse(
    /* 재고 수준 ID */
    Long id,

    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* 로케이션 ID */
    Long locationId,

    /* 로케이션 코드 */
    String locationCode,

    /* 최소 재고 수준 */
    BigDecimal minQuantity,

    /* 최대 재고 수준 */
    BigDecimal maxQuantity,

    /* 발주점 */
    BigDecimal reorderPoint,

    /* 발주 수량 */
    BigDecimal reorderQuantity,

    /* 재고 보충 전략 */
    String replenishmentStrategy,

    /* 현재 재고 수량 */
    BigDecimal currentQuantity,

    /* 현재 가용 수량 */
    BigDecimal currentAvailableQuantity,

    /* 활성 여부 */
    Boolean active,

    /* 생성일시 */
    LocalDateTime createdAt,

    /* 생성자 ID */
    Long createdBy,

    /* 수정일시 */
    LocalDateTime updatedAt,

    /* 수정자 ID */
    Long updatedBy) {}
